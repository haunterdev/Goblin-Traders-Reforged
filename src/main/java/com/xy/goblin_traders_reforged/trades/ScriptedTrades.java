package com.xy.goblin_traders_reforged.trades;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.xy.goblin_traders_reforged.trades.type.BasicTrade;
import com.xy.goblin_traders_reforged.util.Utils;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * What the scripts of one script mod change about the trades. Scripts run before every item has its ore dictionary
 * names, so the changes are kept and made each time the trade files have been read.
 */
public final class ScriptedTrades
{
    public static final ScriptedTrades CRAFT_TWEAKER = new ScriptedTrades();
    public static final ScriptedTrades GROOVY_SCRIPT = new ScriptedTrades();

    private interface Change
    {
        void make(Map<ResourceLocation, EntityTrades.Builder> traders);
    }

    private final List<Change> changes = new ArrayList<>();

    private ScriptedTrades()
    {
    }

    public void clear()
    {
        this.changes.clear();
    }

    /** Adds a trade. The settings are those of a trade file without the items. */
    public void add(String trader, String rarity, ItemStack offer, Supplier<ItemStack> payment,
                    @Nullable Supplier<ItemStack> secondary, JsonObject settings, Consumer<String> errors)
    {
        this.change(errors, traders ->
        {
            BasicTrade.Builder builder = BasicTrade.Builder.create();
            builder.setOfferStack(offer);
            builder.setPaymentStack(payment.get());
            TradeItems.checkPayment(payment.get(), "the payment");
            if (secondary != null)
            {
                builder.setSecondaryPaymentStack(secondary.get());
                TradeItems.checkPayment(secondary.get(), "the second payment");
            }
            for (Map.Entry<String, ?> entry : settings.entrySet())
            {
                String key = entry.getKey();
                if (key.endsWith("_item") || !BasicTrade.SERIALIZER.getKeys().contains(key)
                        && !GoblinTrade.AVAILABILITY_KEYS.contains(key))
                {
                    throw new JsonParseException("there is no option called \"" + key + "\"");
                }
            }
            BasicTrade.Serializer.readSettings(builder, settings);
            GoblinTrade trade = builder.build().createVillagerTrade();
            trade.readAvailability(settings);
            find(traders, trader).add(findRarity(rarity), trade);
        });
    }

    /** Removes the trades whose goods fit, of one trader and rarity or, where that is null, of all. */
    public void remove(@Nullable String trader, @Nullable String rarity, Predicate<ItemStack> goods, Consumer<String> errors)
    {
        this.change(errors, traders ->
        {
            TradeRarity only = rarity == null ? null : findRarity(rarity);
            int removed = 0;
            for (EntityTrades.Builder builder : trader == null ? traders.values() : Arrays.asList(find(traders, trader)))
            {
                removed += builder.remove(only, goods);
            }
            if (removed == 0)
            {
                throw new JsonParseException("there is no such trade to remove");
            }
        });
    }

    private void change(Consumer<String> errors, Change change)
    {
        this.changes.add(traders ->
        {
            try
            {
                change.make(traders);
            }
            catch (RuntimeException e)
            {
                errors.accept(e.getMessage());
            }
        });
    }

    void apply(Map<ResourceLocation, EntityTrades.Builder> traders)
    {
        this.changes.forEach(change -> change.make(traders));
    }

    private static EntityTrades.Builder find(Map<ResourceLocation, EntityTrades.Builder> traders, String name)
    {
        EntityTrades.Builder builder = traders.get(name.contains(":") ? new ResourceLocation(name) : Utils.resource(name));
        if (builder == null)
        {
            throw new JsonParseException("there is no trader called \"" + name + "\", there are "
                    + traders.keySet().stream().map(ResourceLocation::getPath).collect(Collectors.joining(", ")));
        }
        return builder;
    }

    private static TradeRarity findRarity(String name)
    {
        for (TradeRarity rarity : TradeRarity.values())
        {
            if (rarity.getKey().equalsIgnoreCase(name))
            {
                return rarity;
            }
        }
        throw new JsonParseException("there is no rarity called \"" + name + "\", there are "
                + Arrays.stream(TradeRarity.values()).map(TradeRarity::getKey).collect(Collectors.joining(", ")));
    }
}
