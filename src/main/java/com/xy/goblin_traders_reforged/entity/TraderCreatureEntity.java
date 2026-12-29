package com.xy.goblin_traders_reforged.entity;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.INpc;
import net.minecraft.world.World;

/**
 * Base class for all goblin trader entities.
 * <p>
 * In 1.20.1 this extended {@code AgeableMob} and implemented {@code Merchant}.
 * In 1.12.2, goblins do not breed so {@code EntityCreature} is the correct base.
 * The {@code IMerchant} + {@code INpc} implementations live here for the vanilla
 * villager-GUI integration.
 */
public abstract class TraderCreatureEntity extends EntityCreature implements IMerchant, INpc
{
    public TraderCreatureEntity(World world)
    {
        super(world);
    }
}
