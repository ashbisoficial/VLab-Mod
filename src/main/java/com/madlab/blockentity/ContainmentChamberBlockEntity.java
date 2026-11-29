package com.madlab.blockentity;

import com.madlab.block.ContainmentChamberBlock;
import com.madlab.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;

/** Cámara donde se guarda un mob (en formato NBT) para la fusión. */
public class ContainmentChamberBlockEntity extends BlockEntity {
    @Nullable
    private CompoundTag mob;

    // Solo cliente: entidad "fantasma" usada para dibujar el mob dentro del tubo.
    @Nullable
    private Entity renderEntity;
    private boolean renderTried;

    public ContainmentChamberBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CHAMBER.get(), pos, state);
    }

    protected ContainmentChamberBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type,
                                            BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Dónde aparece el mob al soltarlo. */
    protected net.minecraft.world.phys.Vec3 releasePos() {
        return new net.minecraft.world.phys.Vec3(worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5);
    }

    public boolean hasMob() {
        return mob != null;
    }

    @Nullable
    public CompoundTag getMobTag() {
        return mob == null ? null : mob.copy();
    }

    public void setMob(@Nullable CompoundTag tag) {
        this.mob = tag == null ? null : tag.copy();
        sync();
    }

    /** Saca el mob (NBT) de la cámara y la deja vacía. */
    @Nullable
    public CompoundTag takeMob() {
        CompoundTag result = mob;
        mob = null;
        sync();
        return result;
    }

    public Component getMobName() {
        if (mob == null) return Component.translatable("msg.madlab.empty");
        return EntityType.byString(mob.getString("id"))
                .map(EntityType::getDescription)
                .orElse(Component.literal(mob.getString("id")));
    }

    /** Suelta el mob vivo encima de la cámara. */
    public boolean releaseMob() {
        if (mob == null || !(level instanceof ServerLevel serverLevel)) return false;
        final BlockPos p = worldPosition;
        Entity entity = EntityType.loadEntityRecursive(mob, serverLevel, e -> {
            net.minecraft.world.phys.Vec3 at = releasePos();
            e.moveTo(at.x, at.y, at.z, e.getYRot(), e.getXRot());
            return e;
        });
        if (entity == null) return false;
        serverLevel.addFreshEntityWithPassengers(entity);
        mob = null;
        sync();
        return true;
    }

    @Nullable
    public Entity getRenderEntity() {
        if (mob == null || level == null) return null;
        if (renderEntity == null && !renderTried) {
            renderTried = true;
            renderEntity = EntityType.create(mob, level).orElse(null);
        }
        return renderEntity;
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.offset(-2, 0, -2), worldPosition.offset(3, 7, 3));
    }

    private void sync() {
        renderEntity = null;
        renderTried = false;
        setChanged();
        if (level == null || level.isClientSide) return;

        BlockState state = getBlockState();
        boolean filled = mob != null;
        if (state.hasProperty(ContainmentChamberBlock.FILLED) && state.getValue(ContainmentChamberBlock.FILLED) != filled) {
            // El cambio de estado se envía siempre a los clientes y arrastra los datos del bloque.
            level.setBlock(worldPosition, state.setValue(ContainmentChamberBlock.FILLED, filled), 3);
        }
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (mob != null) {
            tag.put("Mob", mob.copy());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        mob = tag.contains("Mob", Tag.TAG_COMPOUND) ? tag.getCompound("Mob") : null;
        renderEntity = null;
        renderTried = false;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
