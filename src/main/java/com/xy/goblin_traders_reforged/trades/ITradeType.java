package com.xy.goblin_traders_reforged.trades;

import com.google.gson.JsonObject;

public interface ITradeType<T>
{
    T createVillagerTrade();

    JsonObject serialize();
}
