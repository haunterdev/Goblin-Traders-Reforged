package com.xy.goblin_traders_reforged.trades;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

import javax.annotation.Nullable;

/** A goblin's trades. */
public class GoblinOffers extends MerchantRecipeList
{
    public GoblinOffers()
    {
    }

    public GoblinOffers(NBTTagCompound compound)
    {
        super(compound);
    }

    @Override
    public void readRecipiesFromTags(NBTTagCompound compound)
    {
        NBTTagList recipes = compound.getTagList("Recipes", 10);
        for (int i = 0; i < recipes.tagCount(); i++)
        {
            this.add(new GoblinMerchantOffer(recipes.getCompoundTagAt(i)));
        }
    }

    /** The trade picked in the screen when it is paid for, or, with the first one picked, any trade that is. */
    @Nullable
    @Override
    public MerchantRecipe canRecipeBeUsed(ItemStack primary, ItemStack secondary, int index)
    {
        if (index > 0 && index < this.size())
        {
            return this.isSatisfied(index, primary, secondary) ? this.get(index) : null;
        }
        for (int i = 0; i < this.size(); i++)
        {
            if (this.isSatisfied(i, primary, secondary))
            {
                return this.get(i);
            }
        }
        return null;
    }

    /** Whether the player may use a trade at all. */
    protected boolean isUnlocked(int index)
    {
        return true;
    }

    private boolean isSatisfied(int index, ItemStack primary, ItemStack secondary)
    {
        MerchantRecipe recipe = this.get(index);
        return this.isUnlocked(index) && recipe instanceof GoblinMerchantOffer && ((GoblinMerchantOffer) recipe).satisfiedBy(primary, secondary);
    }
}
