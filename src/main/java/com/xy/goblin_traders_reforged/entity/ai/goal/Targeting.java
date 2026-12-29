package com.xy.goblin_traders_reforged.entity.ai.goal;

import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Predicate;

/** The non-combat target test of 1.20.1: sneaking and invisible targets have to be closer to be noticed. */
final class Targeting
{
    private Targeting()
    {
    }

    @Nullable
    static <T extends EntityLivingBase> T nearest(List<? extends T> entities, AbstractGoblinEntity goblin, double range,
                                                  boolean needsSight, double y, Predicate<T> filter)
    {
        T nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (T entity : entities)
        {
            if (!filter.test(entity) || !canNotice(goblin, entity, range, needsSight))
            {
                continue;
            }
            double distance = entity.getDistanceSq(goblin.posX, y, goblin.posZ);
            if (distance < nearestDistance)
            {
                nearestDistance = distance;
                nearest = entity;
            }
        }
        return nearest;
    }

    private static boolean canNotice(AbstractGoblinEntity goblin, EntityLivingBase target, double range, boolean needsSight)
    {
        if (target == goblin || !target.isEntityAlive())
        {
            return false;
        }
        if (target instanceof EntityPlayer && ((EntityPlayer) target).isSpectator())
        {
            return false;
        }
        double noticed = Math.max(range * visibility(target), 2.0D);
        if (goblin.getDistanceSq(target.posX, target.posY, target.posZ) > noticed * noticed)
        {
            return false;
        }
        return !needsSight || goblin.getEntitySenses().canSee(target);
    }

    private static double visibility(EntityLivingBase target)
    {
        double visibility = 1.0D;
        if (target.isSneaking())
        {
            visibility *= 0.8D;
        }
        if (target.isInvisible())
        {
            int slots = 0;
            int worn = 0;
            for (ItemStack armour : target.getArmorInventoryList())
            {
                if (!armour.isEmpty())
                {
                    ++worn;
                }
                ++slots;
            }
            float cover = slots > 0 ? (float) worn / (float) slots : 0.0F;
            visibility *= 0.7D * Math.max(cover, 0.1F);
        }
        return visibility;
    }
}
