package com.madlab.block;

import com.madlab.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

/** Decorado / máquina de tamaño real: el controlador es la celda 0 y el resto son BigDecorPartBlock. */
public class BigDecorBlock extends HorizontalDirectionalBlock {
    private static final Set<BlockPos> DISMANTLING = new HashSet<>();
    public final BigDecorSpec spec;

    public BigDecorBlock(Properties properties, BigDecorSpec spec) {
        super(properties);
        this.spec = spec;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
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
        return spec.shape(0, state.getValue(FACING));
    }

    public static boolean isDismantling(BlockPos ctrl) {
        return DISMANTLING.contains(ctrl);
    }

    /** ¿Caben todas las celdas? (el controlador se comprueba aparte) */
    public boolean hasSpace(Level level, BlockPos ctrl, Direction facing) {
        for (int c = 1; c < spec.count(); c++) {
            BlockPos p = ctrl.offset(spec.offsetOf(c, facing));
            if (level.isOutsideBuildHeight(p) || !level.getBlockState(p).canBeReplaced()) return false;
        }
        return true;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (level.isClientSide || oldState.is(this)) return;
        Direction f = state.getValue(FACING);
        Block part = ModBlocks.BIG_PARTS.get(spec.name).get();
        for (int c = 1; c < spec.count(); c++) {
            BlockPos p = pos.offset(spec.offsetOf(c, f));
            if (!level.getBlockState(p).canBeReplaced()) continue;
            level.setBlock(p, part.defaultBlockState().setValue(FACING, f)
                    .setValue(BigDecorPartBlock.CELL, c), 3);
        }
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        dismantle(level, pos, state, pos);
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock())) dismantle(level, pos, state, pos);
        super.onRemove(state, level, pos, newState, moving);
    }

    /** Quita todas las celdas menos "skip". */
    public void dismantle(Level level, BlockPos ctrl, BlockState ctrlState, @Nullable BlockPos skip) {
        if (level.isClientSide) return;
        BlockPos key = ctrl.immutable();
        if (!DISMANTLING.add(key)) return;
        try {
            Direction f = ctrlState.getValue(FACING);
            Block part = ModBlocks.BIG_PARTS.get(spec.name).get();
            for (int c = 1; c < spec.count(); c++) {
                BlockPos p = ctrl.offset(spec.offsetOf(c, f));
                if (p.equals(skip)) continue;
                BlockState s = level.getBlockState(p);
                if (s.is(part) && s.getValue(BigDecorPartBlock.CELL) == c) {
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                }
            }
            if (!ctrl.equals(skip) && level.getBlockState(ctrl).is(this)) {
                level.setBlock(ctrl, Blocks.AIR.defaultBlockState(), 3);
            }
        } finally {
            DISMANTLING.remove(key);
        }
    }
}
