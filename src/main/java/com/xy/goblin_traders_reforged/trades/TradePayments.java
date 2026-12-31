package com.xy.goblin_traders_reforged.trades;

import com.google.gson.JsonParseException;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.nbt.NBTUtil;
import net.minecraftforge.oredict.OreDictionary;

import java.util.Collections;
import java.util.List;

/**
 * Payments that more than one item can settle: anything under an ore dictionary name, or any variant of an item. The
 * payment is an example item with a tag that says so, which saves with the goblin and reaches the client by itself.
 */
public final class TradePayments
{
    private static final String TAG = "GoblinPayment";
    private static final String ANY_DATA = "*";
    private static final String BETTER_BOOK = "+";

    private TradePayments()
    {
    }

    /** A payment that takes every item under an ore dictionary name. */
    public static ItemStack ore(String name, int count)
    {
        List<ItemStack> members = members(name);
        if (members.isEmpty())
        {
            throw new JsonParseException("no item is called \"" + name + "\" in the ore dictionary");
        }
        ItemStack first = members.get(0);
        int data = first.getMetadata() == OreDictionary.WILDCARD_VALUE ? 0 : first.getMetadata();
        return marked(new ItemStack(first.getItem(), count, data), name);
    }

    /** A payment that takes the item with any data value or damage. */
    public static ItemStack anyData(ItemStack payment)
    {
        ItemStack example = payment.copy();
        if (example.getMetadata() == OreDictionary.WILDCARD_VALUE)
        {
            example.setItemDamage(0);
        }
        return marked(example, ANY_DATA);
    }

    /** The payment as the client gets it: an enchanted book says that a better one works too. */
    static ItemStack forClient(ItemStack payment)
    {
        boolean book = payment.getItem() == Items.ENCHANTED_BOOK && !isMarked(payment);
        return book ? marked(payment.copy(), BETTER_BOOK) : payment;
    }

    public static boolean takesBetterBook(ItemStack payment)
    {
        return isMarked(payment) && BETTER_BOOK.equals(payment.getTagCompound().getString(TAG));
    }

    private static ItemStack marked(ItemStack stack, String accepts)
    {
        stack.setTagInfo(TAG, new NBTTagString(accepts));
        return stack;
    }

    public static boolean isMarked(ItemStack payment)
    {
        return payment.hasTagCompound() && payment.getTagCompound().hasKey(TAG, 8);
    }

    public static boolean takesAnyData(ItemStack payment)
    {
        return isMarked(payment) && ANY_DATA.equals(payment.getTagCompound().getString(TAG));
    }

    /** The ore dictionary name of a marked payment. */
    public static String getOre(ItemStack payment)
    {
        return payment.getTagCompound().getString(TAG);
    }

    /** The example item of a payment as a player would hold it. */
    public static ItemStack unmarked(ItemStack payment)
    {
        if (!isMarked(payment))
        {
            return payment;
        }
        ItemStack stack = payment.copy();
        NBTTagCompound compound = stack.getTagCompound();
        compound.removeTag(TAG);
        stack.setTagCompound(compound.isEmpty() ? null : compound);
        return stack;
    }

    /** Whether a stack is one a marked payment takes, its size aside. */
    static boolean isMatching(ItemStack given, ItemStack payment)
    {
        if (takesAnyData(payment))
        {
            ItemStack example = unmarked(payment);
            return given.getItem() == example.getItem()
                    && NBTUtil.areNBTEquals(example.getTagCompound(), given.getTagCompound(), false);
        }
        if (takesBetterBook(payment))
        {
            return GoblinMerchantOffer.isMatching(given, unmarked(payment));
        }
        for (ItemStack member : members(getOre(payment)))
        {
            if (OreDictionary.itemMatches(member, given, false))
            {
                return true;
            }
        }
        return false;
    }

    private static List<ItemStack> members(String ore)
    {
        return OreDictionary.doesOreNameExist(ore) ? OreDictionary.getOres(ore, false) : Collections.emptyList();
    }
}
