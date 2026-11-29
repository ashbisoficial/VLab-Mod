package com.madlab.item;

import com.madlab.block.BigDecorBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

/** Item de un decorado multibloque: solo se coloca si caben todas sus celdas. */
public class BigDecorItem extends BlockItem {
    private final BigDecorBlock big;

    public BigDecorItem(BigDecorBlock block, Properties properties) {
        super(block, properties);
        this.big = block;
    }

    @Override
    protected boolean canPlace(BlockPlaceContext ctx, BlockState state) {
        if (!super.canPlace(ctx, state)) return false;
        if (!big.hasSpace(ctx.getLevel(), ctx.getClickedPos(), state.getValue(HorizontalDirectionalBlock.FACING))) {
            Player player = ctx.getPlayer();
            if (player != null && !ctx.getLevel().isClientSide) {
                player.displayClientMessage(Component.translatable("msg.madlab.no_space"), true);
            }
            return false;
        }
        return true;
    }
}
