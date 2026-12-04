package com.divinedread.network;

import com.divinedread.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Единственный пакет мода: сервер -> клиент, вид события и число. */
public record DreadPacket(int kind, int value) {
    /** value: 1 = включить пасмурную атмосферу, 0 = выключить. */
    public static final int ATMOSPHERE = 0;
    /** value: 1 = играть музыку Arrival, 0 = остановить. */
    public static final int MUSIC = 1;
    /** value: оставшиеся тики таймера God Us, -1 = скрыть таймер. */
    public static final int TIMER = 2;
    /** value: 1 = Он вышел на охоту в God Us. */
    public static final int HUNTED = 3;
    /** value: один из SCARE_*. */
    public static final int SCARE = 4;
    /** value: id сущности Пустого Бога; камера летит к его лицу. */
    public static final int SCARE_3D = 5;

    public static final int SCARE_TAKEN = 0;
    public static final int SCARE_DOOM_DELETE = 1;
    public static final int SCARE_DOOM_KILL = 2;

    public static DreadPacket decode(FriendlyByteBuf buf) {
        return new DreadPacket(buf.readVarInt(), buf.readVarInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(kind);
        buf.writeVarInt(value);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandler.handle(kind, value));
    }
}
