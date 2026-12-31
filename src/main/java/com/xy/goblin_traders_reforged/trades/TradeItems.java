package com.xy.goblin_traders_reforged.trades;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.xy.goblin_traders_reforged.Constants;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.PotionType;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/** Reads and writes the items of a trade file. */
public final class TradeItems
{
    private static final Set<String> KEYS = new HashSet<>(Arrays.asList("item", "ore", "count", "data", "nbt"));
    private static final String[] ENCHANTMENT_LISTS = {"ench", "StoredEnchantments"};

    private TradeItems()
    {
    }

    /** A name in a trade file. One from a data pack for the original Goblin Traders means the same thing here. */
    static ResourceLocation fromOriginal(String name)
    {
        ResourceLocation id = new ResourceLocation(name);
        return id.getNamespace().equals("goblintraders") ? new ResourceLocation(Constants.MOD_ID, id.getPath()) : id;
    }

    public static ItemStack readOffer(JsonObject trade, String key)
    {
        JsonObject object = itemObject(trade, key);
        if (object.has("ore"))
        {
            throw new JsonParseException(key + " has to name one item, an ore dictionary name only works as a payment");
        }
        ItemStack stack = readItem(object, JsonUtils.getInt(object, "data", 0));
        if (stack.getCount() < 1 || stack.getCount() > 64)
        {
            throw new JsonParseException("the count of " + key + " has to be from 1 to 64");
        }
        return stack;
    }

    public static ItemStack readPayment(JsonObject trade, String key)
    {
        JsonObject object = itemObject(trade, key);
        ItemStack stack;
        if (object.has("ore"))
        {
            if (object.has("item"))
            {
                throw new JsonParseException(key + " has both an item and an ore dictionary name, it takes one of them");
            }
            stack = TradePayments.ore(JsonUtils.getString(object, "ore"), JsonUtils.getInt(object, "count", 1));
        }
        else if (object.has("data") && "any".equals(object.get("data").getAsString()))
        {
            stack = TradePayments.anyData(readItem(object, 0));
        }
        else
        {
            stack = readItem(object, JsonUtils.getInt(object, "data", 0));
        }
        checkPayment(stack, key);
        return stack;
    }

    /** A payment slot holds one stack, so a trade that asks for more could never be paid. */
    public static void checkPayment(ItemStack stack, String key)
    {
        if (stack.getCount() < 1 || stack.getCount() > stack.getMaxStackSize())
        {
            throw new JsonParseException("the count of " + key + " has to be from 1 to " + stack.getMaxStackSize()
                    + ", a payment is one stack");
        }
    }

    /** The item as an object; a bare id counts as one of that item. */
    private static JsonObject itemObject(JsonObject trade, String key)
    {
        JsonElement element = trade.get(key);
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString())
        {
            JsonObject object = new JsonObject();
            object.add("item", element);
            return object;
        }
        if (element == null)
        {
            throw new JsonParseException(key + " is missing");
        }
        JsonObject object = JsonUtils.getJsonObject(trade, key);
        object.entrySet().forEach(entry ->
        {
            if (!KEYS.contains(entry.getKey()))
            {
                throw new JsonParseException(key + " does not know \"" + entry.getKey() + "\"");
            }
        });
        return object;
    }

    private static ItemStack readItem(JsonObject object, int data)
    {
        String id = JsonUtils.getString(object, "item");
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        if (item == null)
        {
            throw new JsonParseException("there is no item called \"" + id + "\"");
        }
        ItemStack stack = new ItemStack(item, JsonUtils.getInt(object, "count", 1), data);
        if (object.has("nbt"))
        {
            stack.setTagCompound(readTag(object.get("nbt")));
        }
        return stack;
    }

    private static NBTTagCompound readTag(JsonElement element)
    {
        NBTTagCompound compound;
        try
        {
            compound = JsonToNBT.getTagFromJson(element.isJsonPrimitive() ? element.getAsString() : element.toString());
        }
        catch (NBTException e)
        {
            throw new JsonParseException("the nbt cannot be read: " + e.getMessage());
        }
        if (compound.hasKey("Potion", 8))
        {
            ResourceLocation potion = fromOriginal(compound.getString("Potion"));
            if (!PotionType.REGISTRY.containsKey(potion))
            {
                throw new JsonParseException("there is no potion called \"" + potion + "\"");
            }
            compound.setString("Potion", potion.toString());
        }
        for (String key : ENCHANTMENT_LISTS)
        {
            if (compound.hasKey(key, 9))
            {
                compound.setTag(key, withNumericIds(compound.getTagList(key, 10)));
            }
        }
        return compound;
    }

    /** The trade files name enchantments; 1.12.2 stores them by number. */
    private static NBTTagList withNumericIds(NBTTagList named)
    {
        NBTTagList numbered = new NBTTagList();
        for (int i = 0; i < named.tagCount(); i++)
        {
            NBTTagCompound entry = named.getCompoundTagAt(i).copy();
            if (entry.hasKey("id", 8))
            {
                entry.setShort("id", (short) Enchantment.getEnchantmentID(findEnchantment(entry.getString("id"))));
            }
            entry.setShort("lvl", entry.getShort("lvl"));
            numbered.appendTag(entry);
        }
        return numbered;
    }

    private static NBTTagList withNames(NBTTagList numbered)
    {
        NBTTagList named = new NBTTagList();
        for (int i = 0; i < numbered.tagCount(); i++)
        {
            NBTTagCompound entry = numbered.getCompoundTagAt(i).copy();
            Enchantment enchantment = Enchantment.getEnchantmentByID(entry.getShort("id"));
            if (enchantment != null)
            {
                entry.setString("id", Objects.requireNonNull(enchantment.getRegistryName()).toString());
            }
            named.appendTag(entry);
        }
        return named;
    }

    /** An enchantment by name or number. */
    public static Enchantment findEnchantment(String id)
    {
        Enchantment enchantment = Enchantment.getEnchantmentByLocation(id);
        if (enchantment == null)
        {
            throw new JsonParseException("there is no enchantment called \"" + id + "\"");
        }
        return enchantment;
    }

    /** The item the way a trade file writes it. */
    public static JsonObject write(ItemStack stack)
    {
        JsonObject object = new JsonObject();
        boolean ore = TradePayments.isMarked(stack) && !TradePayments.takesAnyData(stack);
        if (ore)
        {
            object.addProperty("ore", TradePayments.getOre(stack));
        }
        else
        {
            object.addProperty("item", Objects.requireNonNull(stack.getItem().getRegistryName()).toString());
        }
        object.addProperty("count", stack.getCount());
        if (TradePayments.takesAnyData(stack))
        {
            object.addProperty("data", "any");
        }
        else if (!ore && stack.getMetadata() != 0)
        {
            object.addProperty("data", stack.getMetadata());
        }
        NBTTagCompound compound = TradePayments.unmarked(stack).getTagCompound();
        if (!ore && compound != null)
        {
            compound = compound.copy();
            for (String key : ENCHANTMENT_LISTS)
            {
                if (compound.hasKey(key, 9))
                {
                    compound.setTag(key, withNames(compound.getTagList(key, 10)));
                }
            }
            object.addProperty("nbt", compound.toString());
        }
        return object;
    }
}
