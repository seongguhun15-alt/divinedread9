package com.divinedread.client;

import com.divinedread.client.screen.DoomScreen;
import com.divinedread.network.DreadPacket;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientPacketHandler {
    public static void handle(int kind, int value) {
        switch (kind) {
            case DreadPacket.ATMOSPHERE -> ClientDread.setAtmosphere(value != 0);
            case DreadPacket.MUSIC -> ClientDread.playMusic(value);
            case DreadPacket.NOISE -> ClientDread.noise = value;
            case DreadPacket.HIDDEN -> ClientDread.hidden = value != 0;
            case DreadPacket.FILLER_SCARE -> {
                ClientDread.fillerScare = ClientDread.FILLER_SCARE_LENGTH;
                ClientDread.fadeTicks = 0;
            }
            case DreadPacket.FADE -> {
                ClientDread.fadeTicks = Math.max(1, value);
                ClientDread.fadeLength = Math.max(1, value);
            }
            case DreadPacket.TIMER -> ClientDread.timerTicks = value;
            case DreadPacket.HUNTED -> ClientDread.hunted = value != 0;
            case DreadPacket.SCARE_3D -> CameraScare.start(value);
            case DreadPacket.SCARE -> {
                if (value == DreadPacket.SCARE_TAKEN) {
                    ClientDread.startScare();
                } else {
                    CameraScare.stop();
                    ClientDread.playMusic(false);
                    ClientDread.timerTicks = -1;
                    Minecraft.getInstance().setScreen(new DoomScreen(value == DreadPacket.SCARE_DOOM_DELETE, !CameraScare.recentlyPlayed()));
                }
            }
            default -> {
            }
        }
    }

    private ClientPacketHandler() {}
}
