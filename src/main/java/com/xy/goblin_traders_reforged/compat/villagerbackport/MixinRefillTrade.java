package com.xy.goblin_traders_reforged.compat.villagerbackport;

import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import com.xy.goblin_traders_reforged.mixin.IMixinContainerMerchant;
import com.xy.goblin_traders_reforged.trades.GoblinMerchantOffer;
import com.xy.goblin_traders_reforged.trades.PaymentSlots;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.inventory.InventoryMerchant;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets Village & Pillage Backport's trade screen pay a goblin with a better enchanted book than the one asked for. */
@Pseudo
@Mixin(targets = "com.exiledradio.villagerbackport.network.PacketRefillTrade$Handler", remap = false)
public abstract class MixinRefillTrade
{
    @Unique
    private static boolean goblin_traders_reforged$goblin;
    @Unique
    private static boolean goblin_traders_reforged$exact;

    @Inject(method = "refill", at = @At("HEAD"))
    private static void goblin_traders_reforged$whoTrades(EntityPlayerMP player, int index, boolean replace, CallbackInfo callback)
    {
        goblin_traders_reforged$exact = false;
        goblin_traders_reforged$goblin = player.openContainer instanceof ContainerMerchant
                && ((IMixinContainerMerchant) player.openContainer).goblin_traders_reforged$getMerchant() instanceof AbstractGoblinEntity;
    }

    /** With the very book on hand, a better one stays in the inventory. */
    @Inject(method = "load", at = @At("HEAD"))
    private static void goblin_traders_reforged$exactFirst(ContainerMerchant window, InventoryMerchant inventory, int slot, ItemStack wanted,
                                                 CallbackInfoReturnable<Boolean> callback)
    {
        goblin_traders_reforged$exact = goblin_traders_reforged$goblin && !wanted.isEmpty() && PaymentSlots.find(wanted, window).stream()
                .anyMatch(i -> PaymentSlots.isExact(window.getSlot(i).getStack(), wanted));
    }

    @Inject(method = "matches", at = @At("HEAD"), cancellable = true)
    private static void goblin_traders_reforged$goblinRule(ItemStack wanted, ItemStack candidate, CallbackInfoReturnable<Boolean> callback)
    {
        if (goblin_traders_reforged$goblin && wanted.hasTagCompound())
        {
            callback.setReturnValue(goblin_traders_reforged$exact ? PaymentSlots.isExact(candidate, wanted) : GoblinMerchantOffer.isMatching(candidate, wanted));
        }
    }
}
