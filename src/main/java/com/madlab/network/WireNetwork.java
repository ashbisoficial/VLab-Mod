package com.madlab.network;

import com.madlab.block.CableBlock;
import com.madlab.block.StructurePartBlock;
import com.madlab.block.WireConnectable;
import com.madlab.structure.StructureType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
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
    public static final int MAX_NODES = 2048;

    private WireNetwork() {}

    /**
     * Devuelve las posiciones de los controladores (núcleo / cámaras) y paneles
     * alcanzables por cable desde "origin". Un cable puede tocar CUALQUIER pieza
     * de una estructura grande.
     */
    public static Set<BlockPos> findMachines(Level level, BlockPos origin) {
        Set<BlockPos> machines = new LinkedHashSet<>();
        Set<BlockPos> visited = new HashSet<>();
        Set<BlockPos> own = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();

        StructureType type = StructureType.of(level.getBlockState(origin).getBlock());
        if (type == null) {
            own.add(origin);
        } else {
            for (BlockPos p : type.positions(origin)) {
                Block b = level.getBlockState(p).getBlock();
                if (p.equals(origin) || b instanceof StructurePartBlock) {
                    own.add(p);
                }
            }
        }
        visited.addAll(own);
        queue.addAll(own);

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
                    continue;
                }
                BlockPos target = next;
                if (nextState.getBlock() instanceof StructurePartBlock) {
                    target = StructurePartBlock.resolveController(level, next);
                }
                if (target != null && !own.contains(target)) {
                    machines.add(target);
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
