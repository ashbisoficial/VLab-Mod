package com.madlab.block;

import com.madlab.entity.HybridEntity;
import com.madlab.item.DnaSampleItem;
import com.madlab.item.MobCapsuleItem;
import com.madlab.network.MadLabNet;
import com.madlab.network.OpenMachinePacket;
import com.madlab.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraftforge.network.PacketDistributor;

import java.util.Random;
import java.util.UUID;

/**
 * Máquinas del staff (sin receta). Clic derecho con una Cápsula con mob o una muestra de ADN
 * abre una pantalla con el sujeto y sus características; los botones actúan sobre el ítem en la mano.
 */
public class MachineBlock extends BigDecorBlock {
    public enum Kind { MUTATOR, CLONER, ANALYZER, MICROSCOPE }

    private static final UUID MUT_HP = UUID.fromString("5b7d0c8e-1111-4a6e-9a11-0a1b2c3d4e01");
    private static final UUID MUT_SPEED = UUID.fromString("5b7d0c8e-1111-4a6e-9a11-0a1b2c3d4e02");
    private static final UUID MUT_DMG = UUID.fromString("5b7d0c8e-1111-4a6e-9a11-0a1b2c3d4e03");
    private static final String[] VIRUS = {"Z-17", "Cepa Zeta", "Moho Gris", "Pústula Verde", "Gripe Mutante", "Hongo Carmesí", "Plaga N-9"};

    private final Kind kind;

    public MachineBlock(Properties properties, BigDecorSpec spec, Kind kind) {
        super(properties, spec);
        this.kind = kind;
    }

