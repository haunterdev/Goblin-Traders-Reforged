package com.xy.goblin_traders_reforged.trades.type;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.xy.goblin_traders_reforged.trades.GoblinTrade;
import com.xy.goblin_traders_reforged.trades.ITradeType;
import com.xy.goblin_traders_reforged.trades.TradeItems;
import com.xy.goblin_traders_reforged.trades.TradeSerializer;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.init.Items;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;

import java.util.*;

public class BasicTrade implements ITradeType<GoblinTrade>
{
    public static final Serializer SERIALIZER = new Serializer();

    private final ItemStack offerStack;
    private final ItemStack paymentStack;
    private final ItemStack secondaryPaymentStack;
    private final float priceMultiplier;
    private final int maxTrades;
    private final int experience;
    private final EnchantmentData[] enchantments;
    private final Collection<PotionEffect> potionEffects;

    public BasicTrade(ItemStack offerStack, ItemStack paymentStack, ItemStack secondaryPaymentStack,
                      float priceMultiplier, int maxTrades, int experience,
                      EnchantmentData[] enchantments, Collection<PotionEffect> potionEffects)
    {
        this.offerStack = offerStack;
        this.paymentStack = paymentStack;
        this.secondaryPaymentStack = secondaryPaymentStack;
        this.priceMultiplier = priceMultiplier;
        this.maxTrades = maxTrades;
        this.experience = experience;
        this.enchantments = enchantments;
        this.potionEffects = potionEffects;
    }

    @Override
    public GoblinTrade createVillagerTrade()
    {
        ItemStack offerStack = this.offerStack.copy();

        if (this.enchantments.length > 0)
        {
            if (offerStack.getItem() == Items.ENCHANTED_BOOK)
            {
                for (EnchantmentData enchData : this.enchantments)
                {
                    ItemEnchantedBook.addEnchantment(offerStack, enchData);
                }
            }
            else
            {
                for (EnchantmentData enchData : this.enchantments)
                {
                    offerStack.addEnchantment(enchData.enchantment, enchData.enchantmentLevel);
                }
            }
        }

        if (!this.potionEffects.isEmpty())
        {
            PotionUtils.appendEffects(offerStack, this.potionEffects);
        }

        return new GoblinTrade(offerStack, this.paymentStack.copy(), this.secondaryPaymentStack.copy(),
            this.maxTrades, this.experience, this.priceMultiplier);
    }

    @Override
    public JsonObject serialize()
    {
        return SERIALIZER.serialize(this);
    }

    public static class Serializer extends TradeSerializer<BasicTrade>
    {
        private static final Set<String> KEYS = new HashSet<>(Arrays.asList("offer_item", "payment_item",
            "secondary_payment_item", "price_multiplier", "max_trades", "experience", "enchantments", "potion_effects"));

        Serializer()
        {
            super(new ResourceLocation("goblin_traders_reforged", "basic"));
        }

        @Override
        public BasicTrade deserialize(JsonObject object)
        {
            Builder builder = Builder.create();
            builder.setOfferStack(TradeItems.readOffer(object, "offer_item"));
            builder.setPaymentStack(TradeItems.readPayment(object, "payment_item"));
            if (object.has("secondary_payment_item"))
            {
                builder.setSecondaryPaymentStack(TradeItems.readPayment(object, "secondary_payment_item"));
            }
            readSettings(builder, object);
            return builder.build();
        }

        @Override
        public Set<String> getKeys()
        {
            return KEYS;
        }

        /** Reads everything about a trade but its items. */
        public static void readSettings(Builder builder, JsonObject object)
        {
            builder.setPriceMultiplier(JsonUtils.getFloat(object, "price_multiplier", 0.05F));
            builder.setMaxTrades(JsonUtils.getInt(object, "max_trades", 12));
            builder.setExperience(JsonUtils.getInt(object, "experience", 0));

            for (JsonElement element : JsonUtils.getJsonArray(object, "enchantments", new JsonArray()))
            {
                JsonObject enchantment = JsonUtils.getJsonObject(element, "enchantments");
                builder.addEnchantment(new EnchantmentData(TradeItems.findEnchantment(JsonUtils.getString(enchantment, "id")),
                        JsonUtils.getInt(enchantment, "level", 1)));
            }

            for (JsonElement element : JsonUtils.getJsonArray(object, "potion_effects", new JsonArray()))
            {
                JsonObject effect = JsonUtils.getJsonObject(element, "potion_effects");
                String id = JsonUtils.getString(effect, "id");
                Potion potion = Potion.getPotionFromResourceLocation(id);
                if (potion == null)
                {
                    throw new JsonParseException("there is no potion effect called \"" + id + "\"");
                }
                builder.addPotionEffect(new PotionEffect(potion, JsonUtils.getInt(effect, "duration", 1),
                        JsonUtils.getInt(effect, "amplifier", 1), false, JsonUtils.getBoolean(effect, "show_particles", true)));
            }
        }

