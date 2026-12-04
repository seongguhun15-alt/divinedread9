package com.divinedread.client.screen;

import com.divinedread.DivineDread;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.gui.ModListScreen;

/**
 * Главное меню Divine Dread: красный фон, кресты по бокам, кроваво-красные кнопки,
 * выход заблокирован, без музыки и панорамы.
 */
@OnlyIn(Dist.CLIENT)
public class DreadTitleScreen extends Screen {
    private static final ResourceLocation CROSS = DivineDread.id("textures/gui/menu_cross.png");
    private int ticks;

    public DreadTitleScreen() {
        super(Component.literal("Divine Dread"));
    }

    @Override
    protected void init() {
        this.minecraft.getMusicManager().stopPlaying();
        int w = 200;
        int x = this.width / 2 - w / 2;
        int y = this.height / 2 - 10;
        addRenderableWidget(new BloodButton(x, y, w, 20, Component.translatable("menu.singleplayer"),
                b -> this.minecraft.setScreen(new SelectWorldScreen(this))));
        addRenderableWidget(new BloodButton(x, y + 24, w, 20, Component.translatable("menu.multiplayer"),
                b -> this.minecraft.setScreen(new JoinMultiplayerScreen(this))));
        addRenderableWidget(new BloodButton(x, y + 48, w / 2 - 2, 20, Component.translatable("fml.menu.mods"),
                b -> this.minecraft.setScreen(new ModListScreen(this))));
        addRenderableWidget(new BloodButton(x + w / 2 + 2, y + 48, w / 2 - 2, 20, Component.translatable("menu.options"),
                b -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options))));
        BloodButton quit = new BloodButton(x, y + 76, w, 20, Component.translatable("menu.quit"), b -> { });
        quit.active = false; // выхода нет
        addRenderableWidget(quit);
    }

    @Override
    public void tick() {
        ticks++;
        if (this.minecraft.getMusicManager() != null) {
            this.minecraft.getMusicManager().stopPlaying();
        }
    }

    @Override
    public void renderBackground(GuiGraphics g) {
        // тёмно-красный фон с медленной пульсацией
        float pulse = 0.5F + 0.5F * Mth.sin(ticks * 0.05F);
        int top = 0xFF000000 | ((int) (70 + 25 * pulse) << 16) | (4 << 8) | 6;
        g.fillGradient(0, 0, this.width, this.height, top, 0xFF0C0000);
        // виньетка
        g.fillGradient(0, 0, this.width, this.height / 5, 0xAA000000, 0x00000000);
        g.fillGradient(0, this.height - this.height / 5, this.width, this.height, 0x00000000, 0xCC000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        // кресты по бокам
        int size = Math.min(this.height - 40, 220);
        int cw = size / 2;
        int cy = (this.height - size) / 2;
        g.blit(CROSS, 20, cy, cw, size, 0.0F, 0.0F, 64, 128, 64, 128);
        g.blit(CROSS, this.width - 20 - cw, cy, cw, size, 0.0F, 0.0F, 64, 128, 64, 128);
        // название
        g.pose().pushPose();
        g.pose().translate(this.width / 2.0F, this.height / 2.0F - 70, 0);
        g.pose().scale(3.0F, 3.0F, 1.0F);
        int shake = (ticks / 3) % 40 == 0 ? 1 : 0;
        g.drawCenteredString(this.font, "DIVINE DREAD", shake, 0, 0xFFB00000);
        g.pose().popPose();
        g.drawCenteredString(this.font, Component.translatable("menu.divinedread.subtitle"),
                this.width / 2, this.height / 2 - 40, 0xFF7A2020);
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(this.font, Component.translatable("menu.divinedread.warning"),
                this.width / 2, this.height - 12, 0xFF5A1010);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
