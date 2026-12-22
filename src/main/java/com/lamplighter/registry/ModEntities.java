package com.lamplighter.registry;

import com.lamplighter.LamplighterMod;
import com.lamplighter.entity.LamplighterEntity;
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
                            .sized(0.85F, 3.2F)
                            .clientTrackingRange(12)
                            .fireImmune()
                            .build(new ResourceLocation(LamplighterMod.MOD_ID, "lamplighter").toString()));

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(LAMPLIGHTER.get(), LamplighterEntity.createAttributes().build());
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
