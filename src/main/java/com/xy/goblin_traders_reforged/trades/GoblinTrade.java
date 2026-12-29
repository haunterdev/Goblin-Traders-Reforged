package com.xy.goblin_traders_reforged.trades;

import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;

public class GoblinTrade
{
    private final ItemStack offer;
    private final ItemStack payment;
    private final ItemStack secondaryPayment;
    private final int maxTrades;
    private final int experience;
    private final float priceMultiplier;

    public GoblinTrade(ItemStack offer, ItemStack payment, ItemStack secondaryPayment,
                       int maxTrades, int experience, float priceMultiplier)
    {
        this.offer = offer;
        this.payment = payment;
        this.secondaryPayment = secondaryPayment;
        this.maxTrades = maxTrades;
        this.experience = experience;
        this.priceMultiplier = priceMultiplier;
    }

    public MerchantRecipe toMerchantRecipe()
    {
        return new GoblinMerchantOffer(this.payment.copy(), this.secondaryPayment.copy(), this.offer.copy(),
                this.maxTrades, this.experience, this.priceMultiplier);
    }

    public int getExperience()
    {
        return this.experience;
    }

    public float getPriceMultiplier()
    {
        return this.priceMultiplier;
    }
}
