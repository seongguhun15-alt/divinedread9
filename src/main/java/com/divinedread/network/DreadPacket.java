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
    /** value: MUSIC_ARRIVAL, MUSIC_GOD_US или 0 = остановить. */
    public static final int MUSIC = 1;
    public static final int MUSIC_ARRIVAL = 1;
    public static final int MUSIC_GOD_US = 2;
    /** value: оставшиеся тики таймера God Us, -1 = скрыть таймер. */
    public static final int TIMER = 2;
    /** value: 1 = Он вышел на охоту в God Us. */
    public static final int HUNTED = 3;
    /** value: один из SCARE_*. */
    public static final int SCARE = 4;
    /** value: id сущности Пустого Бога; камера летит к его лицу. */
    public static final int SCARE_3D = 5;
    /** value: громкость игрока 0..100 в измерении Хора, -1 = скрыть шкалу. */
    public static final int NOISE = 6;
    /** value: 1 = игрок спрятан в шкафу. */
    public static final int HIDDEN = 7;
    /** Filler поймал: плоский скример. */
    public static final int FILLER_SCARE = 8;
    /** value: тики затемнения экрана (переходы между мирами). */
    public static final int FADE = 9;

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
