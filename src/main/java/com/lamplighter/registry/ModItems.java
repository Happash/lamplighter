package com.lamplighter.registry;

import com.lamplighter.LamplighterMod;
import com.lamplighter.item.DiaryPageItem;
import com.lamplighter.item.FlintWickItem;
import com.lamplighter.item.MinersBellItem;
import com.lamplighter.item.RustedPickaxeItem;
import com.lamplighter.item.RustyCompassItem;
import com.lamplighter.item.OilFlaskItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, LamplighterMod.MOD_ID);

    public static final RegistryObject<Item> EXTINGUISHED_TORCH = ITEMS.register("extinguished_torch",
            () -> new BlockItem(ModBlocks.EXTINGUISHED_TORCH.get(), new Item.Properties()));

    public static final RegistryObject<Item> FALSE_LANTERN = ITEMS.register("false_lantern",
            () -> new BlockItem(ModBlocks.FALSE_LANTERN.get(), new Item.Properties()));

    public static final RegistryObject<Item> SALT_TORCH = ITEMS.register("salt_torch",
            () -> new BlockItem(ModBlocks.SALT_TORCH.get(), new Item.Properties()));

    public static final RegistryObject<Item> MINERS_BELL = ITEMS.register("miners_bell",
            () -> new MinersBellItem(new Item.Properties().stacksTo(1).durability(64)));

    public static final RegistryObject<Item> FLINT_WICK = ITEMS.register("flint_wick",
            () -> new FlintWickItem(new Item.Properties().stacksTo(1).durability(96)));

    public static final RegistryObject<Item> DIARY_PAGE_1 = ITEMS.register("diary_page_1",
            () -> new DiaryPageItem(1, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> DIARY_PAGE_2 = ITEMS.register("diary_page_2",
            () -> new DiaryPageItem(2, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> DIARY_PAGE_3 = ITEMS.register("diary_page_3",
            () -> new DiaryPageItem(3, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> RUSTED_PICKAXE = ITEMS.register("rusted_pickaxe",
            () -> new RustedPickaxeItem(new Item.Properties().stacksTo(1).durability(420)));

    public static final RegistryObject<Item> RUSTY_COMPASS = ITEMS.register("rusty_compass",
            () -> new RustyCompassItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> OIL_FLASK = ITEMS.register("oil_flask",
            () -> new OilFlaskItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> WARD_CHARM = ITEMS.register("ward_charm",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> SOOT_SHARD = ITEMS.register("soot_shard",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> CINDER_CRAWLER_SPAWN_EGG = ITEMS.register("cinder_crawler_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CINDER_CRAWLER, 0x2A2625, 0xE85C18, new Item.Properties()));

    public static final RegistryObject<Item> WICK_MIMIC_SPAWN_EGG = ITEMS.register("wick_mimic_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.WICK_MIMIC, 0x423E3A, 0xF56216, new Item.Properties()));

    public static final RegistryObject<Item> LAMPLIGHTER_SPAWN_EGG = ITEMS.register("lamplighter_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.LAMPLIGHTER, 0x1E1B1A, 0x7CE7DE, new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
