package com.xy.goblin_traders_reforged.client.renderer.entity.model;

import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * The goblin's model: head with ears and nose, body with a bag, arms and legs.
 */
@SideOnly(Side.CLIENT)
public class GoblinTraderModel extends ModelBase
{
    // ---- Top-level parts --------------------------------------------------
    public final ModelRenderer head;
    public final ModelRenderer hood;
    public final ModelRenderer body;
    public final ModelRenderer rightArm;
    public final ModelRenderer leftArm;
    public final ModelRenderer rightLeg;
    public final ModelRenderer leftLeg;

    // ---- Children ---------------------------------------------------------
    public final ModelRenderer nose;
    public final ModelRenderer rightEar;
    public final ModelRenderer leftEar;
    public final ModelRenderer bag;

    // ---- Animation fields (set by renderer before setRotationAngles) ------
    public float headTilt;
    public float armAngle;

    public GoblinTraderModel()
    {
        this.textureWidth = 46;
        this.textureHeight = 46;

        // --- Head -----------------------------------------------------------
        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-4.0F, -6.0F, -3.0F, 8, 6, 6);
        this.head.setRotationPoint(0.0F, 16.0F, 0.0F);

        // Right ear, child of head (flat "plane": width=0)
        this.rightEar = new ModelRenderer(this, 0, 8);
        this.rightEar.addBox(0.0F, -2.0F, 0.0F, 0, 4, 4);
        this.rightEar.setRotationPoint(-4.0F, -3.0F, 1.0F);
        this.rightEar.rotateAngleY = -0.785F; // ~45° back
        this.head.addChild(this.rightEar);

        // Left ear, child of head (flat "plane": width=0)
        this.leftEar = new ModelRenderer(this, 8, 8);
        this.leftEar.addBox(0.0F, -2.0F, 0.0F, 0, 4, 4);
        this.leftEar.setRotationPoint(4.0F, -3.0F, 1.0F);
        this.leftEar.rotateAngleY = 0.785F;
        this.head.addChild(this.leftEar);

        // Nose, child of head
        this.nose = new ModelRenderer(this, 22, 0);
        this.nose.addBox(-1.0F, 0.0F, -2.0F, 2, 4, 2);
        this.nose.setRotationPoint(0.0F, -3.0F, -3.0F);
        this.head.addChild(this.nose);

        // --- Body -----------------------------------------------------------
        this.body = new ModelRenderer(this, 12, 12);
        this.body.addBox(-2.0F, 0.0F, -2.0F, 4, 4, 4);
        this.body.setRotationPoint(0.0F, 16.0F, 0.0F);

        // Bag, child of body
        this.bag = new ModelRenderer(this, 0, 20);
        this.bag.addBox(-2.5F, -2.0F, 2.0F, 5, 7, 3);
        this.bag.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.body.addChild(this.bag);

        // --- Arms -----------------------------------------------------------
        this.rightArm = new ModelRenderer(this, 30, 0);
        this.rightArm.addBox(-1.0F, -1.0F, -1.0F, 2, 5, 2);
        this.rightArm.setRotationPoint(-3.0F, 17.0F, 0.0F);

        this.leftArm = new ModelRenderer(this, 38, 0);
        this.leftArm.addBox(-1.0F, -1.0F, -1.0F, 2, 5, 2);
        this.leftArm.setRotationPoint(3.0F, 17.0F, 0.0F);

        // --- Legs -----------------------------------------------------------
        this.rightLeg = new ModelRenderer(this, 26, 9);
        this.rightLeg.addBox(-1.0F, 0.0F, -1.5F, 2, 4, 3);
        this.rightLeg.setRotationPoint(-1.0F, 20.0F, 0.0F);

        this.leftLeg = new ModelRenderer(this, 36, 9);
        this.leftLeg.addBox(-1.0F, 0.0F, -1.5F, 2, 4, 3);
        this.leftLeg.setRotationPoint(1.0F, 20.0F, 0.0F);

