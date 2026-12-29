package com.xy.goblin_traders_reforged.entity.ai.goal;

import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;

/** Eats the favourite food: soon when it holds some, now and then when it is hurt. */
public class EatFavouriteFoodGoal extends EntityAIBase
{
    private final AbstractGoblinEntity goblin;

    public EatFavouriteFoodGoal(AbstractGoblinEntity goblin)
    {
        this.goblin = goblin;
        this.setMutexBits(3); // MOVE (1) | LOOK (2)
    }

    @Override
    public boolean shouldExecute()
    {
        ItemStack heldItem = this.goblin.getHeldItem(EnumHand.MAIN_HAND);
        if (!heldItem.isEmpty() && heldItem.getItem() == this.goblin.getFavouriteFood().getItem())
        {
            return this.goblin.getRNG().nextInt(40) == 0 && !this.goblin.isStunned();
        }
        return this.goblin.getHealth() < this.goblin.getMaxHealth()
                && this.goblin.getRNG().nextInt(100) == 0 && !this.goblin.isStunned();
    }

    @Override
    public boolean shouldContinueExecuting()
    {
        return this.goblin.isHandActive();
    }

    @Override
    public void startExecuting()
    {
        this.goblin.setHeldItem(EnumHand.MAIN_HAND, this.goblin.getFavouriteFood().copy());
        this.goblin.setActiveHand(EnumHand.MAIN_HAND);
    }

    @Override
    public void resetTask()
    {
        this.goblin.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
        this.goblin.playSound(SoundEvents.ENTITY_PLAYER_BURP, 1.0F, this.goblin.getRNG().nextFloat() * 0.2F + 0.9F);
    }
}
