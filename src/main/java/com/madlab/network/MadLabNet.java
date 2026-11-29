package com.madlab.network;

import com.madlab.MadLab;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/** Canal de red del mod: abrir pantallas de máquinas (servidor -> cliente) y pulsar sus botones (cliente -> servidor). */
public final class MadLabNet {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MadLab.MODID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    private MadLabNet() {}

    public static void init() {
        int id = 0;
        CHANNEL.registerMessage(id++, OpenMachinePacket.class, OpenMachinePacket::encode,
                OpenMachinePacket::decode, OpenMachinePacket::handle);
        CHANNEL.registerMessage(id++, MachineActionPacket.class, MachineActionPacket::encode,
                MachineActionPacket::decode, MachineActionPacket::handle);
    }
}
