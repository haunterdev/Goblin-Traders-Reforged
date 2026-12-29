package com.xy.goblin_traders_reforged.proxy;

import com.xy.goblin_traders_reforged.client.renderer.entity.GoblinTraderRenderer;
import com.xy.goblin_traders_reforged.entity.GoblinTrader;
import com.xy.goblin_traders_reforged.entity.VeinGoblinTrader;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy
{
    /** Renderer factories are read once, right after this phase. */
    @Override
    public void preInit(FMLPreInitializationEvent event)
    {
        super.preInit(event);
        RenderingRegistry.registerEntityRenderingHandler(GoblinTrader.class, GoblinTraderRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(VeinGoblinTrader.class, GoblinTraderRenderer::new);
    }
}
