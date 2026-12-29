package com.xy.goblin_traders_reforged.entity;

import com.xy.goblin_traders_reforged.Config;
import com.xy.goblin_traders_reforged.trades.EntityTrades;
import com.xy.goblin_traders_reforged.trades.GoblinTrade;
import com.xy.goblin_traders_reforged.trades.IRaritySettings;
import com.xy.goblin_traders_reforged.trades.TradeManager;
import com.xy.goblin_traders_reforged.trades.TradeRarity;
import com.xy.goblin_traders_reforged.util.Utils;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class VeinGoblinTrader extends AbstractGoblinEntity
{
    private static final ResourceLocation TEXTURE =
            Utils.resource("textures/entity/vein_goblin_trader.png");
    private static final ResourceLocation TRADER_TYPE =
            Utils.resource("vein_goblin_trader");

    public VeinGoblinTrader(World world)
    {
        super(world);
        this.setSize(0.5F, 1.0F);
        this.isImmuneToFire = true;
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
        return new ItemStack(Items.CARROT);
    }

    @Override
    protected int getMaxRestockDelay()
    {
        return Config.ENTITIES.veinGoblinTrader.getRestockDelay();
    }

    @Override
    public boolean canAttackBack()
    {
        return Config.ENTITIES.veinGoblinTrader.canAttackBack();
    }

    @Override
    public int getTalkInterval()
    {
        return Config.ENTITIES.veinGoblinTrader.getGruntNoiseInterval();
    }

    // ========================================================================
    //  Per-tick, flame particles
    // ========================================================================

    @Override
    public void onLivingUpdate()
    {
        if (this.world.isRemote && this.ticksExisted % 2 == 0)
        {
            double x = this.posX - 0.5D + this.rand.nextDouble();
            double y = this.posY + 0.5D - 0.5D + this.rand.nextDouble();
            double z = this.posZ - 0.5D + this.rand.nextDouble();
            this.world.spawnParticle(EnumParticleTypes.FLAME,
                    x, y, z, 0.0D, 0.0D, 0.0D);
        }

        super.onLivingUpdate();
    }

    // ========================================================================
    //  Trade population
    // ========================================================================

    @Override
    protected void populateTradeData()
    {
        MerchantRecipeList offers = this.getRecipes(null);
        if (offers == null) return;

        EntityTrades entityTrades = TradeManager.instance().getTrades(TRADER_TYPE);
        if (entityTrades == null) return;

        Map<TradeRarity, List<GoblinTrade>> tradeMap = entityTrades.getTradeMap();
        for (TradeRarity rarity : TradeRarity.values())
        {
            IRaritySettings settings = Config.ENTITIES.veinGoblinTrader.trades.getSettings(rarity);
            if (settings.includeChance() <= 0.0D
                    || (settings.includeChance() < 1.0D
                        && this.rand.nextDouble() > settings.includeChance()))
            {
                continue;
            }

            List<GoblinTrade> trades = tradeMap.get(rarity);
            if (trades == null) continue;

            int min = Math.min(settings.getMinValue(), settings.getMaxValue());
            int max = Math.max(settings.getMinValue(), settings.getMaxValue());
            int count = min + this.rand.nextInt(max - min + 1);
            GoblinTrader.addTrades(offers, trades, count, rarity.shouldShuffle());
        }
    }
}
