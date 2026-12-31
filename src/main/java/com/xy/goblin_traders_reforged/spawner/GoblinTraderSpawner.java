package com.xy.goblin_traders_reforged.spawner;

import com.xy.goblin_traders_reforged.Config;
import com.xy.goblin_traders_reforged.Constants;
import com.xy.goblin_traders_reforged.entity.AbstractGoblinEntity;
import com.xy.goblin_traders_reforged.entity.GoblinTrader;
import com.xy.goblin_traders_reforged.entity.VeinGoblinTrader;
import com.xy.goblin_traders_reforged.util.Utils;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Biomes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.WorldEntitySpawner;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

/**
 * Brings one kind of goblin near a random player of its dimensions from time to time. The countdown and the growing
 * chance are saved with the overworld, so the nether goblin's run on while the nether is unloaded.
 */
@Mod.EventBusSubscriber(modid = Constants.MOD_ID)
public class GoblinTraderSpawner extends WorldSavedData
{
    private static final String TRADER_SPAWNING_RULE = "doTraderSpawning";
    private static final int SAFE_POSITION_ATTEMPTS = 50;
    private static final int MIN_SPAWN_DISTANCE = 5;
    private static final int GROUND_SEARCH_DISTANCE = 5;
    private static final int SPAWN_RANGE = 16;
    private static final int SAVE_INTERVAL = 200;

    private static final List<SpawnEntry> ENTRIES = new ArrayList<>();

    private int runDelay = -1;
    private int spawnChance = -1;

    private static final class SpawnEntry
    {
        private final String dataName;
        private final IGoblinData data;
        private final Function<World, AbstractGoblinEntity> factory;

        private SpawnEntry(ResourceLocation key, IGoblinData data,
                           Function<World, AbstractGoblinEntity> factory)
        {
            this.dataName = key.toString().replace(':', '_') + "_spawner";
            this.data = data;
            this.factory = factory;
        }
    }

    /** Called by {@link MapStorage} through reflection. */
    public GoblinTraderSpawner(String name)
    {
        super(name);
    }

    public static void init()
    {
        ENTRIES.add(new SpawnEntry(Utils.resource("goblin_trader"),
                Config.ENTITIES.goblinTrader, GoblinTrader::new));
        ENTRIES.add(new SpawnEntry(Utils.resource("vein_goblin_trader"),
                Config.ENTITIES.veinGoblinTrader, VeinGoblinTrader::new));
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt)
    {
        this.runDelay = nbt.hasKey("RunDelay", 3) ? nbt.getInteger("RunDelay") : -1;
        this.spawnChance = nbt.hasKey("SpawnChance", 3) ? nbt.getInteger("SpawnChance") : -1;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound)
    {
        compound.setInteger("RunDelay", this.runDelay);
        compound.setInteger("SpawnChance", this.spawnChance);
        return compound;
    }

    private void tick(SpawnEntry entry, WorldServer overworld)
    {
        GameRules rules = overworld.getGameRules();
        if (!rules.getBoolean(TRADER_SPAWNING_RULE))
        {
            return;
        }

        --this.runDelay;
        if (this.runDelay % SAVE_INTERVAL == 0)
        {
            this.markDirty();
        }
        if (this.runDelay > 0)
        {
            return;
        }

        this.runDelay = entry.data.getSpawnInterval();
        if (!rules.getBoolean("doMobSpawning"))
        {
            return;
        }

        if ((double) this.spawnChance / 100.0D < overworld.rand.nextDouble())
        {
            this.spawnChance = Math.min(this.spawnChance + entry.data.getSpawnChance(), 100);
            this.markDirty();
            return;
        }

        if (spawnGoblin(entry, overworld.rand))
        {
            this.runDelay = entry.data.getSpawnDelay();
            this.spawnChance = entry.data.getSpawnChance();
            this.markDirty();
        }
    }

