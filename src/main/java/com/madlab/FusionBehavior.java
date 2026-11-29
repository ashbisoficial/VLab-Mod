package com.madlab;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;

/**
 * Comportamiento de los mobs que salen de la fusión (se marcan con una etiqueta,
 * así sobreviven a reinicios y no dependen de goals de la IA).
 * - HOSTIL: persigue y ataca a jugadores cercanos.
 * - ÚTIL: nunca ataca a jugadores y defiende la zona contra monstruos.
 */
@Mod.EventBusSubscriber(modid = MadLab.MODID)
public final class FusionBehavior {
    public static final String TAG_USEFUL = "madlab_useful";
    public static final String TAG_HOSTILE = "madlab_hostile";

    private static final double HOSTILE_RANGE = 20.0;
    private static final double DEFENSE_RANGE = 14.0;
    private static final float DEFAULT_DAMAGE = 3.0F;

    private FusionBehavior() {}

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide || mob.getTags().isEmpty()) return;

        boolean useful = mob.getTags().contains(TAG_USEFUL);
        boolean hostile = mob.getTags().contains(TAG_HOSTILE);
        if (!useful && !hostile) return;

        // Un mob útil jamás apunta a un jugador, aunque su IA original lo quiera.
        if (useful && mob.getTarget() instanceof Player) {
            mob.setTarget(null);
        }
        if (mob.tickCount % 10 != 0) return;

        LivingEntity target = hostile ? findPlayer(mob) : findMonster(mob);
        if (target == null) return;

        mob.setTarget(target);
        double reach = mob.getBbWidth() * 2.0F + target.getBbWidth();
        if (mob.distanceToSqr(target) <= reach * reach) {
            if (mob.tickCount % 20 == 0) {
                mob.swing(InteractionHand.MAIN_HAND);
                target.hurt(mob.damageSources().mobAttack(mob), damageOf(mob));
            }
        } else {
            mob.getNavigation().moveTo(target, 1.2);
        }
    }

    private static LivingEntity findPlayer(Mob mob) {
        return mob.level().getNearestPlayer(mob.getX(), mob.getY(), mob.getZ(), HOSTILE_RANGE,
                EntitySelector.NO_CREATIVE_OR_SPECTATOR);
    }

    private static LivingEntity findMonster(Mob mob) {
        List<Monster> list = mob.level().getEntitiesOfClass(Monster.class,
                mob.getBoundingBox().inflate(DEFENSE_RANGE),
                m -> m.isAlive() && !m.getTags().contains(TAG_USEFUL));
        return list.stream().min(Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);
    }

    private static float damageOf(Mob mob) {
        AttributeInstance attr = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        return attr == null ? DEFAULT_DAMAGE : (float) attr.getValue();
    }
}
