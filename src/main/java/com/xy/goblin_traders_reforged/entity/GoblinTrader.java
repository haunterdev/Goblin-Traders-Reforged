package com.xy.goblin_traders_reforged.entity;

import com.xy.goblin_traders_reforged.Config;
import com.xy.goblin_traders_reforged.trades.IRaritySettings;
import com.xy.goblin_traders_reforged.trades.TradeRarity;
import com.xy.goblin_traders_reforged.util.Utils;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class GoblinTrader extends AbstractGoblinEntity
{
    private static final ResourceLocation TEXTURE =
            Utils.resource("textures/entity/goblin_trader.png");
    private static final ResourceLocation TRADER_TYPE =
            Utils.resource("goblin_trader");

    public GoblinTrader(World world)
    {
        super(world);
        this.setSize(0.5F, 1.0F);
    }

    // ========================================================================
    //  AbstractGoblinEntity overrides
    // ========================================================================

    @Override
    public ResourceLocation getTexture()
    {
        return TEXTURE;
    }

    @Nullable
    @Override
    public ResourceLocation getTraderType()
    {
        return TRADER_TYPE;
    }

    @Override
    public ItemStack getFavouriteFood()
    {
        return new ItemStack(Items.APPLE);
    }

    @Override
    protected int getMaxRestockDelay()
    {
        return Config.ENTITIES.goblinTrader.getRestockDelay();
    }

    @Override
    public boolean canAttackBack()
    {
        return Config.ENTITIES.goblinTrader.canAttackBack();
    }

    @Override
    public int getTalkInterval()
    {
        return Config.ENTITIES.goblinTrader.getGruntNoiseInterval();
    }

    // ========================================================================
    //  Trade population
    // ========================================================================

    @Override
    protected IRaritySettings getRaritySettings(TradeRarity rarity)
    {
        return Config.ENTITIES.goblinTrader.trades.getSettings(rarity);
    }
}
