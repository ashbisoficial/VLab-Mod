package com.madlab.blockentity;

import com.madlab.FusionLogic;
import com.madlab.FusionMode;
import com.madlab.block.ContainmentChamberBlock;
import com.madlab.block.ControlPanelBlock;
import com.madlab.block.FusionCoreBlock;
import com.madlab.network.WireNetwork;
import com.madlab.registry.ModBlockEntities;
import com.madlab.structure.StructureType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Cerebro de la máquina. Recibe órdenes del panel de control a través del
 * cableado y controla las cámaras conectadas.
 */
public class FusionCoreBlockEntity extends BlockEntity {
    /** Duración de una fusión en ticks (200 = 10 s). */
    public static final int FUSION_TICKS = 200;

    private boolean running;
    private int progress;
    private FusionMode mode = FusionMode.UTIL;
    private final List<BlockPos> chamberPositions = new ArrayList<>();

    public FusionCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FUSION_CORE.get(), pos, state);
    }

    public boolean isRunning() {
        return running;
    }

    // ------------------------------------------------------------------ órdenes del panel

    public Component tryStart(FusionMode newMode) {
        if (!(level instanceof ServerLevel serverLevel)) return Component.empty();
        if (running) return Component.translatable("msg.madlab.already_running");

        List<ContainmentChamberBlockEntity> connected = WireNetwork
                .findBlockEntities(serverLevel, worldPosition, ContainmentChamberBlockEntity.class).stream()
                .filter(c -> !(c instanceof OutputCapsuleBlockEntity)).toList();
        List<ContainmentChamberBlockEntity> filled = connected.stream()
                .filter(ContainmentChamberBlockEntity::hasMob).limit(2).toList();
        if (filled.size() < 2) {
            long withMob = connected.stream().filter(ContainmentChamberBlockEntity::hasMob).count();
            return Component.translatable("msg.madlab.need_two", connected.size(), withMob);
        }

        chamberPositions.clear();
        for (ContainmentChamberBlockEntity chamber : filled) {
            chamberPositions.add(chamber.getBlockPos());
            setChamberActive(serverLevel, chamber.getBlockPos(), true);
        }
        mode = newMode;
        progress = 0;
        running = true;
        applyRunningState(serverLevel, true);
        serverLevel.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 0.7F);
        setChanged();
        return Component.translatable("msg.madlab.started", mode.displayName());
    }

    public Component tryStop() {
        if (!(level instanceof ServerLevel serverLevel)) return Component.empty();
        if (!running) return Component.translatable("msg.madlab.not_running");
        stop(serverLevel);
        serverLevel.playSound(null, worldPosition, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.0F, 1.0F);
        return Component.translatable("msg.madlab.stopped");
    }

    public Component emergencyStop() {
        if (!(level instanceof ServerLevel serverLevel)) return Component.empty();
        boolean wasRunning = running;
        stop(serverLevel);
        serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5,
                worldPosition.getY() + 3.0, worldPosition.getZ() + 0.5, 40, 0.8, 1.5, 0.8, 0.02);
        serverLevel.playSound(null, worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 1.0F, 0.5F);
        serverLevel.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 0.8F);
        return Component.translatable(wasRunning ? "msg.madlab.emergency" : "msg.madlab.emergency_idle");
    }

    /** El panel apagó la palanca de energía. */
    public void powerOff() {
        if (running && level instanceof ServerLevel serverLevel) {
            stop(serverLevel);
            notifyNearby(serverLevel, Component.translatable("msg.madlab.power_lost"));
        }
    }

    public Component describeStatus() {
        Component base;
        if (!running) {
            base = Component.translatable("msg.madlab.status_idle");
        } else {
            int percent = Math.min(100, progress * 100 / FUSION_TICKS);
            base = Component.translatable("msg.madlab.status_running", percent, mode.displayName());
        }
        if (level == null) return base;
        List<ContainmentChamberBlockEntity> chambers =
                WireNetwork.findBlockEntities(level, worldPosition, ContainmentChamberBlockEntity.class).stream()
                        .filter(c -> !(c instanceof OutputCapsuleBlockEntity)).toList();
        long withMob = chambers.stream().filter(ContainmentChamberBlockEntity::hasMob).count();
        long panels = WireNetwork.findMachines(level, worldPosition).stream()
                .filter(p -> level.getBlockState(p).getBlock() instanceof ControlPanelBlock).count();
        return Component.empty().append(base).append(" ")
                .append(Component.translatable("msg.madlab.network_info", chambers.size(), withMob, panels));
    }

    // ------------------------------------------------------------------ tick

    public static void serverTick(Level level, BlockPos pos, BlockState state, FusionCoreBlockEntity core) {
        if (!core.running || !(level instanceof ServerLevel serverLevel)) return;

        if (core.progress % 10 == 0 && !core.chambersStillValid(serverLevel)) {
            core.stop(serverLevel);
            core.notifyNearby(serverLevel, Component.translatable("msg.madlab.chamber_lost"));
            return;
        }

        core.progress++;

        if (core.progress % 4 == 0) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 3.5,
                    pos.getZ() + 0.5, 8, 0.6, 1.5, 0.6, 0.05);
            for (BlockPos chamberPos : core.chamberPositions) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, chamberPos.getX() + 0.5,
                        chamberPos.getY() + 3.0, chamberPos.getZ() + 0.5, 4, 0.8, 1.5, 0.8, 0.01);
            }
        }
        if (core.progress % 20 == 0) {
            serverLevel.playSound(null, pos, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.6F, 1.0F);
        }
        if (core.progress >= FUSION_TICKS) {
            core.finish(serverLevel);
        }
    }

    private void finish(ServerLevel serverLevel) {
        List<ContainmentChamberBlockEntity> chambers = loadChambers(serverLevel);
        Component born = null;
        if (chambers.size() == 2) {
            born = FusionLogic.fuse(serverLevel, worldPosition, chambers.get(0), chambers.get(1), mode);
        }
        stop(serverLevel);
        serverLevel.playSound(null, worldPosition, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F, 1.0F);
        notifyNearby(serverLevel, born != null
                ? Component.translatable("msg.madlab.fusion_done", born)
                : Component.translatable("msg.madlab.fusion_pending"));
    }

    // ------------------------------------------------------------------ utilidades

    private void stop(ServerLevel serverLevel) {
        for (BlockPos chamberPos : chamberPositions) {
            setChamberActive(serverLevel, chamberPos, false);
        }
        chamberPositions.clear();
        running = false;
        progress = 0;
        applyRunningState(serverLevel, false);
        setChanged();
    }

    private boolean chambersStillValid(ServerLevel serverLevel) {
        if (chamberPositions.size() != 2) return false;
        for (BlockPos p : chamberPositions) {
            if (!(serverLevel.getBlockEntity(p) instanceof ContainmentChamberBlockEntity chamber) || !chamber.hasMob()) {
                return false;
            }
        }
        return true;
    }

    private List<ContainmentChamberBlockEntity> loadChambers(ServerLevel serverLevel) {
        List<ContainmentChamberBlockEntity> list = new ArrayList<>();
        for (BlockPos p : chamberPositions) {
            if (serverLevel.getBlockEntity(p) instanceof ContainmentChamberBlockEntity chamber) {
                list.add(chamber);
            }
        }
        return list;
    }

    private static void setChamberActive(ServerLevel serverLevel, BlockPos pos, boolean active) {
        StructureType.CHAMBER.setActive(serverLevel, pos, active);
        BlockState s = serverLevel.getBlockState(pos);
        if (active && s.getBlock() instanceof ContainmentChamberBlock && s.getValue(ContainmentChamberBlock.OPEN)) {
            StructureType.CHAMBER.setOpen(serverLevel, pos, false); // las puertas se cierran al empezar
            s = s.setValue(ContainmentChamberBlock.OPEN, false);
            serverLevel.setBlock(pos, s, 3);
        }
        if (s.getBlock() instanceof ContainmentChamberBlock && s.getValue(ContainmentChamberBlock.ACTIVE) != active) {
            serverLevel.setBlock(pos, s.setValue(ContainmentChamberBlock.ACTIVE, active), 3);
        }
    }

    /** Actualiza el modelo del núcleo y la lámpara "en marcha" de todos los paneles conectados. */
    private void applyRunningState(ServerLevel serverLevel, boolean value) {
        BlockState coreState = serverLevel.getBlockState(worldPosition);
        if (coreState.getBlock() instanceof FusionCoreBlock && coreState.getValue(FusionCoreBlock.RUNNING) != value) {
            serverLevel.setBlock(worldPosition, coreState.setValue(FusionCoreBlock.RUNNING, value), 3);
        }
        StructureType.CORE.setActive(serverLevel, worldPosition, value);
        for (BlockPos p : WireNetwork.findMachines(serverLevel, worldPosition)) {
            BlockState s = serverLevel.getBlockState(p);
            if (s.getBlock() instanceof ControlPanelBlock && s.getValue(ControlPanelBlock.RUNNING) != value) {
                serverLevel.setBlock(p, s.setValue(ControlPanelBlock.RUNNING, value), 3);
            }
        }
    }

    private void notifyNearby(ServerLevel serverLevel, Component message) {
        double x = worldPosition.getX() + 0.5;
        double y = worldPosition.getY() + 0.5;
        double z = worldPosition.getZ() + 0.5;
        for (ServerPlayer player : serverLevel.players()) {
            if (player.distanceToSqr(x, y, z) < 32 * 32) {
                player.displayClientMessage(message, true);
            }
        }
    }

    // ------------------------------------------------------------------ NBT

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("Running", running);
        tag.putInt("Progress", progress);
        tag.putString("Mode", mode.name());
        tag.putLongArray("Chambers", chamberPositions.stream().mapToLong(BlockPos::asLong).toArray());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        running = tag.getBoolean("Running");
        progress = tag.getInt("Progress");
        try {
            mode = FusionMode.valueOf(tag.getString("Mode"));
        } catch (IllegalArgumentException e) {
            mode = FusionMode.UTIL;
        }
        chamberPositions.clear();
        for (long packed : tag.getLongArray("Chambers")) {
            chamberPositions.add(BlockPos.of(packed));
        }
    }
}
