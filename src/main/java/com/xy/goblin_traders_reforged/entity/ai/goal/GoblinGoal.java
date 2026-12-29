package com.xy.goblin_traders_reforged.entity.ai.goal;

import net.minecraft.entity.ai.EntityAIBase;

/**
 * A goal that does its work every second tick, which is the pace the original's goals run at, so timers and per-tick
 * chances keep their length. The 1.12.2 look helper forgets its target every tick, so {@link #look()} runs on all of
 * them.
 */
public abstract class GoblinGoal extends EntityAIBase
{
    private boolean offTick;

    @Override
    public void startExecuting()
    {
        this.offTick = false;
    }

    @Override
    public final void updateTask()
    {
        if (!this.offTick)
        {
            this.tick();
        }
        this.offTick = !this.offTick;
        this.look();
    }

    /** The goal's work, every second tick. */
    protected abstract void tick();

    /** Points the head at the goal's target, every tick. */
    protected void look()
    {
    }
}
