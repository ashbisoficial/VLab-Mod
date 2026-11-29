package com.madlab.registry;

import com.madlab.MadLab;
import com.madlab.item.MobCapsuleItem;
import com.madlab.item.StructureBlockItem;
import com.madlab.structure.StructureType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MadLab.MODID);

    public static final RegistryObject<Item> FUSION_CORE = ITEMS.register("fusion_core",
            () -> new StructureBlockItem(ModBlocks.FUSION_CORE.get(), new Item.Properties().rarity(Rarity.EPIC), StructureType.CORE));

    public static final RegistryObject<Item> OUTPUT_CAPSULE = ITEMS.register("output_capsule",
            () -> new StructureBlockItem(ModBlocks.OUTPUT_CAPSULE.get(), new Item.Properties().rarity(Rarity.RARE), StructureType.OUTPUT));

    public static final RegistryObject<Item> CONTAINMENT_CHAMBER = ITEMS.register("containment_chamber",
            () -> new StructureBlockItem(ModBlocks.CONTAINMENT_CHAMBER.get(), new Item.Properties().rarity(Rarity.RARE), StructureType.CHAMBER));

    public static final RegistryObject<Item> CONTROL_PANEL = ITEMS.register("control_panel",
            () -> new BlockItem(ModBlocks.CONTROL_PANEL.get(), new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> LAB_CABLE = ITEMS.register("lab_cable",
            () -> new BlockItem(ModBlocks.LAB_CABLE.get(), new Item.Properties()));

    public static final RegistryObject<Item> MOB_CAPSULE = ITEMS.register("mob_capsule",
            () -> new MobCapsuleItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    /** Items de los bloques decorativos. */
    public static final java.util.List<RegistryObject<Item>> DECOR = new java.util.ArrayList<>();

    static {
        for (java.util.Map.Entry<String, RegistryObject<net.minecraft.world.level.block.Block>> e : ModBlocks.DECOR.entrySet()) {
            DECOR.add(ITEMS.register(e.getKey(), () -> e.getValue().get() instanceof com.madlab.block.BigDecorBlock big
                    ? new com.madlab.item.BigDecorItem(big, new Item.Properties())
                    : new BlockItem(e.getValue().get(), new Item.Properties())));
        }
    }

    /** Planos de las máquinas (se cuelgan en paredes o se apoyan en mesas). */
    public static final java.util.List<RegistryObject<Item>> BLUEPRINTS = new java.util.ArrayList<>();

    static {
        for (com.madlab.block.BlueprintBlock.Plan plan : com.madlab.block.BlueprintBlock.Plan.values()) {
            BLUEPRINTS.add(ITEMS.register("blueprint_" + plan.getSerializedName(), () -> new com.madlab.item.BlueprintItem(
                    (com.madlab.block.BlueprintBlock) ModBlocks.BLUEPRINT.get(), plan, new Item.Properties())));
        }
    }

    public static final RegistryObject<Item> MANUAL = ITEMS.register("manual",
            () -> new com.madlab.item.ManualItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> DNA_SYRINGE = ITEMS.register("dna_syringe",
            () -> new com.madlab.item.DnaSyringeItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> DNA_SAMPLE = ITEMS.register("dna_sample",
            () -> new com.madlab.item.DnaSampleItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> HONEY_MILK_BUCKET = ITEMS.register("honey_milk_bucket",
            () -> new com.madlab.item.HoneyMilkBucketItem(new Item.Properties().stacksTo(1).craftRemainder(net.minecraft.world.item.Items.BUCKET)));

    public static final RegistryObject<Item> HONEY_COOKIE = ITEMS.register("honey_cookie",
            () -> new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder()
                    .nutrition(3).saturationMod(0.5F).fast().build())));

    public static final RegistryObject<Item> MUTANT_NECTAR = ITEMS.register("mutant_nectar",
            () -> new com.madlab.item.MutantNectarItem(new Item.Properties().stacksTo(16)
                    .craftRemainder(net.minecraft.world.item.Items.GLASS_BOTTLE)));

    private ModItems() {}
}
