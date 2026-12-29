package com.xy.goblin_traders_reforged.trades;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.util.ResourceLocation;

import java.util.*;

public class EntityTrades
{
    private final Map<TradeRarity, List<GoblinTrade>> tradeMap;

    public EntityTrades(Map<TradeRarity, List<GoblinTrade>> tradeMap)
    {
        this.tradeMap = ImmutableMap.copyOf(tradeMap);
    }

    public Map<TradeRarity, List<GoblinTrade>> getTradeMap()
    {
        return this.tradeMap;
    }

    public static class Builder
    {
        private final Map<TradeRarity, List<GoblinTrade>> tradeMap;

        private Builder()
        {
            this.tradeMap = new EnumMap<>(TradeRarity.class);
            for (TradeRarity rarity : TradeRarity.values())
            {
                this.tradeMap.put(rarity, new ArrayList<>());
            }
        }

        public static Builder create()
        {
            return new Builder();
        }

        public EntityTrades build()
        {
            return new EntityTrades(this.tradeMap);
        }

        void deserialize(TradeRarity rarity, JsonObject object)
        {
            List<GoblinTrade> trades = this.tradeMap.get(rarity);
            if (object.has("replace") && object.get("replace").getAsBoolean())
            {
                trades.clear();
            }
            JsonArray tradeArray = object.getAsJsonArray("trades");
            for (JsonElement tradeElement : tradeArray)
            {
                JsonObject tradeObject = tradeElement.getAsJsonObject();
                String rawType = tradeObject.get("type").getAsString();
                ResourceLocation typeKey = new ResourceLocation(rawType);
                TradeSerializer<?> serializer = TradeManager.instance().getTypeSerializer(typeKey);
                if (serializer == null)
                {
                    throw new JsonParseException(String.format("Invalid trade type: %s", typeKey));
                }
                ITradeType<?> tradeType = serializer.deserialize(tradeObject);
                if (tradeType != null)
                {
                    Object result = tradeType.createVillagerTrade();
                    if (result instanceof GoblinTrade)
                    {
                        trades.add((GoblinTrade) result);
                    }
                }
            }
        }
    }
}
