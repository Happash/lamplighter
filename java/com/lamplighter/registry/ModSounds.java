package com.lamplighter.registry;

import com.lamplighter.LamplighterMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, LamplighterMod.MOD_ID);

    public static final RegistryObject<SoundEvent> ENTITY_STEP = registerSound("entity.lamplighter.step");
    public static final RegistryObject<SoundEvent> ENTITY_HUM = registerSound("entity.lamplighter.hum");
    public static final RegistryObject<SoundEvent> ENTITY_HUNT = registerSound("entity.lamplighter.hunt");
    public static final RegistryObject<SoundEvent> ENTITY_WAIL = registerSound("entity.lamplighter.wail");
    public static final RegistryObject<SoundEvent> LANTERN_CLICK = registerSound("block.false_lantern.click");
    public static final RegistryObject<SoundEvent> TORCH_SNUFF = registerSound("block.torch.snuff");
    public static final RegistryObject<SoundEvent> BELL_RING = registerSound("item.miners_bell.ring");

    private static RegistryObject<SoundEvent> registerSound(String name) {
        return SOUND_EVENTS.register(name, () ->
                SoundEvent.createVariableRangeEvent(new ResourceLocation(LamplighterMod.MOD_ID, name)));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
