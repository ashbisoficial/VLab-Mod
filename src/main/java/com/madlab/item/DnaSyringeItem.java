package com.madlab.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.List;

/** Jeringa de ADN (solo staff): clic derecho sobre un mob vivo -> muestra de ADN. El mob no sufre daño, pero hay una pausa. */
public class DnaSyringeItem extends Item {
    private static final String COOLDOWN = "madlab_dna_until";
    private static final long PAUSE_TICKS = 20L * 60 * 3;

    public DnaSyringeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target.level().isClientSide) return InteractionResult.SUCCESS;
        if (!target.isAlive()) return InteractionResult.PASS;
        var id = ForgeRegistries.ENTITY_TYPES.getKey(target.getType());
        if (id == null) {
            player.displayClientMessage(Component.translatable("msg.madlab.dna_invalid"), true);
            return InteractionResult.CONSUME;
        }
        long now = target.level().getGameTime();
        long until = target.getPersistentData().getLong(COOLDOWN);
        if (until > now) {
            player.displayClientMessage(Component.translatable("msg.madlab.dna_cooldown", (until - now) / 20), true);
            return InteractionResult.CONSUME;
        }
        target.getPersistentData().putLong(COOLDOWN, now + PAUSE_TICKS);
        ItemStack sample;
        if (target instanceof Player victim) {
            sample = DnaSampleItem.ofPlayer(com.madlab.registry.ModItems.DNA_SAMPLE.get(), victim);
            for (Component line : DnaSampleItem.playerReport(sample)) player.sendSystemMessage(line);
        } else if (target instanceof com.madlab.entity.HybridEntity hy) {
            sample = DnaSampleItem.ofHybrid(com.madlab.registry.ModItems.DNA_SAMPLE.get(),
                    hy.parentAId(), hy.parentBId(), hy.variantId());
        } else if (id.getNamespace().equals("madlab")) {
            player.displayClientMessage(Component.translatable("msg.madlab.dna_invalid"), true);
            return InteractionResult.CONSUME;
        } else {
            sample = DnaSampleItem.of(com.madlab.registry.ModItems.DNA_SAMPLE.get(), id.toString());
        }
        if (!player.getInventory().add(sample)) {
            player.drop(sample, false);
        }
        target.level().playSound(null, target.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.4F);
        player.displayClientMessage(Component.translatable("msg.madlab.dna_taken", target.getDisplayName()), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.madlab.syringe"));
    }
}
