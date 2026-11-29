package com.madlab.registry;

import com.madlab.MadLab;
import com.madlab.entity.HybridEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MadLab.MODID);

    public static final RegistryObject<EntityType<HybridEntity>> HYBRID = ENTITIES.register("hybrid",
            () -> EntityType.Builder.of(HybridEntity::new, MobCategory.MISC)
                    .sized(0.9F, 1.0F).clientTrackingRange(8).build("hybrid"));

    private ModEntities() {}
}
