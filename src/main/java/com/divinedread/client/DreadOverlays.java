package com.divinedread.client;

import com.divinedread.DivineDread;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.gui.overlay.ForgeGui;

@OnlyIn(Dist.CLIENT)
public final class DreadOverlays {
    public static final ResourceLocation FACE = DivineDread.id("textures/gui/hollow_god_face.png");
    private static final RandomSource SHAKE = RandomSource.create();

    /** Таймер God Us сверху по центру. */
    public static void renderTimer(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (ClientDread.timerTicks() < 0 || mc.options.hideGui || !ClientDread.inGodUs()) {
            return;
        }
        Font font = mc.font;
        if (ClientDread.hunted()) {
            boolean blink = (mc.level.getGameTime() / 6) % 2 == 0;
            Component text = Component.translatable("hud.divinedread.hunted");
            g.pose().pushPose();
            g.pose().scale(2.0F, 2.0F, 1.0F);
            g.drawCenteredString(font, text, width / 4, 6, blink ? 0xFFFF2020 : 0xFF900000);
            g.pose().popPose();
            return;
        }
        int seconds = Mth.ceil(ClientDread.timerTicks() / 20.0F);
        String time = String.format("%d:%02d", seconds / 60, seconds % 60);
        int color = 0xFFE8E8E8;
        if (seconds <= 30) {
            boolean blink = seconds <= 10 && (mc.level.getGameTime() / 5) % 2 == 0;
            color = blink ? 0xFFFFFFFF : 0xFFE03030;
        }
        g.pose().pushPose();
        g.pose().scale(2.0F, 2.0F, 1.0F);
        g.drawCenteredString(font, time, width / 4, 5, color);
        g.pose().popPose();
        g.drawCenteredString(font, Component.translatable("hud.divinedread.find_exit"), width / 2, 28, 0xFF9A9A9A);
    }

    public static final ResourceLocation FILLER_FACE = DivineDread.id("textures/gui/filler_face.png");

    /** Шкала громкости в измерении Хора и пометка «спрятан». */
    public static void renderNoise(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        int noise = ClientDread.noise();
        if (noise < 0 || mc.options.hideGui) {
            return;
        }
        int w = 122;
        int x = width / 2 - w / 2;
        int y = height - 58;
        g.fill(x - 1, y - 1, x + w + 1, y + 6, 0xAA000000);
        int fill = (int) (w * noise / 100.0F);
        int color = noise < 35 ? 0xFF4FA34F : noise < 65 ? 0xFFD8B23A : 0xFFD03A2A;
        g.fill(x, y, x + fill, y + 5, color);
        int mark = x + (int) (w * 0.3F); // примерно здесь Filler начинает слышать вблизи
        g.fill(mark, y - 2, mark + 1, y + 7, 0x88FFFFFF);
        g.drawCenteredString(mc.font, Component.translatable("hud.divinedread.noise"), width / 2, y - 11, 0xFF9A9A9A);
        if (ClientDread.hidden()) {
            g.drawCenteredString(mc.font, Component.translatable("hud.divinedread.hidden"), width / 2, y - 22, 0xFF6FB06F);
        }
    }

    /** Скример Filler: чёрная фигура в упор. */
    public static void renderFillerScare(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        int ticks = ClientDread.fillerScare();
        if (ticks <= 0) {
            return;
        }
        float age = ClientDread.FILLER_SCARE_LENGTH - ticks + partialTick;
        g.fill(0, 0, width, height, 0xFF0A0A0C);
        int size = (int) (height * (1.0F + age * 0.04F));
        int x = (width - size) / 2 + SHAKE.nextInt(13) - 6;
        int y = (height - size) / 2 + SHAKE.nextInt(13) - 6;
        g.blit(FILLER_FACE, x, y, size, size, 0.0F, 0.0F, 128, 128, 128, 128);
    }

    /** Затемнение экрана при переходе в другой мир. */
    public static void renderFade(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        float a = ClientDread.fade(partialTick);
        if (a > 0.0F) {
            g.fill(0, 0, width, height, ((int) (a * 255) << 24));
        }
    }

    /** Скример: лицо во весь экран, тряска, красные вспышки. */
    public static void renderScare(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        CameraScare.renderOverlay(g, width, height, partialTick);
        int ticks = ClientDread.scareTicks();
        if (ticks <= 0) {
            return;
        }
        float age = ClientDread.SCARE_LENGTH - ticks + partialTick;
        drawFace(g, width, height, age, 1.0F);
    }

    /** Общая отрисовка лица: используется и в скримере, и в финальном экране. */
    public static void drawFace(GuiGraphics g, int width, int height, float age, float intensity) {
        g.fill(0, 0, width, height, 0xFF000000);
        int size = (int) (height * (1.15F + Math.min(age, 20.0F) * 0.025F));
        int shake = (int) (10 * intensity);
        int x = (width - size) / 2 + (shake > 0 ? SHAKE.nextInt(shake * 2 + 1) - shake : 0);
        int y = (height - size) / 2 + (shake > 0 ? SHAKE.nextInt(shake * 2 + 1) - shake : 0);
        g.blit(FACE, x, y, size, size, 0.0F, 0.0F, 128, 128, 128, 128);
        if (((int) age / 2) % 2 == 0) {
            g.fill(0, 0, width, height, 0x55B00000);
        }
    }

    private DreadOverlays() {}
}
