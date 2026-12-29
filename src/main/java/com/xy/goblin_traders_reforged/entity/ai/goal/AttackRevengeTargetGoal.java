package com.xy.goblin_traders_reforged.entity.ai.goal;

import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;

/** Runs up to whoever hit the goblin and hits back once. */
public class AttackRevengeTargetGoal extends GoblinGoal
{
    private final AbstractGoblinEntity entity;

    public AttackRevengeTargetGoal(AbstractGoblinEntity entity)
    {
        this.entity = entity;
        this.setMutexBits(3); // MOVE (1) | LOOK (2)
    }

    @Override
    public boolean shouldExecute()
    {
        EntityLivingBase revengeTarget = this.entity.getRevengeTarget();
        return this.entity.canAttackBack() && revengeTarget != null && revengeTarget.isEntityAlive()
                && this.entity.getDistance(revengeTarget) <= 10.0F
                && (!(revengeTarget instanceof EntityPlayer) || !((EntityPlayer) revengeTarget).isCreative());
    }

    @Override
    protected void tick()
    {
        EntityLivingBase revengeTarget = this.entity.getRevengeTarget();
        if (this.canReact(revengeTarget))
        {
            if (this.entity.getDistance(revengeTarget) >= 1.5D)
            {
                this.entity.getNavigator().tryMoveToEntityLiving(revengeTarget, 0.5D);
            }
            else
            {
                revengeTarget.attackEntityFrom(DamageSource.causeMobDamage(this.entity), 1.0F);
                this.entity.swingArm(EnumHand.MAIN_HAND);
                this.entity.setRevengeTarget(null);
            }
        }
    }

    @Override
    protected void look()
    {
        EntityLivingBase revengeTarget = this.entity.getRevengeTarget();
        if (this.canReact(revengeTarget))
        {
            this.entity.getLookHelper().setLookPositionWithEntity(revengeTarget, 10.0F, 10.0F);
        }
    }

    private boolean canReact(EntityLivingBase revengeTarget)
    {
        return revengeTarget != null && this.entity.getCustomer() == null && !this.entity.isStunned();
    }

    @Override
    public boolean shouldContinueExecuting()
    {
        EntityLivingBase revengeTarget = this.entity.getRevengeTarget();
        return revengeTarget != null && revengeTarget.isEntityAlive()
                && this.entity.getDistance(revengeTarget) <= 10.0F
                && this.entity.getCustomer() == null;
    }

    @Override
    public void resetTask()
    {
        this.entity.setRevengeTarget(null);
    }
}
