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
                    .lightLevel(state -> state.getValue(FusionCoreBlock.RUNNING) ? 13
                            : state.getValue(FusionCoreBlock.POWERED) ? 9 : 3)));

    public static final RegistryObject<Block> CONTAINMENT_CHAMBER = BLOCKS.register("containment_chamber",
            () -> new ContainmentChamberBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(ContainmentChamberBlock.ACTIVE) ? 11
                            : state.getValue(ContainmentChamberBlock.POWERED) ? 8 : 2)));

    public static final RegistryObject<Block> CONTROL_PANEL = BLOCKS.register("control_panel",
            () -> new ControlPanelBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(ControlPanelBlock.RUNNING) ? 10
                            : state.getValue(ControlPanelBlock.POWER) ? 6 : 0)));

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
                        PartKind kind = state.getValue(StructurePartBlock.KIND);
                        boolean active = state.getValue(StructurePartBlock.ACTIVE);
                        boolean powered = state.getValue(StructurePartBlock.POWERED);
                        if (kind == PartKind.GLOW) return active ? 15 : powered ? 9 : 0;
                        if (kind == PartKind.GLASS) return active ? 9 : powered ? 6 : 0;
                        if (kind == PartKind.TOP) return active ? 8 : powered ? 5 : 0;
                        return 0;
                    })));

    /** Bloques decorativos del laboratorio, en orden de pestaña. */
    public static final java.util.Map<String, RegistryObject<Block>> DECOR = new java.util.LinkedHashMap<>();

    private static void decor(String name, int light, double[]... boxes) {
        DECOR.put(name, BLOCKS.register(name, () -> new com.madlab.block.DecorBlock(
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)
                        .sound(SoundType.METAL).noOcclusion().lightLevel(s -> light), boxes)));
    }

    static {
        double[][] table = {{0, 13, 0, 16, 16, 16}, {1, 0, 1, 3, 13, 3}, {13, 0, 1, 15, 13, 3},
                {1, 0, 13, 3, 13, 15}, {13, 0, 13, 15, 13, 15}};
        decor("lab_table", 0, table);
        decor("lab_table_tools", 0, new double[]{0, 8, 0, 16, 16, 16}, new double[]{1, 0, 1, 15, 8, 15});
        decor("test_tube_rack", 0, new double[]{1, 0, 5, 15, 11, 11});
        decor("lab_flask", 3, new double[]{3, 0, 3, 13, 15, 13});
        decor("chemical_barrel", 0, new double[]{2, 0, 2, 14, 16, 14});
        decor("specimen_jar", 7, new double[]{3, 0, 3, 13, 16, 13});
        decor("lab_monitor", 5, new double[]{1, 0, 5, 15, 15, 11});
        decor("tesla_coil", 12, new double[]{4, 0, 4, 12, 16, 12});
        decor("lab_lamp", 15, new double[]{1, 12, 6, 15, 16, 10});
        decor("tool_rack", 0, new double[]{0, 0, 12, 16, 16, 16});
        decor("lab_shelf", 0, new double[]{0, 0, 3, 16, 16, 16});
        decor("lab_microscope", 0, new double[]{4, 0, 3, 12, 16, 12});
        DECOR.put("lab_pipe", BLOCKS.register("lab_pipe", () -> new net.minecraft.world.level.block.RotatedPillarBlock(
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)
                        .sound(SoundType.COPPER).noOcclusion())));
    }

    private ModBlocks() {}
}
