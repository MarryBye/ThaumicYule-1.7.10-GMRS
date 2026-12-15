package com.marrybye.thaumicyule.common.tile;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleBlessing;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;
import com.marrybye.thaumicyule.common.game.YulePassive;

/**
 * Holiday Planning Table block entity. It anchors one holiday mood region: placed first without a tree the region is
 * 5x5 and inactive, and once a Thaum-Yolka is inside it the table scans the region, stores the mood snapshot synced to
 * clients, spawns gifts and applies the selected blessing/passives.
 */
public class TileEntityYulePlanner extends net.minecraft.tileentity.TileEntity implements IYuleSyncable {

    private int blessing;
    private int passiveMask;

    private boolean regionActive;
    private int moodLevel;
    private int moodPoints;
    private int pointsForCurrent;
    private int pointsForNext = -1;
    private int pointsToNext;
    private int regionHalfExtent;
    private int regionMinY;
    private int regionMaxY;
    private int treeX;
    private int treeY;
    private int treeZ;
    private int treeStage;
    private int treePoints;
    private int ornamentPoints;
    private int decorationCount;
    private int decorationPoints;
    private int snowCount;
    private int snowPoints;
    private int tableCount;
    private int setTableCount;
    private int tablePoints;
    private int giftsCount;
    private int giftsMax;
    private int giftsRemaining;
    private int giftIntervalTicks;

    private int scanCooldown;
    private int effectCooldown;
    private int giftCooldown;

    public int getBlessingIndex() {
        return blessing;
    }

    public YuleBlessing getBlessing() {
        return YuleBlessing.byIndex(blessing);
    }

    public int getPassiveMask() {
        return passiveMask;
    }

    public boolean isPassiveEnabled(YulePassive passive) {
        return passive != null && passive.isUnlocked(moodLevel) && (passiveMask & passive.getBit()) != 0;
    }

    public boolean isRegionActive() {
        return regionActive;
    }

    public int getMoodLevel() {
        return moodLevel;
    }

    public int getMoodPoints() {
        return moodPoints;
    }

    public int getPointsForCurrent() {
        return pointsForCurrent;
    }

    public int getPointsForNext() {
        return pointsForNext;
    }

    public int getPointsToNext() {
        return pointsToNext;
    }

    public int getRegionHalfExtent() {
        return regionHalfExtent > 0 ? regionHalfExtent : YuleFestival.getHalfExtent(1);
    }

    public int getRegionMinY() {
        return regionMaxY > regionMinY ? regionMinY : yCoord - 8;
    }

    public int getRegionMaxY() {
        return regionMaxY > regionMinY ? regionMaxY : yCoord + 16;
    }

    public int getTreeX() {
        return treeX;
    }

    public int getTreeY() {
        return treeY;
    }

    public int getTreeZ() {
        return treeZ;
    }

    public int getTreeStage() {
        return treeStage;
    }

    public int getTreePoints() {
        return treePoints;
    }

    public int getOrnamentPoints() {
        return ornamentPoints;
    }

    public int getDecorationCount() {
        return decorationCount;
    }

    public int getDecorationPoints() {
        return decorationPoints;
    }

    public int getSnowCount() {
        return snowCount;
    }

    public int getSnowPoints() {
        return snowPoints;
    }

    public int getTableCount() {
        return tableCount;
    }

    public int getSetTableCount() {
        return setTableCount;
    }

    public int getTablePoints() {
        return tablePoints;
    }

    public int getGiftsCount() {
        return giftsCount;
    }

    public int getGiftsMax() {
        return giftsMax;
    }

    public int getGiftsRemaining() {
        return giftsRemaining;
    }

    public int getGiftIntervalTicks() {
        return giftIntervalTicks;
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
        if (scanCooldown > 0) {
            scanCooldown--;
        } else {
            scanCooldown = Math.max(20, Config.festivalRefreshTicks);
            refreshRegionNow();
        }
        if (effectCooldown > 0) {
            effectCooldown--;
        } else {
            effectCooldown = Math.max(20, Config.treeBlessingRefreshTicks);
            applyRegionEffects();
        }
        if (giftCooldown > 0) {
            giftCooldown--;
        } else if (regionActive && moodLevel > 0) {
            giftCooldown = Math.max(40, giftIntervalTicks);
            if (giftsCount < giftsMax) {
                spawnGiftBlocks(1);
            }
        } else {
            giftCooldown = 20;
        }
    }

