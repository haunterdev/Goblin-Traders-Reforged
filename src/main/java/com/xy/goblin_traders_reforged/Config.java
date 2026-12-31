package com.xy.goblin_traders_reforged;

import com.xy.goblin_traders_reforged.spawner.IGoblinData;
import com.xy.goblin_traders_reforged.trades.IRaritySettings;
import com.xy.goblin_traders_reforged.trades.TradeRarity;
import net.minecraftforge.common.config.Configuration;

import java.io.File;

/**
 * Raw-Forge reimplementation of the MrCrayfish Framework config used by the
 * 1.20.1 mod. Same access shape: {@code Config.ENTITIES.goblinTrader.getRestockDelay()},
 * {@code Config.ENTITIES.goblinTrader.trades.getSettings(rarity)}, etc.
 *
 * <p>Y-level defaults are clamped to the 1.12.2 world range (0-255); the modern
 * -64 floor does not exist here.
 */
public final class Config
{
    public static final Entities ENTITIES = new Entities();

    private static Configuration config;

    public static void init(File configDir)
    {
        config = new Configuration(new File(configDir, Constants.MOD_ID + ".cfg"));
        load();
    }

    public static void load()
    {
        if(config == null)
        {
            return;
        }
        ENTITIES.preventDespawnIfNamed = config.getBoolean("preventDespawnIfNamed", "entities", true,
            "If true, prevents the trader from despawning if named");
        ENTITIES.goblinTrader.load("goblinTrader");
        ENTITIES.veinGoblinTrader.load("veinGoblinTrader");
        if(config.hasChanged())
        {
            config.save();
        }
    }

    public static class Entities
    {
        public final Goblin goblinTrader = new Goblin(0, 25, 12000, 24000, 24000, 0, 50);
        public final Goblin veinGoblinTrader = new Goblin(-1, 25, 12000, 24000, 24000, 0, 128);
        public boolean preventDespawnIfNamed = true;

        private Entities() {}
    }

    public static class Goblin implements IGoblinData
    {
        private final int defSpawnChance, defSpawnInterval, defSpawnDelay, defDespawnDelay, defMinY, defMaxY;

        private final int defDimension;

        private int[] spawnDimensions;
        private int spawnChance, spawnInterval, spawnDelay, despawnDelay, minSpawnYLevel, maxSpawnYLevel;
        private int restockDelay = 48000;
        private boolean canAttackBack = true;
        private int gruntNoiseInterval = 80;
        public final Trades trades = new Trades();

        private Goblin(int dimension, int spawnChance, int spawnInterval, int spawnDelay, int despawnDelay, int minLevel, int maxLevel)
        {
            this.defDimension = dimension;
            this.spawnDimensions = new int[] {dimension};
            this.defSpawnChance = this.spawnChance = spawnChance;
            this.defSpawnInterval = this.spawnInterval = spawnInterval;
            this.defSpawnDelay = this.spawnDelay = spawnDelay;
            this.defDespawnDelay = this.despawnDelay = despawnDelay;
            this.defMinY = this.minSpawnYLevel = minLevel;
            this.defMaxY = this.maxSpawnYLevel = maxLevel;
        }

