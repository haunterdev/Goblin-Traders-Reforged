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
    protected void populateTradeData()
    {
        MerchantRecipeList offers = this.getRecipes(null);
        if (offers == null) return;

        EntityTrades entityTrades = TradeManager.instance().getTrades(TRADER_TYPE);
        if (entityTrades == null) return;

        Map<TradeRarity, List<GoblinTrade>> tradeMap = entityTrades.getTradeMap();
        for (TradeRarity rarity : TradeRarity.values())
        {
            IRaritySettings settings = Config.ENTITIES.goblinTrader.trades.getSettings(rarity);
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
            addTrades(offers, trades, count, rarity.shouldShuffle());
        }
    }

    /**
     * Shared helper: picks up to {@code max} trades from the list, optionally
     * shuffling the indices first, and adds the resulting
     * {@link MerchantRecipe}s to {@code offers}.
     */
    static void addTrades(MerchantRecipeList offers,
                          @Nullable List<GoblinTrade> trades,
                          int max, boolean shuffle)
    {
        if (trades == null || trades.isEmpty()) return;

        List<Integer> indices = IntStream.range(0, trades.size())
                .boxed().collect(Collectors.toList());
        if (shuffle)
        {
            Collections.shuffle(indices);
        }
        indices = indices.subList(0, Math.min(trades.size(), max));

        for (Integer index : indices)
        {
            GoblinTrade trade = trades.get(index);
            if (trade == null) continue;
            MerchantRecipe recipe = trade.toMerchantRecipe();
            if (recipe != null)
            {
                offers.add(recipe);
            }
        }
    }
}
