package com.divinedread.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Простой предмет локации с одной строкой описания (tooltip.divinedread.<id>). */
public class DreadItem extends Item {
    public DreadItem(Properties properties) {
        super(properties);
    }

    public static void describe(ItemStack stack, List<Component> tooltip) {
        var key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key != null) {
            tooltip.add(Component.translatable("tooltip.divinedread." + key.getPath())
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        describe(stack, tooltip);
    }

}
