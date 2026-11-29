package com.madlab;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Comportamiento de los mobs que salen de la fusión. Todo va con etiquetas y
 * datos persistentes, así sobrevive a reinicios y no depende de goals de la IA.
 *
 * - HOSTIL: persigue y ataca a jugadores cercanos.
 * - ÚTIL: no ataca a jugadores y defiende la zona contra monstruos, PERO si un
 *   jugador le pega se enfurece (como las abejas) y lo persigue 30 segundos.
 * - VOLADOR (madlab_fly): flota y vuela hacia su objetivo (híbridos con alas).
 */
@Mod.EventBusSubscriber(modid = MadLab.MODID)
public final class FusionBehavior {
    public static final String TAG_USEFUL = "madlab_useful";
    public static final String TAG_HOSTILE = "madlab_hostile";
    public static final String TAG_FLY = "madlab_fly";

    private static final String HIT_PREFIX = "madlab_hit_";
    private static final String ANGER_UNTIL = "madlab_anger_until";
    private static final String ANGER_TARGET = "madlab_anger_target";

    private static final int ANGER_TICKS = 20 * 30;
    private static final double HOSTILE_RANGE = 20.0;
    private static final double DEFENSE_RANGE = 14.0;
    private static final float DEFAULT_DAMAGE = 3.0F;
    private static final double FLY_SPEED = 0.22;

    /** Mobs que vuelan por naturaleza: su habilidad se hereda como alas. */
    private static final Set<String> FLIERS = Set.of(
            "minecraft:bee", "minecraft:bat", "minecraft:parrot", "minecraft:allay",
            "minecraft:vex", "minecraft:phantom", "minecraft:ghast", "minecraft:blaze");

    /** Ataques especiales que se heredan al híbrido. */
    private static final Map<String, String> TRAITS = Map.of(
            "minecraft:spider", "poison",
            "minecraft:cave_spider", "poison",
            "minecraft:bee", "poison",
            "minecraft:wither_skeleton", "wither",
            "minecraft:husk", "hunger",
            "minecraft:stray", "slow",
            "minecraft:blaze", "fire");

    private static final Map<String, String> ABILITIES = Map.of(
            "minecraft:creeper", "explode",
            "minecraft:skeleton", "shoot",
            "minecraft:stray", "shoot",
            "minecraft:pillager", "shoot",
            "minecraft:wither_skeleton", "shoot");

    private FusionBehavior() {}

