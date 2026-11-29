package com.madlab;

import com.madlab.registry.ModBlockEntities;
import com.madlab.registry.ModBlocks;
import com.madlab.registry.ModCreativeTabs;
import com.madlab.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Laboratorio del Científico Loco.
 * Máquinas para fusionar mobs. Solo uso del staff: NO hay recetas de crafteo,
 * todo se obtiene desde la pestaña creativa o con /give.
 */
@Mod(MadLab.MODID)
public class MadLab {
    public static final String MODID = "madlab";

    public MadLab() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModBlockEntities.BLOCK_ENTITIES.register(bus);
        com.madlab.registry.ModEntities.ENTITIES.register(bus);
        bus.addListener((net.minecraftforge.event.entity.EntityAttributeCreationEvent ev) ->
                ev.put(com.madlab.registry.ModEntities.HYBRID.get(), com.madlab.entity.HybridEntity.createAttributes().build()));
        ModCreativeTabs.TABS.register(bus);
        com.madlab.network.MadLabNet.init();
    }
}
