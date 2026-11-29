package com.madlab.registry;

import com.madlab.MadLab;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Única forma de obtener los items: pestaña creativa o /give (el mod no tiene crafteos). */
public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MadLab.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.madlab"))
                    .icon(() -> new ItemStack(ModItems.FUSION_CORE.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.MANUAL.get());
                        output.accept(ModItems.FUSION_CORE.get());
                        output.accept(ModItems.CONTAINMENT_CHAMBER.get());
                        output.accept(ModItems.OUTPUT_CAPSULE.get());
                        output.accept(ModItems.CONTROL_PANEL.get());
                        output.accept(ModItems.LAB_CABLE.get());
                        output.accept(ModItems.MOB_CAPSULE.get());
                        output.accept(ModItems.DNA_SYRINGE.get());
                        output.accept(ModItems.HONEY_MILK_BUCKET.get());
                        output.accept(ModItems.HONEY_COOKIE.get());
                        output.accept(ModItems.MUTANT_NECTAR.get());
                        for (RegistryObject<net.minecraft.world.item.Item> item : ModItems.BLUEPRINTS) {
                            output.accept(item.get());
                        }
                        for (RegistryObject<net.minecraft.world.item.Item> item : ModItems.DECOR) {
                            output.accept(item.get());
                        }
                    })
                    .build());

    private ModCreativeTabs() {}
}
