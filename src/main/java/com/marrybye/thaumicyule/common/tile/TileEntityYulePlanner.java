package com.marrybye.thaumicyule.common.tile;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleEffect;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;
import com.marrybye.thaumicyule.common.game.YulePassive;

/**
 * Holiday Planning Table block entity. It anchors one holiday mood region; snow, decorations and tables can raise
 * mood even without a tree, but the top level needs a tree. The table scans the region, stores the mood snapshot synced
 * to clients, spawns gifts and applies the selected holiday effects and passive upgrades.
 */
public class TileEntityYulePlanner extends net.minecraft.tileentity.TileEntity implements IYuleSyncable {

    private int effectMask;
    private final int[] effectLevels = new int[YuleEffect.values().length];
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
    private boolean treePresent;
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

    public int getPassiveMask() {
        return passiveMask & YulePassive.ALL_BITS;
    }

    public boolean isPassiveEnabled(YulePassive passive) {
        return passive != null && passive.isUnlocked(moodLevel) && (getPassiveMask() & passive.getBit()) != 0;
    }

    public boolean isEffectSelected(YuleEffect effect) {
        return effect != null && (effectMask & effect.getBit()) != 0;
    }

    public boolean isEffectSelected(int index) {
        return isEffectSelected(YuleEffect.byIndex(index));
    }

    public int getEffectAmplifier(YuleEffect effect) {
        if (effect == null) {
            return 0;
        }
        return Math.max(0, Math.min(YuleEffect.MAX_LEVEL - 1, effectLevels[effect.getIndex()]));
    }

    /** Display level 1..4 for an effect (stored amplifier + 1). */
    public int getEffectDisplayLevel(YuleEffect effect) {
        return getEffectAmplifier(effect) + 1;
    }

    public int getSelectedEffectCount() {
        return Integer.bitCount(effectMask);
    }

    public int getSpentEffectPoints() {
        int spent = 0;
        for (int level : effectLevels) {
            spent += level;
        }
        return spent;
    }

    public int getTotalEffectPoints() {
        return YuleEffect.getTotalPoints(moodLevel);
    }

    public int getAvailableEffectPoints() {
        return Math.max(0, getTotalEffectPoints() - getSpentEffectPoints());
    }

