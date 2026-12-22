package com.lamplighter.registry;

import com.lamplighter.LamplighterMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LamplighterMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> LAMPLIGHTER_TAB = CREATIVE_TABS.register("lamplighter_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.lamplighter"))
                    .icon(() -> new ItemStack(ModItems.FALSE_LANTERN.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.SALT_TORCH.get());
                        output.accept(ModItems.EXTINGUISHED_TORCH.get());
                        output.accept(ModItems.FALSE_LANTERN.get());
                        output.accept(ModItems.MINERS_BELL.get());
                        output.accept(ModItems.RUSTED_PICKAXE.get());
                        output.accept(ModItems.RUSTY_COMPASS.get());
                        output.accept(ModItems.OIL_FLASK.get());
                        output.accept(ModItems.WARD_CHARM.get());
                        output.accept(ModItems.SOOT_SHARD.get());
                        output.accept(ModItems.FLINT_WICK.get());
                        output.accept(ModItems.DIARY_PAGE_1.get());
                        output.accept(ModItems.DIARY_PAGE_2.get());
                        output.accept(ModItems.DIARY_PAGE_3.get());
                        output.accept(ModItems.LAMPLIGHTER_SPAWN_EGG.get());
                        output.accept(ModItems.CINDER_CRAWLER_SPAWN_EGG.get());
                        output.accept(ModItems.WICK_MIMIC_SPAWN_EGG.get());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_TABS.register(eventBus);
    }
}
