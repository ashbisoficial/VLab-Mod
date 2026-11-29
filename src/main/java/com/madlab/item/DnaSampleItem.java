package com.madlab.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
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

    // ------------------------------------------------------------ híbridos
    /** Muestra de un híbrido ya fusionado: guarda sus padres y variante. */
    public static ItemStack ofHybrid(Item item, String parentA, String parentB, String variant) {
        ItemStack stack = of(item, "madlab:hybrid");
        CompoundTag h = new CompoundTag();
        h.putString("ParentA", parentA);
        h.putString("ParentB", parentB);
        h.putString("Variant", variant);
        stack.getOrCreateTag().put("Hybrid", h);
        return stack;
    }

    /** NBT de mob que representa esta muestra (para meterla en una cámara o máquina). */
    @Nullable
    public static CompoundTag mobTag(ItemStack stack) {
        String dna = getDna(stack);
        if (dna == null) return null;
        CompoundTag t = new CompoundTag();
        t.putString("id", dna);
        if (stack.getTag() != null && stack.getTag().contains("Hybrid")) {
            CompoundTag h = stack.getTag().getCompound("Hybrid");
            for (String k : h.getAllKeys()) t.putString(k, h.getString(k));
        }
        return t;
    }

    // ------------------------------------------------------------ jugadores
    public static final int ABILITIES = 16;

    /** Perfil genético de un jugador: es fijo para cada jugador (sale de su UUID), pero parece aleatorio. */
    public static ItemStack ofPlayer(Item item, Player target) {
        java.util.UUID id = target.getUUID();
        java.util.Random r = new java.util.Random(id.getMostSignificantBits() * 31L ^ id.getLeastSignificantBits());
        ItemStack stack = new ItemStack(item);
        CompoundTag t = stack.getOrCreateTag();
        t.putString("PlayerName", target.getGameProfile().getName());
        t.putInt("Sex", r.nextBoolean() ? 0 : 1);
        t.putInt("IQ", (int) Math.max(40, Math.min(200, Math.round(100 + r.nextGaussian() * 18))));
        t.putFloat("Speed", Math.round((2.0F + r.nextFloat() * 7.0F) * 10) / 10.0F);
        t.putInt("Stamina", 1 + r.nextInt(100));
        t.putInt("Luck", r.nextInt(101));
        t.putInt("Ability", r.nextInt(100) < 30 ? 0 : 1 + r.nextInt(ABILITIES - 1)); // 30 % sin habilidad
        return stack;
    }

    public static boolean isPlayerSample(ItemStack stack) {
        return stack.getTag() != null && stack.getTag().contains("PlayerName");
    }

    public static List<Component> playerReport(ItemStack stack) {
        CompoundTag t = stack.getTag();
        List<Component> out = new java.util.ArrayList<>();
        if (t == null) return out;
        out.add(Component.translatable("dna.madlab.sex", Component.translatable("dna.madlab.sex." + t.getInt("Sex"))));
        out.add(Component.translatable("dna.madlab.iq", t.getInt("IQ")));
        out.add(Component.translatable("dna.madlab.speed", String.format("%.1f", t.getFloat("Speed"))));
        out.add(Component.translatable("dna.madlab.stamina", t.getInt("Stamina")));
        out.add(Component.translatable("dna.madlab.luck", t.getInt("Luck")));
        out.add(Component.translatable("dna.madlab.ability", Component.translatable("ability.madlab." + t.getInt("Ability"))));
        return out;
    }

    private static Component mobName(String id) {
        return EntityType.byString(id).map(EntityType::getDescription).orElse(Component.literal(id));
    }

    @Override
    public Component getName(ItemStack stack) {
        if (isPlayerSample(stack)) return Component.translatable("item.madlab.dna_sample.player", stack.getTag().getString("PlayerName"));
        String id = getDna(stack);
        if (id == null) return super.getName(stack);
        if (stack.getTag() != null && stack.getTag().contains("Hybrid")) {
            return Component.translatable("item.madlab.dna_sample.hybrid", stack.getTag().getCompound("Hybrid").getString("Variant"));
        }
        return Component.translatable("item.madlab.dna_sample.named", mobName(id));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return getDna(stack) != null || isPlayerSample(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (isPlayerSample(stack)) {
            tooltip.addAll(playerReport(stack));
            return;
        }
        String id = getDna(stack);
        tooltip.add(id == null ? Component.translatable("tooltip.madlab.dna_empty")
                : Component.translatable("tooltip.madlab.dna_full", mobName(id)));
    }
}
