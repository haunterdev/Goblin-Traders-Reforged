package com.xy.goblin_traders_reforged.client;

import com.xy.goblin_traders_reforged.Constants;
import com.xy.goblin_traders_reforged.trades.PlayerOffers;
import com.xy.goblin_traders_reforged.trades.TradePayments;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.List;

/** Tells the player in the trade screen which other items pay for a trade, and why a trade is locked. */
@Mod.EventBusSubscriber(value = Side.CLIENT, modid = Constants.MOD_ID)
public final class TradeTooltips
{
    private static final String KEY = "tooltip.goblin_traders_reforged.";

    private TradeTooltips()
    {
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event)
    {
        ItemStack stack = event.getItemStack();
        if (!stack.hasTagCompound())
        {
            return;
        }

        List<String> lines = new ArrayList<>();
        if (TradePayments.isMarked(stack) && !TradePayments.takesBetterBook(stack))
        {
            lines.add(TextFormatting.GRAY + (TradePayments.takesAnyData(stack) ? I18n.format(KEY + "any_data")
                    : I18n.format(KEY + "any_ore", TradePayments.getOre(stack))));
        }
        if (stack.getTagCompound().hasKey(PlayerOffers.LOCKED_TAG, 8))
        {
            lines.add(TextFormatting.RED + I18n.format(KEY + "locked"));
            String text = stack.getTagCompound().getString(PlayerOffers.LOCKED_TAG);
            if (!text.isEmpty())
            {
                for (String line : (I18n.hasKey(text) ? I18n.format(text) : text).split("\n"))
                {
                    lines.add(TextFormatting.GRAY + line);
                }
            }
        }
        event.getToolTip().addAll(Math.min(1, event.getToolTip().size()), lines);
    }
}
