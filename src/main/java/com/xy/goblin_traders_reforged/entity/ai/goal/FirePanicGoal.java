package com.xy.goblin_traders_reforged.entity.ai.goal;

import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import javax.annotation.Nullable;

public class FirePanicGoal extends EntityAIBase
{
    private static final int HORIZONTAL_SEARCH_RANGE = 5;
    private static final int VERTICAL_SEARCH_RANGE = 2;

    private final AbstractGoblinEntity goblin;
    private final double speedModifier;
    private double randPosX;
    private double randPosY;
    private double randPosZ;

    public FirePanicGoal(AbstractGoblinEntity goblin, double speedModifier)
    {
        this.goblin = goblin;
        this.speedModifier = speedModifier;
        this.setMutexBits(1); // MOVE
    }

    @Override
    public boolean shouldExecute()
    {
        if (!this.goblin.isBurning() || this.goblin.isStunned())
        {
            return false;
        }
        BlockPos waterPos = this.findClosestWaterPos();
        if (waterPos != null)
        {
            this.randPosX = waterPos.getX();
            this.randPosY = waterPos.getY();
            this.randPosZ = waterPos.getZ();
            return true;
        }
        return this.findRandomPosition();
    }

    @Override
    public void startExecuting()
    {
        this.goblin.getNavigator().tryMoveToXYZ(this.randPosX, this.randPosY, this.randPosZ, this.speedModifier);
    }

    @Override
    public boolean shouldContinueExecuting()
    {
        return !this.goblin.getNavigator().noPath();
    }

    private boolean findRandomPosition()
    {
        Vec3d randomPos = RandomPositionGenerator.findRandomTarget(this.goblin, 5, 4);
        if (randomPos == null)
        {
            return false;
        }
        this.randPosX = randomPos.x;
        this.randPosY = randomPos.y;
        this.randPosZ = randomPos.z;
        return true;
    }

    @Nullable
    private BlockPos findClosestWaterPos()
    {
        BlockPos entityPos = new BlockPos(this.goblin);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        // Nearest first, by steps along the axes.
        for (int steps = 0; steps <= HORIZONTAL_SEARCH_RANGE * 2 + VERTICAL_SEARCH_RANGE; steps++)
        {
            int maxX = Math.min(HORIZONTAL_SEARCH_RANGE, steps);
            for (int x = -maxX; x <= maxX; x++)
            {
                int maxY = Math.min(VERTICAL_SEARCH_RANGE, steps - Math.abs(x));
                for (int y = -maxY; y <= maxY; y++)
                {
                    int z = steps - Math.abs(x) - Math.abs(y);
                    if (z > HORIZONTAL_SEARCH_RANGE)
                    {
                        continue;
                    }
                    if (this.isWater(pos.setPos(entityPos.getX() + x, entityPos.getY() + y, entityPos.getZ() + z))
                            || this.isWater(pos.setPos(entityPos.getX() + x, entityPos.getY() + y, entityPos.getZ() - z)))
                    {
                        return pos.toImmutable();
                    }
                }
            }
        }
        return null;
    }

    private boolean isWater(BlockPos pos)
    {
        return this.goblin.world.getBlockState(pos).getMaterial() == Material.WATER;
    }
}
