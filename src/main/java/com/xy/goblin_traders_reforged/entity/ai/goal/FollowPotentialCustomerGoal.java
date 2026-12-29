package com.xy.goblin_traders_reforged.entity.ai.goal;

import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import net.minecraft.entity.player.EntityPlayer;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

public class FollowPotentialCustomerGoal extends GoblinGoal
{
    private static final int FOLLOW_TIME = 200;

    @Nullable
    private EntityPlayer potentialCustomer;
    private final AbstractGoblinEntity entity;
    private int coolDown;
    private int timeout = FOLLOW_TIME;

    public FollowPotentialCustomerGoal(AbstractGoblinEntity entity)
    {
        this.entity = entity;
        this.setMutexBits(3); // MOVE (1) | LOOK (2)
    }

    @Override
    public boolean shouldExecute()
    {
        if (this.entity.getCustomer() != null)
        {
            return false;
        }
        if (this.coolDown > 0)
        {
            --this.coolDown;
            return false;
        }
        if (this.entity.isStunned())
        {
            return false;
        }
        this.findCustomer();
        return this.potentialCustomer != null && this.potentialCustomer.isEntityAlive()
                && !this.entity.isPreviousCustomer(this.potentialCustomer);
    }

    @Override
    protected void tick()
    {
        if (this.entity.getDistance(this.potentialCustomer) >= 2.0D)
        {
            this.entity.getNavigator().tryMoveToEntityLiving(this.potentialCustomer, 0.4D);
        }
        --this.timeout;
    }

    @Override
    protected void look()
    {
        this.entity.getLookHelper().setLookPositionWithEntity(this.potentialCustomer, 20.0F, 10.0F);
    }

    @Override
    public boolean shouldContinueExecuting()
    {
        return this.potentialCustomer != null && this.potentialCustomer.isEntityAlive()
                && this.entity.getCustomer() == null
                && !this.entity.isPreviousCustomer(this.potentialCustomer)
                && this.entity.getDistance(this.potentialCustomer.posX, this.potentialCustomer.posY, this.potentialCustomer.posZ) <= 10.0D
                && this.timeout > 0 && !this.entity.getLeashed();
    }

    @Override
    public void resetTask()
    {
        this.entity.getNavigator().clearPath();
        this.potentialCustomer = null;
        this.timeout = FOLLOW_TIME;
        this.coolDown = FOLLOW_TIME;
    }

    private void findCustomer()
    {
        List<EntityPlayer> players = this.entity.world.getEntitiesWithinAABB(EntityPlayer.class,
                this.entity.getEntityBoundingBox().grow(10.0D),
                player -> !player.isSpectator());
        if (!players.isEmpty())
        {
            this.potentialCustomer = players.stream()
                    .min(Comparator.comparingDouble(player -> this.entity.getDistance(player.posX, player.posY, player.posZ)))
                    .orElse(null);
        }
    }
}