        @Override
        public JsonObject serialize(BasicTrade trade)
        {
            JsonObject object = super.serialize(trade);
            object.add("offer_item", TradeItems.write(trade.offerStack));
            object.add("payment_item", TradeItems.write(trade.paymentStack));
            if (!trade.secondaryPaymentStack.isEmpty())
            {
                object.add("secondary_payment_item", TradeItems.write(trade.secondaryPaymentStack));
            }
            if (trade.priceMultiplier != 0.05f)
            {
                object.addProperty("price_multiplier", trade.priceMultiplier);
            }
            if (trade.maxTrades != 12)
            {
                object.addProperty("max_trades", trade.maxTrades);
            }
            if (trade.experience != 0)
            {
                object.addProperty("experience", trade.experience);
            }
            if (trade.enchantments.length > 0)
            {
                JsonArray arr = new JsonArray();
                for (EnchantmentData ench : trade.enchantments)
                {
                    JsonObject enchObj = new JsonObject();
                    enchObj.addProperty("id",
                        Objects.requireNonNull(ench.enchantment.getRegistryName()).toString());
                    enchObj.addProperty("level", ench.enchantmentLevel);
                    arr.add(enchObj);
                }
                object.add("enchantments", arr);
            }
            if (!trade.potionEffects.isEmpty())
            {
                JsonArray arr = new JsonArray();
                for (PotionEffect effect : trade.potionEffects)
                {
                    JsonObject effObj = new JsonObject();
                    effObj.addProperty("id",
                        Objects.requireNonNull(effect.getPotion().getRegistryName()).toString());
                    effObj.addProperty("duration", effect.getDuration());
                    effObj.addProperty("amplifier", effect.getAmplifier());
                    effObj.addProperty("show_particles", effect.doesShowParticles());
                    arr.add(effObj);
                }
                object.add("potion_effects", arr);
            }
            return object;
        }
    }

    public static class Builder
    {
        private ItemStack offerStack;
        private ItemStack paymentStack;
        private ItemStack secondaryPaymentStack = ItemStack.EMPTY;
        private float priceMultiplier = 0.0f;
        private int maxTrades = 12;
        private int experience = 10;
        private final List<EnchantmentData> enchantments = new ArrayList<>();
        private final List<PotionEffect> potionEffects = new ArrayList<>();

        private Builder()
        {
        }

        public static Builder create()
        {
            return new Builder();
        }

        public BasicTrade build()
        {
            return new BasicTrade(this.offerStack, this.paymentStack, this.secondaryPaymentStack,
                this.priceMultiplier, this.maxTrades, this.experience,
                this.enchantments.toArray(new EnchantmentData[0]), this.potionEffects);
        }

        public Builder setOfferStack(ItemStack offerStack)
        {
            this.offerStack = offerStack;
            return this;
        }

        public Builder setPaymentStack(ItemStack paymentStack)
        {
            this.paymentStack = paymentStack;
            return this;
        }

        public Builder setSecondaryPaymentStack(ItemStack secondaryPaymentStack)
        {
            this.secondaryPaymentStack = secondaryPaymentStack;
            return this;
        }

        public Builder setPriceMultiplier(float priceMultiplier)
        {
            this.priceMultiplier = priceMultiplier;
            return this;
        }

        public Builder setMaxTrades(int maxTrades)
        {
            this.maxTrades = maxTrades;
            return this;
        }

        public Builder setExperience(int experience)
        {
            this.experience = experience;
            return this;
        }

        public Builder addEnchantment(EnchantmentData enchantment)
        {
            this.enchantments.add(enchantment);
            return this;
        }

        public Builder addPotionEffect(PotionEffect effect)
        {
            this.potionEffects.add(effect);
            return this;
        }
    }
}
