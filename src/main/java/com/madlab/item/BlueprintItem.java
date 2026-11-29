package com.madlab.item;

import com.madlab.block.BlueprintBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/** Un ítem por plano; todos colocan el mismo bloque con distinto PLAN. */
public class BlueprintItem extends BlockItem {
    private final BlueprintBlock.Plan plan;

    public BlueprintItem(BlueprintBlock block, BlueprintBlock.Plan plan, Properties properties) {
        super(block, properties);
        this.plan = plan;
    }

    @Nullable
    @Override
    protected BlockState getPlacementState(BlockPlaceContext ctx) {
        BlockState s = ((BlueprintBlock) getBlock()).placementFor(ctx, plan);
        return s != null && canPlace(ctx, s) ? s : null;
    }
}
