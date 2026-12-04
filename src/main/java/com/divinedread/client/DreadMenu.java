package com.divinedread.client;

import com.divinedread.DivineDread;
import com.divinedread.client.screen.DreadTitleScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Подменяет главное меню на кроваво-красное и глушит музыку меню. */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = DivineDread.MODID, value = Dist.CLIENT)
public final class DreadMenu {
    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof TitleScreen) {
            event.setNewScreen(new DreadTitleScreen());
        }
    }

    /** В меню тишина: музыка меню останавливается, не успев начаться. */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase == TickEvent.Phase.END && mc.level == null) {
            mc.getMusicManager().stopPlaying();
        }
    }

    private DreadMenu() {}
}
