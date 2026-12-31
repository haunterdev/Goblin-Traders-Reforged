package com.xy.goblin_traders_reforged.trades;

import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Finds the player's stacks that pay for a trade, for the mods that fill the payment slots by themselves. */
public final class PaymentSlots
{
    /** The first slot of the player's own inventory in a trade window. */
    private static final int PLAYER_START = 3;

    private PaymentSlots()
    {
    }

    /**
     * The slots that pay, the ones holding exactly what is shown before the ones holding a better enchanted book or
     * another item the trade takes.
     */
    public static List<Integer> find(ItemStack payment, Container window)
    {
        List<Integer> exact = new ArrayList<>();
        List<Integer> others = new ArrayList<>();
        for (int i = PLAYER_START; i < window.inventorySlots.size(); i++)
        {
            ItemStack given = window.inventorySlots.get(i).getStack();
            if (given.isEmpty() || !GoblinMerchantOffer.isMatching(given, payment))
            {
                continue;
            }
            (isExact(given, payment) ? exact : others).add(i);
        }
        exact.addAll(others);
        return exact;
    }

    public static boolean isExact(ItemStack given, ItemStack payment)
    {
        ItemStack shown = TradePayments.unmarked(payment);
        return ItemStack.areItemsEqual(given, shown) && ItemStack.areItemStackTagsEqual(given, shown);
    }
}
