package com.madlab.block;

import com.madlab.blockentity.ContainmentChamberBlockEntity;
import com.madlab.blockentity.OutputCapsuleBlockEntity;
import com.madlab.structure.StructureType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Cápsula de salida: misma estructura 5x5x7 que la cámara, pero verde. Aquí nace el híbrido.
 * Los botones abren las puertas, sueltan al mob por una cara libre y las puertas se cierran solas.
 * Por dentro es una sala de 3x3x5 por la que se puede caminar.
 */
public class OutputCapsuleBlock extends ContainmentChamberBlock {
    public OutputCapsuleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected StructureType structureType() {
        return StructureType.OUTPUT;
    }

    @Override
    protected int openTicks() {
        return 60;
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

    @Override
    protected void onDoorsOpened(Level level, BlockPos pos, Player player) {
        if (level.getBlockEntity(pos) instanceof ContainmentChamberBlockEntity cap && cap.hasMob() && cap.releaseMob()) {
            level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.5F, 1.4F);
        }
    }
}
