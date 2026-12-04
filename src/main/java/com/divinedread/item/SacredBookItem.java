package com.divinedread.item;

import com.divinedread.client.ClientHooks;
import com.divinedread.lore.LoreProgress;
import com.divinedread.lore.Milestone;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Священная книга. Прогресс (маска вех) сервер копирует из данных игрока в NBT книги,
 * клиент читает его из стека, поэтому отдельные пакеты не нужны.
 */
public class SacredBookItem extends Item {
    public static final String TAG_MILESTONES = "Milestones";

    public SacredBookItem(Properties properties) {
        super(properties);
    }

    public static int getMask(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : tag.getInt(TAG_MILESTONES);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            int mask = getMask(stack);
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.openSacredBook(mask));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && entity instanceof Player player) {
            int mask = LoreProgress.mask(player);
            if (getMask(stack) != mask) {
                stack.getOrCreateTag().putInt(TAG_MILESTONES, mask);
            }
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int pages = Milestone.ALWAYS_OPEN_PAGES + Integer.bitCount(getMask(stack) & ((1 << Milestone.values().length) - 1));
        tooltip.add(Component.translatable("tooltip.divinedread.sacred_book.pages", pages, Milestone.TOTAL_PAGES)
                .withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("tooltip.divinedread.sacred_book.hint")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }
}