        private void load(String category)
        {
            this.spawnChance = config.getInt("traderSpawnChance", category, this.defSpawnChance, 1, 100,
                "The chance out of one hundred that the trader will spawn in the over world");
            this.spawnInterval = config.getInt("spawnInterval", category, this.defSpawnInterval, 1, Integer.MAX_VALUE,
                "The amount of ticks to wait before trying to spawn a trader again if the spawn failed");
            this.spawnDelay = config.getInt("traderSpawnDelay", category, this.defSpawnDelay, 1, Integer.MAX_VALUE,
                "The amount of ticks before the trader will start spawning in a new world");
            this.despawnDelay = config.getInt("traderDespawnDelay", category, this.defDespawnDelay, 1, Integer.MAX_VALUE,
                "The amount of ticks before the trader will despawn");
            this.spawnDimensions = config.get(category, "spawnDimensions", new int[] {this.defDimension},
                "The ids of the dimensions the trader spawns in. Empty for none").getIntList();
            this.minSpawnYLevel = config.getInt("traderMinSpawnLevel", category, this.defMinY, 0, 255,
                "The minimum level the trader can spawn");
            this.maxSpawnYLevel = config.getInt("traderMaxSpawnLevel", category, this.defMaxY, 0, 255,
                "The maximum level the trader can spawn");
            this.restockDelay = config.getInt("restockDelay", category, 48000, -1, Integer.MAX_VALUE,
                "The amount of ticks before the trader will replenish it's trades. Set to -1 to disable restocking");
            this.canAttackBack = config.getBoolean("canAttackBack", category, true,
                "If true, the goblin will try to hit back a player or mob that hit them");
            this.gruntNoiseInterval = config.getInt("gruntNoiseInterval", category, 80, 1, 1000,
                "Goblins will make a grunt noise while walking around. Increase the interval if too frequent. Ticks.");
            this.trades.load(category + ".trades");
        }

        @Override public int getSpawnChance() { return this.spawnChance; }
        @Override public int getSpawnInterval() { return this.spawnInterval; }
        @Override public int getSpawnDelay() { return this.spawnDelay; }
        @Override public int getDespawnDelay() { return this.despawnDelay; }
        @Override public int[] getSpawnDimensions() { return this.spawnDimensions; }
        @Override public int getMinSpawnYLevel() { return this.minSpawnYLevel; }
        @Override public int getMaxSpawnYLevel() { return this.maxSpawnYLevel; }
        @Override public int getRestockDelay() { return this.restockDelay; }
        @Override public boolean canAttackBack() { return this.canAttackBack; }
        @Override public int getGruntNoiseInterval() { return this.gruntNoiseInterval; }

        public static class Trades
        {
            public final Trade common = new Trade(5, 8, 1.0);
            public final Trade uncommon = new Trade(3, 5, 1.0);
            public final Trade rare = new Trade(3, 4, 1.0);
            public final Trade epic = new Trade(0, 2, 1.0);
            public final Trade legendary = new Trade(1, 1, 0.75);

            private void load(String category)
            {
                this.common.load(category + ".common");
                this.uncommon.load(category + ".uncommon");
                this.rare.load(category + ".rare");
                this.epic.load(category + ".epic");
                this.legendary.load(category + ".legendary");
            }

            public IRaritySettings getSettings(TradeRarity rarity)
            {
                switch(rarity)
                {
                    case COMMON: return this.common;
                    case UNCOMMON: return this.uncommon;
                    case RARE: return this.rare;
                    case EPIC: return this.epic;
                    case LEGENDARY: return this.legendary;
                    default: throw new IllegalArgumentException("Unknown rarity: " + rarity);
                }
            }
        }

        public static class Trade implements IRaritySettings
        {
            private final int defMin, defMax;
            private final double defChance;
            private int minAmount, maxAmount;
            private double includeChance;

            private Trade(int min, int max, double includeChance)
            {
                this.defMin = this.minAmount = min;
                this.defMax = this.maxAmount = max;
                this.defChance = this.includeChance = includeChance;
            }

            private void load(String category)
            {
                this.minAmount = config.getInt("minAmount", category, this.defMin, 0, Integer.MAX_VALUE,
                    "The minimum amount of trades that a goblin will have.");
                this.maxAmount = config.getInt("maxAmount", category, this.defMax, 0, Integer.MAX_VALUE,
                    "The maximum amount of trades that a goblin can have.");
                this.includeChance = config.get(category, "includeChance", this.defChance,
                    "The chance this trade rarity will be included in the goblin's trades", 0.0, 1.0).getDouble();
            }

            @Override public int getMinValue() { return this.minAmount; }
            @Override public int getMaxValue() { return this.maxAmount; }
            @Override public double includeChance() { return this.includeChance; }
        }
    }
}
