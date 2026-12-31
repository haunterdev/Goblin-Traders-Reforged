package com.xy.goblin_traders_reforged.proxy;

import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class CommonProxy
{
    public void preInit(FMLPreInitializationEvent event) {}

    public void init(FMLInitializationEvent event) {}

    /** Gives the open trade window a new list of trades. Only the client has windows. */
    public void showOffers(int windowId, PacketBuffer offers) {}
}
