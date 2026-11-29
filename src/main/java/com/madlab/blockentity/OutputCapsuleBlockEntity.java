package com.madlab.blockentity;

import com.madlab.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Cápsula de salida: aquí nace el híbrido fusionado. Al abrirse las puertas sale por una cara libre. */
public class OutputCapsuleBlockEntity extends ContainmentChamberBlockEntity {
    public OutputCapsuleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OUTPUT_CAPSULE.get(), pos, state);
    }

    @Override
    protected Vec3 releasePos() {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos feet = worldPosition.relative(d, 3).above();
            if (level != null && level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()
                    && level.getBlockState(feet.above()).getCollisionShape(level, feet.above()).isEmpty()) {
                return new Vec3(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5);
            }
        }
        return new Vec3(worldPosition.getX() + 0.5, worldPosition.getY() + 8.0, worldPosition.getZ() + 0.5);
    }
}
