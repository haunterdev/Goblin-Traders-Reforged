package com.xy.goblin_traders_reforged.entity.ai.goal;

import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

/** Walks to a dropped favourite food it can reach and picks one up. */
public class FindFavouriteFoodGoal extends GoblinGoal
{
    @Nullable
    private EntityItem targetItem;
    private final AbstractGoblinEntity goblin;

    public FindFavouriteFoodGoal(AbstractGoblinEntity goblin)
    {
        this.goblin = goblin;
        this.setMutexBits(3); // MOVE (1) | LOOK (2)
    }

    @Override
    public boolean shouldExecute()
    {
        this.findFavouriteFood();
        if (this.targetItem == null || !this.targetItem.isEntityAlive())
        {
            return false;
        }
        if (!this.reaches(this.goblin.getNavigator().getPathToEntityLiving(this.targetItem)))
        {
            return false;
        }
        return !this.goblin.isStunned();
    }

    /** A 1.12.2 path that falls short still comes back as a path, so its last point is checked. */
    private boolean reaches(@Nullable Path path)
    {
        PathPoint end = path != null ? path.getFinalPathPoint() : null;
        if (end == null)
        {
            return false;
        }
        BlockPos item = new BlockPos(this.targetItem);
        return end.x == item.getX() && end.z == item.getZ() && Math.abs(end.y - item.getY()) <= 1;
    }

    @Override
    protected void tick()
    {
        if (this.goblin.isStunned())
        {
            return;
        }

        this.goblin.getNavigator().clearPath();
        Path path = this.goblin.getNavigator().getPathToEntityLiving(this.targetItem);
        if (path != null)
        {
            this.goblin.getNavigator().setPath(path, 0.4D);
        }

        if (this.goblin.getDistance(this.targetItem) <= 1.0D && this.targetItem.isEntityAlive())
        {
            this.targetItem.setDead();
            this.goblin.world.playSound(null, this.targetItem.posX, this.targetItem.posY, this.targetItem.posZ,
                    SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.NEUTRAL, 1.0F, 0.75F);
            this.goblin.setHeldItem(EnumHand.MAIN_HAND, this.goblin.getFavouriteFood().copy());
        }
    }

    @Override
    protected void look()
    {
        if (!this.goblin.isStunned())
        {
            this.goblin.getLookHelper().setLookPositionWithEntity(this.targetItem, 10.0F, 10.0F);
        }
    }

    @Override
    public boolean shouldContinueExecuting()
    {
        return this.targetItem.isEntityAlive()
                && this.goblin.getNavigator().getPathToEntityLiving(this.targetItem) != null
                && this.goblin.getHeldItem(EnumHand.MAIN_HAND).isEmpty();
    }

    private void findFavouriteFood()
    {
        ItemStack favourite = this.goblin.getFavouriteFood();
        List<EntityItem> items = this.goblin.world.getEntitiesWithinAABB(EntityItem.class,
                this.goblin.getEntityBoundingBox().grow(10.0D),
                item -> item.getItem().getItem() == favourite.getItem());
        if (!items.isEmpty())
        {
            this.targetItem = items.stream().min(Comparator.comparing(this.goblin::getDistance)).get();
        }
    }
}
