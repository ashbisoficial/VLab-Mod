package com.madlab.block;

import com.madlab.blockentity.StructurePartBlockEntity;
import com.madlab.structure.PartKind;
import com.madlab.structure.StructureType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/**
 * Pieza de una estructura grande (cristal, pilar, base...). Todo clic se reenvía
 * al controlador y romperla desarma la estructura completa.
 */
public class StructurePartBlock extends BaseEntityBlock implements WireConnectable {
    public static final EnumProperty<PartKind> KIND = EnumProperty.create("kind", PartKind.class);
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");
    /** Puerta abierta / botón hundido (cápsula de salida). */
    /** Estilo verde de la cápsula de salida (la cámara de contención es celeste). */
    public static final BooleanProperty OUT = BooleanProperty.create("out");
    public static final BooleanProperty OPEN = BooleanProperty.create("open");

    public StructurePartBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(KIND, PartKind.BASE).setValue(ACTIVE, false).setValue(POWERED, false).setValue(OPEN, false).setValue(OUT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(KIND, ACTIVE, POWERED, OPEN, OUT);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StructurePartBlockEntity(pos, state);
    }

    @Nullable
    private static BlockPos controllerOf(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof StructurePartBlockEntity part ? part.getController() : null;
    }

    /** Posición del controlador al que pertenece la pieza (o null si quedó huérfana). */
    @Nullable
    public static BlockPos resolveController(BlockGetter level, BlockPos pos) {
        BlockPos ctrl = controllerOf(level, pos);
        if (ctrl != null && StructureType.of(level.getBlockState(ctrl).getBlock()) != null) {
            return ctrl;
        }
        // Respaldo: buscar el controlador por geometría y autocorregir la pieza.
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof StructurePartBlock)) return null;
        PartKind kind = state.getValue(KIND);
        for (int dy = 0; dy < StructureType.HEIGHT; dy++) {
            for (int dx = -StructureType.RADIUS; dx <= StructureType.RADIUS; dx++) {
                for (int dz = -StructureType.RADIUS; dz <= StructureType.RADIUS; dz++) {
                    BlockPos candidate = pos.offset(-dx, -dy, -dz);
                    StructureType type = StructureType.of(level.getBlockState(candidate).getBlock());
                    if (type != null && type.kindAt(dx, dy, dz) == kind) {
                        if (level.getBlockEntity(pos) instanceof StructurePartBlockEntity part) {
                            part.setController(candidate);
                        }
                        return candidate;
                    }
                }
            }
        }
        return null;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        BlockPos ctrl = resolveController(level, pos);
        if (ctrl == null) return InteractionResult.PASS;
        PartKind kind = state.getValue(KIND);
        if ((kind == PartKind.BUTTON_NS || kind == PartKind.BUTTON_EW)
                && level.getBlockState(ctrl).getBlock() instanceof ContainmentChamberBlock capsule) {
            if (!level.isClientSide) capsule.pressButton(level, ctrl, player);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        BlockHitResult redirected = new BlockHitResult(hit.getLocation(), hit.getDirection(), ctrl, hit.isInside());
        return level.getBlockState(ctrl).use(level, player, hand, redirected);
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        BlockPos ctrl = resolveController(level, pos);
        return ctrl == null ? ItemStack.EMPTY : new ItemStack(level.getBlockState(ctrl).getBlock());
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            BlockPos ctrl = resolveController(level, pos);
            if (ctrl != null) {
                BlockState ctrlState = level.getBlockState(ctrl);
                StructureType type = StructureType.of(ctrlState.getBlock());
                if (type != null) {
                    if (!player.isCreative()) {
                        Block.dropResources(ctrlState, level, ctrl, level.getBlockEntity(ctrl));
                    }
                    StructureType.dismantle(level, type, ctrl, pos);
                }
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            BlockPos ctrl = resolveController(level, pos);
            if (ctrl != null) {
                StructureType type = StructureType.of(level.getBlockState(ctrl).getBlock());
                if (type != null) {
                    StructureType.dismantle(level, type, ctrl, pos);
                }
            }
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        PartKind k = state.getValue(KIND);
        if ((k == PartKind.DOOR_NS || k == PartKind.DOOR_EW) && state.getValue(OPEN)) return Shapes.empty();
        return super.getCollisionShape(state, level, pos, ctx);
    }

    // --- Aspecto de cristal para las piezas GLASS ---

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacent, Direction side) {
        return adjacent.is(this) && adjacent.getValue(KIND) == state.getValue(KIND)
                && state.getValue(KIND) == PartKind.GLASS;
    }

    @Override
    public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.getValue(KIND) == PartKind.GLASS ? Shapes.empty() : Shapes.block();
    }

    @Override
    public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(KIND) == PartKind.GLASS ? 1.0F : 0.2F;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(KIND) == PartKind.GLASS;
    }
}