    public static boolean isFlier(EntityType<?> type) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
        return id != null && FLIERS.contains(id.toString());
    }

    /** Marca al híbrido con los ataques especiales de sus padres. */
    public static void inheritTraits(Entity result, EntityType<?>... parents) {
        for (EntityType<?> parent : parents) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(parent);
            String trait = id == null ? null : TRAITS.get(id.toString());
            if (trait != null) {
                result.addTag(HIT_PREFIX + trait);
            }
            String ability = id == null ? null : ABILITIES.get(id.toString());
            if (ability != null) {
                result.addTag(HIT_PREFIX + ability);
            }
        }
    }

    // ------------------------------------------------------------------ daño recibido / causado

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        Entity source = event.getSource().getEntity();
        if (!(source instanceof LivingEntity attacker) || attacker == victim) return;

        // Un híbrido ÚTIL al que le pegan se enfurece contra quien lo golpeó.
        if (victim instanceof Mob mob && !mob.level().isClientSide
                && mob.getTags().contains(TAG_USEFUL) && !attacker.getTags().contains(TAG_USEFUL)) {
            CompoundTag data = mob.getPersistentData();
            data.putLong(ANGER_UNTIL, mob.level().getGameTime() + ANGER_TICKS);
            data.putUUID(ANGER_TARGET, attacker.getUUID());
            mob.setTarget(attacker);
        }

        // Ataques especiales heredados.
        if (!attacker.getTags().isEmpty()) {
            Set<String> tags = attacker.getTags();
            if (tags.contains(HIT_PREFIX + "poison")) victim.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
            if (tags.contains(HIT_PREFIX + "wither")) victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 100));
            if (tags.contains(HIT_PREFIX + "hunger")) victim.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200));
            if (tags.contains(HIT_PREFIX + "slow")) victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100));
            if (tags.contains(HIT_PREFIX + "fire")) victim.setSecondsOnFire(5);
        }
    }

    // ------------------------------------------------------------------ comportamiento cada tick

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)
                || mob.getTags().isEmpty()) return;

        boolean useful = mob.getTags().contains(TAG_USEFUL);
        boolean hostile = mob.getTags().contains(TAG_HOSTILE);
        if (!useful && !hostile) return;
        boolean fly = mob.getTags().contains(TAG_FLY);
        if (fly) {
            mob.setNoGravity(true);
        }

        if (mob instanceof com.madlab.entity.HybridEntity hybrid) {
            HybridInteractions.passive(hybrid);
        }
        Set<String> tg = mob.getTags();
        if (tg.contains(HIT_PREFIX + "climb") && mob.horizontalCollision) {
            Vec3 dm = mob.getDeltaMovement();
            mob.setDeltaMovement(dm.x, 0.22, dm.z); // trepa paredes como las arañas
        }
        if (tg.contains(HIT_PREFIX + "glide") && !mob.onGround()) {
            Vec3 dm = mob.getDeltaMovement();
            if (dm.y < -0.08) mob.setDeltaMovement(dm.x, -0.08, dm.z); // planea
            mob.fallDistance = 0.0F;
        }

        LivingEntity angry = useful ? angerTarget(level, mob) : null;
        // Un mob útil no apunta a jugadores salvo que lo hayan atacado.
        if (useful && angry == null && mob.getTarget() instanceof Player) {
            mob.setTarget(null);
        }

        LivingEntity target;
        if (angry != null) {
            target = angry;
            mob.setTarget(angry);
        } else if (mob.tickCount % 10 == 0) {
            target = hostile ? findPlayer(mob) : findMonster(mob);
            if (target != null) {
                mob.setTarget(target);
            }
        } else {
            LivingEntity current = mob.getTarget();
            target = current != null && current.isAlive() ? current : null;
        }

        if (target == null) {
            mob.setAggressive(false);
            if (fly) hover(mob);
            return;
        }

        double reach = mob.getBbWidth() * 2.0F + target.getBbWidth();
        boolean inReach = mob.distanceToSqr(target) <= reach * reach;

        Set<String> tags = mob.getTags();
        boolean shooter = tags.contains(HIT_PREFIX + "shoot");
        double distSqr = mob.distanceToSqr(target);
        boolean holdFire = shooter && distSqr <= 100.0 && mob.hasLineOfSight(target);
        if (shooter && distSqr <= 256.0 && mob.tickCount % 30 == 0 && mob.hasLineOfSight(target)) {
            net.minecraft.world.entity.projectile.Arrow arrow = new net.minecraft.world.entity.projectile.Arrow(level, mob);
            double dx = target.getX() - mob.getX();
            double dy = target.getEyeY() - 1.1 - arrow.getY();
            double dz = target.getZ() - mob.getZ();
            arrow.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2, dz, 1.6F, 4.0F);
            level.addFreshEntity(arrow);
        }
        if (tags.contains(HIT_PREFIX + "explode") && inReach) {
            level.explode(mob, mob.getX(), mob.getY(), mob.getZ(), 2.5F,
                    net.minecraft.world.level.Level.ExplosionInteraction.MOB);
            mob.discard();
            return;
        }

        // ---- saltos y destellos
        if (tags.contains(HIT_PREFIX + "leap") && mob.onGround() && distSqr > 9.0 && distSqr < 144.0
                && mob.tickCount % 40 == 0) {
            Vec3 dir = target.position().subtract(mob.position()).multiply(1, 0, 1).normalize();
            mob.setDeltaMovement(dir.x * 0.9, 0.55, dir.z * 0.9);
            mob.hasImpulse = true;
        }
        if (tags.contains(HIT_PREFIX + "blink") && distSqr > 100.0 && mob.tickCount % 60 == 0) {
            double tx = target.getX() + (mob.getRandom().nextDouble() - 0.5) * 6.0;
            double tz = target.getZ() + (mob.getRandom().nextDouble() - 0.5) * 6.0;
            if (mob.randomTeleport(tx, target.getY(), tz, true)) {
                level.sendParticles(ParticleTypes.PORTAL, mob.getX(), mob.getY() + 1.0, mob.getZ(), 20, 0.4, 0.8, 0.4, 0.2);
            }
        }
        mob.setAggressive(shooter || inReach);

        // ---- habilidades de jefes
        boolean fireballer = tags.contains(HIT_PREFIX + "fireball");
        if (fireballer && distSqr <= 1600.0 && mob.hasLineOfSight(target)) {
            int phase = mob.tickCount % 70;
            if (phase == 0 || phase == 8 || phase == 16) {
                double dx = target.getX() - mob.getX();
                double dy = target.getY(0.5) - mob.getY(0.5);
                double dz = target.getZ() - mob.getZ();
                net.minecraft.world.entity.projectile.SmallFireball fb =
                        new net.minecraft.world.entity.projectile.SmallFireball(level, mob, dx, dy, dz);
                fb.setPos(mob.getX() + dx * 0.02, mob.getY(0.5), mob.getZ() + dz * 0.02);
                level.addFreshEntity(fb);
            }
        }
        if (tags.contains(HIT_PREFIX + "sonic") && distSqr <= 400.0 && mob.tickCount % 80 == 0
                && mob.hasLineOfSight(target)) {
            Vec3 from = mob.position().add(0.0, mob.getBbHeight() * 0.6, 0.0);
            Vec3 to = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
            Vec3 dir = to.subtract(from);
            double len = dir.length();
            for (int i = 1; i < (int) len; i += 2) {
                Vec3 p = from.add(dir.scale(i / len));
                level.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
            level.playSound(null, mob.blockPosition(), net.minecraft.sounds.SoundEvents.WARDEN_SONIC_BOOM,
                    net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 1.0F);
            target.hurt(mob.damageSources().sonicBoom(mob), 10.0F);
            Vec3 push = dir.normalize();
            target.setDeltaMovement(target.getDeltaMovement().add(push.x * 1.5, 0.5, push.z * 1.5));
            target.hurtMarked = true;
        }
        if (tags.contains(HIT_PREFIX + "teleport") && distSqr > 49.0 && mob.tickCount % 60 == 0
                && mob.getRandom().nextInt(3) != 0) {
            Vec3 back = target.getLookAngle().multiply(1, 0, 1).normalize().scale(-3.0);
            double tx = target.getX() + back.x, tz = target.getZ() + back.z;
            if (mob.randomTeleport(tx, target.getY(), tz, true)) {
                level.sendParticles(ParticleTypes.PORTAL, mob.getX(), mob.getY() + 1.0, mob.getZ(), 30, 0.5, 1.0, 0.5, 0.2);
                level.playSound(null, mob.blockPosition(), net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT,
                        net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.0F);
            }
        }

        if (holdFire) {
            mob.getNavigation().stop();
        } else if (fireballer && distSqr <= 576.0) {
            hover(mob);
        } else if (fly) {
            flyToward(mob, target);
        } else if (!inReach && mob.tickCount % 5 == 0) {
            mob.getNavigation().moveTo(target, 1.3);
        }
        if (inReach && mob.tickCount % 20 == 0) {
            mob.swing(InteractionHand.MAIN_HAND);
            target.hurt(mob.damageSources().mobAttack(mob), damageOf(mob));
            if (tags.contains(HIT_PREFIX + "charge")) {
                Vec3 push = target.position().subtract(mob.position()).multiply(1, 0, 1).normalize();
                target.setDeltaMovement(target.getDeltaMovement().add(push.x * 1.6, 0.9, push.z * 1.6));
                target.hurtMarked = true;
            }
        }
        if (angry != null && mob.tickCount % 10 == 0) {
            level.sendParticles(ParticleTypes.ANGRY_VILLAGER, mob.getX(), mob.getEyeY() + 0.3, mob.getZ(),
                    1, 0.25, 0.1, 0.25, 0.0);
        }
    }

    // ------------------------------------------------------------------ utilidades

    @Nullable
    private static LivingEntity angerTarget(ServerLevel level, Mob mob) {
        CompoundTag data = mob.getPersistentData();
        if (!data.contains(ANGER_UNTIL)) return null;
        if (level.getGameTime() > data.getLong(ANGER_UNTIL) || !data.hasUUID(ANGER_TARGET)) {
            data.remove(ANGER_UNTIL);
            data.remove(ANGER_TARGET);
            return null;
        }
        Entity entity = level.getEntity(data.getUUID(ANGER_TARGET));
        return entity instanceof LivingEntity living && living.isAlive() ? living : null;
    }

    @Nullable
    private static LivingEntity findPlayer(Mob mob) {
        return mob.level().getNearestPlayer(mob.getX(), mob.getY(), mob.getZ(), HOSTILE_RANGE,
                EntitySelector.NO_CREATIVE_OR_SPECTATOR);
    }

    @Nullable
    private static LivingEntity findMonster(Mob mob) {
        List<Monster> list = mob.level().getEntitiesOfClass(Monster.class,
                mob.getBoundingBox().inflate(DEFENSE_RANGE),
                m -> m.isAlive() && !m.getTags().contains(TAG_USEFUL));
        return list.stream().min(Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);
    }

    private static float damageOf(Mob mob) {
        AttributeInstance attr = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        return attr == null ? DEFAULT_DAMAGE : (float) Math.max(attr.getValue(), 2.0);
    }

    /** Vuela en línea recta hacia el objetivo. */
    private static void flyToward(Mob mob, LivingEntity target) {
        Vec3 to = new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ())
                .subtract(mob.getX(), mob.getY() + mob.getBbHeight() * 0.5, mob.getZ());
        double length = to.length();
        if (length < 0.6) {
            mob.setDeltaMovement(Vec3.ZERO);
        } else {
            mob.setDeltaMovement(to.scale(FLY_SPEED / length));
        }
        faceHorizontally(mob, to);
    }

    /** Flota a ~2.5 bloques del suelo y vaga despacio. */
    private static void hover(Mob mob) {
        int ground = mob.level().getHeight(Heightmap.Types.MOTION_BLOCKING, mob.getBlockX(), mob.getBlockZ());
        double climb = Mth.clamp((ground + 2.5 - mob.getY()) * 0.15, -0.1, 0.1);
        Vec3 v = mob.getDeltaMovement();
        double vx = v.x * 0.9;
        double vz = v.z * 0.9;
        if (mob.tickCount % 40 == 0 && mob.getRandom().nextBoolean()) {
            double angle = mob.getRandom().nextDouble() * Math.PI * 2.0;
            vx = Math.cos(angle) * 0.06;
            vz = Math.sin(angle) * 0.06;
        }
        mob.setDeltaMovement(vx, climb, vz);
        if (vx * vx + vz * vz > 1.0E-4) {
            faceHorizontally(mob, new Vec3(vx, 0.0, vz));
        }
    }

    private static void faceHorizontally(Mob mob, Vec3 direction) {
        float yaw = (float) (Mth.atan2(direction.z, direction.x) * (180.0 / Math.PI)) - 90.0F;
        mob.setYRot(yaw);
        mob.yBodyRot = yaw;
        mob.setYHeadRot(yaw);
    }
}
