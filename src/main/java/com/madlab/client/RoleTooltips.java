package com.madlab.client;

import com.madlab.MadLab;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Cada ítem del mod dice qué es (máquina / estructura / decoración / plano) y para qué sirve. */
@Mod.EventBusSubscriber(modid = MadLab.MODID, value = Dist.CLIENT)
public final class RoleTooltips {
    private RoleTooltips() {}

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        if (!id.getNamespace().equals(MadLab.MODID)) return;
        String path = id.getPath();
        String key = "role.madlab." + path;
        if (I18n.exists(key)) {
            String[] parts = I18n.get(key).split("\\|", 2);
            ChatFormatting color = switch (parts[0]) {
                case "MÁQUINA", "MACHINE" -> ChatFormatting.GOLD;
                case "ESTRUCTURA", "STRUCTURE" -> ChatFormatting.AQUA;
                case "HERRAMIENTA", "TOOL" -> ChatFormatting.GREEN;
                case "PLANO", "BLUEPRINT" -> ChatFormatting.BLUE;
                default -> ChatFormatting.GRAY;
            };
            event.getToolTip().add(1, Component.literal("[" + parts[0] + "]").withStyle(color, ChatFormatting.BOLD));
            if (parts.length > 1) event.getToolTip().add(2, Component.literal(parts[1]).withStyle(ChatFormatting.GRAY));
        } else if (path.startsWith("blueprint_")) {
            event.getToolTip().add(1, Component.translatable("role.madlab.blueprint").withStyle(ChatFormatting.BLUE));
        } else if (event.getItemStack().getItem() instanceof BlockItem) {
            event.getToolTip().add(1, Component.translatable("role.madlab.decor").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
