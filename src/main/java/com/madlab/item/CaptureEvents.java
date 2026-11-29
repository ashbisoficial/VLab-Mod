package com.madlab.item;

import com.madlab.MadLab;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Hace que la cápsula capture al mob ANTES de que el mob procese el clic (aldeanos, etc.). */
@Mod.EventBusSubscriber(modid = MadLab.MODID)
public final class CaptureEvents {
    private CaptureEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getItemStack().getItem() instanceof MobCapsuleItem)) return;
        if (!(event.getTarget() instanceof LivingEntity target)) return;

        if (MobCapsuleItem.tryCapture(event.getEntity(), event.getHand(), target)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.CONSUME);
        }
    }
}