    private static boolean spawnGoblin(SpawnEntry entry, Random random)
    {
        List<EntityPlayer> players = new ArrayList<>();
        for (int dimension : entry.data.getSpawnDimensions())
        {
            WorldServer world = DimensionManager.getWorld(dimension);
            if (world != null)
            {
                players.addAll(world.getPlayers(EntityPlayer.class, EntityPlayer::isEntityAlive));
            }
        }
        if (players.isEmpty())
        {
            return false;
        }

        EntityPlayer player = players.get(random.nextInt(players.size()));
        WorldServer world = (WorldServer) player.world;
        BlockPos pos = createSpawnPosition(world, new BlockPos(player), SPAWN_RANGE);
        if (pos == null)
        {
            return false;
        }

        // DROPPED: the deep dark check. 1.12.2 has no such biome.
        if (world.getBiome(pos) == Biomes.VOID)
        {
            return false;
        }

        if (pos.getY() < entry.data.getMinSpawnYLevel() || pos.getY() >= entry.data.getMaxSpawnYLevel())
        {
            return false;
        }

        AbstractGoblinEntity goblin = entry.factory.apply(world);
        goblin.setLocationAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                MathHelper.wrapDegrees(world.rand.nextFloat() * 360.0F), 0.0F);
        goblin.rotationYawHead = goblin.rotationYaw;
        goblin.renderYawOffset = goblin.rotationYaw;
        goblin.onInitialSpawn(world.getDifficultyForLocation(pos), null);
        goblin.playLivingSound();
        if (!world.spawnEntity(goblin))
        {
            return false;
        }
        goblin.setDespawnDelay(entry.data.getDespawnDelay());
        goblin.setHomePosAndDistance(pos, SPAWN_RANGE);
        return true;
    }

    @Nullable
    private static BlockPos createSpawnPosition(WorldServer world, BlockPos center, int range)
    {
        for (int i = 0; i < SAFE_POSITION_ATTEMPTS; i++)
        {
            int x = center.getX() + randomDistance(world.rand, range);
            int y = center.getY() + randomDistance(world.rand, range);
            int z = center.getZ() + randomDistance(world.rand, range);
            BlockPos pos = findGround(world, new BlockPos(x, y, z));
            if (pos != null
                    && pos.distanceSq(center) >= MIN_SPAWN_DISTANCE * MIN_SPAWN_DISTANCE
                    && WorldEntitySpawner.canCreatureTypeSpawnAtLocation(EntityLiving.SpawnPlacementType.ON_GROUND, world, pos))
            {
                return pos;
            }
        }
        return null;
    }

    private static int randomDistance(Random random, int maxSpawnDistance)
    {
        int direction = random.nextInt(2) == 0 ? 1 : -1;
        int spawnableRange = Math.max(maxSpawnDistance - MIN_SPAWN_DISTANCE, 0);
        return (MIN_SPAWN_DISTANCE + random.nextInt(spawnableRange + 1)) * direction;
    }

    /** The first standable spot at or below the position, else the first one above it. */
    @Nullable
    private static BlockPos findGround(WorldServer world, BlockPos pos)
    {
        boolean colliding = canCollide(world, pos);
        BlockPos testPos = pos.down();
        for (int i = 0; i < GROUND_SEARCH_DISTANCE && world.isValid(testPos); ++i)
        {
            if (!canCollide(world, testPos))
            {
                colliding = false;
                testPos = testPos.down();
                continue;
            }
            if (!colliding)
            {
                return testPos.up();
            }
            break;
        }

        colliding = canCollide(world, pos);
        testPos = pos.up();
        for (int i = 0; i < GROUND_SEARCH_DISTANCE && world.isValid(testPos); ++i)
        {
            if (canCollide(world, testPos))
            {
                colliding = true;
                testPos = testPos.up();
                continue;
            }
            if (colliding)
            {
                return testPos;
            }
            break;
        }
        return null;
    }

    private static boolean canCollide(WorldServer world, BlockPos pos)
    {
        return world.getBlockState(pos).getCollisionBoundingBox(world, pos) != null;
    }

    private static GoblinTraderSpawner get(WorldServer overworld, SpawnEntry entry)
    {
        MapStorage storage = overworld.getMapStorage();
        GoblinTraderSpawner spawner = (GoblinTraderSpawner) storage.getOrLoadData(GoblinTraderSpawner.class, entry.dataName);
        if (spawner == null)
        {
            spawner = new GoblinTraderSpawner(entry.dataName);
            storage.setData(entry.dataName, spawner);
        }
        if (spawner.runDelay < 0)
        {
            spawner.runDelay = entry.data.getSpawnDelay();
        }
        if (spawner.spawnChance < 0)
        {
            spawner.spawnChance = entry.data.getSpawnChance();
        }
        return spawner;
    }

    /** 1.12.2 has no doTraderSpawning rule of its own. */
    @SubscribeEvent
    public static void onWorldLoad(WorldEvent.Load event)
    {
        GameRules rules = event.getWorld().getGameRules();
        if (!event.getWorld().isRemote && !rules.hasRule(TRADER_SPAWNING_RULE))
        {
            rules.addGameRule(TRADER_SPAWNING_RULE, "true", GameRules.ValueType.BOOLEAN_VALUE);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event)
    {
        WorldServer overworld = DimensionManager.getWorld(0);
        if (event.phase != TickEvent.Phase.START || overworld == null)
        {
            return;
        }
        for (SpawnEntry entry : ENTRIES)
        {
            get(overworld, entry).tick(entry, overworld);
        }
    }
}
