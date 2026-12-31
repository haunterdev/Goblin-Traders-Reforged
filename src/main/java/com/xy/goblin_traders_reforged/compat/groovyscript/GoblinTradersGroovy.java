package com.xy.goblin_traders_reforged.compat.groovyscript;

import com.cleanroommc.groovyscript.api.GroovyPlugin;
import com.cleanroommc.groovyscript.compat.mods.GroovyContainer;
import com.cleanroommc.groovyscript.compat.mods.GroovyPropertyContainer;
import com.xy.goblin_traders_reforged.Constants;

import java.util.Collection;
import java.util.Collections;

/** Found by GroovyScript, which makes the trades {@code mods.goblintraders.trades}. */
public class GoblinTradersGroovy implements GroovyPlugin
{
    @Override
    public String getModId()
    {
        return Constants.MOD_ID;
    }

    @Override
    public String getContainerName()
    {
        return Constants.MOD_NAME;
    }

    @Override
    public Collection<String> getAliases()
    {
        return Collections.singleton("goblintraders");
    }

    @Override
    public GroovyPropertyContainer createGroovyPropertyContainer()
    {
        return new Properties();
    }

    @Override
    public void onCompatLoaded(GroovyContainer<?> container)
    {
    }

    public static class Properties extends GroovyPropertyContainer
    {
        public final GroovyTrades trades = new GroovyTrades();
    }
}
