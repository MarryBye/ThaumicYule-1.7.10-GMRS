package com.marrybye.thaumicyule.common.tile;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleBlessing;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleHangingCategory;
import com.marrybye.thaumicyule.common.game.YuleHangingRegistry;
import com.marrybye.thaumicyule.common.game.YuleHangingVariant;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;

import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.common.tiles.TileJarFillable;
import thaumcraft.common.tiles.TileJarFillableVoid;

/**
 * The Thaum-Yolka. Stage 0 is a frozen sapling; each stage is awakened by passively draining matching essentia from
 * Thaumcraft jars placed around the tree. The tree is the centre of a Holiday Festival zone with player-hung ornament
 * slots, selectable blessings and random surface gifts at every stage.
 */
public class TileEntityYuleTree extends TileEntity implements IYuleSyncable, IInventory {

    public static final int MAX_STAGE = 5;
    public static final float[] TREE_HEIGHTS = { 2.5F, 6.0F, 10.5F, 15.5F, 21.5F, 28.0F };

    private static final Aspect[][] STAGE_ASPECTS = { { Aspect.COLD, Aspect.LIGHT }, { Aspect.TREE, Aspect.PLANT },
        { Aspect.ORDER, Aspect.CRYSTAL }, { Aspect.FIRE, Aspect.ENERGY }, { Aspect.MAGIC, Aspect.AURA, Aspect.GREED } };

    private static final int[][] STAGE_AMOUNTS = { { 8, 8 }, { 12, 8 }, { 12, 8 }, { 12, 8 }, { 12, 8, 8 } };

    private int stage;
    private final AspectList fed = new AspectList();
    private int blessing;
    private int jarsFound;
    private int feedCooldown;
    private int blessCooldown;

    private final ItemStack[] ornaments = new ItemStack[YuleHangingCategory.values().length];

    private int festivalLevel = 1;
    private int festivalPoints;
    private int festivalRadius;
    private int festivalTreePoints;
    private int festivalOrnamentPoints;
    private int festivalDecorationCount;
    private int festivalTableCount;
    private int festivalSetTableCount;
    private int festivalTablePoints;
    private int festivalGiftsCount;
    private int festivalGiftsMax;
    private int festivalGiftsRemaining;
    private int festivalCooldown;
    private int giftCooldown;
    private boolean festivalLeader = true;

    public int getStage() {
        return stage;
    }

    public int getBlessingIndex() {
        return blessing;
    }

    public YuleBlessing getBlessing() {
        return YuleBlessing.byIndex(blessing);
    }

    public int getJarsFound() {
        return jarsFound;
    }

    public int getFedAmount(Aspect aspect) {
        return fed.getAmount(aspect);
    }

    public int getFestivalLevel() {
        return festivalLevel;
    }

    public int getFestivalPoints() {
        return festivalPoints;
    }

    public int getFestivalRadius() {
        return festivalRadius > 0 ? festivalRadius : YuleFestival.getRadius(stage);
    }

    public int getFestivalTreePoints() {
        return festivalTreePoints;
    }

    public int getFestivalOrnamentPoints() {
        return festivalOrnamentPoints;
    }

    public int getFestivalDecorationCount() {
        return festivalDecorationCount;
    }

    public int getFestivalTableCount() {
        return festivalTableCount;
    }

    public int getFestivalSetTableCount() {
        return festivalSetTableCount;
    }

    public int getFestivalTablePoints() {
        return festivalTablePoints;
    }

    public int getFestivalGiftsCount() {
        return festivalGiftsCount;
    }

    public int getFestivalGiftsMax() {
        return festivalGiftsMax;
    }

    public int getFestivalGiftsRemaining() {
        return festivalGiftsRemaining;
    }

    /** Only the largest overlapping tree applies blessings and spawns gifts; trees never stack. */
    public boolean isFestivalLeader() {
        return festivalLeader;
    }

    public int getBlessingRadius() {
        if (stage <= 1 || !Config.enabled) {
            return 0;
        }
        return Math.max(3, getFestivalRadius());
    }

    public static int getRequiredAspectCount(int stage) {
        if (stage < 0 || stage >= MAX_STAGE) {
            return 0;
        }
        return STAGE_ASPECTS[stage].length;
    }

    public static Aspect getRequiredAspect(int stage, int index) {
        return STAGE_ASPECTS[stage][index];
    }

