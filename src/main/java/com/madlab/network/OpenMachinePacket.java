package com.madlab.network;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> cliente: abre (o refresca) la pantalla de una máquina con los datos del escaneo. */
public class OpenMachinePacket {
    public final String kind;
    public final BlockPos pos;
    public final CompoundTag data;

    public OpenMachinePacket(String kind, BlockPos pos, CompoundTag data) {
        this.kind = kind;
        this.pos = pos;
        this.data = data;
    }

    public static void encode(OpenMachinePacket p, FriendlyByteBuf buf) {
        buf.writeUtf(p.kind);
        buf.writeBlockPos(p.pos);
        buf.writeNbt(p.data);
    }

    public static OpenMachinePacket decode(FriendlyByteBuf buf) {
        return new OpenMachinePacket(buf.readUtf(), buf.readBlockPos(), buf.readNbt());
    }

    public static void handle(OpenMachinePacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                com.madlab.client.MachineScreen.open(p.kind, p.pos, p.data)));
        ctx.get().setPacketHandled(true);
    }
}
