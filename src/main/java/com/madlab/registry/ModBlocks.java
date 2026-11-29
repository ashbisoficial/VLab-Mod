package com.madlab.registry;

import com.madlab.MadLab;
import com.madlab.block.CableBlock;
import com.madlab.block.ContainmentChamberBlock;
import com.madlab.block.ControlPanelBlock;
import com.madlab.block.FusionCoreBlock;
import com.madlab.block.StructurePartBlock;
import com.madlab.structure.PartKind;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MadLab.MODID);

    public static final RegistryObject<Block> FUSION_CORE = BLOCKS.register("fusion_core",
            () -> new FusionCoreBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(FusionCoreBlock.RUNNING) ? 13 : 4)));

    public static final RegistryObject<Block> CONTAINMENT_CHAMBER = BLOCKS.register("containment_chamber",
            () -> new ContainmentChamberBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(ContainmentChamberBlock.ACTIVE) ? 10 : 2)));

    public static final RegistryObject<Block> CONTROL_PANEL = BLOCKS.register("control_panel",
            () -> new ControlPanelBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(ControlPanelBlock.RUNNING) ? 6 : 0)));

    public static final RegistryObject<Block> LAB_CABLE = BLOCKS.register("lab_cable",
            () -> new CableBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(1.0F, 1200.0F)
                    .sound(SoundType.COPPER)
                    .noOcclusion()));

    public static final RegistryObject<Block> STRUCTURE_PART = BLOCKS.register("lab_structure_part",
            () -> new StructurePartBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)
                    .lightLevel(state -> {
                        if (!state.getValue(StructurePartBlock.ACTIVE)) return 0;
                        PartKind kind = state.getValue(StructurePartBlock.KIND);
                        return kind == PartKind.GLOW ? 15 : kind == PartKind.GLASS ? 8 : 0;
                    })));

    private ModBlocks() {}
}
