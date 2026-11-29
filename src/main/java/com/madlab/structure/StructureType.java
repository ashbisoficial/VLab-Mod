package com.madlab.structure;

import com.madlab.block.ContainmentChamberBlock;
import com.madlab.block.FusionCoreBlock;
import com.madlab.block.StructurePartBlock;
import com.madlab.blockentity.StructurePartBlockEntity;
import com.madlab.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Estructuras grandes de 5x5 de base y 7 de alto.
 * El bloque "controlador" (el item que se coloca) queda en el centro de la
 * capa de abajo; el resto son piezas (StructurePartBlock) que se generan solas.
 */
public enum StructureType {
    /** Cápsula de cristal donde se guarda el mob. */
    CHAMBER,
    /** Cápsula de salida: igual de grande, con puertas corredizas y botones. */
    OUTPUT,
    /** Máquina central con columna de energía. */
    CORE;

    public static final int RADIUS = 2;
    public static final int HEIGHT = 7;

    private static final Set<BlockPos> DISMANTLING = new HashSet<>();

    @Nullable
    public static StructureType of(Block block) {
        if (block instanceof com.madlab.block.OutputCapsuleBlock) return OUTPUT;
        if (block instanceof ContainmentChamberBlock) return CHAMBER;
        if (block instanceof FusionCoreBlock) return CORE;
        return null;
    }

    /** Pieza que va en el desplazamiento (dx, dy, dz) respecto al controlador; null = aire. */
    @Nullable
    public PartKind kindAt(int dx, int dy, int dz) {
        if (Math.abs(dx) > RADIUS || Math.abs(dz) > RADIUS || dy < 0 || dy >= HEIGHT) return null;
        if (dy == 0) return PartKind.BASE;
        if (dy == HEIGHT - 1) return (this == CORE && dx == 0 && dz == 0) ? PartKind.GLOW : PartKind.TOP;

        boolean edgeX = Math.abs(dx) == RADIUS;
        boolean edgeZ = Math.abs(dz) == RADIUS;
        switch (this) {
            case OUTPUT: {
                if (edgeX && edgeZ) return PartKind.PILLAR;
                boolean ns = edgeZ; // cara norte/sur: el eje de la pared es X
                int off = ns ? dx : dz;
                if (off == 0 && dy >= 1 && dy <= 3) return ns ? PartKind.DOOR_NS : PartKind.DOOR_EW;
                if (dy == 2 && off == -1) return ns ? PartKind.BUTTON_NS : PartKind.BUTTON_EW;
                if (dy == 2 && off == 1) return PartKind.PORT;
                return PartKind.GLASS;
            }
            case CHAMBER:
                if (edgeX && edgeZ) return PartKind.PILLAR;
                if (edgeX || edgeZ) {
                    return (dy == 2 && (dx == 0 || dz == 0)) ? PartKind.PORT : PartKind.GLASS;
                }
                return null;
            case CORE:
            default:
                if (edgeX && edgeZ) return PartKind.PILLAR;
                if (dx == 0 && dz == 0) return PartKind.GLOW;
                if (dy == 2 && edgeX != edgeZ && (dx == 0 || dz == 0)) return PartKind.PORT;
                if (dy == 3 && Math.abs(dx) <= 1 && Math.abs(dz) <= 1) return PartKind.PILLAR;
                return null;
        }
    }

    /** Todas las posiciones ocupadas por la estructura (incluye el controlador). */
    public List<BlockPos> positions(BlockPos controller) {
        List<BlockPos> list = new ArrayList<>();
        for (int dy = 0; dy < HEIGHT; dy++) {
            for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    if (kindAt(dx, dy, dz) != null) {
                        list.add(controller.offset(dx, dy, dz));
                    }
                }
            }
        }
        return list;
    }

    /** ¿Está libre todo el volumen de 5x5x7? */
    public boolean hasSpace(Level level, BlockPos controller) {
        for (int dy = 0; dy < HEIGHT; dy++) {
            for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    BlockPos p = controller.offset(dx, dy, dz);
                    if (level.isOutsideBuildHeight(p)) return false;
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    if (!level.getBlockState(p).canBeReplaced()) return false;
                }
            }
        }
        return true;
    }

    /** Genera todas las piezas alrededor del controlador. */
    public void build(Level level, BlockPos controller) {
        BlockState partState = ModBlocks.STRUCTURE_PART.get().defaultBlockState();
        for (int dy = 0; dy < HEIGHT; dy++) {
            for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    PartKind kind = kindAt(dx, dy, dz);
                    if (kind == null || (dx == 0 && dy == 0 && dz == 0)) continue;
                    BlockPos p = controller.offset(dx, dy, dz);
                    if (!level.getBlockState(p).canBeReplaced()) continue;
                    level.setBlock(p, partState.setValue(StructurePartBlock.KIND, kind), 3);
                    if (level.getBlockEntity(p) instanceof StructurePartBlockEntity part) {
                        part.setController(controller);
                    }
                }
            }
        }
    }

    /** Enciende / apaga el brillo de las piezas (cristal, columna de energía...). */
    public void setActive(Level level, BlockPos controller, boolean active) {
        for (BlockPos p : positions(controller)) {
            if (p.equals(controller)) continue;
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof StructurePartBlock && s.getValue(StructurePartBlock.ACTIVE) != active) {
                level.setBlock(p, s.setValue(StructurePartBlock.ACTIVE, active), 3);
            }
        }
    }

    /** Abre / cierra las puertas corredizas (y hunde los botones) de una cápsula de salida. */
    public void setOpen(Level level, BlockPos controller, boolean open) {
        for (BlockPos p : positions(controller)) {
            if (p.equals(controller)) continue;
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof StructurePartBlock && s.getValue(StructurePartBlock.OPEN) != open) {
                PartKind k = s.getValue(StructurePartBlock.KIND);
                if (k == PartKind.DOOR_NS || k == PartKind.DOOR_EW || k == PartKind.BUTTON_NS || k == PartKind.BUTTON_EW) {
                    level.setBlock(p, s.setValue(StructurePartBlock.OPEN, open), 3);
                }
            }
        }
    }

    /** Enciende / apaga las luces de reposo de las piezas (cuando el panel tiene energía). */
    public void setPowered(Level level, BlockPos controller, boolean powered) {
        for (BlockPos p : positions(controller)) {
            if (p.equals(controller)) continue;
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof StructurePartBlock && s.getValue(StructurePartBlock.POWERED) != powered) {
                level.setBlock(p, s.setValue(StructurePartBlock.POWERED, powered), 3);
            }
        }
    }

    /**
     * Desarma la estructura (quita todas las piezas y el controlador).
     * @param skip posición que NO se toca (la que se está rompiendo en este momento)
     */
    public static void dismantle(Level level, StructureType type, BlockPos controller, @Nullable BlockPos skip) {
        if (level.isClientSide) return;
        BlockPos ctrl = controller.immutable();
        if (!DISMANTLING.add(ctrl)) return;
        try {
            for (BlockPos p : type.positions(ctrl)) {
                if (p.equals(ctrl) || p.equals(skip)) continue;
                BlockState s = level.getBlockState(p);
                if (s.getBlock() instanceof StructurePartBlock
                        && level.getBlockEntity(p) instanceof StructurePartBlockEntity part
                        && ctrl.equals(part.getController())) {
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                }
            }
            if (!ctrl.equals(skip) && of(level.getBlockState(ctrl).getBlock()) == type) {
                level.setBlock(ctrl, Blocks.AIR.defaultBlockState(), 3);
            }
        } finally {
            DISMANTLING.remove(ctrl);
        }
    }
}
