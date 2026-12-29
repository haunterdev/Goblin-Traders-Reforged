package com.xy.goblin_traders_reforged.client.renderer.entity;

import com.xy.goblin_traders_reforged.client.renderer.entity.model.GoblinTraderModel;
import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class GoblinTraderRenderer extends RenderLiving<AbstractGoblinEntity>
{
    public GoblinTraderRenderer(RenderManager manager)
    {
        super(manager, new GoblinTraderModel(), 0.5F);
        this.addLayer(new LayerHeldItem(this)
        {
            @Override
            protected void translateToHand(EnumHandSide side)
            {
                ((GoblinTraderModel) this.livingEntityRenderer.getMainModel()).translateToHand(side);
            }
        });
    }

    @Override
    protected ResourceLocation getEntityTexture(AbstractGoblinEntity entity)
    {
        return entity.getTexture();
    }

    @Override
    protected void applyRotations(AbstractGoblinEntity entity, float ageInTicks, float rotationYaw, float partialTicks)
    {
        super.applyRotations(entity, ageInTicks, rotationYaw, partialTicks);
        GoblinTraderModel model = (GoblinTraderModel) this.mainModel;
        model.headTilt = entity.getHeadTilt(partialTicks);
        model.armAngle = entity.getArmAngle(partialTicks);
    }

    @Override
    public void doRender(AbstractGoblinEntity entity, double x, double y, double z, float entityYaw, float partialTicks)
    {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);

        // Sits on the ground
        if (entity.isHandActive() || entity.isSitting())
        {
            GlStateManager.translate(0.0F, -0.17F, 0.0F);
        }

        // Falls over, away from the hit
        if (entity.isStunned() && entity.isEntityAlive())
        {
            float progress = Math.min(10.0F, entity.getFallCounter() + partialTicks) / 10.0F;
            GlStateManager.rotate(-entity.getStunRotation(), 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(90.0F * progress, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(entity.getStunRotation(), 0.0F, 1.0F, 0.0F);
        }

        super.doRender(entity, 0.0D, 0.0D, 0.0D, 0.0F, partialTicks);
        GlStateManager.popMatrix();
    }
}
