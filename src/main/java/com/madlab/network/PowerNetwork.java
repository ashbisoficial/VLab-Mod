package com.madlab.network;

import com.madlab.block.ContainmentChamberBlock;
import com.madlab.block.FusionCoreBlock;
import com.madlab.structure.StructureType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Enciende / apaga las luces de todas las máquinas conectadas (palanca de energía del panel). */
public final class PowerNetwork {
    private PowerNetwork() {}

    public static void setPowered(Level level, BlockPos origin, boolean powered) {
        for (BlockPos p : WireNetwork.findMachines(level, origin)) {
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof ContainmentChamberBlock) {
                if (s.getValue(ContainmentChamberBlock.POWERED) != powered) {
                    level.setBlock(p, s.setValue(ContainmentChamberBlock.POWERED, powered), 3);
                }
                StructureType.of(s.getBlock()).setPowered(level, p, powered);
            } else if (s.getBlock() instanceof FusionCoreBlock) {
                if (s.getValue(FusionCoreBlock.POWERED) != powered) {
                    level.setBlock(p, s.setValue(FusionCoreBlock.POWERED, powered), 3);
                }
                StructureType.CORE.setPowered(level, p, powered);
            }
        }
    }
}
