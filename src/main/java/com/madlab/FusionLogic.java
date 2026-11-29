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

        Entity result = fromVariant(level, tagA, tagB);
        if (result == null) {
            result = fromRecipe(level, tagA, tagB, mode);
        }
        if (result == null) {
            result = hybrid(level, tagA, tagB, mode);
        }
        if (result == null) return null;

        boolean useful = mode != FusionMode.HOSTILE;
        if (result instanceof com.madlab.entity.HybridEntity he && he.variant() != null) {
            useful = he.variant().useful(); // cada combinación define si es útil u hostil
        }
        result.addTag(useful ? FusionBehavior.TAG_USEFUL : FusionBehavior.TAG_HOSTILE);
        if (result instanceof Mob mob) {
            mob.setPersistenceRequired();
        }
        boolean boss = result instanceof com.madlab.entity.HybridEntity he2 && he2.variant() != null
                && BOSS.containsKey(he2.variant().id());
        if (boss) {
            // Los jefes salen sueltos al lado del núcleo.
            if (!placeNearCore(level, corePos, result)) return null;
            level.addFreshEntity(result);
        } else {
            // Todos los demás nacen dentro de una cápsula: en una cámara de salida conectada, o en una cápsula en el suelo.
            result.moveTo(corePos.getX() + 0.5, corePos.getY() + 1.0, corePos.getZ() + 0.5, 0.0F, 0.0F);
            CompoundTag saved = new CompoundTag();
            if (!result.save(saved)) return null;
            saved.remove("UUID");
            ContainmentChamberBlockEntity output = null;
            for (ContainmentChamberBlockEntity c : com.madlab.network.WireNetwork
                    .findBlockEntities(level, corePos, ContainmentChamberBlockEntity.class)) {
                if (c != chamberA && c != chamberB && !c.hasMob()) {
                    if (c instanceof com.madlab.blockentity.OutputCapsuleBlockEntity) { // la cápsula de salida va primero
                        output = c;
                        break;
                    }
                    if (output == null) output = c;
                }
            }
            if (output != null) {
                output.setMob(saved);
            } else {
                net.minecraft.world.item.ItemStack capsule =
                        new net.minecraft.world.item.ItemStack(com.madlab.registry.ModItems.MOB_CAPSULE.get());
                com.madlab.item.MobCapsuleItem.setMob(capsule, saved);
                net.minecraft.world.entity.item.ItemEntity drop = new net.minecraft.world.entity.item.ItemEntity(
                        level, corePos.getX() + 0.5, corePos.getY() + 2.0, corePos.getZ() + 0.5, capsule);
                level.addFreshEntity(drop);
            }
        }

        // Los dos mobs originales se consumen: las cámaras quedan vacías.
        chamberA.setMob(null);
        chamberB.setMob(null);

        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, corePos.getX() + 0.5, corePos.getY() + 2.0, corePos.getZ() + 0.5,
                40, 0.5, 0.8, 0.5, 0.3);
        level.playSound(null, corePos, SoundEvents.TOTEM_USE, SoundSource.BLOCKS, 1.0F, 0.8F);
        return result.getDisplayName();
    }

    // ------------------------------------------------------------------ variante con modelo propio

    /** Jefes: {vida, daño}. */
    private static final java.util.Map<String, double[]> BOSS = java.util.Map.of(
            "wardenraval", new double[]{600, 18},
            "blazeghast", new double[]{500, 8},
            "aracnoendermante", new double[]{450, 14});
    private static final java.util.Map<String, String[]> BOSS_ABILITIES = java.util.Map.of(
            "wardenraval", new String[]{"sonic", "charge"},
            "blazeghast", new String[]{"fireball"},
            "aracnoendermante", new String[]{"teleport", "poison"});

    /** Ajustes por combinación: {vida x, velocidad x, resistencia al empuje}. */
    private static final java.util.Map<String, double[]> TUNING = java.util.Map.ofEntries(
            java.util.Map.entry("lobozorro", new double[]{1.0, 1.3, 0}),
            java.util.Map.entry("golemaldeano", new double[]{1.5, 1.0, 0.8}),
            java.util.Map.entry("tortupanda", new double[]{2.0, 0.6, 0.6}),
            java.util.Map.entry("wardenzombi", new double[]{1.0, 0.8, 0.7}),
            java.util.Map.entry("ravacerdo", new double[]{1.0, 1.0, 0.5}));
    /** Habilidades extra por combinación (se suman a las heredadas de los padres). */
    private static final java.util.Map<String, String[]> EXTRA = java.util.Map.ofEntries(
            java.util.Map.entry("gallaloro", new String[]{"glide"}),
            java.util.Map.entry("caballoro", new String[]{"glide"}),
            java.util.Map.entry("lobozorro", new String[]{"leap"}),
            java.util.Map.entry("esquenejo", new String[]{"leap"}),
            java.util.Map.entry("creegato", new String[]{"leap"}),
            java.util.Map.entry("slimecreeper", new String[]{"leap"}),
            java.util.Map.entry("endervaca", new String[]{"blink"}),
            java.util.Map.entry("endearana", new String[]{"blink", "climb"}),
            java.util.Map.entry("aranacerdo", new String[]{"climb"}),
            java.util.Map.entry("aranesqueleto", new String[]{"climb"}),
            java.util.Map.entry("aranagallina", new String[]{"climb"}),
            java.util.Map.entry("aranabeja", new String[]{"climb"}),
            java.util.Map.entry("aracnoendermante", new String[]{"climb"}),
            java.util.Map.entry("ravacerdo", new String[]{"charge"}),
            java.util.Map.entry("wardenzombi", new String[]{"sonic"}),
            java.util.Map.entry("ghastcerdo", new String[]{"fireball"}),
            java.util.Map.entry("witherblaze", new String[]{"fireball"}));

    /** Si la pareja (en cualquier orden) tiene un modelo propio, sale ese híbrido. */
    @Nullable
    private static Entity fromVariant(ServerLevel level, CompoundTag tagA, CompoundTag tagB) {
        ResourceLocation idA = ResourceLocation.tryParse(tagA.getString("id"));
        ResourceLocation idB = ResourceLocation.tryParse(tagB.getString("id"));
        if (idA == null || idB == null) return null;
        com.madlab.entity.HybridModels.Variant variant = com.madlab.entity.HybridModels.forPair(idA, idB);
        if (variant == null) return null;
        Optional<EntityType<?>> optA = EntityType.byString(tagA.getString("id"));
        Optional<EntityType<?>> optB = EntityType.byString(tagB.getString("id"));
        if (optA.isEmpty() || optB.isEmpty()) return null;

        com.madlab.entity.HybridEntity living = com.madlab.registry.ModEntities.HYBRID.get().create(level);
        if (living == null) return null;
        living.setParents(optA.get(), optB.get());
        living.setVariant(variant.id());
        if (FusionBehavior.isFlier(optA.get()) || FusionBehavior.isFlier(optB.get())) {
            living.addTag(FusionBehavior.TAG_FLY);
            living.setNoGravity(true);
        }
        living.setCustomName(Component.literal(variant.name().replace("JEFE · ", "")));
        living.setCustomNameVisible(true);
        FusionBehavior.inheritTraits(living, optA.get(), optB.get());

        Entity parentA = EntityType.create(tagA, level).orElse(null);
        Entity parentB = EntityType.create(tagB, level).orElse(null);
        if (parentA instanceof LivingEntity a && parentB instanceof LivingEntity b) {
            combineStats(living, a, b, variant.useful() ? FusionMode.UTIL : FusionMode.HOSTILE);
        }
        double[] tune = TUNING.get(variant.id());
        if (tune != null) {
            AttributeInstance hp = living.getAttribute(Attributes.MAX_HEALTH);
            if (hp != null) {
                double v = Math.min(1024.0, hp.getBaseValue() * tune[0]);
                hp.setBaseValue(v);
                living.setHealth((float) v);
            }
            AttributeInstance sp = living.getAttribute(Attributes.MOVEMENT_SPEED);
            if (sp != null) sp.setBaseValue(sp.getBaseValue() * tune[1]);
            setBase(living, Attributes.KNOCKBACK_RESISTANCE, tune[2]);
        }
        for (String ability : EXTRA.getOrDefault(variant.id(), new String[0])) {
            living.addTag("madlab_hit_" + ability);
        }
        double[] boss = BOSS.get(variant.id());
        if (boss != null) {
            setBase(living, Attributes.MAX_HEALTH, boss[0]);
            living.setHealth((float) boss[0]);
            setBase(living, Attributes.ATTACK_DAMAGE, boss[1]);
            setBase(living, Attributes.KNOCKBACK_RESISTANCE, 0.8);
            setBase(living, Attributes.FOLLOW_RANGE, 48.0);
            for (String ability : BOSS_ABILITIES.getOrDefault(variant.id(), new String[0])) {
                living.addTag("madlab_hit_" + ability);
            }
        }
        return living;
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

        com.madlab.entity.HybridEntity living = com.madlab.registry.ModEntities.HYBRID.get().create(level);
        if (living == null) return null;
        living.setParents(typeA, typeB);

        // Vuelo: si alguno de los padres vuela, el híbrido también.
        if (FusionBehavior.isFlier(typeA) || FusionBehavior.isFlier(typeB)) {
            living.addTag(FusionBehavior.TAG_FLY);
            living.setNoGravity(true);
        }

        living.setCustomName(Component.translatable("madlab.hybrid", typeA.getDescription(), typeB.getDescription()));
        living.setCustomNameVisible(true);
        FusionBehavior.inheritTraits(living, typeA, typeB);
        Entity result = living;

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
