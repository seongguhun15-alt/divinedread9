package com.divinedread.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Экран после удаления мира. */
@OnlyIn(Dist.CLIENT)
public class ForgottenScreen extends Screen {
    private final boolean deleted;

    public ForgottenScreen(boolean deleted) {
        super(Component.translatable("screen.divinedread.forgotten.title"));
        this.deleted = deleted;
    }

    @Override
    protected void init() {
        this.addRenderableWidget(Button.builder(Component.translatable("screen.divinedread.forgotten.menu"),
                        b -> this.minecraft.setScreen(new TitleScreen()))
                .bounds(this.width / 2 - 100, this.height / 2 + 40, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, 0xFF000000);
        g.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 30, 0xFFB01010);
        g.drawCenteredString(this.font, Component.translatable(deleted
                        ? "screen.divinedread.forgotten.text" : "screen.divinedread.forgotten.failed"),
                this.width / 2, this.height / 2 - 10, 0xFFAAAAAA);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
