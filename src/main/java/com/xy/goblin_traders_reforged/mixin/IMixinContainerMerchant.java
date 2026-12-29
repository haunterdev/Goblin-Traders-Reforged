package com.xy.goblin_traders_reforged.mixin;

import net.minecraft.entity.IMerchant;
import net.minecraft.inventory.ContainerMerchant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads who is trading behind a trade window. */
@Mixin(ContainerMerchant.class)
public interface IMixinContainerMerchant
{
    @Accessor("merchant")
    IMerchant goblin_traders_reforged$getMerchant();
}