    public static int getRequiredAmount(int stage, int index) {
        return STAGE_AMOUNTS[stage][index];
    }

    public boolean isStageComplete() {
        if (stage >= MAX_STAGE) {
            return true;
        }
        for (int i = 0; i < STAGE_ASPECTS[stage].length; i++) {
            if (fed.getAmount(STAGE_ASPECTS[stage][i]) < STAGE_AMOUNTS[stage][i]) {
                return false;
            }
        }
        return true;
    }

    public ItemStack getOrnamentStack(YuleHangingCategory category) {
        int index = category.ordinal();
        return index >= 0 && index < ornaments.length ? ornaments[index] : null;
    }

    public YuleHangingVariant getOrnamentVariant(YuleHangingCategory category) {
        return YuleHangingRegistry.byItemStack(getOrnamentStack(category));
    }

    public int getHangingPoints() {
        int points = 0;
        for (ItemStack stack : ornaments) {
            YuleHangingVariant variant = YuleHangingRegistry.byItemStack(stack);
            if (variant != null) {
                points += variant.getFestivalPoints();
            }
        }
        return points;
    }

    public boolean hasGlowingGarland() {
        YuleHangingVariant garland = getOrnamentVariant(YuleHangingCategory.GARLAND);
        return garland != null && garland.isEmissive();
    }

