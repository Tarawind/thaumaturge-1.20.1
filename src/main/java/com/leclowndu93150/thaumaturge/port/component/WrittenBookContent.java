package com.leclowndu93150.thaumaturge.port.component;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import com.leclowndu93150.thaumaturge.port.mc.server.network.Filterable;

public record WrittenBookContent(Filterable<String> title, String author, int generation,
        List<Filterable<Component>> pages, boolean resolved) {

    public static final int MAX_GENERATION = 2;

    public static final Codec<WrittenBookContent> CODEC =
            CompoundTag.CODEC.xmap(WrittenBookContent::fromTag, WrittenBookContent::toTag);

    private static WrittenBookContent fromTag(CompoundTag tag) {
        List<Filterable<Component>> pages = new ArrayList<>();
        ListTag list = tag.getList("pages", 8);
        for (int i = 0; i < list.size(); i++) {
            pages.add(Filterable.passThrough(Component.literal(list.getString(i))));
        }
        return new WrittenBookContent(Filterable.passThrough(tag.getString("title")), tag.getString("author"),
                tag.getInt("generation"), pages, tag.getBoolean("resolved"));
    }

    private static CompoundTag toTag(WrittenBookContent content) {
        CompoundTag tag = new CompoundTag();
        tag.putString("title", content.title().get(false));
        tag.putString("author", content.author());
        tag.putInt("generation", content.generation());
        tag.putBoolean("resolved", content.resolved());
        ListTag pages = new ListTag();
        for (Filterable<Component> page : content.pages()) {
            pages.add(StringTag.valueOf(page.get(false).getString()));
        }
        tag.put("pages", pages);
        return tag;
    }
}
