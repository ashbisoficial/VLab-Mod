package com.madlab.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Bloque decorativo del laboratorio: mira hacia el jugador y tiene una forma (cajas en píxeles). */
public class DecorBlock extends HorizontalDirectionalBlock {
    private final VoxelShape[] shapes = new VoxelShape[4];

    /** boxes: {x1,y1,z1,x2,y2,z2} con el bloque mirando al norte; se rotan para las otras direcciones. */
    public DecorBlock(Properties properties, double[][] boxes) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
        double[][] cur = boxes;
        for (int i = 0; i < 4; i++) {
            VoxelShape shape = Shapes.empty();
            for (double[] b : cur) {
                shape = Shapes.or(shape, Block.box(b[0], b[1], b[2], b[3], b[4], b[5]));
            }
            shapes[i] = shape;
            double[][] next = new double[cur.length][];
            for (int k = 0; k < cur.length; k++) {
                double[] b = cur[k];
                next[k] = new double[]{16 - b[5], b[1], b[0], 16 - b[2], b[4], b[3]};
            }
            cur = next;
        }
    }

    private static int index(Direction d) {
        return switch (d) {
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return shapes[index(state.getValue(FACING))];
    }
}
