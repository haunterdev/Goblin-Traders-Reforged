package com.xy.goblin_traders_reforged.entity;

import net.minecraft.entity.EntityBodyHelper;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.math.MathHelper;

/**
 * Custom body-rotation helper for AbstractGoblinEntity.
 * <p>
 * When the goblin is sitting, the body rotation is locked so it does not
 * constantly face the player. The head-rotation limit is 90° (vanilla uses
 * 75° for most mobs, widened here so the goblin has more expressive range).
 */
public class GoblinRotationControl extends EntityBodyHelper
{
    private static final float HEAD_ROT_LIMIT = 90.0F;

    private final AbstractGoblinEntity goblin;
    private int rotationTickCounter;
    private float prevRenderYawHead;

    public GoblinRotationControl(AbstractGoblinEntity goblin)
    {
        super(goblin);
        this.goblin = goblin;
    }

    @Override
    public void updateRenderAngles()
    {
        if (!this.goblin.isSitting())
        {
            this.updateStanding();
            return;
        }

        // When sitting, only allow head rotation within the limit, body stays.
        if (Math.abs(this.goblin.rotationYawHead - this.goblin.renderYawOffset) > HEAD_ROT_LIMIT)
        {
            this.goblin.renderYawOffset = computeAngleWithBound(
                    this.goblin.rotationYawHead,
                    this.goblin.renderYawOffset,
                    HEAD_ROT_LIMIT);
        }
    }

    /**
     * Clamps the difference between two angles so it does not exceed
     * {@code angleMax}. Copied from EntityBodyHelper.computeAngleWithBound.
     */
    /** The vanilla body helper with the goblin's 90 degree neck; vanilla has its 75 written in. */
    private void updateStanding()
    {
        double motionX = this.goblin.posX - this.goblin.prevPosX;
        double motionZ = this.goblin.posZ - this.goblin.prevPosZ;
        if (motionX * motionX + motionZ * motionZ > 2.500000277905201E-7D)
        {
            this.goblin.renderYawOffset = this.goblin.rotationYaw;
            this.goblin.rotationYawHead = computeAngleWithBound(this.goblin.renderYawOffset,
                    this.goblin.rotationYawHead, HEAD_ROT_LIMIT);
            this.prevRenderYawHead = this.goblin.rotationYawHead;
            this.rotationTickCounter = 0;
            return;
        }

        if (!this.goblin.getPassengers().isEmpty() && this.goblin.getPassengers().get(0) instanceof EntityLiving)
        {
            return;
        }

        float limit = HEAD_ROT_LIMIT;
        if (Math.abs(this.goblin.rotationYawHead - this.prevRenderYawHead) > 15.0F)
        {
            this.rotationTickCounter = 0;
            this.prevRenderYawHead = this.goblin.rotationYawHead;
        }
        else if (++this.rotationTickCounter > 10)
        {
            limit = Math.max(1.0F - (float) (this.rotationTickCounter - 10) / 10.0F, 0.0F) * HEAD_ROT_LIMIT;
        }
        this.goblin.renderYawOffset = computeAngleWithBound(this.goblin.rotationYawHead, this.goblin.renderYawOffset, limit);
    }

    private float computeAngleWithBound(float target, float current, float angleMax)
    {
        float f = MathHelper.wrapDegrees(target - current);

        if (f < -angleMax)
        {
            f = -angleMax;
        }

        if (f >= angleMax)
        {
            f = angleMax;
        }

        return target - f;
    }
}
