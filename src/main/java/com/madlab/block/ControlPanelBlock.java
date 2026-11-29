package com.madlab.block;

import com.madlab.FusionMode;
import com.madlab.blockentity.FusionCoreBlockEntity;
import com.madlab.network.PowerNetwork;
import com.madlab.network.WireNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Panel de control del científico loco.
 *
 * Superficie (vista desde el jugador, de izquierda a derecha):
 *   Fila de botones:  [INICIAR verde] [DETENER amarillo] [EMERGENCIA rojo]
 *   Fila de palancas: [ENERGÍA]  (lámpara "en marcha")  [MODO útil/hostil]
 *
 * Se conecta con cables al Núcleo de Fusión.
 */
public class ControlPanelBlock extends Block implements WireConnectable {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** Palanca de energía general. */
    public static final BooleanProperty POWER = BooleanProperty.create("power");
    /** Palanca de modo: false = mob útil, true = mob hostil. */
    public static final BooleanProperty HOSTILE = BooleanProperty.create("hostile");
    /** Lámpara de "en marcha" (la controla el núcleo). */
    public static final BooleanProperty RUNNING = BooleanProperty.create("running");
    public static final BooleanProperty BTN_START = BooleanProperty.create("btn_start");
    public static final BooleanProperty BTN_STOP = BooleanProperty.create("btn_stop");
    public static final BooleanProperty BTN_EMERGENCY = BooleanProperty.create("btn_emergency");

    private static final int BUTTON_PULSE_TICKS = 8;

    private enum Control { START, STOP, EMERGENCY, POWER_LEVER, MODE_LEVER }

    private static final VoxelShape BASE = Block.box(0, 0, 0, 16, 9, 16);
    private static final VoxelShape RISER_NORTH = Block.box(0, 9, 10, 16, 16, 16);
    private static final VoxelShape RISER_SOUTH = Block.box(0, 9, 0, 16, 16, 6);
    private static final VoxelShape RISER_EAST = Block.box(0, 9, 0, 6, 16, 16);
    private static final VoxelShape RISER_WEST = Block.box(10, 9, 0, 16, 16, 16);

    public ControlPanelBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(POWER, false)
                .setValue(HOSTILE, false)
                .setValue(RUNNING, false)
                .setValue(BTN_START, false)
                .setValue(BTN_STOP, false)
                .setValue(BTN_EMERGENCY, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWER, HOSTILE, RUNNING, BTN_START, BTN_STOP, BTN_EMERGENCY);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        // El frente del panel mira hacia quien lo coloca.
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.or(BASE, switch (state.getValue(FACING)) {
            case SOUTH -> RISER_SOUTH;
            case EAST -> RISER_EAST;
            case WEST -> RISER_WEST;
            default -> RISER_NORTH;
        });
    }

    // ------------------------------------------------------------------ interacción

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        Vec3 local = hit.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        if (local.y < 0.5) return InteractionResult.PASS;

        Control control = controlAt(state.getValue(FACING), local.x, local.z);
        if (control == null) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        switch (control) {
            case POWER_LEVER -> {
                BlockState next = state.cycle(POWER);
                level.setBlock(pos, next, 3);
                level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4F,
                        next.getValue(POWER) ? 0.6F : 0.5F);
                PowerNetwork.setPowered(level, pos, next.getValue(POWER));
                if (!next.getValue(POWER)) {
                    FusionCoreBlockEntity core = WireNetwork.findFirst(level, pos, FusionCoreBlockEntity.class);
                    if (core != null) core.powerOff();
                }
                player.displayClientMessage(Component.translatable(
                        next.getValue(POWER) ? "msg.madlab.power_on" : "msg.madlab.power_off"), true);
            }
            case MODE_LEVER -> {
                BlockState next = state.cycle(HOSTILE);
                level.setBlock(pos, next, 3);
                level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4F, 0.55F);
                FusionMode mode = next.getValue(HOSTILE) ? FusionMode.HOSTILE : FusionMode.UTIL;
                player.displayClientMessage(Component.translatable("msg.madlab.mode_set", mode.displayName()), true);
            }
            case START -> pressButton(state, level, pos, player, BTN_START);
            case STOP -> pressButton(state, level, pos, player, BTN_STOP);
            case EMERGENCY -> pressButton(state, level, pos, player, BTN_EMERGENCY);
        }
        return InteractionResult.CONSUME;
    }

    private void pressButton(BlockState state, Level level, BlockPos pos, Player player, BooleanProperty button) {
        if (state.getValue(button)) return; // ya está pulsado
        level.setBlock(pos, state.setValue(button, true), 3);
        level.scheduleTick(pos, this, BUTTON_PULSE_TICKS);
        level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.5F, 0.9F);

        FusionCoreBlockEntity core = WireNetwork.findFirst(level, pos, FusionCoreBlockEntity.class);
        Component message;
        if (core == null) {
            message = Component.translatable("msg.madlab.no_core");
        } else if (button == BTN_EMERGENCY) {
            message = core.emergencyStop();
        } else if (!state.getValue(POWER)) {
            message = Component.translatable("msg.madlab.system_off");
        } else if (button == BTN_START) {
            FusionMode mode = state.getValue(HOSTILE) ? FusionMode.HOSTILE : FusionMode.UTIL;
            message = core.tryStart(mode);
        } else {
            message = core.tryStop();
        }
        player.displayClientMessage(message, true);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(BTN_START) || state.getValue(BTN_STOP) || state.getValue(BTN_EMERGENCY)) {
            level.setBlock(pos, state.setValue(BTN_START, false)
                    .setValue(BTN_STOP, false).setValue(BTN_EMERGENCY, false), 3);
            level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_OFF, SoundSource.BLOCKS, 0.4F, 0.9F);
        }
    }

    /**
     * Convierte el punto de clic a coordenadas del panel mirando al norte
     * (u = eje de izquierda a derecha del modelo, v = distancia desde el frente)
     * y busca qué control hay ahí. Medidas en píxeles (0-16).
     */
    private static Control controlAt(Direction facing, double x, double z) {
        double u;
        double v;
        switch (facing) {
            case SOUTH -> { u = 1 - x; v = 1 - z; }
            case EAST -> { u = z; v = 1 - x; }
            case WEST -> { u = 1 - z; v = x; }
            default -> { u = x; v = z; }
        }
        u *= 16;
        v *= 16;

        if (v >= 1.5 && v < 5.5) {
            if (u >= 10.5 && u <= 14.5) return Control.START;
            if (u >= 6.0 && u <= 10.0) return Control.STOP;
            if (u >= 1.5 && u <= 5.5) return Control.EMERGENCY;
        } else if (v >= 5.5 && v <= 10.0) {
            if (u >= 9.5 && u <= 14.5) return Control.POWER_LEVER;
            if (u >= 1.5 && u <= 6.5) return Control.MODE_LEVER;
        }
        return null;
    }
}
