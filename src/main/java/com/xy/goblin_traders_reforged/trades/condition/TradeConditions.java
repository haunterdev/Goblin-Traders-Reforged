package com.xy.goblin_traders_reforged.trades.condition;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.xy.goblin_traders_reforged.Constants;
import net.minecraft.util.JsonUtils;
import net.minecraftforge.fml.common.Loader;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The kinds of condition a trade can have. The {@code conditions} of a trade are an object with one entry per
 * condition, and the trade is on offer while all of them hold.
 */
public final class TradeConditions
{
    /** Reads the value of one kind of condition, and throws a {@link JsonParseException} on one it cannot use. */
    @FunctionalInterface
    public interface Reader
    {
        TradeCondition read(JsonElement value);
    }

    private static final Map<String, Reader> READERS = new TreeMap<>();
    private static final Map<String, TradeCondition> SAVED = new ConcurrentHashMap<>();

    static
    {
        register("any", TradeConditions::readAny);
        register("not", value -> negate(read(JsonUtils.getJsonObject(value, "not"))));
        WorldConditions.register();
        ModConditions.register();
    }

    private TradeConditions()
    {
    }

    /** Adds a kind of condition. Other mods can call this before the game has finished loading. */
    public static void register(String key, Reader reader)
    {
        READERS.put(key, reader);
    }

    /** Adds a kind of condition that only exists together with another mod. */
    public static void register(String key, String modId, Reader reader)
    {
        register(key, value ->
        {
            if (!Loader.isModLoaded(modId))
            {
                throw new JsonParseException("it needs the mod " + modId);
            }
            return reader.read(value);
        });
    }

    public static TradeCondition read(JsonObject object)
    {
        List<TradeCondition> conditions = new ArrayList<>();
        for (Map.Entry<String, JsonElement> entry : object.entrySet())
        {
            Reader reader = READERS.get(entry.getKey());
            if (reader == null)
            {
                throw new JsonParseException("there is no condition called \"" + entry.getKey() + "\", there are "
                        + String.join(", ", READERS.keySet()));
            }
            try
            {
                conditions.add(reader.read(entry.getValue()));
            }
            catch (RuntimeException e)
            {
                throw new JsonParseException("condition \"" + entry.getKey() + "\": " + e.getMessage(), e);
            }
        }
        return context -> conditions.stream().allMatch(condition -> condition.test(context));
    }

    /** The conditions a goblin was saved with. When they no longer make sense the trade stays locked. */
    public static TradeCondition readSaved(String json)
    {
        return SAVED.computeIfAbsent(json, text ->
        {
            try
            {
                return read(new JsonParser().parse(text).getAsJsonObject());
            }
            catch (RuntimeException e)
            {
                Constants.LOG.warn("A saved goblin trade stays locked, its conditions cannot be read: {}", e.getMessage());
                return context -> false;
            }
        });
    }

    private static TradeCondition readAny(JsonElement value)
    {
        List<TradeCondition> conditions = new ArrayList<>();
        for (JsonElement element : JsonUtils.getJsonArray(value, "any"))
        {
            conditions.add(read(JsonUtils.getJsonObject(element, "any")));
        }
        return context -> conditions.stream().anyMatch(condition -> condition.test(context));
    }

    private static TradeCondition negate(TradeCondition condition)
    {
        return context -> !condition.test(context);
    }
}
