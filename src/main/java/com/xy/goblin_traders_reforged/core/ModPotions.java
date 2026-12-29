package com.xy.goblin_traders_reforged.core;

import com.xy.goblin_traders_reforged.Constants;
import com.xy.goblin_traders_reforged.util.Utils;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionType;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** The potions the vein goblin sells. */
@Mod.EventBusSubscriber(modid = Constants.MOD_ID)
public class ModPotions
{
    // DROPPED: dolphins_grace and extended_slow_falling. 1.12.2 has neither effect.
    @SubscribeEvent
    public static void registerPotions(RegistryEvent.Register<PotionType> event)
    {
        register(event, "haste", "haste", MobEffects.HASTE, 3600, 0);
        register(event, "absorption", "absorption", MobEffects.ABSORPTION, 3600, 0);
        register(event, "extended_night_vision", "night_vision", MobEffects.NIGHT_VISION, 18000, 0);
        register(event, "extended_invisibility", "invisibility", MobEffects.INVISIBILITY, 7200, 0);
        register(event, "powerful_jump_boost", "leaping", MobEffects.JUMP_BOOST, 1800, 2);
        register(event, "extended_fire_resistance", "fire_resistance", MobEffects.FIRE_RESISTANCE, 7200, 0);
        register(event, "powerful_speed", "swiftness", MobEffects.SPEED, 1800, 2);
        register(event, "extended_water_breathing", "water_breathing", MobEffects.WATER_BREATHING, 18000, 0);
        register(event, "powerful_instant_health", "healing", MobEffects.INSTANT_HEALTH, 1, 2);
        register(event, "powerful_regeneration", "regeneration", MobEffects.REGENERATION, 450, 2);
        register(event, "powerful_strength", "strength", MobEffects.STRENGTH, 900, 2);
        register(event, "levitation", "levitation", MobEffects.LEVITATION, 900, 0);
        register(event, "luck", "luck", MobEffects.LUCK, 3600, 0);
    }

    private static void register(RegistryEvent.Register<PotionType> event, String id, String name, Potion effect,
                                 int duration, int amplifier)
    {
        event.getRegistry().register(new PotionType(name, new PotionEffect(effect, duration, amplifier))
                .setRegistryName(Utils.resource(id)));
    }
}
