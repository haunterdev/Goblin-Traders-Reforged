package com.xy.goblin_traders_reforged.core;

import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatBasic;
import net.minecraft.util.text.TextComponentTranslation;

/**
 * Custom stats for Goblin Traders.
 * <p>1.12.2 note: StatBase does not implement IForgeRegistryEntry, so it cannot be
 * registered via {@code RegistryEvent.Register<StatBase>}. Stats are registered
 * through vanilla {@link StatBase#registerStat()} instead, called here in a static
 * initializer. The stat is registered when this class is first loaded.
 */
public class ModStats
{
    public static final StatBase TRADE_WITH_GOBLIN;

    static
    {
        TRADE_WITH_GOBLIN = new StatBasic(
                "stat.goblin_traders_reforged.trade_with_goblin",
                new TextComponentTranslation("stat.goblin_traders_reforged.trade_with_goblin")
        ).initIndependentStat().registerStat();
    }

    /** Loads this class, which registers the stat. */
    public static void init()
    {
    }
}
