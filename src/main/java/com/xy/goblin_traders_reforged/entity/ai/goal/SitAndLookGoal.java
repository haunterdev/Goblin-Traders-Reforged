package com.xy.goblin_traders_reforged.entity.ai.goal;

import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import javax.annotation.Nullable;
import java.util.List;

public class SitAndLookGoal extends GoblinGoal
{
    private static final int MIN_REST_TIME = 60;
    private static final int MAX_REST_TIME = 200;
    private static final double LOOK_RANGE = 8.0;

    private final AbstractGoblinEntity goblin;
    private int timeout;
    @Nullable
    private Entity focusAt;

    public SitAndLookGoal(AbstractGoblinEntity goblin)
    {
        this.goblin = goblin;
        this.setMutexBits(3); // MOVE (1) | LOOK (2)
    }

    @Override
    public boolean shouldExecute()
    {
        if (this.goblin.isSitting())
        {
            return false;
        }
        return this.goblin.getRNG().nextInt(200) == 0;
    }

    @Override
    public boolean shouldContinueExecuting()
    {
        return !this.goblin.isStunned() && this.goblin.isSitting() && this.timeout > 0;
    }

    @Override
    public void startExecuting()
    {
        super.startExecuting();
        this.goblin.setSitting(true);
        this.timeout = MIN_REST_TIME + this.goblin.getRNG().nextInt(MAX_REST_TIME - MIN_REST_TIME + 1);
    }

    @Override
    public void resetTask()
    {
        this.goblin.setSitting(false);
        this.goblin.setCurious(false);
        this.focusAt = null;
    }

    @Override
    protected void tick()
    {
        --this.timeout;
        if (this.focusAt != null)
        {
            if (!this.goblin.isCurious() && this.goblin.getRNG().nextFloat() < 0.05F)
            {
                this.goblin.setCurious(true);
            }
        }
        else if (this.goblin.isCurious())
        {
            this.goblin.setCurious(false);
        }
        this.updateFocusTarget();
    }

    @Override
    protected void look()
    {
        if (this.focusAt != null)
        {
            this.goblin.getLookHelper().setLookPosition(this.focusAt.posX,
                    this.focusAt.posY + this.focusAt.getEyeHeight(),
                    this.focusAt.posZ, 10.0F, 40.0F);
        }
    }

    private void updateFocusTarget()
    {
        if (this.focusAt == null)
        {
            if (this.goblin.getRNG().nextFloat() >= 0.05F)
            {
                return;
            }
            List<EntityLivingBase> entities = this.goblin.world.getEntitiesWithinAABB(EntityLivingBase.class,
                    this.goblin.getEntityBoundingBox().grow(LOOK_RANGE, 3.0D, LOOK_RANGE));
            this.focusAt = Targeting.nearest(entities, this.goblin, LOOK_RANGE, true,
                    this.goblin.posY + this.goblin.getEyeHeight(), entity -> true);
        }

        if (this.focusAt != null && (!this.focusAt.isEntityAlive()
                || this.focusAt.getDistanceSq(this.goblin.posX, this.goblin.posY, this.goblin.posZ) > 64.0D))
        {
            this.focusAt = null;
        }
    }
}