    public void refreshRegionNow() {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        YuleFestival.Snapshot snap = YuleFestival.compute(this);
        boolean changed = regionActive != snap.active || moodLevel != snap.level
            || moodPoints != snap.points
            || pointsForCurrent != snap.pointsForCurrent
            || pointsForNext != snap.pointsForNext
            || pointsToNext != snap.pointsToNext
            || regionHalfExtent != snap.halfExtent
            || regionMinY != snap.regionMinY
            || regionMaxY != snap.regionMaxY
            || treeX != snap.treeX
            || treeY != snap.treeY
            || treeZ != snap.treeZ
            || treeStage != snap.treeStage
            || treePoints != snap.treePoints
            || ornamentPoints != snap.ornamentPoints
            || decorationCount != snap.decorationCount
            || decorationPoints != snap.decorationPoints
            || snowCount != snap.snowCount
            || snowPoints != snap.snowPoints
            || tableCount != snap.tableCount
            || setTableCount != snap.setTableCount
            || tablePoints != snap.tablePoints
            || giftsCount != snap.giftsCount
            || giftsMax != snap.giftsMax
            || giftsRemaining != snap.giftsRemaining
            || giftIntervalTicks != snap.giftIntervalTicks;
        regionActive = snap.active;
        moodLevel = snap.level;
        moodPoints = snap.points;
        pointsForCurrent = snap.pointsForCurrent;
        pointsForNext = snap.pointsForNext;
        pointsToNext = snap.pointsToNext;
        regionHalfExtent = snap.halfExtent;
        regionMinY = snap.regionMinY;
        regionMaxY = snap.regionMaxY;
        treeX = snap.treeX;
        treeY = snap.treeY;
        treeZ = snap.treeZ;
        treeStage = snap.treeStage;
        treePoints = snap.treePoints;
        ornamentPoints = snap.ornamentPoints;
        decorationCount = snap.decorationCount;
        decorationPoints = snap.decorationPoints;
        snowCount = snap.snowCount;
        snowPoints = snap.snowPoints;
        tableCount = snap.tableCount;
        setTableCount = snap.setTableCount;
        tablePoints = snap.tablePoints;
        giftsCount = snap.giftsCount;
        giftsMax = snap.giftsMax;
        giftsRemaining = snap.giftsRemaining;
        giftIntervalTicks = snap.giftIntervalTicks;
        if (changed) {
            sync();
        }
    }

    private void applyRegionEffects() {
        if (worldObj == null || !regionActive || moodLevel <= 0) {
            return;
        }
        int duration = Math.max(20, Config.treeBlessingRefreshTicks) + 40;
        YuleBlessing active = getBlessing();
        boolean frostlight = isPassiveEnabled(YulePassive.FROSTLIGHT);
        boolean hearthward = isPassiveEnabled(YulePassive.HEARTHWARD);
        for (Object entry : worldObj.playerEntities) {
            if (!(entry instanceof EntityPlayer)) {
                continue;
            }
            EntityPlayer player = (EntityPlayer) entry;
            if (!YuleFestival.isInsideRegion(this, player.posX, player.posY, player.posZ)) {
                continue;
            }
            active.apply(player, moodLevel, duration);
            if (frostlight) {
                applyPotion(player, Potion.nightVision, duration, 0);
            }
            if (hearthward) {
                applyPotion(player, Potion.fireResistance, duration, 0);
            }
        }
    }

    private static void applyPotion(EntityPlayer player, Potion potion, int durationTicks, int amplifier) {
        PotionEffect existing = player.getActivePotionEffect(potion);
        if (existing != null && existing.getDuration() >= durationTicks && existing.getAmplifier() >= amplifier) {
            return;
        }
        player.addPotionEffect(new PotionEffect(potion.id, durationTicks, amplifier, true));
    }

