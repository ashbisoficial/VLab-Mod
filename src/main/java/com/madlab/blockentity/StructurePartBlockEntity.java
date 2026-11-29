package com.madlab.blockentity;

import com.madlab.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/** Guarda a qué controlador (núcleo / cámara) pertenece una pieza de la estructura. */
public class StructurePartBlockEntity extends BlockEntity {
    @Nullable
    private BlockPos controller;

    public StructurePartBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STRUCTURE_PART.get(), pos, state);
    }

    @Nullable
    public BlockPos getController() {
        return controller;
    }

    public void setController(BlockPos pos) {
        this.controller = pos.immutable();
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (controller != null) {
            tag.putLong("Controller", controller.asLong());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        controller = tag.contains("Controller", Tag.TAG_LONG) ? BlockPos.of(tag.getLong("Controller")) : null;
    }
}
