package com.madlab.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Cualquier bloque que pueda conectarse al cableado del laboratorio. */
public interface WireConnectable {
    /** @param side cara de ESTE bloque por la que llega el cable. */
    default boolean canWireConnect(BlockState state, Direction side) {
        return true;
    }
}
