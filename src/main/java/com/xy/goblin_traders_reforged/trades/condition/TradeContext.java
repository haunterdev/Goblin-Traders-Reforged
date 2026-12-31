package com.xy.goblin_traders_reforged.trades.condition;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** The goblin and the player a trade is offered to. */
public final class TradeContext
{
    private final Entity goblin;
    private final EntityPlayer player;

    public TradeContext(Entity goblin, EntityPlayer player)
    {
        this.goblin = goblin;
        this.player = player;
    }

    public Entity getGoblin()
    {
        return this.goblin;
    }

    public EntityPlayer getPlayer()
    {
        return this.player;
    }

    /** The world the goblin is in. */
    public World getWorld()
    {
        return this.goblin.world;
    }

    /** Where the goblin stands. */
    public BlockPos getPos()
    {
        return new BlockPos(this.goblin);
    }
}
