package com.madlab.block;

import com.madlab.blockentity.ContainmentChamberBlockEntity;
import com.madlab.item.MobCapsuleItem;
import com.madlab.structure.StructureType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Cámara de contención: aquí se meten los mobs a fusionar.
 * - Clic derecho con Cápsula llena: mete el mob.
 * - Clic derecho con Cápsula vacía: saca el mob a la cápsula.
 * - Clic derecho con la mano vacía: suelta el mob vivo.
 */
public class ContainmentChamberBlock extends BaseEntityBlock implements WireConnectable {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");
    /** Hay un mob dentro. Va en el estado del bloque para que el cliente SIEMPRE se actualice. */
    public static final BooleanProperty FILLED = BooleanProperty.create("filled");

    public ContainmentChamberBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, false).setValue(POWERED, false).setValue(FILLED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE, POWERED, FILLED);
    }

    protected StructureType structureType() {
        return StructureType.CHAMBER;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ContainmentChamberBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof ContainmentChamberBlockEntity chamber)) {
            return InteractionResult.PASS;
        }
        if (state.getValue(ACTIVE)) {
            player.displayClientMessage(Component.translatable("msg.madlab.chamber_busy"), true);
            return InteractionResult.CONSUME;
        }

        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof com.madlab.item.DnaSampleItem) {
            String dna = com.madlab.item.DnaSampleItem.getDna(held);
            if (dna == null) return InteractionResult.CONSUME;
            if (chamber.hasMob()) {
                player.displayClientMessage(Component.translatable("msg.madlab.chamber_full"), true);
            } else {
                CompoundTag tag = new CompoundTag();
                tag.putString("id", dna);
                chamber.setMob(tag);
                if (!player.getAbilities().instabuild) held.shrink(1);
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.2F);
                player.displayClientMessage(Component.translatable("msg.madlab.inserted", chamber.getMobName()), true);
            }
            return InteractionResult.CONSUME;
        }
        if (held.getItem() instanceof MobCapsuleItem) {
            if (MobCapsuleItem.hasMob(held)) {
                if (chamber.hasMob()) {
                    player.displayClientMessage(Component.translatable("msg.madlab.chamber_full"), true);
                } else {
                    chamber.setMob(MobCapsuleItem.getMob(held));
                    MobCapsuleItem.clearMob(held);
                    level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 0.8F);
                    player.displayClientMessage(
                            Component.translatable("msg.madlab.inserted", chamber.getMobName()), true);
                }
            } else if (chamber.hasMob()) {
                Component name = chamber.getMobName();
                CompoundTag tag = chamber.takeMob();
                MobCapsuleItem.setMob(held, tag);
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 0.8F);
                player.displayClientMessage(Component.translatable("msg.madlab.extracted", name), true);
            } else {
                player.displayClientMessage(Component.translatable("msg.madlab.chamber_empty"), true);
            }
            return InteractionResult.CONSUME;
        }

        if (held.isEmpty() && chamber.hasMob()) {
            if (chamber.releaseMob()) {
                level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.6F, 1.2F);
            }
            return InteractionResult.CONSUME;
        }

        player.displayClientMessage(chamber.hasMob()
                ? Component.translatable("msg.madlab.chamber_contains", chamber.getMobName())
                : Component.translatable("msg.madlab.chamber_empty"), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (!level.isClientSide && !oldState.is(state.getBlock())) {
            structureType().build(level, pos);
        }
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        StructureType.dismantle(level, structureType(), pos, pos);
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            if (level.getBlockEntity(pos) instanceof ContainmentChamberBlockEntity chamber) {
                chamber.releaseMob();
            }
            StructureType.dismantle(level, structureType(), pos, pos);
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
