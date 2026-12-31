package com.xy.goblin_traders_reforged.trades.condition;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/** The shapes the values of conditions come in. */
public final class ConditionValues
{
    /** A span of numbers, both ends included. */
    public static final class Range
    {
        private final double min;
        private final double max;

        private Range(double min, double max)
        {
            this.min = min;
            this.max = max;
        }

        public boolean contains(double value)
        {
            return value >= this.min && value <= this.max;
        }
    }

    private ConditionValues()
    {
    }

    /** One value or a list of them. */
    public static List<String> strings(JsonElement value)
    {
        List<String> strings = new ArrayList<>();
        if (value.isJsonArray())
        {
            value.getAsJsonArray().forEach(element -> strings.add(string(element)));
        }
        else
        {
            strings.add(string(value));
        }
        if (strings.isEmpty())
        {
            throw new JsonParseException("the list is empty");
        }
        return strings;
    }

    private static String string(JsonElement value)
    {
        if (!value.isJsonPrimitive())
        {
            throw new JsonParseException("expected a name or a list of names, not " + value);
        }
        return value.getAsString();
    }

    /** One of the known names, whatever its case, or an error that lists them. */
    public static String oneOf(String name, Collection<String> known)
    {
        for (String candidate : known)
        {
            if (candidate.equalsIgnoreCase(name))
            {
                return candidate;
            }
        }
        throw new JsonParseException("\"" + name + "\" is not one of " + String.join(", ", known));
    }

    /** A number is the least that will do; an object sets {@code min}, {@code max} or both. */
    public static Range range(JsonElement value)
    {
        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber())
        {
            return new Range(value.getAsDouble(), Double.POSITIVE_INFINITY);
        }
        if (!value.isJsonObject() || value.getAsJsonObject().entrySet().isEmpty())
        {
            throw new JsonParseException("expected a number, or an object with min, max or both, not " + value);
        }
        JsonObject object = value.getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : object.entrySet())
        {
            if (!entry.getKey().equals("min") && !entry.getKey().equals("max"))
            {
                throw new JsonParseException("expected min and max, not \"" + entry.getKey() + "\"");
            }
        }
        return new Range(object.has("min") ? object.get("min").getAsDouble() : Double.NEGATIVE_INFINITY,
                object.has("max") ? object.get("max").getAsDouble() : Double.POSITIVE_INFINITY);
    }
}
