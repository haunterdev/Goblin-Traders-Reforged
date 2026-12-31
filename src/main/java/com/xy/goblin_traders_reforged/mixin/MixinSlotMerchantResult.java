package com.xy.goblin_traders_reforged.mixin;

import com.xy.goblin_traders_reforged.core.ModStats;
import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import com.xy.goblin_traders_reforged.trades.GoblinMerchantOffer;
import net.minecraft.entity.IMerchant;
import net.minecraft.inventory.SlotMerchantResult;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatBase;
import net.minecraft.village.MerchantRecipe;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Counts a trade with a goblin as one, and not as a trade with a villager, and pays for it by the goblin's own rule. */
@Mixin(SlotMerchantResult.class)
public abstract class MixinSlotMerchantResult
{
    @Shadow
    @Final
    private IMerchant merchant;

    @ModifyArg(method = "onTake", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;addStat(Lnet/minecraft/stats/StatBase;)V"))
    private StatBase goblin_traders_reforged$countTrade(StatBase stat)
    {
        return this.merchant instanceof AbstractGoblinEntity ? ModStats.TRADE_WITH_GOBLIN : stat;
    }

    /** Vanilla takes nothing for a payment that is not the very item asked for. */
    @Inject(method = "doTrade", at = @At("HEAD"), cancellable = true)
    private void goblin_traders_reforged$takePayment(MerchantRecipe trade, ItemStack primary, ItemStack secondary,
                                                     CallbackInfoReturnable<Boolean> callback)
    {
        if (trade instanceof GoblinMerchantOffer)
        {
            boolean paid = ((GoblinMerchantOffer) trade).satisfiedBy(primary, secondary);
            if (paid)
            {
                primary.shrink(trade.getItemToBuy().getCount());
                secondary.shrink(trade.getSecondItemToBuy().getCount());
            }
            callback.setReturnValue(paid);
        }
    }
}
