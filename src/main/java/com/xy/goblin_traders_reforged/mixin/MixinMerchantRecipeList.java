package com.xy.goblin_traders_reforged.mixin;

import com.xy.goblin_traders_reforged.trades.GoblinMerchantOffer;
import com.xy.goblin_traders_reforged.trades.TradePayments;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipeList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The client has the trades as a vanilla list, and looks in it by itself for what the payment slots buy. */
@Mixin(MerchantRecipeList.class)
public abstract class MixinMerchantRecipeList
{
    @Inject(method = "areItemStacksExactlyEqual", at = @At("HEAD"), cancellable = true)
    private void goblin_traders_reforged$matchPayment(ItemStack given, ItemStack payment, CallbackInfoReturnable<Boolean> callback)
    {
        if (TradePayments.isMarked(payment))
        {
            callback.setReturnValue(GoblinMerchantOffer.isMatching(given, payment));
        }
    }
}
