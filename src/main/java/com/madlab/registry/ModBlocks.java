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

    public static final RegistryObject<Block> OUTPUT_CAPSULE = BLOCKS.register("output_capsule",
            () -> new com.madlab.block.OutputCapsuleBlock(BlockBehaviour.Properties.of()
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

    public static final RegistryObject<Block> BLUEPRINT = BLOCKS.register("blueprint",
            () -> new com.madlab.block.BlueprintBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE)
                    .strength(0.3F).sound(SoundType.WOOL).noOcclusion().noCollission()));

    /** Piezas (celdas extra) de los decorados multibloque. */
    public static final java.util.Map<String, RegistryObject<Block>> BIG_PARTS = new java.util.LinkedHashMap<>();

    private static void decor(String name, int light, double[]... boxes) {
        if (com.madlab.block.BigDecorSpec.has(name)) {
            big(name, light, null, 1.5F, 6.0F);
            return;
        }
        DECOR.put(name, BLOCKS.register(name, () -> new com.madlab.block.DecorBlock(
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)
                        .sound(SoundType.METAL).noOcclusion().lightLevel(s -> light), boxes)));
    }

    /** Cables y ductos decorativos: sin colisión; los rotos sueltan chispas. */
    private static void cable(String name, int light, double sparkY, double[]... boxes) {
        DECOR.put(name, BLOCKS.register(name, () -> {
            BlockBehaviour.Properties pr = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.6F, 2.0F)
                    .sound(SoundType.WOOL).noOcclusion().noCollission().lightLevel(s -> light);
            return sparkY < 0 ? new com.madlab.block.DecorBlock(pr, boxes)
                    : new com.madlab.block.SparkDecorBlock(pr, boxes, sparkY);
        }));
    }

    private static void machine(String name, int light, com.madlab.block.MachineBlock.Kind kind, double[]... boxes) {
        big(name, light, kind, 2.0F, 8.0F);
    }

    private static void big(String name, int light, com.madlab.block.MachineBlock.Kind kind, float hardness, float resist) {
        final com.madlab.block.BigDecorSpec spec = new com.madlab.block.BigDecorSpec(name);
        DECOR.put(name, BLOCKS.register(name, () -> {
            BlockBehaviour.Properties pr = BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(hardness, resist).sound(SoundType.METAL).noOcclusion().lightLevel(s -> light);
            return kind == null ? new com.madlab.block.BigDecorBlock(pr, spec)
                    : new com.madlab.block.MachineBlock(pr, spec, kind);
        }));
        BIG_PARTS.put(name, BLOCKS.register(name + "_part", () -> new com.madlab.block.BigDecorPartBlock(
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(hardness, resist)
                        .sound(SoundType.METAL).noOcclusion().lightLevel(s -> light)
                        .isViewBlocking((st, lv, ps) -> false).isSuffocating((st, lv, ps) -> false), spec)));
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
        machine("lab_microscope", 0, com.madlab.block.MachineBlock.Kind.MICROSCOPE, new double[]{4, 0, 3, 12, 16, 12});
        decor("mutation_tank", 9, new double[]{0, 0, 0, 16, 16, 16});
        decor("lab_cage", 0, new double[]{1, 0, 1, 15, 16, 15});
        decor("lab_chair", 0, new double[]{3, 0, 3, 13, 16, 13});
        decor("lab_stool", 0, new double[]{3, 0, 3, 13, 12, 13});
        decor("blueprint_board", 0, new double[]{0, 0, 14, 16, 16, 16});
        decor("hazard_sign", 0, new double[]{3, 3, 15, 13, 13, 16});
        decor("gauge_panel", 2, new double[]{1, 1, 14, 15, 15, 16});
        decor("lab_cabinet", 0, new double[]{0, 0, 1, 16, 16, 16});
        decor("lab_sink", 0, new double[]{0, 0, 2, 16, 14, 16});
        decor("cable_spool", 0, new double[]{2, 0, 2, 14, 12, 14});
        decor("lab_crate", 0, new double[]{1, 0, 1, 15, 14, 15});
        decor("skull_specimen", 0, new double[]{4, 0, 4, 12, 14, 12});
        machine("mutator", 8, com.madlab.block.MachineBlock.Kind.MUTATOR, new double[]{0, 0, 0, 16, 16, 16});
        machine("cloner", 7, com.madlab.block.MachineBlock.Kind.CLONER, new double[]{0, 0, 0, 16, 16, 16});
        machine("dna_analyzer", 4, com.madlab.block.MachineBlock.Kind.ANALYZER, new double[]{2, 0, 3, 14, 15, 13});
        cable("cable_bundle", 0, -1, new double[]{0, 0, 2, 16, 3.5, 14});
        cable("cable_floor", 0, -1, new double[]{0, 0, 2, 16, 2, 14});
        cable("cable_wall", 0, -1, new double[]{0, 0, 13.8, 16, 11, 16});
        cable("cable_hanging", 0, -1, new double[]{1, 1, 3, 15, 16, 13});
        cable("cable_broken", 5, 0.12, new double[]{0, 0, 2, 16, 3, 14});
        cable("cable_broken_hanging", 5, 0.2, new double[]{1, 2.6, 3, 15, 16, 13});
        cable("wall_duct", 0, -1, new double[]{0, 0, 10, 16, 13.5, 16});
        cable("fuse_box", 5, 0.08, new double[]{2, 0, 9.5, 15, 14, 16});
        for (String n : new String[]{"lab_tile", "lab_tile_dark", "lab_grate"}) {
            final boolean grate = n.equals("lab_grate");
            DECOR.put(n, BLOCKS.register(n, () -> {
                BlockBehaviour.Properties pr = BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                        .strength(1.5F, 6.0F).sound(SoundType.METAL);
                if (grate) pr = pr.noOcclusion().isViewBlocking((st, lv, ps) -> false).isSuffocating((st, lv, ps) -> false);
                return new Block(pr);
            }));
        }
        DECOR.put("lab_pipe", BLOCKS.register("lab_pipe", () -> new net.minecraft.world.level.block.RotatedPillarBlock(
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5F, 6.0F)
                        .sound(SoundType.COPPER).noOcclusion())));
    }

    private ModBlocks() {}
}
