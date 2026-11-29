package com.madlab.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/** Cable grueso de laboratorio. Se conecta solo a otros cables y a máquinas. */
public class CableBlock extends Block implements WireConnectable {
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;

    public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = Map.of(
            Direction.NORTH, NORTH,
            Direction.EAST, EAST,
            Direction.SOUTH, SOUTH,
            Direction.WEST, WEST,
            Direction.UP, UP,
            Direction.DOWN, DOWN);

    private static final VoxelShape CORE_SHAPE = Block.box(5, 5, 5, 11, 11, 11);
    private static final VoxelShape[] ARM_SHAPES = new VoxelShape[6];
    private static final VoxelShape[] SHAPES = new VoxelShape[64];

    static {
        ARM_SHAPES[Direction.DOWN.get3DDataValue()] = Block.box(5, 0, 5, 11, 5, 11);
        ARM_SHAPES[Direction.UP.get3DDataValue()] = Block.box(5, 11, 5, 11, 16, 11);
        ARM_SHAPES[Direction.NORTH.get3DDataValue()] = Block.box(5, 5, 0, 11, 11, 5);
        ARM_SHAPES[Direction.SOUTH.get3DDataValue()] = Block.box(5, 5, 11, 11, 11, 16);
        ARM_SHAPES[Direction.WEST.get3DDataValue()] = Block.box(0, 5, 5, 5, 11, 11);
        ARM_SHAPES[Direction.EAST.get3DDataValue()] = Block.box(11, 5, 5, 16, 11, 11);
        for (int i = 0; i < SHAPES.length; i++) {
            VoxelShape shape = CORE_SHAPE;
            for (Direction dir : Direction.values()) {
                if ((i & (1 << dir.get3DDataValue())) != 0) {
                    shape = Shapes.or(shape, ARM_SHAPES[dir.get3DDataValue()]);
                }
            }
            SHAPES[i] = shape;
        }
    }

    public CableBlock(Properties properties) {
        super(properties);
        BlockState def = this.stateDefinition.any();
        for (BooleanProperty prop : PROPERTY_BY_DIRECTION.values()) {
            def = def.setValue(prop, false);
        }
        this.registerDefaultState(def);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState state = this.defaultBlockState();
        for (Direction dir : Direction.values()) {
            BlockState neighbor = ctx.getLevel().getBlockState(ctx.getClickedPos().relative(dir));
            state = state.setValue(PROPERTY_BY_DIRECTION.get(dir), canConnectTo(neighbor, dir));
        }
        return state;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state.setValue(PROPERTY_BY_DIRECTION.get(dir), canConnectTo(neighborState, dir));
    }

    private static boolean canConnectTo(BlockState neighbor, Direction dirToNeighbor) {
        return neighbor.getBlock() instanceof WireConnectable conn
                && conn.canWireConnect(neighbor, dirToNeighbor.getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        int index = 0;
        for (Direction dir : Direction.values()) {
            if (state.getValue(PROPERTY_BY_DIRECTION.get(dir))) {
                index |= 1 << dir.get3DDataValue();
            }
        }
        return SHAPES[index];
    }
}
