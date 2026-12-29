package com.xy.goblin_traders_reforged.mixin;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.IInventory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Keeps enchantments above their usual top level when items are combined in an anvil. */
@Mixin(ContainerRepair.class)
public abstract class MixinContainerRepair
{
    @Shadow
    @Final
    private IInventory inputSlots;

    @ModifyArg(method = "updateRepairOutput", index = 1, at = @At(value = "INVOKE", remap = false,
            target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object goblin_traders_reforged$keepLevel(Object key, Object level)
    {
        Enchantment enchantment = (Enchantment) key;
        int left = EnchantmentHelper.getEnchantments(this.inputSlots.getStackInSlot(0)).getOrDefault(enchantment, 0);
        int right = EnchantmentHelper.getEnchantments(this.inputSlots.getStackInSlot(1)).getOrDefault(enchantment, 0);
        return left == right && left < enchantment.getMaxLevel() ? right + 1 : Math.max(left, right);
    }
}
