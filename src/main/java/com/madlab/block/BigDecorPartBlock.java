package com.madlab.block;

import com.madlab.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/** Celda (no controladora) de un decorado multibloque. Clic -> controlador; romperla desarma todo. */
public class BigDecorPartBlock extends HorizontalDirectionalBlock {
    public static final IntegerProperty CELL = IntegerProperty.create("cell", 0, 35);
    public final BigDecorSpec spec;

    public BigDecorPartBlock(Properties properties, BigDecorSpec spec) {
        super(properties);
        this.spec = spec;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(CELL, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CELL);
    }

    private Block controllerBlock() {
        return ModBlocks.DECOR.get(spec.name).get();
    }

    @Nullable
    private BlockPos controllerOf(BlockGetter level, BlockPos pos, BlockState state) {
        BlockPos ctrl = pos.subtract(spec.offsetOf(state.getValue(CELL), state.getValue(FACING)));
        return level.getBlockState(ctrl).is(controllerBlock()) ? ctrl : null;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return spec.shape(state.getValue(CELL), state.getValue(FACING));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        BlockPos ctrl = controllerOf(level, pos, state);
        if (ctrl == null) return InteractionResult.PASS;
        BlockHitResult redirected = new BlockHitResult(hit.getLocation(), hit.getDirection(), ctrl, hit.isInside());
        return level.getBlockState(ctrl).use(level, player, hand, redirected);
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(controllerBlock());
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            BlockPos ctrl = controllerOf(level, pos, state);
            if (ctrl != null) {
                BlockState cs = level.getBlockState(ctrl);
                if (!player.isCreative()) Block.dropResources(cs, level, ctrl, null);
                ((BigDecorBlock) controllerBlock()).dismantle(level, ctrl, cs, pos);
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            BlockPos ctrl = controllerOf(level, pos, state);
            if (ctrl != null && !BigDecorBlock.isDismantling(ctrl)) {
                BlockState cs = level.getBlockState(ctrl);
                Block.dropResources(cs, level, ctrl, null); // explosión u otra causa
                ((BigDecorBlock) controllerBlock()).dismantle(level, ctrl, cs, pos);
            }
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
