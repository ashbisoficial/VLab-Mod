package com.madlab.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Locale;

/** Plano de una máquina: se cuelga en una pared o se apoya sobre una mesa. El dibujo depende de PLAN. */
public class BlueprintBlock extends HorizontalDirectionalBlock {
    public enum Plan implements StringRepresentable {
        MUTATOR, CLONER, DNA_ANALYZER, LAB_MICROSCOPE, MUTATION_TANK, LAB_CAGE, TESLA_COIL,
        CONTAINMENT_CHAMBER, FUSION_CORE, CONTROL_PANEL, OUTPUT_CAPSULE;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final BooleanProperty FLOOR = BooleanProperty.create("floor");
    public static final EnumProperty<Plan> PLAN = EnumProperty.create("plan", Plan.class);

    private static final VoxelShape[] WALL = new VoxelShape[4];
    private static final VoxelShape FLAT = Block.box(1, 0, 1, 15, 1, 15);

    static {
        WALL[0] = Block.box(0, 0, 15, 16, 16, 16);   // frente al norte
        WALL[1] = Block.box(0, 0, 0, 1, 16, 16);     // este
        WALL[2] = Block.box(0, 0, 0, 16, 16, 1);     // sur
        WALL[3] = Block.box(15, 0, 0, 16, 16, 16);   // oeste
    }

    public BlueprintBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FLOOR, false)
                .setValue(PLAN, Plan.MUTATOR));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FLOOR, PLAN);
    }

    /** Estado de colocación para un plano concreto (null si no se puede en esa cara). */
    public BlockState placementFor(BlockPlaceContext ctx, Plan plan) {
        Direction face = ctx.getClickedFace();
        if (face == Direction.DOWN) return null;
        BlockState s = defaultBlockState().setValue(PLAN, plan);
        if (face == Direction.UP) return s.setValue(FLOOR, true).setValue(FACING, ctx.getHorizontalDirection());
        return s.setValue(FLOOR, false).setValue(FACING, face);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return placementFor(ctx, Plan.MUTATOR);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        if (state.getValue(FLOOR)) return FLAT;
        return WALL[com.madlab.block.BigDecorSpec.rotIndex(state.getValue(FACING))];
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.empty();
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(FLOOR)) {
            return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
        }
        Direction f = state.getValue(FACING);
        BlockPos back = pos.relative(f.getOpposite());
        return level.getBlockState(back).isFaceSturdy(level, back, f);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level,
                                  BlockPos pos, BlockPos neighborPos) {
        return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
    }
}
