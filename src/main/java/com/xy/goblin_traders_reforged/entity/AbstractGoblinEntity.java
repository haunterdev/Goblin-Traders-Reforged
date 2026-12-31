package com.xy.goblin_traders_reforged.entity;

import com.xy.goblin_traders_reforged.Config;
import com.xy.goblin_traders_reforged.core.ModSounds;
import com.xy.goblin_traders_reforged.entity.ai.goal.*;
import com.xy.goblin_traders_reforged.network.OffersMessage;
import com.xy.goblin_traders_reforged.trades.EntityTrades;
import com.xy.goblin_traders_reforged.trades.GoblinMerchantOffer;
import com.xy.goblin_traders_reforged.trades.GoblinOffers;
import com.xy.goblin_traders_reforged.trades.GoblinTrade;
import com.xy.goblin_traders_reforged.trades.IRaritySettings;
import com.xy.goblin_traders_reforged.trades.PlayerOffers;
import com.xy.goblin_traders_reforged.trades.TradeManager;
import com.xy.goblin_traders_reforged.trades.TradeRarity;
import com.xy.goblin_traders_reforged.trades.condition.TradeContext;
import com.xy.goblin_traders_reforged.util.Utils;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import io.netty.buffer.Unpooled;

import javax.annotation.Nullable;
import java.util.*;

public abstract class AbstractGoblinEntity extends TraderCreatureEntity
{
    /** How often the conditions of the trades are looked at while the trade screen is open, in ticks. */
    private static final int CONDITION_INTERVAL = 20;

    // ---- Synced data keys -------------------------------------------------
    protected static final DataParameter<Boolean> STUNNED =
            EntityDataManager.createKey(AbstractGoblinEntity.class, DataSerializers.BOOLEAN);
    protected static final DataParameter<Float> STUN_ROTATION =
            EntityDataManager.createKey(AbstractGoblinEntity.class, DataSerializers.FLOAT);
    protected static final DataParameter<Boolean> SITTING =
            EntityDataManager.createKey(AbstractGoblinEntity.class, DataSerializers.BOOLEAN);
    protected static final DataParameter<Boolean> CURIOUS =
            EntityDataManager.createKey(AbstractGoblinEntity.class, DataSerializers.BOOLEAN);

    // ---- Merchant state ---------------------------------------------------
    @Nullable
    private EntityPlayer customer;
    private final Set<UUID> tradedCustomers = new HashSet<>();

    @Nullable
    private GoblinOffers offers;

    /** What the customer sees of the offers. */
    @Nullable
    private PlayerOffers customerOffers;

    // ---- Timers -----------------------------------------------------------
    private int stunDelay;
    private int despawnDelay = -1;
    private int fallCounter;
    private int restockDelay;

    // ---- Animation fields -------------------------------------------------
    private float headTilt;
    private float headTiltO;
    private float armAngle;
    private float armAngleO;
    private int curiousTime;

    /** Set by a player's hit; running goals are stopped before the next AI pass. */
    private boolean stopGoals;

    /** Set by a finished trade; the customer's slots are sent again on the next tick. */
    private boolean resendTrade;

    // ========================================================================
    //  Constructor
    // ========================================================================

    public AbstractGoblinEntity(World world)
    {
        super(world);
    }

    // ========================================================================
    //  Data + AI initialisation
    // ========================================================================

    @Override
    protected void entityInit()
    {
        super.entityInit();
        this.dataManager.register(STUNNED, false);
        this.dataManager.register(STUN_ROTATION, 0.0F);
        this.dataManager.register(SITTING, false);
        this.dataManager.register(CURIOUS, false);
    }

