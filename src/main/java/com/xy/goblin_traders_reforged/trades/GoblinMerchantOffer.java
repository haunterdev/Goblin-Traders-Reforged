package com.xy.goblin_traders_reforged.trades;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.village.MerchantRecipe;

import java.util.Map;

/** A trade that knows its experience, and takes any enchanted book that is at least as good as the one asked for. */
public class GoblinMerchantOffer extends MerchantRecipe
{
    // No initializers: the NBT constructor of the parent fills these before they would run.
    private int experience;
    private float priceMultiplier;

    public GoblinMerchantOffer(NBTTagCompound compound)
    {
        super(compound);
    }

    public GoblinMerchantOffer(ItemStack payment, ItemStack secondaryPayment, ItemStack offer, int maxUses,
                               int experience, float priceMultiplier)
    {
        super(payment, secondaryPayment, offer, 0, maxUses);
        this.experience = experience;
        this.priceMultiplier = priceMultiplier;
    }

    /** The experience the player gets for the trade. */
    public int getExperience()
    {
        return this.experience;
    }

    public void resetUses()
    {
        NBTTagCompound compound = this.writeToTags();
        compound.setInteger("uses", 0);
        this.readFromTags(compound);
    }

    public boolean satisfiedBy(ItemStack primary, ItemStack secondary)
    {
        return isMatching(primary, this.getItemToBuy()) && primary.getCount() >= this.getItemToBuy().getCount()
                && isMatching(secondary, this.getSecondItemToBuy())
                && secondary.getCount() >= this.getSecondItemToBuy().getCount();
    }

    /** Whether a stack is what a payment asks for, its size aside. */
    public static boolean isMatching(ItemStack given, ItemStack payment)
    {
        if (payment.isEmpty() && given.isEmpty())
        {
            return true;
        }
        if (!ItemStack.areItemsEqual(given, payment))
        {
            return false;
        }
        if (!payment.hasTagCompound())
        {
            return true;
        }
        if (!given.hasTagCompound())
        {
            return false;
        }
        if (given.getItem() == Items.ENCHANTED_BOOK && payment.getItem() == Items.ENCHANTED_BOOK)
        {
            Map<Enchantment, Integer> givenEnchantments = EnchantmentHelper.getEnchantments(given);
            Map<Enchantment, Integer> wanted = EnchantmentHelper.getEnchantments(payment);
            wanted.entrySet().removeIf(entry ->
            {
                Integer level = givenEnchantments.get(entry.getKey());
                return level != null && level >= entry.getValue();
            });
            if (wanted.isEmpty())
            {
                return true;
            }
        }
        return NBTUtil.areNBTEquals(payment.getTagCompound(), given.getTagCompound(), false);
    }

    @Override
    public void readFromTags(NBTTagCompound compound)
    {
        super.readFromTags(compound);
        this.experience = compound.getInteger("xp");
        this.priceMultiplier = compound.getFloat("priceMultiplier");
    }

    @Override
    public NBTTagCompound writeToTags()
    {
        NBTTagCompound compound = super.writeToTags();
        compound.setInteger("xp", this.experience);
        compound.setFloat("priceMultiplier", this.priceMultiplier);
        return compound;
    }
}
