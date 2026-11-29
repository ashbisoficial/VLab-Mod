package com.madlab.block;

import com.madlab.blockentity.ContainmentChamberBlockEntity;
import com.madlab.blockentity.OutputCapsuleBlockEntity;
import com.madlab.structure.StructureType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Cápsula de salida: misma estructura 5x5x7 que la cámara de contención, con puertas corredizas.
 * Los botones de las paredes abren las puertas: el mob sale y las puertas se cierran solas.
 */
public class OutputCapsuleBlock extends ContainmentChamberBlock {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private static final int OPEN_TICKS = 60;

    public OutputCapsuleBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OPEN);
    }

    @Override
    protected StructureType structureType() {
        return StructureType.OUTPUT;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OutputCapsuleBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (player.getItemInHand(hand).isEmpty()) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof ContainmentChamberBlockEntity cap) {
                player.displayClientMessage(cap.hasMob()
                        ? Component.translatable("msg.madlab.capsule_press_button", cap.getMobName())
                        : Component.translatable("msg.madlab.chamber_empty"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.use(state, level, pos, player, hand, hit);
    }

    /** Un botón de la pared fue pulsado. */
    public void pressButton(Level level, BlockPos pos, Player player) {
        BlockState state = level.getBlockState(pos);
        if (!(level.getBlockEntity(pos) instanceof ContainmentChamberBlockEntity cap)) return;
        if (state.getValue(OPEN)) return;
        if (!cap.hasMob()) {
            player.displayClientMessage(Component.translatable("msg.madlab.chamber_empty"), true);
            level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.5F, 0.6F);
            return;
        }
        level.setBlock(pos, state.setValue(OPEN, true), 3);
        StructureType.OUTPUT.setOpen(level, pos, true);
        level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.6F, 1.0F);
        level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.9F, 1.3F);
        if (cap.releaseMob()) {
            level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.5F, 1.4F);
        }
        level.scheduleTick(pos, this, OPEN_TICKS);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(OPEN)) {
            level.setBlock(pos, state.setValue(OPEN, false), 3);
            StructureType.OUTPUT.setOpen(level, pos, false);
            level.playSound(null, pos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.9F, 1.3F);
        }
    }
}
