package com.madlab.block;

import com.madlab.item.DnaSampleItem;
import com.madlab.item.MobCapsuleItem;
import com.madlab.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.UUID;

/** Máquinas del staff que trabajan con Cápsulas y muestras de ADN. Sin receta. */
public class MachineBlock extends BigDecorBlock {
    public enum Kind { MUTATOR, CLONER, ANALYZER }

    private static final UUID MUT_HP = UUID.fromString("5b7d0c8e-1111-4a6e-9a11-0a1b2c3d4e01");
    private static final UUID MUT_SPEED = UUID.fromString("5b7d0c8e-1111-4a6e-9a11-0a1b2c3d4e02");
    private static final UUID MUT_DMG = UUID.fromString("5b7d0c8e-1111-4a6e-9a11-0a1b2c3d4e03");

    private final Kind kind;

    public MachineBlock(Properties properties, BigDecorSpec spec, Kind kind) {
        super(properties, spec);
        this.kind = kind;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        boolean capsule = held.getItem() instanceof MobCapsuleItem && MobCapsuleItem.hasMob(held);
        boolean sample = held.getItem() instanceof DnaSampleItem && DnaSampleItem.getDna(held) != null;
        if (level.isClientSide) return (capsule || sample) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        if (!capsule && !sample) {
            player.displayClientMessage(Component.translatable("msg.madlab.machine_help." + kind.name().toLowerCase()), true);
            return InteractionResult.CONSUME;
        }
        ServerLevel server = (ServerLevel) level;
        switch (kind) {
            case MUTATOR -> mutate(server, pos, player, held, capsule);
            case CLONER -> clone(server, pos, player, held, capsule);
            case ANALYZER -> analyze(server, pos, player, held, capsule);
        }
        return InteractionResult.CONSUME;
    }

    private static CompoundTag mobTag(ItemStack held, boolean capsule) {
        if (capsule) return MobCapsuleItem.getMob(held).copy();
        CompoundTag t = new CompoundTag();
        t.putString("id", DnaSampleItem.getDna(held));
        return t;
    }

    private void mutate(ServerLevel level, BlockPos pos, Player player, ItemStack held, boolean capsule) {
        if (!capsule) {
            player.displayClientMessage(Component.translatable("msg.madlab.needs_capsule"), true);
            return;
        }
        if (player.getCooldowns().isOnCooldown(held.getItem())) return;
        CompoundTag tag = MobCapsuleItem.getMob(held).copy();
        var entity = EntityType.create(tag, level).orElse(null);
        if (!(entity instanceof LivingEntity mob)) {
            player.displayClientMessage(Component.translatable("msg.madlab.machine_fail"), true);
            return;
        }
        int done = mob.getPersistentData().getInt("madlab_mutations");
        if (done >= 3) {
            player.displayClientMessage(Component.translatable("msg.madlab.mutation_max"), true);
            return;
        }
        int pick = level.random.nextInt(4);
        String name;
        switch (pick) {
            case 0 -> { name = "vigor"; ok(mob, Attributes.MAX_HEALTH, MUT_HP, 0.5); mob.setHealth(mob.getMaxHealth()); }
            case 1 -> { name = "swift"; ok(mob, Attributes.MOVEMENT_SPEED, MUT_SPEED, 0.3); }
            case 2 -> { name = "brutal"; ok(mob, Attributes.ATTACK_DAMAGE, MUT_DMG, 0.4); }
            default -> { name = "glow"; mob.setGlowingTag(true); }
        }
        mob.getPersistentData().putInt("madlab_mutations", done + 1);
        CompoundTag out = new CompoundTag();
        mob.save(out);
        out.remove("UUID");
        MobCapsuleItem.setMob(held, out);
        player.getCooldowns().addCooldown(held.getItem(), 40);
        effects(level, pos, ParticleTypes.ELECTRIC_SPARK, SoundEvents.BEACON_ACTIVATE);
        player.displayClientMessage(Component.translatable("msg.madlab.mutated", Component.translatable("mutation.madlab." + name)), true);
    }

    private static void ok(LivingEntity mob, Attribute attr, UUID id, double amount) {
        AttributeInstance inst = mob.getAttribute(attr);
        if (inst != null && inst.getModifier(id) == null) {
            inst.addPermanentModifier(new AttributeModifier(id, "madlab_mutation", amount, AttributeModifier.Operation.MULTIPLY_BASE));
        }
    }

    private void clone(ServerLevel level, BlockPos pos, Player player, ItemStack held, boolean capsule) {
        if (player.getCooldowns().isOnCooldown(held.getItem())) return;
        ItemStack copy;
        if (capsule) {
            copy = held.copy();
            copy.setCount(1);
        } else {
            copy = new ItemStack(ModItems.MOB_CAPSULE.get());
            MobCapsuleItem.setMob(copy, mobTag(held, false));
            if (!player.getAbilities().instabuild) held.shrink(1);
        }
        if (!player.getInventory().add(copy)) player.drop(copy, false);
        if (capsule) player.getCooldowns().addCooldown(held.getItem(), 100);
        effects(level, pos, ParticleTypes.HAPPY_VILLAGER, SoundEvents.BREWING_STAND_BREW);
        player.displayClientMessage(Component.translatable("msg.madlab.cloned"), true);
    }

    private void analyze(ServerLevel level, BlockPos pos, Player player, ItemStack held, boolean capsule) {
        var entity = EntityType.create(mobTag(held, capsule), level).orElse(null);
        if (!(entity instanceof LivingEntity mob)) {
            player.displayClientMessage(Component.translatable("msg.madlab.machine_fail"), true);
            return;
        }
        player.sendSystemMessage(Component.translatable("msg.madlab.analysis", mob.getDisplayName(),
                String.format("%.0f", mob.getMaxHealth()),
                String.format("%.2f", mob.getAttributeValue(Attributes.MOVEMENT_SPEED)),
                mob.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)
                        ? String.format("%.1f", mob.getAttributeValue(Attributes.ATTACK_DAMAGE)) : "-"));
        level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.get(), SoundSource.BLOCKS, 0.8F, 1.6F);
    }

    private static void effects(ServerLevel level, BlockPos pos, net.minecraft.core.particles.ParticleOptions p,
                                net.minecraft.sounds.SoundEvent sound) {
        level.sendParticles(p, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 20, 0.3, 0.4, 0.3, 0.05);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.8F, 1.0F);
    }
}
