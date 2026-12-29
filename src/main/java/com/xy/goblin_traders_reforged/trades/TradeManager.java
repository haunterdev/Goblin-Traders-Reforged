package com.xy.goblin_traders_reforged.trades;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.xy.goblin_traders_reforged.Constants;
import com.xy.goblin_traders_reforged.trades.type.BasicTrade;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class TradeManager
{
    private static final Gson GSON = new GsonBuilder().create();
    private static TradeManager instance;

    private final Map<ResourceLocation, TradeSerializer<?>> serializers = new HashMap<>();
    private final LinkedHashSet<ResourceLocation> traders = new LinkedHashSet<>();
    private Map<ResourceLocation, EntityTrades> entityToTrades = new HashMap<>();

    private TradeManager()
    {
        this.registerTypeSerializer(BasicTrade.SERIALIZER);
    }

    public static TradeManager instance()
    {
        if (instance == null)
        {
            instance = new TradeManager();
        }
        return instance;
    }

    public void registerTrader(ResourceLocation key)
    {
        this.traders.add(key);
    }

    @Nullable
    public EntityTrades getTrades(ResourceLocation key)
    {
        return this.entityToTrades.get(key);
    }

    public void registerTypeSerializer(TradeSerializer<?> serializer)
    {
        this.serializers.putIfAbsent(serializer.getId(), serializer);
    }

    @Nullable
    public TradeSerializer<?> getTypeSerializer(ResourceLocation id)
    {
        return this.serializers.get(id);
    }

    public void load()
    {
        Map<ResourceLocation, EntityTrades> map = new HashMap<>();

        for (ResourceLocation traderKey : this.traders)
        {
            EntityTrades.Builder builder = EntityTrades.Builder.create();

            for (TradeRarity rarity : TradeRarity.values())
            {
                String path = String.format("/assets/goblin_traders_reforged/trades/%s/%s.json",
                    traderKey.getPath(), rarity.getKey());
                try (InputStream is = TradeManager.class.getResourceAsStream(path))
                {
                    if (is == null)
                    {
                        continue;
                    }
                    try (Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8))
                    {
                        JsonObject object = GSON.fromJson(reader, JsonObject.class);
                        builder.deserialize(rarity, object);
                    }
                }
                catch (IOException e)
                {
                    Constants.LOG.error("Failed to load trade file: {}", path, e);
                }
            }

            map.put(traderKey, builder.build());
        }

        this.entityToTrades = map;
    }
}
