package com.xy.goblin_traders_reforged.spawner;

public interface IGoblinData
{
    int getSpawnChance();

    int getSpawnDelay();

    int getSpawnInterval();

    int getDespawnDelay();

    int[] getSpawnDimensions();

    int getMinSpawnYLevel();

    int getMaxSpawnYLevel();

    int getRestockDelay();

    boolean canAttackBack();

    int getGruntNoiseInterval();
}
