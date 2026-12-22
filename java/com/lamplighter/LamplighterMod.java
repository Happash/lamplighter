package com.lamplighter;

import com.lamplighter.registry.ModBlocks;
import com.lamplighter.registry.ModCreativeTabs;
import com.lamplighter.registry.ModEntities;
import com.lamplighter.registry.ModItems;
import com.lamplighter.registry.ModSounds;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import software.bernie.geckolib.GeckoLib;

@Mod(LamplighterMod.MOD_ID)
public class LamplighterMod {
    public static final String MOD_ID = "lamplighter";
    public static final Logger LOGGER = LogUtils.getLogger();

    public LamplighterMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        GeckoLib.initialize();

        ModSounds.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModEntities.register(modEventBus);
        ModCreativeTabs.register(modEventBus);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC, "lamplighter-common.toml");
        MinecraftForge.EVENT_BUS.register(this);

        LOGGER.info("The Lamplighter mod initialized. Keep your torches lit...");
    }
}
