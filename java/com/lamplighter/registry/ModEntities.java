package com.lamplighter.registry;

import com.lamplighter.LamplighterMod;
import com.lamplighter.entity.CinderCrawlerEntity;
import com.lamplighter.entity.LamplighterEntity;
import com.lamplighter.entity.WickMimicEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = LamplighterMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, LamplighterMod.MOD_ID);

    public static final RegistryObject<EntityType<LamplighterEntity>> LAMPLIGHTER =
            ENTITY_TYPES.register("lamplighter", () ->
                    EntityType.Builder.of(LamplighterEntity::new, MobCategory.MONSTER)
                            .sized(0.85F, 3.8F).clientTrackingRange(14).fireImmune()
                            .build(new ResourceLocation(LamplighterMod.MOD_ID, "lamplighter").toString()));

    public static final RegistryObject<EntityType<CinderCrawlerEntity>> CINDER_CRAWLER =
            ENTITY_TYPES.register("cinder_crawler", () ->
                    EntityType.Builder.of(CinderCrawlerEntity::new, MobCategory.MONSTER)
                            .sized(1.15F, 0.9F).clientTrackingRange(10).fireImmune()
                            .build(new ResourceLocation(LamplighterMod.MOD_ID, "cinder_crawler").toString()));

    public static final RegistryObject<EntityType<WickMimicEntity>> WICK_MIMIC =
            ENTITY_TYPES.register("wick_mimic", () ->
                    EntityType.Builder.of(WickMimicEntity::new, MobCategory.MONSTER)
                            .sized(0.75F, 2.0F).clientTrackingRange(10)
                            .build(new ResourceLocation(LamplighterMod.MOD_ID, "wick_mimic").toString()));

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(LAMPLIGHTER.get(), LamplighterEntity.createAttributes().build());
        event.put(CINDER_CRAWLER.get(), CinderCrawlerEntity.createAttributes().build());
        event.put(WICK_MIMIC.get(), WickMimicEntity.createAttributes().build());
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
