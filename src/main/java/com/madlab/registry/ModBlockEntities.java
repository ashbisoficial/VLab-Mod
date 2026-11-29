package com.madlab.registry;

import com.madlab.MadLab;
import com.madlab.blockentity.ContainmentChamberBlockEntity;
import com.madlab.blockentity.FusionCoreBlockEntity;
import com.madlab.blockentity.StructurePartBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MadLab.MODID);

    public static final RegistryObject<BlockEntityType<FusionCoreBlockEntity>> FUSION_CORE =
            BLOCK_ENTITIES.register("fusion_core", () -> BlockEntityType.Builder
                    .of(FusionCoreBlockEntity::new, ModBlocks.FUSION_CORE.get()).build(null));

    public static final RegistryObject<BlockEntityType<ContainmentChamberBlockEntity>> CHAMBER =
            BLOCK_ENTITIES.register("containment_chamber", () -> BlockEntityType.Builder
                    .of(ContainmentChamberBlockEntity::new, ModBlocks.CONTAINMENT_CHAMBER.get()).build(null));

    public static final RegistryObject<BlockEntityType<com.madlab.blockentity.OutputCapsuleBlockEntity>> OUTPUT_CAPSULE =
            BLOCK_ENTITIES.register("output_capsule", () -> BlockEntityType.Builder
                    .of(com.madlab.blockentity.OutputCapsuleBlockEntity::new, ModBlocks.DECOR.get("output_capsule").get()).build(null));

    public static final RegistryObject<BlockEntityType<StructurePartBlockEntity>> STRUCTURE_PART =
            BLOCK_ENTITIES.register("lab_structure_part", () -> BlockEntityType.Builder
                    .of(StructurePartBlockEntity::new, ModBlocks.STRUCTURE_PART.get()).build(null));

    private ModBlockEntities() {}
}
