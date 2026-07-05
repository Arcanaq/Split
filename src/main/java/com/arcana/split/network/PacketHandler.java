package com.arcana.split.network;

import com.arcana.split.Tags;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class PacketHandler {
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);

    public static void registerMessages() {
        int msgId = 0;
        CHANNEL.registerMessage(PacketSplit.Handler.class, PacketSplit.class, msgId++, Side.SERVER);
    }
}
