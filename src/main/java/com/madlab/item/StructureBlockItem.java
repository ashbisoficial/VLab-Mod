package com.madlab.item;

import com.madlab.structure.StructureType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Item de una estructura 5x5x7: solo se coloca si hay espacio libre para toda la estructura. */
public class StructureBlockItem extends BlockItem {
    private final StructureType type;

    public StructureBlockItem(Block block, Properties properties, StructureType type) {
        super(block, properties);
        this.type = type;
    }

    @Override
    protected boolean canPlace(BlockPlaceContext ctx, BlockState state) {
        if (!super.canPlace(ctx, state)) return false;
        if (!type.hasSpace(ctx.getLevel(), ctx.getClickedPos())) {
            Player player = ctx.getPlayer();
            if (player != null && !ctx.getLevel().isClientSide) {
                player.displayClientMessage(Component.translatable("msg.madlab.no_space"), true);
            }
            return false;
        }
        return true;
    }
}