        // --- Hood (same position as head, inflated by 0.5) ------------------
        this.hood = new ModelRenderer(this, 0, 32);
        this.hood.addBox(-4.0F, -6.0F, -3.0F, 8, 8, 6, 0.5F);
        this.hood.setRotationPoint(0.0F, 16.0F, 0.0F);
    }

    // ========================================================================
    //  Render
    // ========================================================================

    @Override
    public void render(Entity entityIn, float limbSwing, float limbSwingAmount,
                       float ageInTicks, float netHeadYaw, float headPitch, float scale)
    {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, scale, entityIn);

        // Render top-level parts; children (ears, nose, bag) render
        // automatically via addChild.
        this.head.render(scale);
        this.body.render(scale);
        this.rightArm.render(scale);
        this.leftArm.render(scale);
        this.rightLeg.render(scale);
        this.leftLeg.render(scale);
        this.hood.render(scale);
    }

    // ========================================================================
    //  Animation
    // ========================================================================

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount,
                                   float ageInTicks, float netHeadYaw, float headPitch,
                                   float scaleFactor, Entity entityIn)
    {
        if (!(entityIn instanceof AbstractGoblinEntity))
            return;

        AbstractGoblinEntity entity = (AbstractGoblinEntity) entityIn;

        // -- Rotate factor from horizontal speed (identical to 1.20.1) -------
        float rotateFactor = (float) (entity.motionX * entity.motionX + entity.motionY * entity.motionY
                + entity.motionZ * entity.motionZ);
        rotateFactor /= 0.2F;
        rotateFactor = rotateFactor * rotateFactor * rotateFactor;
        if (rotateFactor < 1.0F)
        {
            rotateFactor = 1.0F;
        }

        // -- Arm swing -------------------------------------------------------
        if (entity.getHeldItem(EnumHand.MAIN_HAND).isEmpty())
        {
            this.rightArm.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI)
                    * 2.0F * limbSwingAmount * 0.5F / rotateFactor;
            this.leftArm.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F)
                    * 2.0F * limbSwingAmount * 0.5F / rotateFactor;
        }
        else
        {
            this.rightArm.rotateAngleX = 0.0F;
            this.leftArm.rotateAngleX = 0.0F;
        }

        // Apply curious / holding-food arm angle (subtract to tilt arms up)
        this.rightArm.rotateAngleX -= (float) Math.toRadians(this.armAngle);
        this.leftArm.rotateAngleX -= (float) Math.toRadians(this.armAngle);
        this.rightArm.rotateAngleY = 0.0F;
        this.rightArm.rotateAngleZ = 0.0F;
        this.leftArm.rotateAngleY = 0.0F;
        this.leftArm.rotateAngleZ = 0.0F;

        // -- Leg swing -------------------------------------------------------
        this.rightLeg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F)
                * 1.4F * limbSwingAmount / rotateFactor;
        this.leftLeg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI)
                * 1.4F * limbSwingAmount / rotateFactor;

        // -- Head rotation: pitch, then yaw, then roll, taken apart into the model's angles --
        float halfPitch = (float) Math.toRadians(headPitch) * 0.5F;
        float halfYaw = (float) Math.toRadians(netHeadYaw) * 0.5F;
        float halfRoll = (float) Math.toRadians(this.headTilt) * 0.5F;
        double sinPitch = Math.sin(halfPitch), cosPitch = Math.cos(halfPitch);
        double sinYaw = Math.sin(halfYaw), cosYaw = Math.cos(halfYaw);
        double sinRoll = Math.sin(halfRoll), cosRoll = Math.cos(halfRoll);
        double w0 = cosPitch * cosYaw, x0 = sinPitch * cosYaw, y0 = cosPitch * sinYaw, z0 = sinPitch * sinYaw;
        double w = w0 * cosRoll - z0 * sinRoll;
        double x = x0 * cosRoll + y0 * sinRoll;
        double y = y0 * cosRoll - x0 * sinRoll;
        double z = z0 * cosRoll + w0 * sinRoll;
        this.head.rotateAngleX = (float) Math.asin(MathHelper.clamp(2.0D * (w * x + y * z), -1.0D, 1.0D));
        this.head.rotateAngleY = (float) Math.atan2(w * y - x * z, 0.5D - y * y - x * x);
        this.head.rotateAngleZ = (float) Math.atan2(w * z - x * y, 0.5D - z * z - x * x);

        // Hood follows head exactly (1.20.1: hood.copyFrom(head))
        this.hood.rotateAngleX = this.head.rotateAngleX;
        this.hood.rotateAngleY = this.head.rotateAngleY;
        this.hood.rotateAngleZ = this.head.rotateAngleZ;

        // -- Attack swing ----------------------------------------------------
        if (this.swingProgress > 0.0F)
        {
            ModelRenderer arm = this.rightArm;
            float progress = this.swingProgress;
            this.body.rotateAngleY = MathHelper.sin(
                    MathHelper.sqrt(progress) * ((float) Math.PI * 2)) * 0.2F;
            this.rightArm.rotateAngleY += this.body.rotateAngleY;
            this.leftArm.rotateAngleY += this.body.rotateAngleY;
            this.leftArm.rotateAngleX += this.body.rotateAngleY;

            progress = 1.0F - this.swingProgress;
            progress *= progress;
            progress *= progress;
            progress = 1.0F - progress;
            float f2 = MathHelper.sin(progress * (float) Math.PI);
            float f3 = MathHelper.sin(this.swingProgress * (float) Math.PI)
                    * -(this.head.rotateAngleX - 0.7F) * 0.75F;
            arm.rotateAngleX = (float) ((double) arm.rotateAngleX
                    - ((double) f2 * 1.2 + (double) f3));
            arm.rotateAngleY += this.body.rotateAngleY * 2.0F;
            arm.rotateAngleZ += MathHelper.sin(this.swingProgress * (float) Math.PI) * -0.4F;
        }

        // -- Sitting and eating pose - -------------------------------------------
        if (entity.isSitting() || entity.isHandActive())
        {
            this.rightLeg.rotateAngleX = (float) Math.toRadians(-90.0);
            this.rightLeg.rotateAngleY = (float) Math.toRadians(30.0);
            this.leftLeg.rotateAngleX = (float) Math.toRadians(-90.0);
            this.leftLeg.rotateAngleY = (float) Math.toRadians(-30.0);

            if (entity.isHandActive())
            {
                double rotateX = Math.toRadians(-90.0 + 5.0 * Math.sin(ageInTicks));
                this.rightArm.rotateAngleX = (float) rotateX;
                this.leftArm.rotateAngleX = (float) rotateX;
            }
        }
        else
        {
            this.rightLeg.rotateAngleY = 0.0F;
            this.leftLeg.rotateAngleY = 0.0F;
        }
    }

    /** Moves the held item to the goblin's small hand. */
    public void translateToHand(EnumHandSide side)
    {
        boolean right = side == EnumHandSide.RIGHT;
        (right ? this.rightArm : this.leftArm).postRender(0.0625F);
        GlStateManager.translate(right ? 0.235F : -0.235F, -0.15F, 0.25F);
        GlStateManager.scale(0.75F, 0.75F, 0.75F);
    }
}