    @Override
    protected void initEntityAI()
    {
        // The goal selector of the original looks for new goals every second tick, 1.12.2 every third.
        ReflectionHelper.setPrivateValue(EntityAITasks.class, this.tasks, 2, "tickRate", "field_75779_e");

        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new FirePanicGoal(this, 0.5D));
        this.tasks.addTask(2, new TradeWithPlayerGoal(this));
        this.tasks.addTask(3, new LookAtCustomerGoal(this));
        this.tasks.addTask(4, new AttackRevengeTargetGoal(this));
        this.tasks.addTask(5, new EatFavouriteFoodGoal(this));
        this.tasks.addTask(6, new FindFavouriteFoodGoal(this));
        this.tasks.addTask(7, new GoblinTemptGoal(this, 0.4D,
                Ingredient.fromStacks(this.getFavouriteFood())));
        this.tasks.addTask(8, new FollowPotentialCustomerGoal(this));
        this.tasks.addTask(9, new SitAndLookGoal(this));
        EntityAIWander wander = new EntityAIWanderAvoidWater(this, 0.4D);
        wander.setExecutionChance(60);
        this.tasks.addTask(10, wander);
        this.tasks.addTask(11, new EntityAIMoveTowardsRestriction(this, 0.4D));
        this.tasks.addTask(12, new EntityAIWatchClosest2(this, EntityPlayer.class, 4.0F, 1.0F));
        this.tasks.addTask(13, new EntityAIWatchClosest(this, EntityLiving.class, 8.0F));
    }

    @Override
    protected EntityBodyHelper createBodyHelper()
    {
        return new GoblinRotationControl(this);
    }

    @Override
    protected void applyEntityAttributes()
    {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(20.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.6D);
    }

    // ========================================================================
    //  Abstract methods, concrete classes define identity
    // ========================================================================

    /** Path to the entity texture, e.g. {@code textures/entity/goblin_trader.png}. */
    public abstract ResourceLocation getTexture();

    /** Favourite food item that heals and tempts the goblin. */
    public abstract ItemStack getFavouriteFood();

    /** Trader-type key used to look up trades via {@code TradeManager}. */
    @Nullable
    public abstract ResourceLocation getTraderType();

    /** Maximum restock delay in ticks, or -1 to disable restocking. */
    protected abstract int getMaxRestockDelay();

    /** Whether this goblin attacks back when hit. */
    public abstract boolean canAttackBack();

    // ========================================================================
    //  Per-tick update
    // ========================================================================

    @Override
    public void onEntityUpdate()
    {
        this.headTiltO = this.headTilt;
        this.armAngleO = this.armAngle;

        if (this.despawnDelay > 0)
        {
            --this.despawnDelay;
        }

        super.onEntityUpdate();

        this.updateArmSwingProgress();

        if (this.stopGoals)
        {
            this.stopGoals = false;
            this.stopRunningGoals();
        }

        if (this.resendTrade)
        {
            this.resendTrade = false;
            this.resendTradeSlots();
        }

        if (this.customerOffers != null && this.ticksExisted % CONDITION_INTERVAL == 0
                && this.customerOffers.update(new TradeContext(this, this.customer)))
        {
            this.resendOffers();
        }

        // Stun timer tick
        if (this.stunDelay > 0)
        {
            --this.stunDelay;
            if (this.stunDelay == 0 && this.isEntityAlive())
            {
                this.dataManager.set(STUNNED, false);
                this.world.playSound(null, this.posX, this.posY, this.posZ,
                        ModSounds.ENTITY_GOBLIN_TRADER_ANNOYED_GRUNT,
                        SoundCategory.NEUTRAL, 1.0F,
                        0.9F + this.rand.nextFloat() * 0.2F);
            }
        }

        if (this.isStunned())
        {
            if (this.fallCounter < 10)
            {
                ++this.fallCounter;
            }
        }
        else
        {
            this.fallCounter = 0;
        }

        // Restock timer
        if (!this.world.isRemote && this.getMaxRestockDelay() != -1
                && ++this.restockDelay >= this.getMaxRestockDelay())
        {
            MerchantRecipeList recipes = this.getRecipes(null);
            if (recipes != null)
            {
                for (MerchantRecipe recipe : recipes)
                {
                    if (recipe instanceof GoblinMerchantOffer)
                    {
                        ((GoblinMerchantOffer) recipe).resetUses();
                    }
                }
            }
            this.restockDelay = 0;
        }

        // Curious timer
        if (!this.world.isRemote && --this.curiousTime <= 0)
        {
            this.setCurious(false);
        }

        // Animation lerps
        float targetTilt = this.isCurious() ? 20.0F : 0.0F;
        this.headTilt = lerp(0.35F, this.headTilt, targetTilt);
        float targetAngle = this.getTargetArmAngle();
        this.armAngle = lerp(0.35F, this.armAngle, targetAngle);
    }

    /** Stops every running goal; goals that are not running are left as they are. */
    private void stopRunningGoals()
    {
        for (EntityAITasks.EntityAITaskEntry entry : new ArrayList<>(this.tasks.taskEntries))
        {
            this.tasks.removeTask(entry.action);
            this.tasks.addTask(entry.priority, entry.action);
        }
    }

    /**
     * The client matches payments with the vanilla rule, which does not know about books that are better than asked
     * for, so after a trade it is told what the slots really hold.
     */
    private void resendTradeSlots()
    {
        if (this.customer instanceof EntityPlayerMP && this.customer.openContainer instanceof ContainerMerchant)
        {
            ((EntityPlayerMP) this.customer).sendContainerToPlayer(this.customer.openContainer);
        }
    }

    /** Shows the customer which trades are locked now. */
    private void resendOffers()
    {
        if (!(this.customer instanceof EntityPlayerMP) || !(this.customer.openContainer instanceof ContainerMerchant))
        {
            return;
        }
        ContainerMerchant window = (ContainerMerchant) this.customer.openContainer;
        window.getMerchantInventory().resetRecipeAndSlots();
        PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());
        this.customerOffers.writeToBuf(buffer);
        OffersMessage.send((EntityPlayerMP) this.customer, window.windowId, buffer);
        this.resendTradeSlots();
    }

    // Simple lerp helper, 1.12.2 MathHelper has no lerp(float,float,float)
    private static float lerp(float delta, float start, float end)
    {
        return start + (end - start) * delta;
    }

    // ========================================================================
    //  IMerchant implementation
    // ========================================================================

    @Override
    public void setCustomer(@Nullable EntityPlayer player)
    {
        this.customer = player;
        this.customerOffers = null;
    }

    @Override
    @Nullable
    public EntityPlayer getCustomer()
    {
        return this.customer;
    }

    public boolean hasCustomer()
    {
        return this.customer != null;
    }

    /** The trades a player can have, or all trades of the goblin when none is given. The client knows of none. */
    @Override
    public MerchantRecipeList getRecipes(@Nullable EntityPlayer player)
    {
        if (this.world.isRemote)
        {
            return new GoblinOffers();
        }
        if (this.offers == null)
        {
            this.offers = new GoblinOffers();
            this.populateTradeData();
        }
        if (player == null)
        {
            return this.offers;
        }
        if (player != this.customer)
        {
            return new PlayerOffers(this.offers, new TradeContext(this, player));
        }
        if (this.customerOffers == null)
        {
            this.customerOffers = new PlayerOffers(this.offers, new TradeContext(this, player));
        }
        return this.customerOffers;
    }

    /** Throws the trades away; new ones are picked when they are next asked for. */
    public void renewTrades()
    {
        if (this.customer != null)
        {
            this.customer.closeScreen();
        }
        this.offers = null;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void setRecipes(@Nullable MerchantRecipeList recipeList)
    {
        // No-op on server, handled by vanilla client sync.
        // The original 1.20.1 mod left this empty as well.
    }

    @Override
    public void useRecipe(MerchantRecipe recipe)
    {
        recipe.incrementToolUses();

        if (this.customer != null)
        {
            this.tradedCustomers.add(this.customer.getUniqueID());
        }

        if (!this.world.isRemote)
        {
            this.resendTrade = true;

            int xp = recipe instanceof GoblinMerchantOffer ? ((GoblinMerchantOffer) recipe).getExperience() : 0;
            while (xp > 0)
            {
                int split = EntityXPOrb.getXPSplit(xp);
                xp -= split;
                this.world.spawnEntity(new EntityXPOrb(this.world, this.posX, this.posY, this.posZ, split));
            }
        }
    }

    @Override
    public void verifySellingItem(ItemStack stack)
    {
        // Empty in the original: goblins make no villager sounds over what is put in the slots.
    }

    @Override
    public World getWorld()
    {
        return this.world;
    }

    @Override
    public BlockPos getPos()
    {
        return new BlockPos(this);
    }

    // ========================================================================
    //  Trade population
    // ========================================================================

    /** How many trades of a rarity this goblin has. */
    protected abstract IRaritySettings getRaritySettings(TradeRarity rarity);

    /** Picks the trades of the goblin, by the settings of each rarity. */
    private void populateTradeData()
    {
        EntityTrades entityTrades = TradeManager.instance().getTrades(this.getTraderType());
        if (entityTrades == null)
        {
            return;
        }

        for (TradeRarity rarity : TradeRarity.values())
        {
            IRaritySettings settings = this.getRaritySettings(rarity);
            if (settings.includeChance() <= 0.0D
                    || (settings.includeChance() < 1.0D && this.rand.nextDouble() > settings.includeChance()))
            {
                continue;
            }

            int min = Math.min(settings.getMinValue(), settings.getMaxValue());
            int max = Math.max(settings.getMinValue(), settings.getMaxValue());
            int count = min + this.rand.nextInt(max - min + 1);
            this.addTrades(rarity, entityTrades.getTradeMap().get(rarity), count);
        }
    }

    /**
     * Adds trades until {@code count} of them are there for every player. The ones with conditions come on top, and
     * out of all of them each player sees the first {@code count} that are on offer to them.
     */
    private void addTrades(TradeRarity rarity, List<GoblinTrade> trades, int count)
    {
        List<GoblinTrade> pool = new ArrayList<>(trades);
        if (rarity.shouldShuffle())
        {
            Collections.shuffle(pool);
        }

        int shown = 0;
        for (GoblinTrade trade : pool)
        {
            if (shown >= count)
            {
                break;
            }
            if (trade.isAlwaysShown())
            {
                shown++;
            }
            GoblinMerchantOffer offer = trade.toMerchantRecipe();
            offer.setGroup(rarity.getKey(), count);
            this.offers.add(offer);
        }
    }

    // ========================================================================
    //  Interaction
    // ========================================================================

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand)
    {
        ItemStack heldItem = player.getHeldItem(hand);

        if (heldItem.getItem() == Items.NAME_TAG)
        {
            boolean used = heldItem.interactWithEntity(player, this, hand);
            if (used)
            {
                this.detachHome();
            }
            return used;
        }

        // Favourite food goes into the main hand when that is empty.
        if (this.getFavouriteFood().getItem() == heldItem.getItem())
        {
            if (this.getHeldItem(EnumHand.MAIN_HAND).isEmpty())
            {
                ItemStack copy = heldItem.copy();
                copy.setCount(1);
                this.setHeldItem(EnumHand.MAIN_HAND, copy);
                heldItem.shrink(1);
                return true;
            }
        }
        else if (this.isEntityAlive() && !this.hasCustomer() && !this.isChild()
                && (this.isImmuneToFire || !this.isBurning()) && !this.isStunned())
        {
            if (this.world.isRemote)
            {
                return true;
            }

            if (this.getRecipes(player).isEmpty())
            {
                if (!this.getRecipes(null).isEmpty())
                {
                    this.playSound(ModSounds.ENTITY_GOBLIN_TRADER_ANNOYED_GRUNT, 1.0F,
                            0.9F + this.rand.nextFloat() * 0.2F);
                }
                return true;
            }

            if (this.getRevengeTarget() != player)
            {
                this.setCustomer(player);
                player.displayVillagerTradeGui(this);
            }
            return true;
        }

        return super.processInteract(player, hand);
    }

    // ========================================================================
    //  Damage / stun
    // ========================================================================

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount)
    {
        boolean attacked = super.attackEntityFrom(source, amount);
        if (attacked)
        {
            this.resetActiveHand();
            this.setCurious(false);
            this.setSitting(false);

            if (source.getTrueSource() instanceof EntityPlayer)
            {
                this.getNavigator().clearPath();
                this.dataManager.set(STUNNED, true);
                this.dataManager.set(STUN_ROTATION,
                        getStunRotation(source.getTrueSource()));
                // Deferred, because a hit can land while a goal of this goblin is running (thorns).
                this.stopGoals = true;
                this.stunDelay = 20;
            }
        }
        return attacked;
    }

    private float getStunRotation(@Nullable Entity entity)
    {
        return entity != null ? entity.rotationYaw : 0.0F;
    }

    // ========================================================================
    //  Death
    // ========================================================================

    @Override
    public void onDeath(DamageSource cause)
    {
        super.onDeath(cause);
        this.setCustomer(null);
    }

    // ========================================================================
    //  Leash / dimension change
    // ========================================================================

    @Override
    public void setLeashHolder(Entity entityIn, boolean sendAttachNotification)
    {
        super.setLeashHolder(entityIn, sendAttachNotification);
        this.detachHome();
    }

    // DROPPED: getLeashOffset (eye height minus 0.25). 1.12.2 has no per-entity leash anchor.

    @Nullable
    @Override
    public Entity changeDimension(int dimensionIn, ITeleporter teleporter)
    {
        this.setCustomer(null);
        return super.changeDimension(dimensionIn, teleporter);
    }

    @Nullable
    @Override
    protected ResourceLocation getLootTable()
    {
        ResourceLocation type = this.getTraderType();
        return type != null ? new ResourceLocation(type.getNamespace(), "entities/" + type.getPath()) : null;
    }

    // ========================================================================
    //  Food / eating
    // ========================================================================

    @Override
    protected void onItemUseFinish()
    {
        ItemStack stack = this.activeItemStack;
        if (!stack.isEmpty() && this.isHandActive() && stack.getItem() instanceof ItemFood)
        {
            if (stack.getItem() == this.getFavouriteFood().getItem())
            {
                this.setHealth(this.getHealth() + ((ItemFood) stack.getItem()).getHealAmount(stack));
            }
            this.world.playSound(null, this.posX, this.posY, this.posZ, SoundEvents.ENTITY_GENERIC_EAT,
                    SoundCategory.NEUTRAL, 1.0F,
                    1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.4F);
        }
        super.onItemUseFinish();
    }

    @Override
    protected void updateItemUse(ItemStack stack, int eatingParticleCount)
    {
        if (!stack.isEmpty() && this.isHandActive())
        {
            if (stack.getItemUseAction() == EnumAction.DRINK)
            {
                this.playSound(SoundEvents.ENTITY_GENERIC_DRINK, 0.5F, this.world.rand.nextFloat() * 0.1F + 0.9F);
            }
            if (stack.getItemUseAction() == EnumAction.EAT)
            {
                this.spawnFoodParticles(stack, eatingParticleCount);
                this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 0.5F + 0.5F * (float) this.rand.nextInt(2),
                        (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
            }
        }
    }

    /** Food crumbs a quarter block in front of the body, at mouth height. */
    private void spawnFoodParticles(ItemStack stack, int count)
    {
        int id = Item.getIdFromItem(stack.getItem());
        int meta = stack.getMetadata();
        for (int i = 0; i < count; ++i)
        {
            float yaw = this.renderYawOffset * 0.017453292F;
            double x = this.posX - MathHelper.sin(yaw) * 0.25D;
            double y = this.posY + 0.35D;
            double z = this.posZ + MathHelper.cos(yaw) * 0.25D;
            double motionX = this.rand.nextDouble() * 0.2D - 0.1D;
            double motionY = 0.1D;
            double motionZ = this.rand.nextDouble() * 0.2D - 0.1D;
            if (this.world instanceof WorldServer)
            {
                ((WorldServer) this.world).spawnParticle(EnumParticleTypes.ITEM_CRACK, x, y, z, 1,
                        motionX, motionY + 0.05D, motionZ, 0.0D, id, meta);
            }
            else
            {
                this.world.spawnParticle(EnumParticleTypes.ITEM_CRACK, x, y, z,
                        motionX, motionY + 0.05D, motionZ, id, meta);
            }
        }
    }

    public boolean isPreviousCustomer(EntityPlayer player)
    {
        return this.tradedCustomers.contains(player.getUniqueID());
    }

    // ========================================================================
    //  Despawn control
    // ========================================================================

    public void setDespawnDelay(int despawnDelay)
    {
        this.despawnDelay = despawnDelay;
    }

    @Override
    public boolean canDespawn()
    {
        if (Config.ENTITIES.preventDespawnIfNamed && this.hasCustomName())
        {
            return false;
        }
        if (this.hasCustomer() || this.despawnDelay != 0)
        {
            return false;
        }
        if (this.getLeashed() || this.isRiding())
        {
            return false;
        }
        return super.canDespawn();
    }

    @Override
    protected void despawnEntity()
    {
        // The original starts the far-away timer only once nothing keeps the goblin any more.
        if (!this.canDespawn())
        {
            this.idleTime = 0;
            return;
        }
        super.despawnEntity();
    }

    // ========================================================================
    //  Sitting / Curious flags
    // ========================================================================

    public void setSitting(boolean sitting)
    {
        this.dataManager.set(SITTING, sitting);
    }

    public boolean isSitting()
    {
        return this.dataManager.get(SITTING);
    }

    public void setCurious(boolean curious)
    {
        this.dataManager.set(CURIOUS, curious);
        this.curiousTime = curious ? 100 : 0;
    }

    public void resetCurious()
    {
        this.dataManager.set(CURIOUS, false);
        this.curiousTime = 0;
    }

    public boolean isCurious()
    {
        return this.dataManager.get(CURIOUS);
    }

    // ========================================================================
    //  Stun accessors
    // ========================================================================

    public boolean isStunned()
    {
        return this.dataManager.get(STUNNED);
    }

    public float getStunRotation()
    {
        return this.dataManager.get(STUN_ROTATION);
    }

    public int getFallCounter()
    {
        return this.fallCounter;
    }

    // ========================================================================
    //  Animation helpers (used by renderer)
    // ========================================================================

    public float getHeadTilt(float partialTicks)
    {
        return lerp(partialTicks, this.headTiltO, this.headTilt);
    }

    public float getArmAngle(float partialTicks)
    {
        return lerp(partialTicks, this.armAngleO, this.armAngle);
    }

    @Override
    public float getEyeHeight()
    {
        return this.isSitting() ? super.getEyeHeight() - 0.17F : super.getEyeHeight();
    }

    private float getTargetArmAngle()
    {
        if (this.isCurious() && !this.isSitting())
        {
            return 110.0F;
        }
        if (!this.getHeldItem(EnumHand.MAIN_HAND).isEmpty())
        {
            return 80.0F;
        }
        return 0.0F;
    }

    // ========================================================================
    //  Sounds
    // ========================================================================

    @Nullable
    @Override
    protected SoundEvent getAmbientSound()
    {
        return ModSounds.ENTITY_GOBLIN_TRADER_IDLE_GRUNT;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource)
    {
        return ModSounds.ENTITY_GOBLIN_TRADER_IDLE_GRUNT;
    }

    @Override
    public int getTalkInterval()
    {
        return 90;
    }

    // ========================================================================
    //  NBT  (offers, timers, traded-customer set)
    // ========================================================================

    @Override
    public void readEntityFromNBT(NBTTagCompound compound)
    {
        super.readEntityFromNBT(compound);

        if (compound.hasKey("Offers", 10))
        {
            this.offers = new GoblinOffers(compound.getCompoundTag("Offers"));
        }

        if (compound.hasKey("DespawnDelay", 3))
        {
            this.despawnDelay = compound.getInteger("DespawnDelay");
        }

        if (compound.hasKey("RestockDelay", 3))
        {
            this.restockDelay = compound.getInteger("RestockDelay");
        }

        if (compound.hasKey("TradedCustomers", 9))
        {
            this.tradedCustomers.clear();
            NBTTagList list = compound.getTagList("TradedCustomers", 8);
            for (int i = 0; i < list.tagCount(); i++)
            {
                String s = list.getStringTagAt(i);
                UUID id = Utils.parseUuid(s);
                if (id != null)
                {
                    this.tradedCustomers.add(id);
                }
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound)
    {
        super.writeEntityToNBT(compound);

        MerchantRecipeList offers = this.getRecipes(null);
        if (offers != null && !offers.isEmpty())
        {
            compound.setTag("Offers", offers.getRecipiesAsTags());
        }

        compound.setInteger("DespawnDelay", this.despawnDelay);
        compound.setInteger("RestockDelay", this.restockDelay);

        if (!this.tradedCustomers.isEmpty())
        {
            NBTTagList list = new NBTTagList();
            for (UUID id : this.tradedCustomers)
            {
                list.appendTag(new NBTTagString(id.toString()));
            }
            compound.setTag("TradedCustomers", list);
        }
    }
}
