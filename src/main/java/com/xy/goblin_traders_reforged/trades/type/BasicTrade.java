package com.xy.goblin_traders_reforged.trades.type;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.xy.goblin_traders_reforged.Constants;
import com.xy.goblin_traders_reforged.trades.GoblinTrade;
import com.xy.goblin_traders_reforged.trades.ITradeType;
import com.xy.goblin_traders_reforged.trades.TradeSerializer;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionType;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import javax.annotation.Nullable;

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
        Serializer()
        {
            super(new ResourceLocation("goblin_traders_reforged", "basic"));
        }

        @Override
        public BasicTrade deserialize(JsonObject object)
        {
            Builder builder = Builder.create();

            ItemStack offerStack = deserializeItem(object.getAsJsonObject("offer_item"));
            if (offerStack == null)
            {
                Constants.LOG.info("Skipping trade: offer_item not in 1.12.2");
                return null;
            }
            builder.setOfferStack(offerStack);

            ItemStack paymentStack = deserializeItem(object.getAsJsonObject("payment_item"));
            if (paymentStack == null)
            {
                Constants.LOG.info("Skipping trade: payment_item not in 1.12.2");
                return null;
            }
            builder.setPaymentStack(paymentStack);

            if (object.has("secondary_payment_item"))
            {
                ItemStack secondaryStack = deserializeItem(object.getAsJsonObject("secondary_payment_item"));
                if (secondaryStack == null)
                {
                    Constants.LOG.info("Skipping trade: secondary_payment_item not in 1.12.2");
                    return null;
                }
                builder.setSecondaryPaymentStack(secondaryStack);
            }

            builder.setPriceMultiplier(object.has("price_multiplier")
                ? object.get("price_multiplier").getAsFloat() : 0.05f);
            builder.setMaxTrades(object.has("max_trades")
                ? object.get("max_trades").getAsInt() : 12);
            builder.setExperience(object.has("experience")
                ? object.get("experience").getAsInt() : 0);

            if (object.has("enchantments"))
            {
                JsonArray enchantmentArray = object.getAsJsonArray("enchantments");
                for (JsonElement element : enchantmentArray)
                {
                    JsonObject enchObj = element.getAsJsonObject();
                    String id = enchObj.get("id").getAsString();
                    Enchantment enchantment = Enchantment.getEnchantmentByLocation(id);
                    if (enchantment == null)
                    {
                        Constants.LOG.warn("Unknown enchantment: {}, skipping", id);
                        continue;
                    }
                    int level = enchObj.has("level") ? enchObj.get("level").getAsInt() : 1;
                    builder.addEnchantment(new EnchantmentData(enchantment, level));
                }
            }

            if (object.has("potion_effects"))
            {
                JsonArray effectsArray = object.getAsJsonArray("potion_effects");
                for (JsonElement element : effectsArray)
                {
                    JsonObject effectObj = element.getAsJsonObject();
                    String id = effectObj.get("id").getAsString();
                    Potion potion = Potion.getPotionFromResourceLocation(id);
                    if (potion == null)
                    {
                        Constants.LOG.warn("Unknown potion: {}, skipping", id);
                        continue;
                    }
                    int duration = effectObj.has("duration") ? effectObj.get("duration").getAsInt() : 1;
                    int amplifier = effectObj.has("amplifier") ? effectObj.get("amplifier").getAsInt() : 1;
                    boolean showParticles = effectObj.has("show_particles")
                        ? effectObj.get("show_particles").getAsBoolean() : true;
                    builder.addPotionEffect(new PotionEffect(potion, duration, amplifier, false, showParticles));
                }
            }

            return builder.build();
        }

        @Override
        public JsonObject serialize(BasicTrade trade)
        {
            JsonObject object = super.serialize(trade);
            object.add("offer_item", serializeItemStack(trade.offerStack));
            object.add("payment_item", serializeItemStack(trade.paymentStack));
            if (!trade.secondaryPaymentStack.isEmpty())
            {
                object.add("secondary_payment_item", serializeItemStack(trade.secondaryPaymentStack));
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

        private JsonObject serializeItemStack(ItemStack stack)
        {
            JsonObject object = new JsonObject();
            object.addProperty("item",
                Objects.requireNonNull(stack.getItem().getRegistryName()).toString());
            object.addProperty("count", stack.getCount());
            if (stack.hasTagCompound())
            {
                object.addProperty("nbt",
                    Objects.requireNonNull(stack.getTagCompound()).toString());
            }
            return object;
        }

        /** The trade files name enchantments; 1.12.2 stores them by number. */
        private static NBTTagList withNumericIds(NBTTagList named)
        {
            NBTTagList numbered = new NBTTagList();
            for (int i = 0; i < named.tagCount(); i++)
            {
                NBTTagCompound entry = named.getCompoundTagAt(i);
                Enchantment enchantment = Enchantment.getEnchantmentByLocation(entry.getString("id"));
                if (enchantment == null)
                {
                    Constants.LOG.warn("Unknown enchantment: {}, skipping", entry.getString("id"));
                    continue;
                }
                NBTTagCompound converted = new NBTTagCompound();
                converted.setShort("id", (short) Enchantment.getEnchantmentID(enchantment));
                converted.setShort("lvl", entry.getShort("lvl"));
                numbered.appendTag(converted);
            }
            return numbered;
        }

        @Nullable
        private ItemStack deserializeItem(JsonObject object)
        {
            String itemId = object.get("item").getAsString();
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(itemId));
            if (item == null)
            {
                Constants.LOG.info("Item not in 1.12.2: {}", itemId);
                return null;
            }
            int count = object.has("count") ? object.get("count").getAsInt() : 1;
            // Metadata picks the variant of an item that 1.13 split up, such as a dragon head.
            int data = object.has("data") ? object.get("data").getAsInt() : 0;
            ItemStack stack = new ItemStack(item, count, data);
            if (object.has("nbt"))
            {
                try
                {
                    NBTTagCompound tag = JsonToNBT.getTagFromJson(object.get("nbt").getAsString());
                    if (tag.hasKey("Potion", 8) && !PotionType.REGISTRY.containsKey(new ResourceLocation(tag.getString("Potion"))))
                    {
                        Constants.LOG.info("Potion not in 1.12.2: {}", tag.getString("Potion"));
                        return null;
                    }
                    if (tag.hasKey("StoredEnchantments", 9))
                    {
                        tag.setTag("StoredEnchantments", withNumericIds(tag.getTagList("StoredEnchantments", 10)));
                    }
                    stack.setTagCompound(tag);
                }
                catch (NBTException e)
                {
                    Constants.LOG.warn("Failed to parse NBT for item: {}", itemId, e);
                }
            }
            return stack;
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
