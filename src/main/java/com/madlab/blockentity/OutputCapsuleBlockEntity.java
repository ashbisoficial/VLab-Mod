package com.madlab.blockentity;

import com.madlab.block.OutputCapsuleBlock;
import com.madlab.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Cápsula de salida: aquí nace el híbrido fusionado. Se suelta por delante al abrir las puertas. */
public class OutputCapsuleBlockEntity extends ContainmentChamberBlockEntity {
    public OutputCapsuleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OUTPUT_CAPSULE.get(), pos, state);
    }

    @Override
    protected Vec3 releasePos() {
        Direction front = getBlockState().hasProperty(OutputCapsuleBlock.FACING)
                ? getBlockState().getValue(OutputCapsuleBlock.FACING) : Direction.NORTH;
        return new Vec3(worldPosition.getX() + 0.5 + front.getStepX() * 1.3, worldPosition.getY() + 0.1,
                worldPosition.getZ() + 0.5 + front.getStepZ() * 1.3);
    }
}
