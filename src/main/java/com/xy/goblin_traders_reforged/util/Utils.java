package com.xy.goblin_traders_reforged.util;

import com.xy.goblin_traders_reforged.Constants;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.UUID;

public class Utils
{
    public static ResourceLocation resource(String path)
    {
        return new ResourceLocation(Constants.MOD_ID, path);
    }

    @Nullable
    public static UUID parseUuid(String value)
    {
        try
        {
            return UUID.fromString(value);
        }
        catch (IllegalArgumentException e)
        {
            return null;
        }
    }
}
