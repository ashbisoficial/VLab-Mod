package com.madlab;

import com.madlab.entity.HybridEntity;
import com.madlab.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Pequeñas interacciones propias de cada híbrido (ordeñar, esquilar, producir objetos). */
@Mod.EventBusSubscriber(modid = MadLab.MODID)
public final class HybridInteractions {
    private HybridInteractions() {}

    private static boolean ready(HybridEntity e, String key, long pause) {
        long now = e.level().getGameTime();
        if (e.getPersistentData().getLong(key) > now) return false;
        e.getPersistentData().putLong(key, now + pause);
        return true;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide() || !(event.getTarget() instanceof HybridEntity e)) return;
        var variant = e.variant();
        if (variant == null) return;
        Player player = event.getEntity();
        InteractionHand hand = event.getHand();
        ItemStack held = player.getItemInHand(hand);
        String id = variant.id();

        // Vacabeja + cubo -> leche con miel
        if (id.equals("vacabeja") && held.is(Items.BUCKET)) {
            finish(event, e, player, hand, held);
            if (ready(e, "madlab_milk", 20 * 60 * 5)) {
                e.playSound(SoundEvents.COW_MILK, 1.0F, 1.0F);
                give(player, hand, held, new ItemStack(ModItems.HONEY_MILK_BUCKET.get()));
            } else {
                player.displayClientMessage(Component.translatable("msg.madlab.not_yet"), true);
            }
            return;
        }
        // Creeoveja + tijeras -> lana verde (y a veces pólvora)
        if (id.equals("creeoveja") && held.is(Items.SHEARS)) {
            finish(event, e, player, hand, held);
            if (ready(e, "madlab_shear", 20 * 150)) {
                e.level().playSound(null, e.blockPosition(), SoundEvents.SHEEP_SHEAR, SoundSource.NEUTRAL, 1.0F, 1.0F);
                e.spawnAtLocation(new ItemStack(Items.LIME_WOOL, 1 + e.getRandom().nextInt(2)), 1.0F);
                if (e.getRandom().nextInt(4) == 0) e.spawnAtLocation(new ItemStack(Items.GUNPOWDER), 1.0F);
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            } else {
                player.displayClientMessage(Component.translatable("msg.madlab.not_yet"), true);
            }
            return;
        }
        // Híbridos con alas de abeja + botella de vidrio -> néctar mutante
        if ((id.equals("cerdeja") || id.equals("vacabeja") || id.equals("zorrabeja") || id.equals("aranabeja"))
                && held.is(Items.GLASS_BOTTLE)) {
            finish(event, e, player, hand, held);
            if (ready(e, "madlab_nectar", 20 * 240)) {
                e.playSound(SoundEvents.BOTTLE_FILL, 1.0F, 1.0F);
                give(player, hand, held, new ItemStack(ModItems.MUTANT_NECTAR.get()));
            } else {
                player.displayClientMessage(Component.translatable("msg.madlab.not_yet"), true);
            }
            return;
        }
        // Cerdeja / Zorrabeja / Arañabeja + tijeras -> panal
        if ((id.equals("cerdeja") || id.equals("zorrabeja") || id.equals("aranabeja")) && held.is(Items.SHEARS)) {
            finish(event, e, player, hand, held);
            if (ready(e, "madlab_comb", 20 * 300)) {
                e.level().playSound(null, e.blockPosition(), SoundEvents.BEEHIVE_SHEAR, SoundSource.NEUTRAL, 1.0F, 1.0F);
                e.spawnAtLocation(new ItemStack(Items.HONEYCOMB, 1 + e.getRandom().nextInt(2)), 1.0F);
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            } else {
                player.displayClientMessage(Component.translatable("msg.madlab.not_yet"), true);
            }
        }
    }

    private static void finish(PlayerInteractEvent.EntityInteract event, HybridEntity e, Player player,
                               InteractionHand hand, ItemStack held) {
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
    }

    private static void give(Player player, InteractionHand hand, ItemStack held, ItemStack result) {
        if (player.getAbilities().instabuild) {
            if (!player.getInventory().add(result)) player.drop(result, false);
            return;
        }
        held.shrink(1);
        if (held.isEmpty()) {
            player.setItemInHand(hand, result);
        } else if (!player.getInventory().add(result)) {
            player.drop(result, false);
        }
    }

    /** Producción pasiva (se llama desde el tick del comportamiento). */
    public static void passive(HybridEntity e) {
        var variant = e.variant();
        if (variant == null || e.tickCount % 200 != 0) return;
        switch (variant.id()) {
            case "gallaloro" -> {
                if (e.getRandom().nextInt(25) == 0) {
                    e.spawnAtLocation(new ItemStack(e.getRandom().nextBoolean() ? Items.EGG : Items.FEATHER), 0.3F);
                    e.playSound(SoundEvents.CHICKEN_EGG, 1.0F, 1.0F);
                }
            }
            case "calacerdo" -> {
                if (e.isInWater() && e.getRandom().nextInt(25) == 0) e.spawnAtLocation(new ItemStack(Items.INK_SAC), 0.3F);
            }
            default -> { }
        }
    }
}
