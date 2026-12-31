package com.xy.goblin_traders_reforged.compat.groovyscript;

import com.cleanroommc.groovyscript.api.GroovyBlacklist;
import com.cleanroommc.groovyscript.api.GroovyLog;
import com.cleanroommc.groovyscript.api.IIngredient;
import com.cleanroommc.groovyscript.helper.ingredient.OreDictIngredient;
import com.cleanroommc.groovyscript.registry.VirtualizedRegistry;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.xy.goblin_traders_reforged.trades.ScriptedTrades;
import com.xy.goblin_traders_reforged.trades.TradeManager;
import com.xy.goblin_traders_reforged.trades.TradePayments;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** The goblins' trades in GroovyScript scripts. */
public class GroovyTrades extends VirtualizedRegistry<Object>
{
    public GroovyTrades()
    {
        super(Collections.singletonList("trades"));
    }

    @Override
    @GroovyBlacklist
    public void onReload()
    {
        ScriptedTrades.GROOVY_SCRIPT.clear();
    }

    /** The first run of the scripts comes before the trades are read. */
    @Override
    @GroovyBlacklist
    public void afterScriptLoad()
    {
        if (TradeManager.instance().isLoaded())
        {
            TradeManager.instance().load();
        }
    }

    public void add(String trader, String rarity, ItemStack offer, IIngredient payment)
    {
        this.add(trader, rarity, offer, payment, null, Collections.emptyMap());
    }

    public void add(String trader, String rarity, ItemStack offer, IIngredient payment, IIngredient secondPayment)
    {
        this.add(trader, rarity, offer, payment, secondPayment, Collections.emptyMap());
    }

    public void add(String trader, String rarity, ItemStack offer, IIngredient payment, Map<?, ?> options)
    {
        this.add(trader, rarity, offer, payment, null, options);
    }

    /** Options are what a trade file says about a trade besides its items, such as [max_trades: 4]. */
    public void add(String trader, String rarity, ItemStack offer, IIngredient payment, @Nullable IIngredient secondPayment, Map<?, ?> options)
    {
        if (offer == null || offer.isEmpty() || payment == null || payment.isEmpty())
        {
            log("a trade needs goods and a payment");
            return;
        }
        ScriptedTrades.GROOVY_SCRIPT.add(trader, rarity, offer.copy(), payment(payment),
                secondPayment == null || secondPayment.isEmpty() ? null : payment(secondPayment),
                toJson(options).getAsJsonObject(), problem -> log("the trade for " + offer.getDisplayName() + ": " + problem));
    }

    public void remove(IIngredient goods)
    {
        this.remove(goods, null, null);
    }

    public void remove(IIngredient goods, @Nullable String trader)
    {
        this.remove(goods, trader, null);
    }

    public void remove(IIngredient goods, @Nullable String trader, @Nullable String rarity)
    {
        this.remove(trader, rarity, goods, goods.toString());
    }

    public void removeAll()
    {
        this.removeAll(null, null);
    }

    public void removeAll(@Nullable String trader)
    {
        this.removeAll(trader, null);
    }

    public void removeAll(@Nullable String trader, @Nullable String rarity)
    {
        this.remove(trader, rarity, stack -> true, "all");
    }

    private void remove(@Nullable String trader, @Nullable String rarity, Predicate<ItemStack> goods, String name)
    {
        ScriptedTrades.GROOVY_SCRIPT.remove(trader, rarity, goods, problem -> log("removing " + name + ": " + problem));
    }

    /** Read when the trades load, by which time every ore dictionary name has its items. */
    private static Supplier<ItemStack> payment(IIngredient ingredient)
    {
        if (ingredient instanceof OreDictIngredient)
        {
            String name = ((OreDictIngredient) ingredient).getOreDict();
            int count = ingredient.getAmount();
            return () -> TradePayments.ore(name, count);
        }
        if ((Object) ingredient instanceof ItemStack)
        {
            ItemStack stack = ((ItemStack) (Object) ingredient).copy();
            return () -> stack.getMetadata() == OreDictionary.WILDCARD_VALUE ? TradePayments.anyData(stack) : stack.copy();
        }
        return () ->
        {
            throw new JsonParseException("a payment has to be an item or an ore dictionary entry, not " + ingredient);
        };
    }

    private static JsonElement toJson(@Nullable Object value)
    {
        if (value instanceof Map)
        {
            JsonObject object = new JsonObject();
            ((Map<?, ?>) value).forEach((key, entry) -> object.add(String.valueOf(key), toJson(entry)));
            return object;
        }
        if (value instanceof Iterable)
        {
            JsonArray array = new JsonArray();
            ((Iterable<?>) value).forEach(entry -> array.add(toJson(entry)));
            return array;
        }
        if (value instanceof Number)
        {
            return new JsonPrimitive((Number) value);
        }
        if (value instanceof Boolean)
        {
            return new JsonPrimitive((Boolean) value);
        }
        return value == null ? JsonNull.INSTANCE : new JsonPrimitive(value.toString());
    }

    private static void log(String problem)
    {
        GroovyLog.get().error("Goblin trades: {}", problem);
    }
}
