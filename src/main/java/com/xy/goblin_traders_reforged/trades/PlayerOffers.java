package com.xy.goblin_traders_reforged.trades;

import com.xy.goblin_traders_reforged.trades.condition.TradeContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.PacketBuffer;
import net.minecraft.village.MerchantRecipe;

import java.util.BitSet;
import java.util.HashMap;
import java.util.Map;

/**
 * A goblin's trades as one player sees them. The offers are the goblin's own, so their stock is shared. While the
 * trade screen is open the list keeps its length and order, and a trade whose conditions end is locked in place.
 */
public class PlayerOffers extends GoblinOffers
{
    /** Marks the goods of a locked trade for the client; holds the text of the pack author. */
    public static final String LOCKED_TAG = "GoblinLocked";
    /** The packet that carries the list counts in one byte. */
    private static final int MAX_SIZE = 255;

    private final BitSet locked = new BitSet();

    public PlayerOffers(GoblinOffers offers, TradeContext context)
    {
        Map<String, Integer> places = new HashMap<>();
        for (MerchantRecipe recipe : offers)
        {
            if (this.size() == MAX_SIZE)
            {
                return;
            }
            boolean available = isAvailable(recipe, context);
            if (!available && !((GoblinMerchantOffer) recipe).isShownLocked())
            {
                continue;
            }
            if (recipe instanceof GoblinMerchantOffer && ((GoblinMerchantOffer) recipe).getGroup() != null)
            {
                GoblinMerchantOffer offer = (GoblinMerchantOffer) recipe;
                if (places.merge(offer.getGroup(), 1, Integer::sum) > offer.getGroupSize())
                {
                    continue;
                }
            }
            this.locked.set(this.size(), !available);
            this.add(recipe);
        }
    }

    private static boolean isAvailable(MerchantRecipe recipe, TradeContext context)
    {
        return !(recipe instanceof GoblinMerchantOffer) || ((GoblinMerchantOffer) recipe).isAvailable(context);
    }

    /** Looks at the conditions again. Returns whether a trade was locked or unlocked. */
    public boolean update(TradeContext context)
    {
        boolean changed = false;
        for (int i = 0; i < this.size(); i++)
        {
            boolean lock = !isAvailable(this.get(i), context);
            changed |= lock != this.locked.get(i);
            this.locked.set(i, lock);
        }
        return changed;
    }

    @Override
    protected boolean isUnlocked(int index)
    {
        return !this.locked.get(index);
    }

    /** The vanilla layout, with the locked trades sent as used up. */
    @Override
    public void writeToBuf(PacketBuffer buffer)
    {
        buffer.writeByte((byte) (this.size() & 255));
        for (int i = 0; i < this.size(); i++)
        {
            MerchantRecipe recipe = this.get(i);
            boolean locked = this.locked.get(i);
            buffer.writeItemStack(TradePayments.forClient(recipe.getItemToBuy()));
            buffer.writeItemStack(locked ? withLock(recipe) : recipe.getItemToSell());
            ItemStack secondary = recipe.getSecondItemToBuy();
            buffer.writeBoolean(!secondary.isEmpty());
            if (!secondary.isEmpty())
            {
                buffer.writeItemStack(TradePayments.forClient(secondary));
            }
            buffer.writeBoolean(locked || recipe.isRecipeDisabled());
            buffer.writeInt(recipe.getToolUses());
            buffer.writeInt(recipe.getMaxTradeUses());
        }
    }

    private static ItemStack withLock(MerchantRecipe recipe)
    {
        ItemStack goods = recipe.getItemToSell().copy();
        goods.setTagInfo(LOCKED_TAG, new NBTTagString(((GoblinMerchantOffer) recipe).getLockedText()));
        return goods;
    }
}
