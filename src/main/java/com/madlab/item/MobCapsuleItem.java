package com.madlab.item;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Cápsula de captura (solo staff).
 * - Clic derecho sobre un mob: lo captura.
 * - Agacharse + clic derecho sobre un bloque: libera el mob.
 * - Clic derecho sobre una cámara: mete / saca el mob (ver ContainmentChamberBlock).
 */
public class MobCapsuleItem extends Item {
    private static final String KEY = "Mob";

    public MobCapsuleItem(Properties properties) {
        super(properties);
    }

    public static boolean hasMob(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(KEY, Tag.TAG_COMPOUND);
    }

    @Nullable
    public static CompoundTag getMob(ItemStack stack) {
        return hasMob(stack) ? stack.getTag().getCompound(KEY).copy() : null;
    }

    public static void setMob(ItemStack stack, @Nullable CompoundTag mob) {
        if (mob == null) {
            clearMob(stack);
        } else {
            stack.getOrCreateTag().put(KEY, mob.copy());
        }
    }

    public static void clearMob(ItemStack stack) {
        stack.removeTagKey(KEY);
    }

    /**
     * Captura el mob con la cápsula que el jugador tiene en la mano (solo servidor).
     * Se llama desde CaptureEvents (antes que la interacción propia del mob, así
     * también se pueden capturar aldeanos, vacas con cubo, etc.).
     *
     * @return true si la interacción quedó resuelta (capturado o error mostrado).
     */
    public static boolean tryCapture(Player player, InteractionHand hand, LivingEntity target) {
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof MobCapsuleItem) || hasMob(held)) return false;
        if (target instanceof Player || !target.isAlive()) return false;

        CompoundTag tag = new CompoundTag();
        if (!target.save(tag)) {
            player.displayClientMessage(Component.translatable("msg.madlab.cannot_capture"), true);
            return true;
        }
        tag.remove("UUID");

        // Se modifica la pila real de la mano (en creativo una copia no sirve).
        setMob(held, tag);
        Component name = target.getDisplayName();
        target.discard();
        target.level().playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.displayClientMessage(Component.translatable("msg.madlab.captured", name), true);
        return true;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
                                                  InteractionHand hand) {
        // Respaldo por si el evento no llegó a ejecutarse.
        if (target.level().isClientSide) return InteractionResult.PASS;
        return tryCapture(player, hand, target) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player player = ctx.getPlayer();
        ItemStack stack = ctx.getItemInHand();
        if (player == null || !player.isShiftKeyDown() || !hasMob(stack)) return InteractionResult.PASS;
        if (!(ctx.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;

        BlockPos target = ctx.getClickedPos().relative(ctx.getClickedFace());
        CompoundTag tag = getMob(stack);
        Entity entity = EntityType.loadEntityRecursive(tag, level, e -> {
            e.moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, e.getYRot(), e.getXRot());
            return e;
        });
        if (entity == null) {
            player.displayClientMessage(Component.translatable("msg.madlab.cannot_release"), true);
            return InteractionResult.CONSUME;
        }
        level.addFreshEntityWithPassengers(entity);
        clearMob(stack);
        level.playSound(null, target, SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1.0F, 1.0F);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return hasMob(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag mob = getMob(stack);
        if (mob == null) {
            tooltip.add(Component.translatable("tooltip.madlab.capsule_empty"));
        } else {
            Component name = EntityType.byString(mob.getString("id"))
                    .map(EntityType::getDescription)
                    .orElse(Component.literal(mob.getString("id")));
            tooltip.add(Component.translatable("tooltip.madlab.capsule_full", name));
        }
    }
}
