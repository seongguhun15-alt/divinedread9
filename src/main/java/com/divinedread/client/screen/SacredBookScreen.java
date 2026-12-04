package com.divinedread.client.screen;

import com.divinedread.lore.Milestone;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.glfw.GLFW;

import java.util.List;

@OnlyIn(Dist.CLIENT)
public class SacredBookScreen extends Screen {
    private static final ResourceLocation BOOK_TEXTURE = new ResourceLocation("textures/gui/book.png");
    private static final int PAGE_WIDTH = 192;

    private final int mask;
    private int page;
    private PageButton prevButton;
    private PageButton nextButton;

    public SacredBookScreen(int milestoneMask) {
        super(Component.translatable("item.divinedread.sacred_book"));
        this.mask = milestoneMask;
    }

    private boolean isUnlocked(int index) {
        if (index < Milestone.ALWAYS_OPEN_PAGES) {
            return true;
        }
        return (mask & Milestone.values()[index - Milestone.ALWAYS_OPEN_PAGES].bit()) != 0;
    }

    private Component pageText(int index) {
        if (isUnlocked(index)) {
            return Component.translatable("book.divinedread.page." + index);
        }
        MutableComponent sealed = Component.translatable("book.divinedread.sealed").withStyle(ChatFormatting.DARK_RED);
        MutableComponent scribble = Component.literal("\n\n▒▒▒▒▒▒▒▒▒▒\n▒▒▒▒▒▒▒▒\n▒▒▒▒▒▒▒▒▒▒▒\n\n").withStyle(ChatFormatting.OBFUSCATED, ChatFormatting.DARK_GRAY);
        MutableComponent hint = Component.translatable("book.divinedread.hint." + index).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC);
        return Component.empty().append(sealed).append(scribble).append(hint);
    }

    @Override
    protected void init() {
        int left = (this.width - PAGE_WIDTH) / 2;
        this.prevButton = this.addRenderableWidget(new PageButton(left + 43, 159, false, b -> turn(-1), true));
        this.nextButton = this.addRenderableWidget(new PageButton(left + 116, 159, true, b -> turn(1), true));
        this.addRenderableWidget(net.minecraft.client.gui.components.Button
                .builder(CommonComponents.GUI_DONE, b -> this.onClose())
                .bounds(this.width / 2 - 100, 196, 200, 20).build());
        updateButtons();
    }

    private void turn(int delta) {
        page = Math.max(0, Math.min(Milestone.TOTAL_PAGES - 1, page + delta));
        updateButtons();
    }

    private void updateButtons() {
        prevButton.visible = page > 0;
        nextButton.visible = page < Milestone.TOTAL_PAGES - 1;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT || keyCode == GLFW.GLFW_KEY_PAGE_DOWN) {
            turn(1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_LEFT || keyCode == GLFW.GLFW_KEY_PAGE_UP) {
            turn(-1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        int left = (this.width - PAGE_WIDTH) / 2;

        // Тёмная, выцветшая бумага: тонируем ванильную текстуру книги.
        graphics.setColor(0.55F, 0.42F, 0.42F, 1.0F);
        graphics.blit(BOOK_TEXTURE, left, 2, 0, 0, PAGE_WIDTH, 192);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);

        Component indicator = Component.translatable("book.pageIndicator", page + 1, Milestone.TOTAL_PAGES);
        int indicatorWidth = this.font.width(indicator);
        graphics.drawString(this.font, indicator, left - indicatorWidth + PAGE_WIDTH - 44, 18, 0, false);

        List<FormattedCharSequence> lines = this.font.split(pageText(page), 114);
        int max = Math.min(14, lines.size());
        for (int i = 0; i < max; i++) {
            graphics.drawString(this.font, lines.get(i), left + 36, 32 + i * 9, 0, false);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
