package com.divinedread.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Кроваво-красная кнопка меню. Неактивная - тёмная, с перечёркнутой надписью. */
@OnlyIn(Dist.CLIENT)
public class BloodButton extends Button {
    public BloodButton(int x, int y, int width, int height, Component message, OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
    }

    @Override
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = getX();
        int y = getY();
        int w = getWidth();
        int h = getHeight();
        boolean hover = this.active && this.isHoveredOrFocused();
        int border = !this.active ? 0xFF2A0606 : hover ? 0xFFFF3A2A : 0xFF8A0D0D;
        int top = !this.active ? 0xFF1A0303 : hover ? 0xFFB01414 : 0xFF6E0808;
        int bottom = !this.active ? 0xFF120202 : hover ? 0xFF6E0808 : 0xFF3A0303;
        g.fill(x, y, x + w, y + h, border);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, top, bottom);
        // капли крови снизу кнопки
        if (this.active) {
            for (int i = 0; i < 5; i++) {
                int dx = x + 8 + (i * 37 + (x * 13)) % Math.max(1, w - 16);
                int len = 2 + (i * 7 + y) % 5;
                g.fill(dx, y + h - 1, dx + 1, y + h - 1 + len, 0xFF6E0808);
            }
        }
        int color = !this.active ? 0xFF4A1A1A : hover ? 0xFFFFE0D0 : 0xFFE8B0A0;
        g.drawCenteredString(Minecraft.getInstance().font, getMessage(), x + w / 2, y + (h - 8) / 2, color);
        if (!this.active) {
            int tw = Minecraft.getInstance().font.width(getMessage());
            g.fill(x + w / 2 - tw / 2 - 2, y + h / 2, x + w / 2 + tw / 2 + 2, y + h / 2 + 1, 0xFF6E0808);
        }
    }
}
