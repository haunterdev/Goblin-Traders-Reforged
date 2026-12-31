package com.xy.goblin_traders_reforged.proxy;

import com.xy.goblin_traders_reforged.Constants;
import com.xy.goblin_traders_reforged.client.renderer.entity.GoblinTraderRenderer;
import com.xy.goblin_traders_reforged.entity.GoblinTrader;
import com.xy.goblin_traders_reforged.entity.VeinGoblinTrader;
import com.xy.goblin_traders_reforged.mixin.IMixinContainerMerchant;
import net.minecraft.client.Minecraft;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.network.PacketBuffer;
import net.minecraft.village.MerchantRecipeList;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.IOException;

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

    /** Whatever screen is up, the trades belong to the window behind it. */
    @Override
    public void showOffers(int windowId, PacketBuffer offers)
    {
        Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.addScheduledTask(() ->
        {
            Container window = minecraft.player == null ? null : minecraft.player.openContainer;
            if (!(window instanceof ContainerMerchant) || window.windowId != windowId)
            {
                return;
            }
            try
            {
                ((IMixinContainerMerchant) window).goblin_traders_reforged$getMerchant().setRecipes(MerchantRecipeList.readFromBuf(offers));
            }
            catch (IOException | RuntimeException e)
            {
                Constants.LOG.error("Could not read the changed trades of a goblin", e);
            }
        });
    }
}
