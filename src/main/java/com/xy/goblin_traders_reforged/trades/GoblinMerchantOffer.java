package com.xy.goblin_traders_reforged.trades;

import com.xy.goblin_traders_reforged.trades.condition.TradeConditions;
import com.xy.goblin_traders_reforged.trades.condition.TradeContext;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.village.MerchantRecipe;

import javax.annotation.Nullable;
import java.util.Map;

/** A trade that knows its experience, and takes any enchanted book that is at least as good as the one asked for. */
public class GoblinMerchantOffer extends MerchantRecipe
{
    // No initializers: the NBT constructor of the parent fills these before they would run.
    private int experience;
    private float priceMultiplier;
    @Nullable
    private String conditions;
    private boolean showLocked;
    @Nullable
    private String lockedText;
    @Nullable
    private String group;
    private int groupSize;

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

    public void setAvailability(@Nullable String conditions, boolean showLocked, String lockedText)
    {
        this.conditions = conditions;
        this.showLocked = showLocked;
        this.lockedText = lockedText;
    }

    /** Puts the offer in a group of which a player sees only the first few that are on offer to them. */
    public void setGroup(String group, int size)
    {
        this.group = group;
        this.groupSize = size;
    }

    /** The group of the offer; null for one that always has a place. */
    @Nullable
    public String getGroup()
    {
        return this.group;
    }

    public int getGroupSize()
    {
        return this.groupSize;
    }

    public boolean isAvailable(TradeContext context)
    {
        return this.conditions == null || TradeConditions.readSaved(this.conditions).test(context);
    }

    /** Whether a player sees the trade while it is locked. */
    public boolean isShownLocked()
    {
        return this.showLocked;
    }

    /** What the pack author wrote for players to read on the locked trade. */
    public String getLockedText()
    {
        return this.lockedText == null ? "" : this.lockedText;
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
        if (given.isEmpty() || payment.isEmpty())
        {
            return false;
        }
        if (TradePayments.isMarked(payment))
        {
            return TradePayments.isMatching(given, payment);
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
        this.conditions = compound.hasKey("Conditions", 8) ? compound.getString("Conditions") : null;
        this.showLocked = compound.getBoolean("ShowLocked");
        this.lockedText = compound.getString("LockedText");
        this.group = compound.hasKey("Group", 8) ? compound.getString("Group") : null;
        this.groupSize = compound.getInteger("GroupSize");
    }

    @Override
    public NBTTagCompound writeToTags()
    {
        NBTTagCompound compound = super.writeToTags();
        compound.setInteger("xp", this.experience);
        compound.setFloat("priceMultiplier", this.priceMultiplier);
        if (this.conditions != null)
        {
            compound.setString("Conditions", this.conditions);
            compound.setBoolean("ShowLocked", this.showLocked);
            compound.setString("LockedText", this.getLockedText());
        }
        if (this.group != null)
        {
            compound.setString("Group", this.group);
            compound.setInteger("GroupSize", this.groupSize);
        }
        return compound;
    }
}
