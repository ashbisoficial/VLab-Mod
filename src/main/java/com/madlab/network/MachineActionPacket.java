package com.madlab.network;

import com.madlab.block.MachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor: botón pulsado en la pantalla de una máquina. */
public class MachineActionPacket {
    public static final int MUTATE = 0;
    public static final int CLONE = 1;

    public final BlockPos pos;
    public final int action;

    public MachineActionPacket(BlockPos pos, int action) {
        this.pos = pos;
        this.action = action;
    }

    public static void encode(MachineActionPacket p, FriendlyByteBuf buf) {
        buf.writeBlockPos(p.pos);
        buf.writeInt(p.action);
    }

    public static MachineActionPacket decode(FriendlyByteBuf buf) {
        return new MachineActionPacket(buf.readBlockPos(), buf.readInt());
    }

    public static void handle(MachineActionPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null || !(player.level() instanceof ServerLevel level)) return;
            if (!level.isLoaded(p.pos) || player.distanceToSqr(p.pos.getX() + 0.5, p.pos.getY() + 0.5, p.pos.getZ() + 0.5) > 144) return;
            if (level.getBlockState(p.pos).getBlock() instanceof MachineBlock machine) {
                machine.handleAction(level, p.pos, player, p.action);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
