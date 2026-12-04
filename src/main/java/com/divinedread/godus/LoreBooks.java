package com.divinedread.godus;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Записки прошлых жертв God Us. Текст в lang-файлах: note.divinedread.<id>.<страница>. */
final class LoreBooks {

    static ItemStack note(String id, int pages, Object... args) {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag tag = book.getOrCreateTag();
        tag.putString("title", "God Us");
        tag.putString("author", "?");
        tag.putBoolean("resolved", true);
        ListTag list = new ListTag();
        for (int i = 0; i < pages; i++) {
            Component page = Component.translatable("note.divinedread." + id + "." + i, args);
            list.add(StringTag.valueOf(Component.Serializer.toJson(page)));
        }
        tag.put("pages", list);
        book.setHoverName(Component.translatable("note.divinedread." + id + ".title")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        return book;
    }

    /** Направление по сторонам света из (dx, dz) мировых координат. */
    static Component direction(int dx, int dz) {
        double angle = Math.toDegrees(Math.atan2(dz, dx)); // 0 = восток, 90 = юг
        String[] names = {"east", "southeast", "south", "southwest", "west", "northwest", "north", "northeast"};
        int index = (int) Math.floorMod(Math.round(angle / 45.0), 8L);
        return Component.translatable("dir.divinedread." + names[index]);
    }

    private LoreBooks() {}
}