    public int getMaxSelectedEffects() {
        int base = YuleEffect.getBaseMaxSelected(moodLevel);
        if (isPassiveEnabled(YulePassive.FOCUS)) {
            base++;
        }
        return base;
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

    public boolean hasTree() {
        return treePresent;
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
            || treePresent != snap.treePresent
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
        treePresent = snap.treePresent;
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
        if (enforceEffectLimits()) {
            changed = true;
        }
        if (changed) {
            sync();
        }
    }

    /** Drops selections and invested levels that are no longer allowed after a mood level change. */
    private boolean enforceEffectLimits() {
        boolean changed = false;
        for (YuleEffect effect : YuleEffect.values()) {
            if (effect.isUnlocked(moodLevel)) {
                continue;
            }
            if (effectLevels[effect.getIndex()] != 0) {
                effectLevels[effect.getIndex()] = 0;
                changed = true;
            }
            if ((effectMask & effect.getBit()) != 0) {
                effectMask &= ~effect.getBit();
                changed = true;
            }
        }
        int maxSelected = Math.max(0, YuleEffect.getBaseMaxSelected(moodLevel) + focusBonus());
        int selected = Integer.bitCount(effectMask);
        for (int i = YuleEffect.values().length - 1; i >= 0 && selected > maxSelected; i--) {
            int bit = 1 << i;
            if ((effectMask & bit) != 0) {
                effectMask &= ~bit;
                selected--;
                changed = true;
            }
        }
        int totalPoints = Math.max(0, moodLevel - 2);
        int spent = getSpentEffectPoints();
        while (spent > totalPoints) {
            int reduced = -1;
            for (int i = effectLevels.length - 1; i >= 0; i--) {
                if (effectLevels[i] > 0) {
                    effectLevels[i]--;
                    reduced = i;
                    spent--;
                    changed = true;
                    break;
                }
            }
            if (reduced < 0) {
                break;
            }
        }
        return changed;
    }

    private int focusBonus() {
        return YulePassive.FOCUS.isUnlocked(moodLevel) && (getPassiveMask() & YulePassive.FOCUS.getBit()) != 0 ? 1 : 0;
    }

    private void applyRegionEffects() {
        if (worldObj == null || !regionActive || moodLevel <= 0) {
            return;
        }
        int duration = Math.max(20, Config.treeBlessingRefreshTicks) + 40;
        for (Object entry : worldObj.playerEntities) {
            if (!(entry instanceof EntityPlayer)) {
                continue;
            }
            EntityPlayer player = (EntityPlayer) entry;
            if (!YuleFestival.isInsideRegion(this, player.posX, player.posY, player.posZ)) {
                continue;
            }
            for (YuleEffect effect : YuleEffect.values()) {
                if (effect.isUnlocked(moodLevel) && isEffectSelected(effect)) {
                    effect.apply(player, getEffectAmplifier(effect), duration);
                }
            }
        }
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
        // Full 15-block clearance from the tree at level 4+; smaller regions cannot fit a full 15-block ring around
        // a centered tree, so they use the largest clearance that still leaves spawnable surface points.
        int minTreeDistance = treePresent ? Math.min(15, Math.max(2, half)) : 0;
        for (int attempt = 0; attempt < 96; attempt++) {
            int dx = worldObj.rand.nextInt(half * 2 + 1) - half;
            int dz = worldObj.rand.nextInt(half * 2 + 1) - half;
            if (dx == 0 && dz == 0) {
                continue;
            }
            int gx = xCoord + dx;
            int gz = zCoord + dz;
            if (treePresent) {
                double tx = treeX + 0.5D - (gx + 0.5D);
                double tz = treeZ + 0.5D - (gz + 0.5D);
                if (tx * tx + tz * tz < (double) minTreeDistance * (double) minTreeDistance) {
                    continue;
                }
            }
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

    /** Places gifts only on the top surface (highest solid block in the column or up to 4 blocks down for leaves). */
    private int findGiftY(int gx, int gz) {
        int top = worldObj.getTopSolidOrLiquidBlock(gx, gz);
        int maxHeight = worldObj.getHeight() - 2;
        if (top > maxHeight) {
            top = maxHeight;
        }
        if (top < 2) {
            return -1;
        }
        int minY = Math.max(1, top - 4);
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
            return placeY;
        }
        return -1;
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

    public void toggleEffect(int index) {
        YuleEffect effect = YuleEffect.byIndex(index);
        if (effect == null || !effect.isUnlocked(moodLevel)) {
            return;
        }
        int bit = effect.getBit();
        if ((effectMask & bit) != 0) {
            effectMask &= ~bit;
        } else {
            if (getSelectedEffectCount() >= getMaxSelectedEffects()) {
                return;
            }
            effectMask |= bit;
        }
        effectCooldown = 0;
        playClick();
        sync();
    }

    public void changeEffectLevel(int index, int delta) {
        YuleEffect effect = YuleEffect.byIndex(index);
        if (effect == null || !effect.isUnlocked(moodLevel) || delta == 0) {
            return;
        }
        int current = effectLevels[effect.getIndex()];
        if (delta > 0) {
            if (current >= YuleEffect.MAX_LEVEL - 1 || getAvailableEffectPoints() <= 0) {
                return;
            }
            effectLevels[effect.getIndex()] = current + 1;
        } else if (current > 0) {
            effectLevels[effect.getIndex()] = current - 1;
        } else {
            return;
        }
        effectCooldown = 0;
        playClick();
        sync();
    }

    public void togglePassive(int index) {
        YulePassive passive = YulePassive.byIndex(index);
        if (passive == null || !passive.isUnlocked(moodLevel)) {
            return;
        }
        passiveMask ^= passive.getBit();
        passiveMask &= YulePassive.ALL_BITS;
        effectCooldown = 0;
        playClick();
        if (passive == YulePassive.FOCUS) {
            enforceEffectLimits();
        }
        refreshRegionNow();
        sync();
    }

    private void playClick() {
        if (worldObj != null && !worldObj.isRemote) {
            worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "random.click", 0.7F, 1.2F);
        }
    }

    @Override
    public void sync() {
        YuleSyncHelper.sync(this);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        effectMask = tag.getInteger("EffectMask");
        int[] storedLevels = tag.getIntArray("EffectLevels");
        for (int i = 0; i < effectLevels.length; i++) {
            int stored = storedLevels != null && i < storedLevels.length ? storedLevels[i] : 0;
            effectLevels[i] = Math.max(0, Math.min(YuleEffect.MAX_LEVEL - 1, stored));
        }
        passiveMask = tag.getInteger("PassiveMask") & YulePassive.ALL_BITS;
        regionActive = tag.getBoolean("RegionActive");
        moodLevel = tag.getInteger("MoodLevel");
        moodPoints = tag.getInteger("MoodPoints");
        pointsForCurrent = tag.getInteger("PointsForCurrent");
        pointsForNext = tag.hasKey("PointsForNext") ? tag.getInteger("PointsForNext") : -1;
        pointsToNext = tag.getInteger("PointsToNext");
        regionHalfExtent = tag.getInteger("RegionHalfExtent");
        regionMinY = tag.getInteger("RegionMinY");
        regionMaxY = tag.getInteger("RegionMaxY");
        treePresent = tag.getBoolean("TreePresent");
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
        tag.setInteger("EffectMask", effectMask);
        tag.setIntArray("EffectLevels", effectLevels);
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
        tag.setBoolean("TreePresent", treePresent);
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

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
    }
}
