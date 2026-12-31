package com.xy.goblin_traders_reforged.trades.condition;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.xy.goblin_traders_reforged.Constants;
import com.xy.goblin_traders_reforged.trades.condition.ConditionValues.Range;
import net.minecraft.advancements.Advancement;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Conditions on the world, the goblin's place in it and the player. */
final class WorldConditions
{
    private static final int DAY_LENGTH = 24000;
    private static final int NIGHTFALL = 12000;
    private static final List<String> TIMES = Arrays.asList("day", "night");
    private static final List<String> WEATHERS = Arrays.asList("clear", "rain", "thunder");
    /** In the order the game counts them. */
    private static final List<String> MOON_PHASES = Arrays.asList("full", "waning_gibbous", "last_quarter",
            "waning_crescent", "new", "waxing_crescent", "first_quarter", "waxing_gibbous");

    private static final Set<String> MISSING_ADVANCEMENTS = new HashSet<>();

    private WorldConditions()
    {
    }

    static void register()
    {
        TradeConditions.register("time", WorldConditions::readTime);
        TradeConditions.register("dimension", WorldConditions::readDimension);
        TradeConditions.register("biome", WorldConditions::readBiome);
        TradeConditions.register("biome_type", WorldConditions::readBiomeType);
        TradeConditions.register("weather", WorldConditions::readWeather);
        TradeConditions.register("moon_phase", WorldConditions::readMoonPhase);
        TradeConditions.register("height", value ->
        {
            Range range = ConditionValues.range(value);
            return context -> range.contains(context.getPos().getY());
        });
        TradeConditions.register("day", value ->
        {
            Range range = ConditionValues.range(value);
            return context -> range.contains(context.getWorld().getWorldTime() / DAY_LENGTH);
        });
        TradeConditions.register("level", value ->
        {
            Range range = ConditionValues.range(value);
            return context -> range.contains(context.getPlayer().experienceLevel);
        });
        TradeConditions.register("advancements", value ->
        {
            List<String> ids = ConditionValues.strings(value);
            return context -> ids.stream().allMatch(id -> hasAdvancement(context, id));
        });
        TradeConditions.register("player_tag", value ->
        {
            List<String> tags = ConditionValues.strings(value);
            return context -> context.getPlayer().getTags().containsAll(tags);
        });
        TradeConditions.register("mods", value ->
        {
            boolean loaded = ConditionValues.strings(value).stream().allMatch(Loader::isModLoaded);
            return context -> loaded;
        });
    }

    private static TradeCondition readTime(JsonElement value)
    {
        int from;
        int to;
        if (value.isJsonObject())
        {
            JsonObject object = value.getAsJsonObject();
            from = JsonUtils.getInt(object, "from");
            to = JsonUtils.getInt(object, "to");
            if (from < 0 || from > DAY_LENGTH || to < 0 || to > DAY_LENGTH)
            {
                throw new JsonParseException("from and to have to be from 0 to " + DAY_LENGTH);
            }
        }
        else
        {
            boolean day = ConditionValues.oneOf(value.getAsString(), TIMES).equals("day");
            from = day ? 0 : NIGHTFALL;
            to = day ? NIGHTFALL : DAY_LENGTH;
        }
        return context ->
        {
            long time = context.getWorld().getWorldTime() % DAY_LENGTH;
            return from <= to ? time >= from && time < to : time >= from || time < to;
        };
    }

    private static TradeCondition readDimension(JsonElement value)
    {
        Set<Integer> ids = new HashSet<>();
        Set<String> names = new HashSet<>();
        for (String dimension : ConditionValues.strings(value))
        {
            if (dimension.matches("-?\\d+"))
            {
                ids.add(Integer.parseInt(dimension));
            }
            else
            {
                names.add(ConditionValues.oneOf(dimension,
                        Arrays.stream(DimensionType.values()).map(DimensionType::getName).collect(Collectors.toList())));
            }
        }
        return context -> ids.contains(context.getWorld().provider.getDimension())
                || names.contains(context.getWorld().provider.getDimensionType().getName());
    }

    private static TradeCondition readBiome(JsonElement value)
    {
        Set<ResourceLocation> biomes = new HashSet<>();
        for (String name : ConditionValues.strings(value))
        {
            ResourceLocation id = new ResourceLocation(name);
            if (!ForgeRegistries.BIOMES.containsKey(id))
            {
                throw new JsonParseException("there is no biome called \"" + name + "\"");
            }
            biomes.add(id);
        }
        return context -> biomes.contains(context.getWorld().getBiome(context.getPos()).getRegistryName());
    }

    private static TradeCondition readBiomeType(JsonElement value)
    {
        List<String> known = BiomeDictionary.Type.getAll().stream().map(BiomeDictionary.Type::getName).sorted()
                .collect(Collectors.toList());
        List<BiomeDictionary.Type> types = new ArrayList<>();
        for (String name : ConditionValues.strings(value))
        {
            types.add(BiomeDictionary.Type.getType(ConditionValues.oneOf(name, known)));
        }
        return context ->
        {
            Biome biome = context.getWorld().getBiome(context.getPos());
            return types.stream().anyMatch(type -> BiomeDictionary.hasType(biome, type));
        };
    }

    private static TradeCondition readWeather(JsonElement value)
    {
        Set<String> weathers = ConditionValues.strings(value).stream()
                .map(name -> ConditionValues.oneOf(name, WEATHERS)).collect(Collectors.toSet());
        return context ->
        {
            World world = context.getWorld();
            return !world.isRaining() && weathers.contains("clear")
                    || world.isRaining() && weathers.contains("rain")
                    || world.isThundering() && weathers.contains("thunder");
        };
    }

    private static TradeCondition readMoonPhase(JsonElement value)
    {
        Set<Integer> phases = new HashSet<>();
        for (String phase : ConditionValues.strings(value))
        {
            phases.add(phase.matches("[0-7]") ? Integer.parseInt(phase)
                    : MOON_PHASES.indexOf(ConditionValues.oneOf(phase, MOON_PHASES)));
        }
        return context ->
        {
            World world = context.getWorld();
            return phases.contains(world.provider.getMoonPhase(world.getWorldTime()));
        };
    }

    /** Advancements load with the world, so a name can only be checked once somebody trades. */
    private static boolean hasAdvancement(TradeContext context, String id)
    {
        if (!(context.getPlayer() instanceof EntityPlayerMP))
        {
            return false;
        }
        EntityPlayerMP player = (EntityPlayerMP) context.getPlayer();
        Advancement advancement = player.getServerWorld().getAdvancementManager().getAdvancement(new ResourceLocation(id));
        if (advancement == null)
        {
            if (MISSING_ADVANCEMENTS.add(id))
            {
                Constants.LOG.warn("A goblin trade asks for the advancement {}, which does not exist", id);
            }
            return false;
        }
        return player.getAdvancements().getProgress(advancement).isDone();
    }
}
