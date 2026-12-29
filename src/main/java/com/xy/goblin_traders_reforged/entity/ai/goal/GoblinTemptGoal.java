package com.xy.goblin_traders_reforged.entity.ai.goal;

import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.EnumHand;

import javax.annotation.Nullable;

/** Follows a player who holds the favourite food, and gets curious once it stands in front of them. */
public class GoblinTemptGoal extends GoblinGoal
{
    private static final double TEMPT_RANGE = 10.0D;

    private final AbstractGoblinEntity goblin;
    private final double speedModifier;
    private final Ingredient temptItem;

    @Nullable
    private EntityPlayer temptingPlayer;
    /** Counted down in goal checks, one every second tick. */
    private int calmDown;

    // DROPPED: canScare. The original passes false and nothing else reads it.
    public GoblinTemptGoal(AbstractGoblinEntity goblin, double speedModifier, Ingredient ingredient)
    {
        this.goblin = goblin;
        this.speedModifier = speedModifier;
        this.temptItem = ingredient;
        this.setMutexBits(3); // MOVE (1) | LOOK (2)
    }

    @Override
    public boolean shouldExecute()
    {
        if (this.calmDown > 0)
        {
            --this.calmDown;
            return false;
        }
        this.temptingPlayer = Targeting.nearest(this.goblin.world.playerEntities, this.goblin, TEMPT_RANGE, false,
                this.goblin.posY, this::isTempting);
        return this.temptingPlayer != null && !this.goblin.getLeashed();
    }

    private boolean isTempting(EntityPlayer player)
    {
        return this.temptItem.apply(player.getHeldItem(EnumHand.MAIN_HAND))
                || this.temptItem.apply(player.getHeldItem(EnumHand.OFF_HAND));
    }

    @Override
    public boolean shouldContinueExecuting()
    {
        return this.shouldExecute() && this.goblin.getHeldItem(EnumHand.MAIN_HAND).isEmpty();
    }

    @Override
    protected void tick()
    {
        if (this.goblin.getDistanceSq(this.temptingPlayer) < 6.25D)
        {
            this.goblin.getNavigator().clearPath();
        }
        else
        {
            this.goblin.getNavigator().tryMoveToEntityLiving(this.temptingPlayer, this.speedModifier);
        }

        this.goblin.setCurious(this.goblin.getNavigator().noPath());
    }

    @Override
    protected void look()
    {
        this.goblin.getLookHelper().setLookPositionWithEntity(this.temptingPlayer, 110.0F,
                (float) this.goblin.getVerticalFaceSpeed());
    }

    @Override
    public void resetTask()
    {
        this.temptingPlayer = null;
        this.goblin.getNavigator().clearPath();
        this.calmDown = 50;
        this.goblin.setCurious(false);
    }
}