    public int spawnGiftBlocks(int count) {
        if (worldObj == null || worldObj.isRemote) {
            return 0;
        }
        int placed = 0;
        for (int i = 0; i < count && giftsCount < giftsMax; i++) {
            if (!tryPlaceGift()) {
                break;
            }
            giftsCount++;
            giftsRemaining = Math.max(0, giftsMax - giftsCount);
            placed++;
        }
        if (placed > 0) {
            worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "random.chestopen", 0.7F, 1.25F);
            sync();
        }
        return placed;
    }

    private boolean tryPlaceGift() {
        int half = Math.max(1, getRegionHalfExtent());
        for (int attempt = 0; attempt < 64; attempt++) {
            int dx = worldObj.rand.nextInt(half * 2 + 1) - half;
            int dz = worldObj.rand.nextInt(half * 2 + 1) - half;
            if (dx == 0 && dz == 0) {
                continue;
            }
            int gx = xCoord + dx;
            int gz = zCoord + dz;
            if (!worldObj.blockExists(gx, yCoord, gz)) {
                continue;
            }
            int gy = findGiftY(gx, gz);
            if (gy < 0) {
                continue;
            }
            int bonus = isPassiveEnabled(YulePassive.FORTUNE) ? 3 : 0;
            YuleMailboxRarity rarity = YuleFestival.rollGiftRarity(worldObj.rand, treeStage, moodLevel, bonus);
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
            int placeY = y + 1;
            if (placeY < getRegionMinY() || placeY > getRegionMaxY()) {
                continue;
            }
            if (!worldObj.isAirBlock(gx, placeY, gz) || !worldObj.isAirBlock(gx, placeY + 1, gz)) {
                continue;
            }
            boolean sky = worldObj.canBlockSeeTheSky(gx, placeY, gz);
            boolean lit = worldObj.getBlockLightValue(gx, placeY, gz) >= 7;
            if (sky || lit) {
                candidates.add(placeY);
            }
        }
        if (candidates.isEmpty()) {
            return -1;
        }
        return candidates.get(worldObj.rand.nextInt(candidates.size()));
    }

    private boolean isBadGiftGround(Block block, int x, int y, int z) {
        if (block == ModBlocks.yuleTree || block == ModBlocks.yuleGift
            || ModBlocks.isYuleDecoration(block)
            || block == ModBlocks.yuleTable
            || block == ModBlocks.yuleMailbox
            || block == ModBlocks.yulePlanner) {
            return true;
        }
        if (block.getMaterial() != null && block.getMaterial()
            .isLiquid()) {
            return true;
        }
        return block.isLeaves(worldObj, x, y, z);
    }

    public void setBlessing(int index) {
        YuleBlessing[] values = YuleBlessing.values();
        int next = index % values.length;
        if (next < 0) {
            next += values.length;
        }
        if (next != blessing) {
            blessing = next;
            effectCooldown = 0;
            if (worldObj != null && !worldObj.isRemote) {
                worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "random.orb", 0.7F, 1.4F);
            }
        }
        sync();
    }

    public void togglePassive(int index) {
        YulePassive passive = YulePassive.byIndex(index);
        if (passive == null || !passive.isUnlocked(moodLevel)) {
            return;
        }
        passiveMask ^= passive.getBit();
        effectCooldown = 0;
        if (worldObj != null && !worldObj.isRemote) {
            worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "random.click", 0.7F, 1.2F);
        }
        refreshRegionNow();
        sync();
    }

    @Override
    public void sync() {
        YuleSyncHelper.sync(this);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        blessing = YuleBlessing.byIndex(tag.getInteger("Blessing"))
            .ordinal();
        passiveMask = tag.getInteger("PassiveMask") & 0xF;
        regionActive = tag.getBoolean("RegionActive");
        moodLevel = tag.getInteger("MoodLevel");
        moodPoints = tag.getInteger("MoodPoints");
        pointsForCurrent = tag.getInteger("PointsForCurrent");
        pointsForNext = tag.hasKey("PointsForNext") ? tag.getInteger("PointsForNext") : -1;
        pointsToNext = tag.getInteger("PointsToNext");
        regionHalfExtent = tag.getInteger("RegionHalfExtent");
        regionMinY = tag.getInteger("RegionMinY");
        regionMaxY = tag.getInteger("RegionMaxY");
        treeX = tag.getInteger("TreeX");
        treeY = tag.getInteger("TreeY");
        treeZ = tag.getInteger("TreeZ");
        treeStage = tag.getInteger("TreeStage");
        treePoints = tag.getInteger("TreePoints");
        ornamentPoints = tag.getInteger("OrnamentPoints");
        decorationCount = tag.getInteger("DecorationCount");
        decorationPoints = tag.getInteger("DecorationPoints");
        snowCount = tag.getInteger("SnowCount");
        snowPoints = tag.getInteger("SnowPoints");
        tableCount = tag.getInteger("TableCount");
        setTableCount = tag.getInteger("SetTableCount");
        tablePoints = tag.getInteger("TablePoints");
        giftsCount = tag.getInteger("GiftsCount");
        giftsMax = tag.getInteger("GiftsMax");
        giftsRemaining = tag.getInteger("GiftsRemaining");
        giftIntervalTicks = tag.getInteger("GiftIntervalTicks");
        scanCooldown = 0;
        effectCooldown = 0;
        giftCooldown = 0;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("Blessing", blessing);
        tag.setInteger("PassiveMask", passiveMask);
        tag.setBoolean("RegionActive", regionActive);
        tag.setInteger("MoodLevel", moodLevel);
        tag.setInteger("MoodPoints", moodPoints);
        tag.setInteger("PointsForCurrent", pointsForCurrent);
        tag.setInteger("PointsForNext", pointsForNext);
        tag.setInteger("PointsToNext", pointsToNext);
        tag.setInteger("RegionHalfExtent", regionHalfExtent);
        tag.setInteger("RegionMinY", regionMinY);
        tag.setInteger("RegionMaxY", regionMaxY);
        tag.setInteger("TreeX", treeX);
        tag.setInteger("TreeY", treeY);
        tag.setInteger("TreeZ", treeZ);
        tag.setInteger("TreeStage", treeStage);
        tag.setInteger("TreePoints", treePoints);
        tag.setInteger("OrnamentPoints", ornamentPoints);
        tag.setInteger("DecorationCount", decorationCount);
        tag.setInteger("DecorationPoints", decorationPoints);
        tag.setInteger("SnowCount", snowCount);
        tag.setInteger("SnowPoints", snowPoints);
        tag.setInteger("TableCount", tableCount);
        tag.setInteger("SetTableCount", setTableCount);
        tag.setInteger("TablePoints", tablePoints);
        tag.setInteger("GiftsCount", giftsCount);
        tag.setInteger("GiftsMax", giftsMax);
        tag.setInteger("GiftsRemaining", giftsRemaining);
        tag.setInteger("GiftIntervalTicks", giftIntervalTicks);
    }
}
