package com.xy.goblin_traders_reforged.mixin;

import com.xy.goblin_traders_reforged.core.ModStats;
import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import net.minecraft.entity.IMerchant;
import net.minecraft.inventory.SlotMerchantResult;
import net.minecraft.stats.StatBase;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Counts a trade with a goblin as one, and not as a trade with a villager. */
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
}
