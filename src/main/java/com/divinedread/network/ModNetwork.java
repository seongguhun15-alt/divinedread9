package com.divinedread.network;

import com.divinedread.DivineDread;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            DivineDread.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);

    public static void register() {
        CHANNEL.messageBuilder(DreadPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(DreadPacket::encode)
                .decoder(DreadPacket::decode)
                .consumerMainThread(DreadPacket::handle)
                .add();
    }

    public static void send(ServerPlayer player, int kind, int value) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new DreadPacket(kind, value));
    }

    private ModNetwork() {}
}
