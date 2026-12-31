package com.xy.goblin_traders_reforged.trades.condition;

/** Decides whether a goblin offers a trade to a player at this moment. */
@FunctionalInterface
public interface TradeCondition
{
    boolean test(TradeContext context);
}
