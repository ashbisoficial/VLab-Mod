package com.madlab.block;

import com.madlab.blockentity.ContainmentChamberBlockEntity;
import com.madlab.blockentity.OutputCapsuleBlockEntity;
import com.madlab.item.DnaSampleItem;
import com.madlab.item.MobCapsuleItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Cápsula de salida con puertas corredizas. Se conecta con cable al núcleo: el híbrido fusionado nace dentro.
 * Botón (clic derecho con la mano vacía): las puertas se abren y el mob sale por el frente; luego se cierran.
 * También acepta Cápsula (llena / vacía) para meter o sacar el mob.
 */
public class OutputCapsuleBlock extends BaseEntityBlock implements WireConnectable {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    public OutputCapsuleBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false)
                .setValue(ContainmentChamberBlock.FILLED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, ContainmentChamberBlock.FILLED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OutputCapsuleBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof ContainmentChamberBlockEntity cap)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);

        if (held.getItem() instanceof MobCapsuleItem) {
            if (MobCapsuleItem.hasMob(held)) {
                if (cap.hasMob()) {
                    player.displayClientMessage(Component.translatable("msg.madlab.chamber_full"), true);
                } else {
                    cap.setMob(MobCapsuleItem.getMob(held));
                    MobCapsuleItem.clearMob(held);
                    level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 0.8F);
                    player.displayClientMessage(Component.translatable("msg.madlab.inserted", cap.getMobName()), true);
                }
            } else if (cap.hasMob()) {
                Component name = cap.getMobName();
                MobCapsuleItem.setMob(held, cap.takeMob());
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 0.8F);
                player.displayClientMessage(Component.translatable("msg.madlab.extracted", name), true);
            } else {
                player.displayClientMessage(Component.translatable("msg.madlab.chamber_empty"), true);
            }
            return InteractionResult.CONSUME;
        }
        if (held.getItem() instanceof DnaSampleItem) {
            String dna = DnaSampleItem.getDna(held);
            if (dna != null && !cap.hasMob()) {
                CompoundTag tag = new CompoundTag();
                tag.putString("id", dna);
                cap.setMob(tag);
                if (!player.getAbilities().instabuild) held.shrink(1);
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.2F);
            }
            return InteractionResult.CONSUME;
        }

        // Botón: abrir las puertas y soltar al mob.
        if (!cap.hasMob()) {
            player.displayClientMessage(Component.translatable("msg.madlab.chamber_empty"), true);
            return InteractionResult.CONSUME;
        }
        if (state.getValue(OPEN)) return InteractionResult.CONSUME;
        level.setBlock(pos, state.setValue(OPEN, true), 3);
        level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.8F, 1.3F);
        if (cap.releaseMob()) {
            level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.5F, 1.4F);
        }
        level.scheduleTick(pos, this, 50);
        return InteractionResult.CONSUME;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(OPEN)) {
            level.setBlock(pos, state.setValue(OPEN, false), 3);
            level.playSound(null, pos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.8F, 1.3F);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof ContainmentChamberBlockEntity cap) {
            cap.releaseMob();
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
