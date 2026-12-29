package com.xy.goblin_traders_reforged.compat.bettertradingmenu;

import com.xy.goblin_traders_reforged.trades.PaymentSlots;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** Better Trading Menu picks a payment by its item alone. A certain book or potion has to be that book or potion. */
@Pseudo
@Mixin(targets = "io.bluebeaker.bettertradingmenu.BTMManager", remap = false)
public abstract class MixinBTMManager
{
    @Inject(method = "findItemInContainer", at = @At("RETURN"), cancellable = true)
    private static void goblin_traders_reforged$findPayment(ItemStack payment, Container window, CallbackInfoReturnable<List<Integer>> callback)
    {
        if (payment.hasTagCompound())
        {
            callback.setReturnValue(PaymentSlots.find(payment, window));
        }
    }
}
