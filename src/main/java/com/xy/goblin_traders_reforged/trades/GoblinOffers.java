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
            MerchantRecipe recipe = this.get(index);
            return isSatisfied(recipe, primary, secondary) ? recipe : null;
        }
        for (MerchantRecipe recipe : this)
        {
            if (isSatisfied(recipe, primary, secondary))
            {
                return recipe;
            }
        }
        return null;
    }

    private static boolean isSatisfied(MerchantRecipe recipe, ItemStack primary, ItemStack secondary)
    {
        return recipe instanceof GoblinMerchantOffer && ((GoblinMerchantOffer) recipe).satisfiedBy(primary, secondary);
    }
}
