package com.xy.goblin_traders_reforged.trades;

import com.google.gson.JsonObject;
import net.minecraft.util.ResourceLocation;

import java.util.Collections;
import java.util.Set;

public abstract class TradeSerializer<T extends ITradeType<?>>
{
    private final ResourceLocation id;

    public TradeSerializer(ResourceLocation id)
    {
        this.id = id;
    }

    public ResourceLocation getId()
    {
        return this.id;
    }

    public JsonObject serialize(T trade)
    {
        JsonObject object = new JsonObject();
        object.addProperty("type", this.id.toString());
        return object;
    }

    public abstract T deserialize(JsonObject object);

    /** The keys this type of trade reads, to point out misspelled ones. Empty when it does not say. */
    public Set<String> getKeys()
    {
        return Collections.emptySet();
    }
}
