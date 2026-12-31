package com.xy.goblin_traders_reforged.compat.crafttweaker;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.xy.goblin_traders_reforged.trades.ScriptedTrades;
import com.xy.goblin_traders_reforged.trades.TradePayments;
import crafttweaker.CraftTweakerAPI;
import crafttweaker.IAction;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.data.IData;
import crafttweaker.api.data.IDataConverter;
import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import crafttweaker.api.oredict.IOreDictEntry;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import stanhebben.zenscript.annotations.Optional;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** The goblins' trades in CraftTweaker scripts. */
@ZenRegister
@ZenClass("mods.goblintraders.Trades")
public final class CraftTweakerTrades
{
    private CraftTweakerTrades()
    {
    }

    /** Options are what a trade file says about a trade besides its items, such as {max_trades: 4}. */
    @ZenMethod
    public static void add(String trader, String rarity, IItemStack offer, IIngredient payment,
                           @Optional IIngredient secondPayment, @Optional IData options)
    {
        ItemStack goods = CraftTweakerMC.getItemStack(offer);
        JsonElement settings = options == null ? new JsonObject() : options.convert(ToJson.INSTANCE);
        Consumer<String> errors = errors();
        if (goods.isEmpty() || payment == null || !settings.isJsonObject())
        {
            errors.accept("a trade needs goods, a payment and, where it has options, a map of them");
            return;
        }
        apply("Adding a goblin trade for " + goods.getDisplayName(), () -> ScriptedTrades.CRAFT_TWEAKER.add(trader, rarity,
                goods, payment(payment), secondPayment == null ? null : payment(secondPayment), settings.getAsJsonObject(), errors));
    }

    @ZenMethod
    public static void remove(IIngredient goods, @Optional String trader, @Optional String rarity)
    {
        Consumer<String> errors = errors();
        if (goods == null)
        {
            errors.accept("there are no goods to remove the trades of");
            return;
        }
        remove("Removing goblin trades for " + goods.toCommandString(), trader, rarity,
                stack -> goods.matches(CraftTweakerMC.getIItemStackForMatching(stack)), errors);
    }

    @ZenMethod
    public static void removeAll(@Optional String trader, @Optional String rarity)
    {
        remove("Removing all goblin trades", trader, rarity, stack -> true, errors());
    }

    private static void remove(String description, @Nullable String trader, @Nullable String rarity,
                               Predicate<ItemStack> goods, Consumer<String> errors)
    {
        apply(description, () -> ScriptedTrades.CRAFT_TWEAKER.remove(trader, rarity, goods, errors));
    }

    /** Read when the trades load, by which time every ore dictionary name has its items. */
    private static Supplier<ItemStack> payment(IIngredient ingredient)
    {
        Object kind = ingredient instanceof IItemStack || ingredient instanceof IOreDictEntry ? ingredient : ingredient.getInternal();
        int count = ingredient.getAmount();
        if (kind instanceof IOreDictEntry)
        {
            String name = ((IOreDictEntry) kind).getName();
            return () -> TradePayments.ore(name, count);
        }
        if (kind instanceof IItemStack)
        {
            ItemStack stack = CraftTweakerMC.getItemStack((IItemStack) kind);
            stack.setCount(count);
            return () -> stack.getMetadata() == OreDictionary.WILDCARD_VALUE ? TradePayments.anyData(stack) : stack.copy();
        }
        return () ->
        {
            throw new JsonParseException("a payment has to be an item or an ore dictionary entry, not " + ingredient.toCommandString());
        };
    }

    /** Problems come up long after the script has run, so they remember the line they belong to. */
    private static Consumer<String> errors()
    {
        String place = CraftTweakerAPI.getScriptFileAndLine();
        return problem -> CraftTweakerAPI.logError(place + ": goblin trades: " + problem);
    }

    private static void apply(String description, Runnable change)
    {
        CraftTweakerAPI.apply(new IAction()
        {
            @Override
            public void apply()
            {
                change.run();
            }

            @Override
            public String describe()
            {
                return description;
            }
        });
    }

    private enum ToJson implements IDataConverter<JsonElement>
    {
        INSTANCE;

        @Override
        public JsonElement fromBool(boolean value)
        {
            return new JsonPrimitive(value);
        }

        @Override
        public JsonElement fromByte(byte value)
        {
            return new JsonPrimitive(value);
        }

        @Override
        public JsonElement fromShort(short value)
        {
            return new JsonPrimitive(value);
        }

        @Override
        public JsonElement fromInt(int value)
        {
            return new JsonPrimitive(value);
        }

        @Override
        public JsonElement fromLong(long value)
        {
            return new JsonPrimitive(value);
        }

        @Override
        public JsonElement fromFloat(float value)
        {
            return new JsonPrimitive(value);
        }

        @Override
        public JsonElement fromDouble(double value)
        {
            return new JsonPrimitive(value);
        }

        @Override
        public JsonElement fromString(String value)
        {
            return new JsonPrimitive(value);
        }

        @Override
        public JsonElement fromList(List<IData> values)
        {
            JsonArray array = new JsonArray();
            values.forEach(value -> array.add(value.convert(this)));
            return array;
        }

        @Override
        public JsonElement fromMap(Map<String, IData> values)
        {
            JsonObject object = new JsonObject();
            values.forEach((key, value) -> object.add(key, value.convert(this)));
            return object;
        }

        @Override
        public JsonElement fromByteArray(byte[] values)
        {
            JsonArray array = new JsonArray();
            for (byte value : values)
            {
                array.add(new JsonPrimitive(value));
            }
            return array;
        }

        @Override
        public JsonElement fromIntArray(int[] values)
        {
            JsonArray array = new JsonArray();
            for (int value : values)
            {
                array.add(new JsonPrimitive(value));
            }
            return array;
        }
    }
}