    @Override
    public boolean canUpdate() {
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj == null || worldObj.isRemote || !Config.enabled) {
            return;
        }
        if (stage >= 0 && stage < MAX_STAGE) {
            if (feedCooldown > 0) {
                feedCooldown--;
            }
            if (feedCooldown <= 0) {
                feedCooldown = Math.max(5, Config.treeFeedIntervalTicks);
                feedFromJars();
            }
        }
        if (stage > 1) {
            if (blessCooldown > 0) {
                blessCooldown--;
            }
            if (blessCooldown <= 0) {
                blessCooldown = Math.max(20, Config.treeBlessingRefreshTicks);
                applyBlessing();
            }
        }
        if (festivalCooldown > 0) {
            festivalCooldown--;
        }
        if (festivalCooldown <= 0) {
            festivalCooldown = Math.max(20, Config.festivalRefreshTicks);
            refreshFestivalNow();
        }
        if (giftCooldown > 0) {
            giftCooldown--;
        }
        if (giftCooldown <= 0) {
            giftCooldown = Math.max(20, Config.treeGiftIntervalTicks);
            if (festivalLeader && festivalGiftsCount < festivalGiftsMax) {
                spawnGiftBlocks(1);
            }
        }
    }

    private boolean computeFestivalLeader() {
        if (worldObj == null) {
            return true;
        }
        int myRadius = getFestivalRadius();
        List<Object> tiles;
        try {
            tiles = new ArrayList<Object>(worldObj.loadedTileEntityList);
        } catch (RuntimeException e) {
            return true;
        }
        for (Object entry : tiles) {
            if (!(entry instanceof TileEntityYuleTree) || entry == this) {
                continue;
            }
            TileEntityYuleTree other = (TileEntityYuleTree) entry;
            if (other.getWorldObj() != worldObj) {
                continue;
            }
            double dx = other.xCoord - xCoord;
            double dz = other.zCoord - zCoord;
            int otherRadius = other.getFestivalRadius();
            int reach = Math.max(myRadius, otherRadius);
            if (dx * dx + dz * dz > (double) reach * reach) {
                continue;
            }
            if (other.stage > stage) {
                return false;
            }
            if (other.stage == stage) {
                if (xCoord > other.xCoord || (xCoord == other.xCoord && zCoord > other.zCoord)) {
                    return false;
                }
            }
        }
        return true;
    }

    public void refreshFestivalNow() {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        YuleFestival.Snapshot snap = YuleFestival.compute(this);
        boolean changed = festivalLevel != snap.level || festivalPoints != snap.points
            || festivalRadius != snap.radius
            || festivalTreePoints != snap.treePoints
            || festivalOrnamentPoints != snap.ornamentPoints
            || festivalDecorationCount != snap.decorationCount
            || festivalTableCount != snap.tableCount
            || festivalSetTableCount != snap.setTableCount
            || festivalTablePoints != snap.tablePoints
            || festivalGiftsCount != snap.giftsCount
            || festivalGiftsMax != snap.giftsMax
            || festivalGiftsRemaining != snap.giftsRemaining;
        festivalLevel = snap.level;
        festivalPoints = snap.points;
        festivalRadius = snap.radius;
        festivalTreePoints = snap.treePoints;
        festivalOrnamentPoints = snap.ornamentPoints;
        festivalDecorationCount = snap.decorationCount;
        festivalTableCount = snap.tableCount;
        festivalSetTableCount = snap.setTableCount;
        festivalTablePoints = snap.tablePoints;
        festivalGiftsCount = snap.giftsCount;
        festivalGiftsMax = snap.giftsMax;
        festivalGiftsRemaining = snap.giftsRemaining;
        festivalLeader = computeFestivalLeader();
        if (changed) {
            sync();
        }
    }

    private void feedFromJars() {
        if (stage >= MAX_STAGE) {
            return;
        }
        int radius = Math.max(2, Config.treeJarRadius);
        List<TileJarFillable> jars = new ArrayList<TileJarFillable>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -1; dy <= radius; dy++) {
                    int tx = xCoord + dx;
                    int ty = yCoord + dy;
                    int tz = zCoord + dz;
                    if (!worldObj.blockExists(tx, ty, tz)) {
                        continue;
                    }
                    TileEntity tile = worldObj.getTileEntity(tx, ty, tz);
                    if (tile instanceof TileJarFillable && !(tile instanceof TileJarFillableVoid)) {
                        jars.add((TileJarFillable) tile);
                    }
                }
            }
        }
        boolean changed = false;
        if (jarsFound != jars.size()) {
            jarsFound = jars.size();
            changed = true;
        }
        boolean progressed = false;
        for (int i = 0; i < STAGE_ASPECTS[stage].length; i++) {
            Aspect aspect = STAGE_ASPECTS[stage][i];
            int required = STAGE_AMOUNTS[stage][i];
            if (fed.getAmount(aspect) >= required) {
                continue;
            }
            for (TileJarFillable jar : jars) {
                if (jar.aspect == aspect && jar.amount > 0 && jar.takeFromContainer(aspect, 1)) {
                    fed.add(aspect, 1);
                    jar.markDirty();
                    worldObj.markBlockForUpdate(jar.xCoord, jar.yCoord, jar.zCoord);
                    progressed = true;
                    break;
                }
            }
        }
        if (isStageComplete()) {
            advanceStage();
            return;
        }
        if (changed || progressed) {
            if (Config.debugLogging && progressed) {
                ThaumicYule.LOG
                    .info("Yule tree at {}, {}, {} drained essentia (stage {})", xCoord, yCoord, zCoord, stage);
            }
            sync();
        }
    }

    private void advanceStage() {
        int oldStage = stage;
        stage = Math.min(MAX_STAGE, stage + 1);
        fed.aspects.clear();
        feedCooldown = Math.max(5, Config.treeFeedIntervalTicks);
        blessCooldown = 0;
        festivalCooldown = 0;
        giftCooldown = 0;
        refreshFestivalNow();
        if (oldStage != stage) {
            celebrateStageUp();
            int initialGifts = Math.min(1 + stage, Math.max(0, festivalGiftsMax - festivalGiftsCount));
            if (festivalLeader && initialGifts > 0) {
                spawnGiftBlocks(initialGifts);
            }
        }
        sync();
    }

    private void celebrateStageUp() {
        worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, "random.levelup", 1.0F, 0.8F);
        worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, "fireworks.launch", 1.0F, 1.0F);
        float height = TREE_HEIGHTS[stage];
        for (int i = 0; i < 36; i++) {
            double angle = (Math.PI * 2.0D * i) / 36.0D;
            double radius = 0.6D + Math.random() * Math.max(1.0D, height * 0.18D);
            double px = xCoord + 0.5D + Math.cos(angle) * radius;
            double pz = zCoord + 0.5D + Math.sin(angle) * radius;
            double py = yCoord + 0.8D + Math.random() * height;
            worldObj.spawnParticle("fireworksSpark", px, py, pz, 0.0D, 0.04D, 0.0D);
            if (i % 3 == 0) {
                worldObj.spawnParticle("snowflake", px, py, pz, 0.0D, 0.02D, 0.0D);
            }
        }
        ChatComponentTranslation stageName = new ChatComponentTranslation("gui.thaumicyule.tree.stage." + stage);
        for (Object entry : worldObj.playerEntities) {
            if (!(entry instanceof EntityPlayer)) {
                continue;
            }
            EntityPlayer player = (EntityPlayer) entry;
            if (player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 40.0D * 40.0D) {
                player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.tree.stageup", stageName));
            }
        }
    }

    /** Places up to count random surface gifts in the festival zone; never places them deep in caves. */
    public int spawnGiftBlocks(int count) {
        if (worldObj == null || worldObj.isRemote) {
            return 0;
        }
        int placed = 0;
        for (int i = 0; i < count && festivalGiftsCount < festivalGiftsMax; i++) {
            if (!tryPlaceGift()) {
                break;
            }
            festivalGiftsCount++;
            festivalGiftsRemaining = Math.max(0, festivalGiftsMax - festivalGiftsCount);
            placed++;
        }
        if (placed > 0) {
            worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, "random.chestopen", 0.7F, 1.25F);
            sync();
        }
        return placed;
    }

    private boolean tryPlaceGift() {
        int radius = Math.max(4, getFestivalRadius());
        for (int attempt = 0; attempt < 48; attempt++) {
            double angle = worldObj.rand.nextDouble() * Math.PI * 2.0D;
            double distance = 3.0D + Math.sqrt(worldObj.rand.nextDouble()) * Math.max(1.0D, radius - 3.0D);
            int gx = xCoord + (int) Math.round(Math.cos(angle) * distance);
            int gz = zCoord + (int) Math.round(Math.sin(angle) * distance);
            if (Math.abs(gx - xCoord) <= 2 && Math.abs(gz - zCoord) <= 2) {
                continue;
            }
            if (!worldObj.blockExists(gx, yCoord, gz)) {
                continue;
            }
            int gy = findGiftY(gx, gz);
            if (gy < 0) {
                continue;
            }
            YuleMailboxRarity rarity = YuleFestival.rollGiftRarity(worldObj.rand, stage, festivalLevel);
            worldObj.setBlock(gx, gy, gz, ModBlocks.yuleGift, 0, 3);
            TileEntity placedTile = worldObj.getTileEntity(gx, gy, gz);
            if (placedTile instanceof TileEntityYuleDecor) {
                ((TileEntityYuleDecor) placedTile).setGiftRarity(rarity);
                placedTile.markDirty();
            }
            return true;
        }
        return false;
    }

    private int findGiftY(int gx, int gz) {
        int top = worldObj.getTopSolidOrLiquidBlock(gx, gz);
        int maxHeight = worldObj.getHeight() - 2;
        if (top > maxHeight) {
            top = maxHeight;
        }
        if (top < 2) {
            return -1;
        }
        int minY = Math.max(1, top - 10);
        List<Integer> candidates = new ArrayList<Integer>();
        for (int y = top; y >= minY; y--) {
            if (!worldObj.blockExists(gx, y, gz)) {
                continue;
            }
            Block ground = worldObj.getBlock(gx, y, gz);
            if (!World.doesBlockHaveSolidTopSurface(worldObj, gx, y, gz)) {
                continue;
            }
            if (isBadGiftGround(ground, gx, y, gz)) {
                continue;
            }
            if (!worldObj.isAirBlock(gx, y + 1, gz) || !worldObj.isAirBlock(gx, y + 2, gz)) {
                continue;
            }
            boolean sky = worldObj.canBlockSeeTheSky(gx, y + 1, gz);
            boolean lit = worldObj.getBlockLightValue(gx, y + 1, gz) >= 7;
            if (sky || lit) {
                candidates.add(y + 1);
            }
        }
        if (candidates.isEmpty()) {
            return -1;
        }
        // Topmost candidate is usually the surface; lower candidates can be a player house floor or a roof terrace.
        return candidates.get(worldObj.rand.nextInt(candidates.size()));
    }

    private boolean isBadGiftGround(Block block, int x, int y, int z) {
        if (block == ModBlocks.yuleTree || block == ModBlocks.yuleGift
            || ModBlocks.isYuleDecoration(block)
            || block == ModBlocks.yuleTable
            || block == ModBlocks.yuleMailbox) {
            return true;
        }
        if (block.getMaterial() != null && block.getMaterial()
            .isLiquid()) {
            return true;
        }
        return block.isLeaves(worldObj, x, y, z);
    }

    private void applyBlessing() {
        int radius = getBlessingRadius();
        if (radius <= 0 || !festivalLeader) {
            return;
        }
        YuleBlessing active = getBlessing();
        int duration = Math.max(20, Config.treeBlessingRefreshTicks) + 40;
        double radiusSq = (double) radius * radius;
        double minY = yCoord - 4.0D;
        double maxY = yCoord + TREE_HEIGHTS[stage] + 4.0D;
        for (Object entry : worldObj.playerEntities) {
            if (!(entry instanceof EntityPlayer)) {
                continue;
            }
            EntityPlayer player = (EntityPlayer) entry;
            double dx = player.posX - (xCoord + 0.5D);
            double dz = player.posZ - (zCoord + 0.5D);
            if (dx * dx + dz * dz <= radiusSq && player.posY >= minY && player.posY <= maxY) {
                active.apply(player, stage, duration);
            }
        }
    }

    public void setBlessing(int index) {
        YuleBlessing[] values = YuleBlessing.values();
        int next = index % values.length;
        if (next < 0) {
            next += values.length;
        }
        if (next != blessing) {
            blessing = next;
            blessCooldown = 0;
            if (worldObj != null && !worldObj.isRemote) {
                worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, "random.orb", 0.7F, 1.4F);
            }
        }
        sync();
    }

    /** Right-clicking the tree with a Frozen Star feeds one small holiday spark into the current stage. */
    public boolean applyStarSpark() {
        if (stage >= MAX_STAGE) {
            return false;
        }
        boolean changed = false;
        for (int i = 0; i < STAGE_ASPECTS[stage].length; i++) {
            Aspect aspect = STAGE_ASPECTS[stage][i];
            int missing = STAGE_AMOUNTS[stage][i] - fed.getAmount(aspect);
            if (missing > 0) {
                fed.add(aspect, Math.min(2, missing));
                changed = true;
            }
        }
        if (!changed) {
            return false;
        }
        if (worldObj != null && !worldObj.isRemote) {
            worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, "random.orb", 0.8F, 1.5F);
            float height = TREE_HEIGHTS[stage];
            for (int i = 0; i < 18; i++) {
                double angle = (Math.PI * 2.0D * i) / 18.0D;
                double radius = 0.4D + height * 0.12D;
                worldObj.spawnParticle(
                    "happyVillager",
                    xCoord + 0.5D + Math.cos(angle) * radius,
                    yCoord + 1.0D + Math.random() * height * 0.6D,
                    zCoord + 0.5D + Math.sin(angle) * radius,
                    0.0D,
                    0.04D,
                    0.0D);
            }
        }
        if (isStageComplete()) {
            advanceStage();
        } else {
            sync();
        }
        return true;
    }

    /** Admin command helper: jump to a stage and refresh visuals, festival zone and gifts. */
    public void setStageForCommand(int newStage) {
        int clamped = Math.max(0, Math.min(MAX_STAGE, newStage));
        stage = clamped;
        fed.aspects.clear();
        feedCooldown = Math.max(5, Config.treeFeedIntervalTicks);
        blessCooldown = 0;
        festivalCooldown = 0;
        giftCooldown = 0;
        refreshFestivalNow();
        sync();
        spawnGiftBlocks(1);
    }

    /** Admin command helper: complete the current stage's essentia requirements. */
    public void completeCurrentStageForCommand() {
        if (stage >= MAX_STAGE) {
            return;
        }
        for (int i = 0; i < STAGE_ASPECTS[stage].length; i++) {
            Aspect aspect = STAGE_ASPECTS[stage][i];
            int missing = STAGE_AMOUNTS[stage][i] - fed.getAmount(aspect);
            if (missing > 0) {
                fed.add(aspect, missing);
            }
        }
        advanceStage();
    }

    @Override
    public void sync() {
        YuleSyncHelper.sync(this);
    }

    // ---- IInventory: three hanging-decoration slots ----

    @Override
    public int getSizeInventory() {
        return ornaments.length;
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        return index >= 0 && index < ornaments.length ? ornaments[index] : null;
    }

    @Override
    public ItemStack decrStackSize(int index, int amount) {
        if (index < 0 || index >= ornaments.length || ornaments[index] == null) {
            return null;
        }
        ItemStack stack = ornaments[index];
        if (stack.stackSize <= amount) {
            ornaments[index] = null;
        } else {
            ItemStack split = stack.splitStack(amount);
            if (split.stackSize <= 0) {
                split = null;
            }
            stack = split;
        }
        onOrnamentChanged();
        return stack;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int index) {
        if (index < 0 || index >= ornaments.length) {
            return null;
        }
        ItemStack stack = ornaments[index];
        ornaments[index] = null;
        return stack;
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        if (index < 0 || index >= ornaments.length) {
            return;
        }
        if (stack != null && stack.stackSize > getInventoryStackLimit()) {
            stack.stackSize = getInventoryStackLimit();
        }
        ornaments[index] = stack;
        onOrnamentChanged();
    }

    private void onOrnamentChanged() {
        if (worldObj != null && !worldObj.isRemote) {
            refreshFestivalNow();
            sync();
        }
    }

    @Override
    public String getInventoryName() {
        return "container.thaumicyule.yule_tree";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        if (index < 0 || index >= ornaments.length) {
            return false;
        }
        YuleHangingCategory category = YuleHangingCategory.values()[index];
        YuleHangingVariant variant = YuleHangingRegistry.byItemStack(stack);
        if (variant == null || variant.getCategory() != category) {
            return false;
        }
        return stage >= variant.getMinTreeStage() && getFestivalLevel() >= variant.getMinFestivalLevel();
    }

    @Override
    public void markDirty() {
        super.markDirty();
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        if (worldObj == null || worldObj.getTileEntity(xCoord, yCoord, zCoord) != this) {
            return false;
        }
        return player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 144.0D;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        stage = Math.max(0, Math.min(MAX_STAGE, tag.getInteger("Stage")));
        fed.aspects.clear();
        if (tag.hasKey("Fed")) {
            fed.readFromNBT(tag, "Fed");
        }
        blessing = YuleBlessing.byIndex(tag.getInteger("Blessing"))
            .ordinal();
        jarsFound = tag.getInteger("Jars");
        for (int i = 0; i < ornaments.length; i++) {
            String key = "Ornament" + i;
            ornaments[i] = tag.hasKey(key) ? ItemStack.loadItemStackFromNBT(tag.getCompoundTag(key)) : null;
        }
        festivalLevel = tag.hasKey("FestivalLevel") ? Math.max(1, tag.getInteger("FestivalLevel")) : 1;
        festivalPoints = tag.getInteger("FestivalPoints");
        festivalRadius = tag.getInteger("FestivalRadius");
        festivalTreePoints = tag.getInteger("FestivalTreePoints");
        festivalOrnamentPoints = tag.getInteger("FestivalOrnamentPoints");
        festivalDecorationCount = tag.getInteger("FestivalDecorations");
        festivalTableCount = tag.getInteger("FestivalTables");
        festivalSetTableCount = tag.getInteger("FestivalSetTables");
        festivalTablePoints = tag.getInteger("FestivalTablePoints");
        festivalGiftsCount = tag.getInteger("FestivalGifts");
        festivalGiftsMax = tag.getInteger("FestivalGiftsMax");
        festivalGiftsRemaining = tag.getInteger("FestivalGiftsRemaining");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("Stage", stage);
        fed.writeToNBT(tag, "Fed");
        tag.setInteger("Blessing", blessing);
        tag.setInteger("Jars", jarsFound);
        for (int i = 0; i < ornaments.length; i++) {
            if (ornaments[i] != null) {
                NBTTagCompound itemTag = new NBTTagCompound();
                ornaments[i].writeToNBT(itemTag);
                tag.setTag("Ornament" + i, itemTag);
            }
        }
        tag.setInteger("FestivalLevel", festivalLevel);
        tag.setInteger("FestivalPoints", festivalPoints);
        tag.setInteger("FestivalRadius", festivalRadius);
        tag.setInteger("FestivalTreePoints", festivalTreePoints);
        tag.setInteger("FestivalOrnamentPoints", festivalOrnamentPoints);
        tag.setInteger("FestivalDecorations", festivalDecorationCount);
        tag.setInteger("FestivalTables", festivalTableCount);
        tag.setInteger("FestivalSetTables", festivalSetTableCount);
        tag.setInteger("FestivalTablePoints", festivalTablePoints);
        tag.setInteger("FestivalGifts", festivalGiftsCount);
        tag.setInteger("FestivalGiftsMax", festivalGiftsMax);
        tag.setInteger("FestivalGiftsRemaining", festivalGiftsRemaining);
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(xCoord - 9, yCoord, zCoord - 9, xCoord + 10, yCoord + 36, zCoord + 10);
    }
}
