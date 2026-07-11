package com.zxcendox.villagertalk.gui;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class VillagerGuideBook {
    public static ItemStack createGuideBook() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag tag = new CompoundTag();
        ListTag pages = new ListTag();
        
        pages.add(StringTag.valueOf("{\"text\":\"Руководство VillagerTalk\\n\\nАвтор: zxcendox\\nСоавтор: DeepSeek\"}"));
        pages.add(StringTag.valueOf("{\"text\":\"Описание мода\\n\\nЖивые собеседники.\\n- Имена\\n- Характер\\n- Настроение\\n- Память\\n- Доверие\"}"));
        pages.add(StringTag.valueOf("{\"text\":\"Управление\\n\\nCTRL+ПКМ - диалог\\nALT+O - настройки\"}"));
        pages.add(StringTag.valueOf("{\"text\":\"Спасибо за игру!\"}"));
        
        tag.put("pages", pages);
        tag.putString("author", "zxcendox & DeepSeek");
        tag.putString("title", "VillagerTalk Guide");
        book.setTag(tag);
        return book;
    }
}