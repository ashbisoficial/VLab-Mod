package com.madlab.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Mob híbrido: guarda los dos tipos de mob que lo formaron. El cliente dibuja
 * AMBOS modelos fusionados y el comportamiento (vuelo, ataques) lo da FusionBehavior.
 */
public class HybridEntity extends PathfinderMob {
    private static final EntityDataAccessor<String> PARENT_A =
            SynchedEntityData.defineId(HybridEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> PARENT_B =
            SynchedEntityData.defineId(HybridEntity.class, EntityDataSerializers.STRING);

    private static final EntityDataAccessor<String> VARIANT =
            SynchedEntityData.defineId(HybridEntity.class, EntityDataSerializers.STRING);

    public HybridEntity(EntityType<? extends HybridEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PARENT_A, "minecraft:pig");
        entityData.define(PARENT_B, "minecraft:pig");
        entityData.define(VARIANT, "");
    }

    public void setVariant(String id) {
        entityData.set(VARIANT, id);
        refreshDimensions();
    }

    public String parentAId() { return entityData.get(PARENT_A); }

    public String parentBId() { return entityData.get(PARENT_B); }

    public String variantId() { return entityData.get(VARIANT); }

    @javax.annotation.Nullable
    public HybridModels.Variant variant() {
        return HybridModels.byId(entityData.get(VARIANT));
    }

    public void setParents(EntityType<?> a, EntityType<?> b) {
        entityData.set(PARENT_A, String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(a)));
        entityData.set(PARENT_B, String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(b)));
        refreshDimensions();
    }

    public EntityType<?> parentA() {
        return typeOf(entityData.get(PARENT_A));
    }

    public EntityType<?> parentB() {
        return typeOf(entityData.get(PARENT_B));
    }

    private static EntityType<?> typeOf(String id) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(id));
        return type == null ? EntityType.PIG : type;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key == PARENT_A || key == PARENT_B || key == VARIANT) {
            refreshDimensions();
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        HybridModels.Variant v = variant();
        if (v != null) {
            return EntityDimensions.scalable(v.width(), v.height());
        }
        EntityDimensions a = parentA().getDimensions();
        EntityDimensions b = parentB().getDimensions();
        return EntityDimensions.scalable(Math.max(a.width, b.width), Math.max(a.height, b.height) * 1.1F);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("ParentA", entityData.get(PARENT_A));
        tag.putString("ParentB", entityData.get(PARENT_B));
        tag.putString("Variant", entityData.get(VARIANT));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ParentA")) entityData.set(PARENT_A, tag.getString("ParentA"));
        if (tag.contains("ParentB")) entityData.set(PARENT_B, tag.getString("ParentB"));
        if (tag.contains("Variant")) entityData.set(VARIANT, tag.getString("Variant"));
    }
}
