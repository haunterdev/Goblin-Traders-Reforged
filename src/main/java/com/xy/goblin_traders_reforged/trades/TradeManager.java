package com.xy.goblin_traders_reforged.trades;

import com.xy.goblin_traders_reforged.Constants;
import com.xy.goblin_traders_reforged.trades.type.BasicTrade;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import com.google.gson.JsonSyntaxException;
import java.io.File;
import java.util.*;

public class TradeManager
{
    private static TradeManager instance;

    private final Map<ResourceLocation, TradeSerializer<?>> serializers = new HashMap<>();
    private final LinkedHashSet<ResourceLocation> traders = new LinkedHashSet<>();
    private Map<ResourceLocation, EntityTrades> entityToTrades = new HashMap<>();
    private TradeFiles files;
    private boolean loaded;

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

    /** Where the trade files are. */
    public void setFolder(File folder)
    {
        this.files = new TradeFiles(folder);
    }

    /**
     * Reads the trade files and makes the changes of the scripts. Returns what is wrong with them, a line per problem;
     * what is not wrong is in use either way.
     */
    public List<String> load()
    {
        List<String> problems = new ArrayList<>();
        Map<ResourceLocation, EntityTrades.Builder> builders = new LinkedHashMap<>();
        this.files.writeGuide();
        for (ResourceLocation traderKey : this.traders)
        {
            EntityTrades.Builder builder = EntityTrades.Builder.create();
            for (TradeRarity rarity : TradeRarity.values())
            {
                String name = TradeFiles.name(traderKey, rarity);
                try
                {
                    builder.deserialize(rarity, this.files.read(name), problem -> problems.add(name + ", " + problem));
                }
                catch (JsonSyntaxException e)
                {
                    problems.add(name + ": this is not JSON, " + (e.getCause() == null ? e : e.getCause()).getMessage());
                }
                catch (RuntimeException e)
                {
                    problems.add(name + ": " + e.getMessage());
                }
            }
            builders.put(traderKey, builder);
        }
        ScriptedTrades.CRAFT_TWEAKER.apply(builders);
        ScriptedTrades.GROOVY_SCRIPT.apply(builders);

        Map<ResourceLocation, EntityTrades> map = new HashMap<>();
        builders.forEach((key, builder) -> map.put(key, builder.build()));
        this.entityToTrades = map;
        this.loaded = true;

        problems.forEach(problem -> Constants.LOG.error("Goblin trades: {}", problem));
        Constants.LOG.info("{} goblin trades loaded", this.size());
        return problems;
    }

    /** Whether the trades have been read once, after which a change to them needs another {@link #load()}. */
    public boolean isLoaded()
    {
        return this.loaded;
    }

    /** The number of trades of all traders. */
    public int size()
    {
        return this.entityToTrades.values().stream().mapToInt(EntityTrades::size).sum();
    }
}
