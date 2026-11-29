package com.madlab.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Muestra de ADN: guarda solo el tipo de mob (pesa casi nada). La cámara de contención la acepta como si fuera el mob. */
public class DnaSampleItem extends Item {
    private static final String KEY = "Dna";

    public DnaSampleItem(Properties properties) {
        super(properties);
    }

    @Nullable
    public static String getDna(ItemStack stack) {
        var tag = stack.getTag();
        return tag != null && tag.contains(KEY) ? tag.getString(KEY) : null;
    }

    public static ItemStack of(Item item, String entityId) {
        ItemStack stack = new ItemStack(item);
        stack.getOrCreateTag().putString(KEY, entityId);
        return stack;
    }

    private static Component mobName(String id) {
        return EntityType.byString(id).map(EntityType::getDescription).orElse(Component.literal(id));
    }

    @Override
    public Component getName(ItemStack stack) {
        String id = getDna(stack);
        return id == null ? super.getName(stack) : Component.translatable("item.madlab.dna_sample.named", mobName(id));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return getDna(stack) != null;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String id = getDna(stack);
        tooltip.add(id == null ? Component.translatable("tooltip.madlab.dna_empty")
                : Component.translatable("tooltip.madlab.dna_full", mobName(id)));
    }
}
