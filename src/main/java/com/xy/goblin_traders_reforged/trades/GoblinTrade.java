package com.xy.goblin_traders_reforged.trades;

import com.google.gson.JsonObject;
import com.xy.goblin_traders_reforged.trades.condition.TradeConditions;
import net.minecraft.item.ItemStack;
import net.minecraft.util.JsonUtils;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class GoblinTrade
{
    /** The keys that say when a trade is on offer. They work on every type of trade. */
    static final Set<String> AVAILABILITY_KEYS = new HashSet<>(Arrays.asList("conditions", "show_locked", "locked_text"));

    private final ItemStack offer;
    private final ItemStack payment;
    private final ItemStack secondaryPayment;
    private final int maxTrades;
    private final int experience;
    private final float priceMultiplier;

    @Nullable
    private String conditions;
    private boolean showLocked;
    private String lockedText = "";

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

    /** Takes over when the trade is on offer, and what a player sees while it is not. */
    public void readAvailability(JsonObject object)
    {
        if (object.has("conditions"))
        {
            JsonObject conditions = JsonUtils.getJsonObject(object, "conditions");
            TradeConditions.read(conditions);
            this.conditions = conditions.entrySet().isEmpty() ? null : conditions.toString();
        }
        this.showLocked = JsonUtils.getBoolean(object, "show_locked", false);
        this.lockedText = JsonUtils.getString(object, "locked_text", "");
    }

    public GoblinMerchantOffer toMerchantRecipe()
    {
        GoblinMerchantOffer offer = new GoblinMerchantOffer(this.payment.copy(), this.secondaryPayment.copy(),
                this.offer.copy(), this.maxTrades, this.experience, this.priceMultiplier);
        offer.setAvailability(this.conditions, this.showLocked, this.lockedText);
        return offer;
    }

    /** Whether every player sees the trade, be it locked, so that it always takes up a place. */
    public boolean isAlwaysShown()
    {
        return this.conditions == null || this.showLocked;
    }

    public ItemStack getOffer()
    {
        return this.offer;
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
