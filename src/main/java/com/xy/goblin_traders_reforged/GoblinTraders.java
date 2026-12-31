package com.xy.goblin_traders_reforged;

import com.xy.goblin_traders_reforged.command.GoblinTradersCommand;
import com.xy.goblin_traders_reforged.core.ModStats;
import com.xy.goblin_traders_reforged.network.OffersMessage;
import com.xy.goblin_traders_reforged.proxy.CommonProxy;
import com.xy.goblin_traders_reforged.spawner.GoblinTraderSpawner;
import com.xy.goblin_traders_reforged.trades.TradeManager;
import com.xy.goblin_traders_reforged.util.Utils;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;

import java.io.File;

@Mod(modid = Constants.MOD_ID, name = Constants.MOD_NAME, acceptedMinecraftVersions = "[1.12.2]",
        dependencies = "required-after:mixinbooter@[8.0,)")
public class GoblinTraders
{
    @Mod.Instance(Constants.MOD_ID)
    public static GoblinTraders instance;

    @SidedProxy(clientSide = "com.xy.goblin_traders_reforged.proxy.ClientProxy", serverSide = "com.xy.goblin_traders_reforged.proxy.CommonProxy")
    public static CommonProxy PROXY;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event)
    {
        Config.init(event.getModConfigurationDirectory());
        TradeManager.instance().registerTrader(Utils.resource("goblin_trader"));
        TradeManager.instance().registerTrader(Utils.resource("vein_goblin_trader"));
        TradeManager.instance().setFolder(new File(event.getModConfigurationDirectory(), Constants.MOD_ID + "/trades"));
        OffersMessage.register();
        PROXY.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event)
    {
        ModStats.init();
        LootTableList.register(Utils.resource("entities/goblin_trader"));
        LootTableList.register(Utils.resource("entities/vein_goblin_trader"));
        GoblinTraderSpawner.init();
        PROXY.init(event);
    }

    /** The other mods have registered their ore dictionary names and run their scripts by now. */
    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event)
    {
        TradeManager.instance().load();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event)
    {
        event.registerServerCommand(new GoblinTradersCommand());
    }
}
