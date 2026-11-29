package com.madlab;

import com.madlab.blockentity.ContainmentChamberBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Lógica de la fusión. El Núcleo la llama al terminar el ciclo.
 *
 * 1) Si existe una receta (data/.../fusion_recipes) para la pareja, sale el mob
 *    de la receta según el modo (útil u hostil).
 * 2) Si no, sale un híbrido: toma el tipo de uno de los dos mobs (prefiere uno
 *    hostil/pasivo según el modo) con vida, daño y velocidad combinados.
 * Los dos mobs originales se consumen. Devuelve el nombre del resultado, o null (sin
 * consumir nada) si no se pudo crear o no hay espacio libre alrededor del núcleo.
 */
public final class FusionLogic {
    private FusionLogic() {}

    @Nullable
    public static Component fuse(ServerLevel level, BlockPos corePos,
                               ContainmentChamberBlockEntity chamberA,
                               ContainmentChamberBlockEntity chamberB,
                               FusionMode mode) {
        CompoundTag tagA = chamberA.getMobTag();
        CompoundTag tagB = chamberB.getMobTag();
        if (tagA == null || tagB == null) return null;

        Entity result = fromRecipe(level, tagA, tagB, mode);
        if (result == null) {
            result = hybrid(level, tagA, tagB, mode);
        }
        if (result == null) return null;

        result.addTag(mode == FusionMode.HOSTILE ? FusionBehavior.TAG_HOSTILE : FusionBehavior.TAG_USEFUL);
        if (result instanceof Mob mob) {
            mob.setPersistenceRequired();
        }
        if (!placeNearCore(level, corePos, result)) return null;
        level.addFreshEntity(result);

        // Los dos mobs originales se consumen: las cámaras quedan vacías.
        chamberA.setMob(null);
        chamberB.setMob(null);

        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, result.getX(), result.getY() + 1.0, result.getZ(),
                40, 0.5, 0.8, 0.5, 0.3);
        level.playSound(null, corePos, SoundEvents.TOTEM_USE, SoundSource.BLOCKS, 1.0F, 0.8F);
        return result.getDisplayName();
    }

    // ------------------------------------------------------------------ receta

    @Nullable
    private static Entity fromRecipe(ServerLevel level, CompoundTag tagA, CompoundTag tagB, FusionMode mode) {
        ResourceLocation idA = ResourceLocation.tryParse(tagA.getString("id"));
        ResourceLocation idB = ResourceLocation.tryParse(tagB.getString("id"));
        if (idA == null || idB == null) return null;

        FusionRecipes.Recipe recipe = FusionRecipes.find(idA, idB);
        if (recipe == null) return null;

        ResourceLocation id = mode == FusionMode.HOSTILE ? recipe.hostile() : recipe.useful();
        if (!ForgeRegistries.ENTITY_TYPES.containsKey(id)) return null;
        return ForgeRegistries.ENTITY_TYPES.getValue(id).create(level);
    }

    // ------------------------------------------------------------------ híbrido

    @Nullable
    private static Entity hybrid(ServerLevel level, CompoundTag tagA, CompoundTag tagB, FusionMode mode) {
        Optional<EntityType<?>> optA = EntityType.byString(tagA.getString("id"));
        Optional<EntityType<?>> optB = EntityType.byString(tagB.getString("id"));
        if (optA.isEmpty() || optB.isEmpty()) return null;
        EntityType<?> typeA = optA.get();
        EntityType<?> typeB = optB.get();

        // Cuerpo del híbrido: si solo uno de los dos vuela, el cuerpo es el otro y gana alas.
        boolean flierA = FusionBehavior.isFlier(typeA);
        boolean flierB = FusionBehavior.isFlier(typeB);
        EntityType<?> chosen;
        if (flierA != flierB) {
            chosen = flierA ? typeB : typeA;
        } else {
            List<EntityType<?>> pool = new ArrayList<>(List.of(typeA, typeB));
            boolean wantMonster = mode == FusionMode.HOSTILE;
            List<EntityType<?>> preferred = pool.stream()
                    .filter(t -> (t.getCategory() == MobCategory.MONSTER) == wantMonster).toList();
            if (!preferred.isEmpty()) {
                pool = new ArrayList<>(preferred);
            }
            chosen = pool.get(level.random.nextInt(pool.size()));
        }

        Entity result = chosen.create(level);
        if (!(result instanceof LivingEntity living)) return result;

        // Alas y vuelo: el híbrido hereda la capacidad de volar de un padre volador.
        boolean winged = (flierA || flierB) && !FusionBehavior.isFlier(chosen);
        if (winged) {
            living.addTag(FusionBehavior.TAG_FLY);
            living.setNoGravity(true);
        }

        // Identidad del híbrido: nombre combinado visible, brillo y ataques de ambos padres.
        // La clave de traducción le dice al cliente si debe dibujarle alas.
        living.setCustomName(Component.translatable(winged ? "madlab.hybrid.winged" : "madlab.hybrid",
                typeA.getDescription(), typeB.getDescription()));
        living.setCustomNameVisible(true);
        living.addEffect(new MobEffectInstance(MobEffects.GLOWING, MobEffectInstance.INFINITE_DURATION,
                0, false, false));
        FusionBehavior.inheritTraits(living, typeA, typeB);

        Entity parentA = EntityType.create(tagA, level).orElse(null);
        Entity parentB = EntityType.create(tagB, level).orElse(null);
        if (parentA instanceof LivingEntity a && parentB instanceof LivingEntity b) {
            combineStats(living, a, b, mode);
        }
        return result;
    }

    private static void combineStats(LivingEntity result, LivingEntity a, LivingEntity b, FusionMode mode) {
        double health = Math.min(1024.0, (a.getMaxHealth() + b.getMaxHealth()) * 0.75);
        setBase(result, Attributes.MAX_HEALTH, health);
        result.setHealth((float) health);

        double damage = Math.max(attr(a, Attributes.ATTACK_DAMAGE), attr(b, Attributes.ATTACK_DAMAGE));
        if (damage <= 0) damage = 2.0;
        if (mode == FusionMode.HOSTILE) damage *= 1.25;
        setBase(result, Attributes.ATTACK_DAMAGE, damage);

        double speed = Math.max(attr(a, Attributes.MOVEMENT_SPEED), attr(b, Attributes.MOVEMENT_SPEED)) * 1.1;
        if (speed > 0) {
            setBase(result, Attributes.MOVEMENT_SPEED, Math.min(speed, 0.6));
        }
    }

    private static double attr(LivingEntity entity, Attribute attribute) {
        AttributeInstance instance = entity.getAttribute(attribute);
        return instance == null ? 0.0 : instance.getValue();
    }

    private static void setBase(LivingEntity entity, Attribute attribute, double value) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    // ------------------------------------------------------------------ aparición

    /** Busca un hueco libre: primero a los 4 lados del núcleo, si no, encima de la estructura. */
    private static boolean placeNearCore(ServerLevel level, BlockPos core, Entity entity) {
        double cx = core.getX() + 0.5;
        double cz = core.getZ() + 0.5;
        double cy = core.getY();
        double[][] candidates = {
                {cx + 3.6, cy, cz}, {cx - 3.6, cy, cz}, {cx, cy, cz + 3.6}, {cx, cy, cz - 3.6},
                {cx, cy + StructureHeight.TOP, cz}
        };
        for (double[] c : candidates) {
            entity.moveTo(c[0], c[1], c[2], level.random.nextFloat() * 360.0F, 0.0F);
            if (level.noCollision(entity)) {
                return true;
            }
        }
        return false;
    }

    private static final class StructureHeight {
        static final double TOP = 7.0;
    }
}
