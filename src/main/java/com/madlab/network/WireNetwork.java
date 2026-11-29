package com.madlab.network;

import com.madlab.block.CableBlock;
import com.madlab.block.WireConnectable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Red de cableado: recorre los cables conectados desde una máquina y devuelve
 * las demás máquinas alcanzables. Las máquinas son puntos finales (no se
 * atraviesan). Dos máquinas pegadas también quedan conectadas entre sí.
 */
public final class WireNetwork {
    public static final int MAX_NODES = 512;

    private WireNetwork() {}

    public static Set<BlockPos> findMachines(Level level, BlockPos origin) {
        Set<BlockPos> machines = new LinkedHashSet<>();
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        visited.add(origin);
        queue.add(origin);

        while (!queue.isEmpty() && visited.size() <= MAX_NODES) {
            BlockPos current = queue.poll();
            BlockState currentState = level.getBlockState(current);
            for (Direction dir : Direction.values()) {
                BlockPos next = current.relative(dir);
                if (visited.contains(next)) continue;
                BlockState nextState = level.getBlockState(next);
                if (!(nextState.getBlock() instanceof WireConnectable nextConn)) continue;
                if (currentState.getBlock() instanceof WireConnectable curConn
                        && !curConn.canWireConnect(currentState, dir)) continue;
                if (!nextConn.canWireConnect(nextState, dir.getOpposite())) continue;

                visited.add(next);
                if (nextState.getBlock() instanceof CableBlock) {
                    queue.add(next);
                } else {
                    machines.add(next);
                }
            }
        }
        return machines;
    }

    public static <T extends BlockEntity> List<T> findBlockEntities(Level level, BlockPos origin, Class<T> type) {
        List<T> result = new ArrayList<>();
        for (BlockPos pos : findMachines(level, origin)) {
            BlockEntity be = level.getBlockEntity(pos);
            if (type.isInstance(be)) {
                result.add(type.cast(be));
            }
        }
        result.sort(Comparator.comparingLong((T be) -> be.getBlockPos().asLong()));
        return result;
    }

    public static <T extends BlockEntity> T findFirst(Level level, BlockPos origin, Class<T> type) {
        List<T> list = findBlockEntities(level, origin, type);
        return list.isEmpty() ? null : list.get(0);
    }
}
