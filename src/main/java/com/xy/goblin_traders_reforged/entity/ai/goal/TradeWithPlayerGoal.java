package com.xy.goblin_traders_reforged.entity.ai.goal;

import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;

public class TradeWithPlayerGoal extends EntityAIBase
{
    private final AbstractGoblinEntity entity;

    public TradeWithPlayerGoal(AbstractGoblinEntity entity)
    {
        this.entity = entity;
        this.setMutexBits(5); // JUMP (4) | MOVE (1)
    }

    @Override
    public boolean shouldExecute()
    {
        if (!this.entity.isEntityAlive())
        {
            return false;
        }
        if (this.entity.isInWater())
        {
            return false;
        }
        if (!this.entity.onGround)
        {
            return false;
        }
        if (this.entity.velocityChanged)
        {
            return false;
        }
        EntityPlayer player = this.entity.getCustomer();
        if (player == null)
        {
            return false;
        }
        if (this.entity.getDistanceSq(player) > 16.0D)
        {
            return false;
        }
        return player.openContainer != null;
    }

    @Override
    public void startExecuting()
    {
        this.entity.getNavigator().clearPath();
    }

    @Override
    public void resetTask()
    {
        this.entity.setCustomer(null);
    }
}
