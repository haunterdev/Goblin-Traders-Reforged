package com.xy.goblin_traders_reforged.core;

import com.xy.goblin_traders_reforged.Constants;
import com.xy.goblin_traders_reforged.util.Utils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID)
public class ModSounds
{
    public static SoundEvent ENTITY_GOBLIN_TRADER_ANNOYED_GRUNT;
    public static SoundEvent ENTITY_GOBLIN_TRADER_IDLE_GRUNT;

    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event)
    {
        ENTITY_GOBLIN_TRADER_ANNOYED_GRUNT = registerSound(event, "entity.goblin_trader.annoyed_grunt");
        ENTITY_GOBLIN_TRADER_IDLE_GRUNT = registerSound(event, "entity.goblin_trader.idle_grunt");
    }

    private static SoundEvent registerSound(RegistryEvent.Register<SoundEvent> event, String name)
    {
        ResourceLocation rl = Utils.resource(name);
        SoundEvent sound = new SoundEvent(rl);
        sound.setRegistryName(rl);
        event.getRegistry().register(sound);
        return sound;
    }
}
