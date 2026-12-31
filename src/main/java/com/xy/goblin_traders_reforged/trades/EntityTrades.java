package com.xy.goblin_traders_reforged.trades;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.xy.goblin_traders_reforged.trades.type.BasicTrade;
import net.minecraft.item.ItemStack;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;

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

    public int size()
    {
        return this.tradeMap.values().stream().mapToInt(List::size).sum();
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

        public void add(TradeRarity rarity, GoblinTrade trade)
        {
            this.tradeMap.get(rarity).add(trade);
        }

        /** Takes out every trade of a rarity, or of all of them, whose goods fit. Returns how many there were. */
        public int remove(@Nullable TradeRarity rarity, Predicate<ItemStack> goods)
        {
            int removed = 0;
            for (Map.Entry<TradeRarity, List<GoblinTrade>> entry : this.tradeMap.entrySet())
            {
                if (rarity == null || rarity == entry.getKey())
                {
                    int before = entry.getValue().size();
                    entry.getValue().removeIf(trade -> goods.test(trade.getOffer()));
                    removed += before - entry.getValue().size();
                }
            }
            return removed;
        }

        /** Reads one file. A trade that makes no sense is left out and reported, the others load. */
        void deserialize(TradeRarity rarity, JsonObject object, Consumer<String> problems)
        {
            if (JsonUtils.getBoolean(object, "replace", false))
            {
                this.tradeMap.get(rarity).clear();
            }
            JsonArray trades = JsonUtils.getJsonArray(object, "trades");
            for (int i = 0; i < trades.size(); i++)
            {
                String name = "trade " + (i + 1) + ": ";
                try
                {
                    GoblinTrade trade = readTrade(trades.get(i), problem -> problems.accept(name + problem));
                    if (trade != null)
                    {
                        this.add(rarity, trade);
                    }
                }
                catch (RuntimeException e)
                {
                    problems.accept(name + e.getMessage());
                }
            }
        }

        /** Null for a trade that waits for a mod that is not installed. */
        @Nullable
        private static GoblinTrade readTrade(JsonElement element, Consumer<String> problems)
        {
            JsonObject object = JsonUtils.getJsonObject(element, "trades");
            if (isForMissingMod(object))
            {
                return null;
            }
            ResourceLocation type = TradeItems.fromOriginal(JsonUtils.getString(object, "type", BasicTrade.SERIALIZER.getId().toString()));
            TradeSerializer<?> serializer = TradeManager.instance().getTypeSerializer(type);
            if (serializer == null)
            {
                throw new JsonParseException("there is no trade type called \"" + type + "\"");
            }
            ITradeType<?> tradeType = serializer.deserialize(object);
            Object trade = tradeType == null ? null : tradeType.createVillagerTrade();
            if (!(trade instanceof GoblinTrade))
            {
                return null;
            }
            ((GoblinTrade) trade).readAvailability(object);

            Set<String> keys = serializer.getKeys();
            for (Map.Entry<String, JsonElement> entry : object.entrySet())
            {
                String key = entry.getKey();
                if (!keys.isEmpty() && !keys.contains(key) && !key.equals("type") && !GoblinTrade.AVAILABILITY_KEYS.contains(key))
                {
                    problems.accept("\"" + key + "\" means nothing here and is ignored");
                }
            }
            return (GoblinTrade) trade;
        }

        /** Asked before the items are read, which such a mod would add. */
        private static boolean isForMissingMod(JsonObject trade)
        {
            JsonElement conditions = trade.get("conditions");
            if (conditions == null || !conditions.isJsonObject() || !conditions.getAsJsonObject().has("mods"))
            {
                return false;
            }
            JsonElement mods = conditions.getAsJsonObject().get("mods");
            if (!mods.isJsonArray())
            {
                return !Loader.isModLoaded(mods.getAsString());
            }
            for (JsonElement mod : mods.getAsJsonArray())
            {
                if (!Loader.isModLoaded(mod.getAsString()))
                {
                    return true;
                }
            }
            return false;
        }
    }
}
