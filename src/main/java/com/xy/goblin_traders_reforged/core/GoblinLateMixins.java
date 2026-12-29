package com.xy.goblin_traders_reforged.core;

import net.minecraftforge.fml.common.Loader;
import zone.rong.mixinbooter.ILateMixinLoader;

import java.util.ArrayList;
import java.util.List;

/** Queues the mixins into other trading mods, each only when its mod is installed. */
public class GoblinLateMixins implements ILateMixinLoader
{
    private static final String[] MODS = {"bettertradingmenu", "villagerbackport"};

    @Override
    public List<String> getMixinConfigs()
    {
        List<String> configs = new ArrayList<>();
        for (String mod : MODS)
        {
            if (Loader.isModLoaded(mod))
            {
                configs.add("mixins.goblin_traders_reforged." + mod + ".json");
            }
        }
        return configs;
    }
}
