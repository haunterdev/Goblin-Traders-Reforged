package com.xy.goblin_traders_reforged.core;

import com.xy.goblin_traders_reforged.Constants;
import com.xy.goblin_traders_reforged.entity.GoblinTrader;
import com.xy.goblin_traders_reforged.entity.VeinGoblinTrader;
import com.xy.goblin_traders_reforged.util.Utils;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID)
public class ModEntities
{
    @SubscribeEvent
    public static void registerEntities(RegistryEvent.Register<EntityEntry> event)
    {
        // @formatter:off
        EntityEntry goblinTrader = EntityEntryBuilder.create()
                .entity(GoblinTrader.class)
                .id(Utils.resource("goblin_trader"), 0)
                .name(Constants.MOD_ID + ".goblin_trader")
                .tracker(80, 3, true)
                .egg(5089092, 3239773)
                .build();
        EntityEntry veinGoblinTrader = EntityEntryBuilder.create()
                .entity(VeinGoblinTrader.class)
                .id(Utils.resource("vein_goblin_trader"), 1)
                .name(Constants.MOD_ID + ".vein_goblin_trader")
                .tracker(80, 3, true)
                .egg(15964206, 16014111)
                .build();
        // @formatter:on
        event.getRegistry().register(goblinTrader);
        event.getRegistry().register(veinGoblinTrader);
    }
}