    private static boolean hasSubject(ItemStack held) {
        if (held.getItem() instanceof MobCapsuleItem) return MobCapsuleItem.hasMob(held);
        return held.getItem() instanceof DnaSampleItem
                && (DnaSampleItem.getDna(held) != null || DnaSampleItem.isPlayerSample(held));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!hasSubject(held) || !(player instanceof ServerPlayer sp)) {
            player.displayClientMessage(Component.translatable("msg.madlab.machine_help." + kind.name().toLowerCase()), true);
            return InteractionResult.CONSUME;
        }
        send(sp, pos, held);
        return InteractionResult.CONSUME;
    }

    private void send(ServerPlayer player, BlockPos pos, ItemStack held) {
        CompoundTag data = scan(player.serverLevel(), held);
        MadLabNet.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenMachinePacket(kind.name(), pos, data));
    }

    private static ItemStack findSubject(Player player) {
        for (InteractionHand h : InteractionHand.values()) {
            ItemStack s = player.getItemInHand(h);
            if (hasSubject(s)) return s;
        }
        return ItemStack.EMPTY;
    }

    /** Botón pulsado en la pantalla. */
    public void handleAction(ServerLevel level, BlockPos pos, ServerPlayer player, int action) {
        ItemStack held = findSubject(player);
        if (held.isEmpty()) return;
        boolean capsule = held.getItem() instanceof MobCapsuleItem;
        if (action == 0 && kind == Kind.MUTATOR) mutate(level, pos, player, held, capsule);
        else if (action == 1 && kind == Kind.CLONER) clone(level, pos, player, held, capsule);
        send(player, pos, findSubject(player).isEmpty() ? held : findSubject(player));
    }

    // ------------------------------------------------------------ escaneo
    private static void line(ListTag lines, Component c) {
        lines.add(StringTag.valueOf(Component.Serializer.toJson(c)));
    }

    private static CompoundTag mobOf(ItemStack held) {
        if (held.getItem() instanceof MobCapsuleItem) return MobCapsuleItem.getMob(held).copy();
        return DnaSampleItem.mobTag(held);
    }

    /** Datos que se mandan a la pantalla: nombre, mob a dibujar, líneas de características y datos para el microscopio. */
    public static CompoundTag scan(ServerLevel level, ItemStack held) {
        CompoundTag data = new CompoundTag();
        ListTag lines = new ListTag();
        long seed;
        int mutations = 0;
        if (DnaSampleItem.isPlayerSample(held)) {
            String name = held.getTag().getString("PlayerName");
            data.putString("Name", Component.Serializer.toJson(Component.translatable("item.madlab.dna_sample.player", name)));
            data.putBoolean("Player", true);
            for (Component c : DnaSampleItem.playerReport(held)) line(lines, c);
            seed = name.hashCode() * 31L + held.getTag().getInt("IQ");
        } else {
            CompoundTag tag = mobOf(held);
            var entity = tag == null ? null : EntityType.create(tag, level).orElse(null);
            if (!(entity instanceof LivingEntity mob)) {
                data.putString("Name", Component.Serializer.toJson(Component.translatable("msg.madlab.machine_fail")));
                data.put("Lines", lines);
                return data;
            }
            data.put("Mob", tag);
            mutations = mob.getPersistentData().getInt("madlab_mutations");
            Component title = mob.getDisplayName();
            if (mob instanceof HybridEntity hy) {
                var v = hy.variant();
                title = Component.literal(v == null ? hy.variantId() : v.name());
                line(lines, Component.translatable("scan.madlab.hybrid"));
                line(lines, Component.translatable("scan.madlab.parents", parentName(hy.parentAId()), parentName(hy.parentBId())));
                if (v != null) line(lines, Component.translatable(v.useful() ? "scan.madlab.useful" : "scan.madlab.hostile"));
            } else {
                line(lines, Component.translatable("scan.madlab.species", mob.getType().getDescription()));
            }
            data.putString("Name", Component.Serializer.toJson(title));
            line(lines, Component.translatable("scan.madlab.health", String.format("%.0f", mob.getMaxHealth())));
            line(lines, Component.translatable("scan.madlab.speed", String.format("%.2f", mob.getAttributeValue(Attributes.MOVEMENT_SPEED))));
            line(lines, Component.translatable("scan.madlab.damage", mob.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)
                    ? String.format("%.1f", mob.getAttributeValue(Attributes.ATTACK_DAMAGE)) : "-"));
            line(lines, Component.translatable("scan.madlab.mutations", mutations));
            seed = tag.getString("id").hashCode() * 131L + tag.getString("Variant").hashCode();
        }
        Random r = new Random(seed);
        int infected = Math.min(95, 4 + r.nextInt(30) + mutations * 12);
        data.putInt("Infected", infected);
        data.putLong("Seed", seed);
        data.putInt("Mutations", mutations);
        data.putString("Virus", VIRUS[r.nextInt(VIRUS.length)]);
        data.put("Lines", lines);
        return data;
    }

    private static Component parentName(String id) {
        return EntityType.byString(id).map(EntityType::getDescription).orElse(Component.literal(id));
    }

    // ------------------------------------------------------------ acciones
    private void mutate(ServerLevel level, BlockPos pos, Player player, ItemStack held, boolean capsule) {
        if (!capsule) {
            player.displayClientMessage(Component.translatable("msg.madlab.needs_capsule"), true);
            return;
        }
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
        ItemStack copy;
        if (capsule) {
            copy = held.copy();
            copy.setCount(1);
        } else {
            CompoundTag tag = DnaSampleItem.mobTag(held);
            if (tag == null) {
                player.displayClientMessage(Component.translatable("msg.madlab.machine_fail"), true);
                return;
            }
            copy = new ItemStack(ModItems.MOB_CAPSULE.get());
            MobCapsuleItem.setMob(copy, tag);
            if (!player.getAbilities().instabuild) held.shrink(1);
        }
        if (!player.getInventory().add(copy)) player.drop(copy, false);
        effects(level, pos, ParticleTypes.HAPPY_VILLAGER, SoundEvents.BREWING_STAND_BREW);
        player.displayClientMessage(Component.translatable("msg.madlab.cloned"), true);
    }

    private static void effects(ServerLevel level, BlockPos pos, net.minecraft.core.particles.ParticleOptions p,
                                net.minecraft.sounds.SoundEvent sound) {
        level.sendParticles(p, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 20, 0.3, 0.4, 0.3, 0.05);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.8F, 1.0F);
    }
}
