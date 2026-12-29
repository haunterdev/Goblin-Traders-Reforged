package com.xy.goblin_traders_reforged.core;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import zone.rong.mixinbooter.IEarlyMixinLoader;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Hands the mixin config to MixinBooter before the game's own classes load. */
@IFMLLoadingPlugin.MCVersion("1.12.2")
public class GoblinTradersPlugin implements IFMLLoadingPlugin, IEarlyMixinLoader
{
    @Override
    public List<String> getMixinConfigs()
    {
        return Collections.singletonList("mixins.goblin_traders_reforged.json");
    }

    @Override
    public String[] getASMTransformerClass()
    {
        return new String[0];
    }

    @Nullable
    @Override
    public String getModContainerClass()
    {
        return null;
    }

    @Nullable
    @Override
    public String getSetupClass()
    {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data)
    {
    }

    @Nullable
    @Override
    public String getAccessTransformerClass()
    {
        return null;
    }
}
