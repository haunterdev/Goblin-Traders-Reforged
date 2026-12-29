package com.xy.goblin_traders_reforged.entity.ai.goal;

import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;

/** Watches the player it is trading with. */
public class LookAtCustomerGoal extends EntityAIWatchClosest
{
    private final AbstractGoblinEntity goblin;

    public LookAtCustomerGoal(AbstractGoblinEntity goblin)
    {
        super(goblin, EntityPlayer.class, 8.0F);
        this.goblin = goblin;
    }

    @Override
    public boolean shouldExecute()
    {
        if (this.goblin.getCustomer() != null)
        {
            this.closestEntity = this.goblin.getCustomer();
            return true;
        }
        return false;
    }
}
