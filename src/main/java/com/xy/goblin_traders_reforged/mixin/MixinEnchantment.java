package com.xy.goblin_traders_reforged.mixin;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.util.text.TextFormatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Writes enchantments above their usual top level in light purple. */
@Mixin(Enchantment.class)
public abstract class MixinEnchantment
{
    @Shadow
    public abstract int getMaxLevel();

    @Shadow
    public abstract boolean isCurse();

    @Inject(method = "getTranslatedName", at = @At("RETURN"), cancellable = true)
    private void goblin_traders_reforged$colourName(int level, CallbackInfoReturnable<String> cir)
    {
        if (level > this.getMaxLevel() && !this.isCurse())
        {
            cir.setReturnValue(TextFormatting.LIGHT_PURPLE + cir.getReturnValue());
        }
    }
}
