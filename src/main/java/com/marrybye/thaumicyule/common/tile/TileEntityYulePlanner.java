package com.marrybye.thaumicyule.common.tile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSnow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleEffect;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleLoot;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;
import com.marrybye.thaumicyule.common.game.YulePassive;
import com.marrybye.thaumicyule.common.game.YulePlannerRegistry;
import com.marrybye.thaumicyule.common.game.YuleSounds;

/**
 * Holiday Planning Table block entity. It anchors one holiday mood region; snow, decorations and tables can raise
 * mood even without a tree, but the top level needs a tree. The table scans the region, stores the mood snapshot synced
 * to clients, spawns gifts and applies the selected holiday effects and passive upgrades.
 */
public class TileEntityYulePlanner extends net.minecraft.tileentity.TileEntity {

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
    private int ornamentCount;
    private int ornamentPoints;
    private int decorationCount;
    private int decorationPoints;
    private int snowCount;
    private int snowPoints;
    private int tableCount;
    private int tableCap;
    private int tablePoints;
    private int giftsCount;
    private int giftsMax;
    private int giftsRemaining;
    private int giftIntervalTicks;

    private int scanCooldown;
    private int effectCooldown;
    private int giftCooldown;
    /** Positions of gifts spawned by this table, so gifts in unloaded chunks still count towards the limit. */
    private final List<int[]> spawnedGifts = new ArrayList<int[]>();
    private boolean giftsAdopted;
    /** World time of placement; the oldest table decides region access where several regions overlap. */
    private long placedAt;

    /** Player who placed this planning table; manages privacy and the allowed-player list. */
    private String owner = "";
    private boolean privateAccess;
    private final List<String> allowedPlayers = new ArrayList<String>();
    /** Server players plus the owner and allowed names, synced to clients for the access tab. */
    private final List<String> candidatePlayers = new ArrayList<String>();
    private int playerListCooldown;

    public String getOwner() {
        return owner == null ? "" : owner;
    }

    public void setOwner(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.length() > 32) {
            clean = clean.substring(0, 32);
        }
        if (!clean.equals(owner)) {
            owner = clean;
            refreshCandidatePlayers();
        }
    }

    public void ensureOwner(EntityPlayer player) {
        if ((owner == null || owner.isEmpty()) && player != null) {
            setOwner(player.getCommandSenderName());
            sync();
        }
    }

    public long getPlacedAt() {
        return placedAt;
    }

    /** Called once when the board is placed: remembers its age and starts a full gift interval. */
    public void markPlaced() {
        if (worldObj != null) {
            placedAt = worldObj.getTotalWorldTime();
            giftCooldown = YuleFestival.getGiftIntervalTicks(1, false);
        }
    }

    /** Private with a known owner; a private flag without an owner restricts nobody. */
    public boolean isEffectivelyPrivate() {
        return privateAccess && !owner.isEmpty();
    }

    public boolean isPrivateAccess() {
        return privateAccess;
    }

    public boolean isOwnerName(String name) {
        return name != null && !owner.isEmpty() && owner.equalsIgnoreCase(name);
    }

    public boolean isOwner(EntityPlayer player) {
        return player != null && isOwnerName(player.getCommandSenderName());
    }

    public boolean canManageAccess(EntityPlayer player) {
        return player != null && (owner.isEmpty() || isOwnerName(player.getCommandSenderName()));
    }

    public boolean isAllowedPlayerName(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        if (isOwnerName(name)) {
            return true;
        }
        for (int i = 0; i < allowedPlayers.size(); i++) {
            if (allowedPlayers.get(i)
                .equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    public boolean canPlayerAccess(EntityPlayer player) {
        if (!privateAccess || owner == null || owner.isEmpty()) {
            return true;
        }
        if (player == null) {
            return false;
        }
        return isOwner(player) || isAllowedPlayerName(player.getCommandSenderName());
    }

    public List<String> getAllowedPlayers() {
        return Collections.unmodifiableList(allowedPlayers);
    }

    public List<String> getCandidatePlayers() {
        return Collections.unmodifiableList(candidatePlayers);
    }

    public boolean setPrivateAccess(EntityPlayer actor, boolean value) {
        if (!canManageAccess(actor) || privateAccess == value) {
            return false;
        }
        privateAccess = value;
        refreshCandidatePlayers();
        playClick();
        sync();
        return true;
    }

    public boolean togglePrivateAccess(EntityPlayer actor) {
        return setPrivateAccess(actor, !privateAccess);
    }

    public boolean setPrivateAccessForCommand(boolean value) {
        if (privateAccess == value) {
            return false;
        }
        privateAccess = value;
        refreshCandidatePlayers();
        sync();
        return true;
    }

    public boolean toggleAllowedPlayer(String name, EntityPlayer actor) {
        if (!canManageAccess(actor) || name == null) {
            return false;
        }
        String clean = name.trim();
        if (clean.isEmpty() || clean.length() > 32 || isOwnerName(clean)) {
            return false;
        }
        if (!isCandidateName(clean)) {
            return false;
        }
        if (!removeAllowedIgnoreCase(clean)) {
            allowedPlayers.add(clean);
            sortNames(allowedPlayers);
        }
        refreshCandidatePlayers();
        playClick();
        sync();
        return true;
    }

    public boolean addAllowedPlayerForCommand(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty() || clean.length() > 32 || isOwnerName(clean)) {
            return false;
        }
        if (isAllowedPlayerName(clean)) {
            return false;
        }
        allowedPlayers.add(clean);
        sortNames(allowedPlayers);
        refreshCandidatePlayers();
        sync();
        return true;
    }

    public boolean removeAllowedPlayerForCommand(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty() || isOwnerName(clean)) {
            return false;
        }
        boolean removed = removeAllowedIgnoreCase(clean);
        if (removed) {
            refreshCandidatePlayers();
            sync();
        }
        return removed;
    }

    public void clearAllowedPlayersForCommand() {
        if (!allowedPlayers.isEmpty()) {
            allowedPlayers.clear();
            refreshCandidatePlayers();
            sync();
        }
    }

    private boolean removeAllowedIgnoreCase(String name) {
        for (int i = 0; i < allowedPlayers.size(); i++) {
            if (allowedPlayers.get(i)
                .equalsIgnoreCase(name)) {
                allowedPlayers.remove(i);
                return true;
            }
        }
        return false;
    }

    private boolean isCandidateName(String name) {
        for (int i = 0; i < candidatePlayers.size(); i++) {
            if (candidatePlayers.get(i)
                .equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    /** Updates the synced server player list; returns true when it changed. */
    public boolean refreshCandidatePlayers() {
        List<String> next = new ArrayList<String>();
        if (!owner.isEmpty()) {
            next.add(owner);
        }
        List<String> allowed = new ArrayList<String>(allowedPlayers);
        sortNames(allowed);
        for (int i = 0; i < allowed.size(); i++) {
            addNameIgnoreCase(next, allowed.get(i));
        }
        List<String> online = new ArrayList<String>();
        MinecraftServer server = MinecraftServer.getServer();
        if (server != null && server.getConfigurationManager() != null) {
            try {
                for (Object entry : server.getConfigurationManager().playerEntityList) {
                    if (entry instanceof EntityPlayerMP) {
                        online.add(((EntityPlayerMP) entry).getCommandSenderName());
                    }
                }
            } catch (RuntimeException ignored) {
                // Keep the owner/allowed list if the player list is unavailable during shutdown.
            }
        }
        sortNames(online);
        for (int i = 0; i < online.size(); i++) {
            addNameIgnoreCase(next, online.get(i));
        }
        if (next.equals(candidatePlayers)) {
            return false;
        }
        candidatePlayers.clear();
        candidatePlayers.addAll(next);
        return true;
    }

    private static void addNameIgnoreCase(List<String> list, String name) {
        if (name == null || name.isEmpty()) {
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i)
                .equalsIgnoreCase(name)) {
                return;
            }
        }
        list.add(name);
    }

    private static void sortNames(List<String> list) {
        Collections.sort(list, new Comparator<String>() {

            @Override
            public int compare(String a, String b) {
                return String.CASE_INSENSITIVE_ORDER.compare(a, b);
            }
        });
    }

    private static String joinNames(List<String> list) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                builder.append('\n');
            }
            builder.append(list.get(i));
        }
        return builder.toString();
    }

    private static void readNames(NBTTagCompound tag, String key, List<String> out) {
        out.clear();
        String stored = tag.getString(key);
        if (stored.isEmpty()) {
            return;
        }
        String[] parts = stored.split("\n");
        for (int i = 0; i < parts.length; i++) {
            String name = parts[i].trim();
            if (!name.isEmpty() && name.length() <= 32) {
                addNameIgnoreCase(out, name);
            }
        }
    }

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

    public int getOrnamentCount() {
        return ornamentCount;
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

    public int getTableCap() {
        return tableCap;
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

    public int getGiftIntervalTicks() {
        return giftIntervalTicks;
    }

    @Override
    public boolean canUpdate() {
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj == null) {
            return;
        }
        if (worldObj.isRemote) {
            return;
        }
        if (!Config.enabled) {
            return;
        }
        if (playerListCooldown > 0) {
            playerListCooldown--;
        } else {
            playerListCooldown = 40;
            if (refreshCandidatePlayers()) {
                sync();
            }
        }
        if (scanCooldown > 0) {
            scanCooldown--;
        } else {
            scanCooldown = Math.max(20, Config.festivalRefreshTicks);
            refreshRegionNow();
            // Saves the running gift timer without notifying neighbours or clients.
            worldObj.markTileEntityChunkModified(xCoord, yCoord, zCoord, this);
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
        int oldMoodLevel = moodLevel;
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
            || ornamentCount != snap.ornamentCount
            || ornamentPoints != snap.ornamentPoints
            || decorationCount != snap.decorationCount
            || decorationPoints != snap.decorationPoints
            || snowCount != snap.snowCount
            || snowPoints != snap.snowPoints
            || tableCount != snap.tableCount
            || tableCap != snap.tableCap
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
        ornamentCount = snap.ornamentCount;
        ornamentPoints = snap.ornamentPoints;
        decorationCount = snap.decorationCount;
        decorationPoints = snap.decorationPoints;
        snowCount = snap.snowCount;
        snowPoints = snap.snowPoints;
        tableCount = snap.tableCount;
        tableCap = snap.tableCap;
        tablePoints = snap.tablePoints;
        giftsCount = snap.giftsCount;
        giftsMax = snap.giftsMax;
        giftsRemaining = snap.giftsRemaining;
        giftIntervalTicks = snap.giftIntervalTicks;
        if (enforceEffectLimits()) {
            changed = true;
        }
        if (snap.active && moodLevel > oldMoodLevel) {
            celebrateMoodLevelUp();
        }
        if (changed) {
            com.marrybye.thaumicyule.ThaumicYule.debug(
                "Planner at {}, {}, {} refreshed: active={}, level={}, points={}, regionHalfExtent={}",
                xCoord,
                yCoord,
                zCoord,
                regionActive,
                moodLevel,
                moodPoints,
                regionHalfExtent);
            sync();
        }
    }

    private void celebrateMoodLevelUp() {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        YuleSounds
            .playAt(worldObj, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, YuleSounds.FESTIVAL_LEVELUP, 1.0F, 1.0F);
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
        int radius = Math.max(1, Config.treeGiftSpawnRadius);
        double radiusSq = (double) radius * (double) radius;
        int minTreeDistance = treePresent ? Math.min(15, radius) : 0;
        for (int attempt = 0; attempt < 160; attempt++) {
            double angle = worldObj.rand.nextDouble() * Math.PI * 2.0D;
            double distance = Math.sqrt(worldObj.rand.nextDouble()) * radius;
            int dx = (int) Math.round(Math.cos(angle) * distance);
            int dz = (int) Math.round(Math.sin(angle) * distance);
            if (dx == 0 && dz == 0) {
                continue;
            }
            if ((double) dx * dx + (double) dz * dz > radiusSq) {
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
            boolean fortune = isPassiveEnabled(YulePassive.FORTUNE);
            YuleMailboxRarity rarity = YuleLoot.rollGiftRarity(worldObj.rand, Math.max(1, moodLevel), fortune);
            worldObj.setBlock(gx, gy, gz, ModBlocks.yuleGift, 0, 3);
            TileEntity placedTile = worldObj.getTileEntity(gx, gy, gz);
            if (placedTile instanceof TileEntityYuleDecor) {
                TileEntityYuleDecor giftTile = (TileEntityYuleDecor) placedTile;
                giftTile.setGiftRarity(rarity);
                giftTile.setGiftPlanner(xCoord, yCoord, zCoord);
                placedTile.markDirty();
                spawnedGifts.add(new int[] { gx, gy, gz });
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
            if (!canGiftReplace(gx, placeY, gz) || !worldObj.isAirBlock(gx, placeY + 1, gz)) {
                continue;
            }
            return placeY;
        }
        return -1;
    }

    /** Gifts settle on bare ground or into a layer of snow. */
    private boolean canGiftReplace(int x, int y, int z) {
        Block block = worldObj.getBlock(x, y, z);
        return block.isAir(worldObj, x, y, z) || block instanceof BlockSnow;
    }

    /** Spawned gifts still waiting to be found; positions whose loaded block is no longer our gift are dropped. */
    public int countSpawnedGifts() {
        if (worldObj == null || worldObj.isRemote) {
            return giftsCount;
        }
        if (!giftsAdopted) {
            adoptLoadedGifts();
        }
        Iterator<int[]> iterator = spawnedGifts.iterator();
        while (iterator.hasNext()) {
            int[] pos = iterator.next();
            if (worldObj.blockExists(pos[0], pos[1], pos[2]) && !isOwnGift(pos[0], pos[1], pos[2])) {
                iterator.remove();
            }
        }
        return spawnedGifts.size();
    }

    private boolean isOwnGift(int x, int y, int z) {
        if (worldObj.getBlock(x, y, z) != ModBlocks.yuleGift) {
            return false;
        }
        TileEntity tile = worldObj.getTileEntity(x, y, z);
        if (!(tile instanceof TileEntityYuleDecor)) {
            return false;
        }
        TileEntityYuleDecor gift = (TileEntityYuleDecor) tile;
        return gift.hasGiftPlanner() && gift.getGiftPlannerX() == xCoord
            && gift.getGiftPlannerY() == yCoord
            && gift.getGiftPlannerZ() == zCoord;
    }

    /** A new table on an old spot takes over the gifts its predecessor left in loaded chunks. */
    private void adoptLoadedGifts() {
        giftsAdopted = true;
        for (Object entry : worldObj.loadedTileEntityList) {
            if (entry instanceof TileEntityYuleDecor) {
                TileEntityYuleDecor tile = (TileEntityYuleDecor) entry;
                if (tile.hasGiftPlanner() && isOwnGift(tile.xCoord, tile.yCoord, tile.zCoord)) {
                    spawnedGifts.add(new int[] { tile.xCoord, tile.yCoord, tile.zCoord });
                }
            }
        }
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
        ornamentCount = tag.getInteger("OrnamentCount");
        ornamentPoints = tag.getInteger("OrnamentPoints");
        decorationCount = tag.getInteger("DecorationCount");
        decorationPoints = tag.getInteger("DecorationPoints");
        snowCount = tag.getInteger("SnowCount");
        snowPoints = tag.getInteger("SnowPoints");
        tableCount = tag.getInteger("TableCount");
        tableCap = tag.hasKey("TableCap") ? tag.getInteger("TableCap") : YuleFestival.getTableCap(moodLevel);
        tablePoints = tag.getInteger("TablePoints");
        giftsCount = tag.getInteger("GiftsCount");
        giftsMax = tag.getInteger("GiftsMax");
        giftsRemaining = tag.getInteger("GiftsRemaining");
        giftIntervalTicks = tag.getInteger("GiftIntervalTicks");
        owner = tag.hasKey("Owner") ? tag.getString("Owner")
            .trim() : "";
        if (owner.length() > 32) {
            owner = owner.substring(0, 32);
        }
        privateAccess = tag.getBoolean("PrivateAccess");
        readNames(tag, "AllowedPlayers", allowedPlayers);
        readNames(tag, "CandidatePlayers", candidatePlayers);
        if (!owner.isEmpty()) {
            addNameIgnoreCase(candidatePlayers, owner);
        }
        for (int i = 0; i < allowedPlayers.size(); i++) {
            addNameIgnoreCase(candidatePlayers, allowedPlayers.get(i));
        }
        scanCooldown = 0;
        effectCooldown = 0;
        playerListCooldown = 0;
        placedAt = tag.getLong("PlacedAt");
        giftCooldown = tag.hasKey("GiftCooldown") ? tag.getInteger("GiftCooldown") : giftIntervalTicks;
        spawnedGifts.clear();
        giftsAdopted = tag.hasKey("SpawnedGifts");
        int[] packed = tag.getIntArray("SpawnedGifts");
        for (int i = 0; i + 2 < packed.length; i += 3) {
            spawnedGifts.add(new int[] { packed[i], packed[i + 1], packed[i + 2] });
        }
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
        tag.setInteger("OrnamentCount", ornamentCount);
        tag.setInteger("OrnamentPoints", ornamentPoints);
        tag.setInteger("DecorationCount", decorationCount);
        tag.setInteger("DecorationPoints", decorationPoints);
        tag.setInteger("SnowCount", snowCount);
        tag.setInteger("SnowPoints", snowPoints);
        tag.setInteger("TableCount", tableCount);
        tag.setInteger("TableCap", tableCap);
        tag.setInteger("TablePoints", tablePoints);
        tag.setInteger("GiftsCount", giftsCount);
        tag.setInteger("GiftsMax", giftsMax);
        tag.setInteger("GiftsRemaining", giftsRemaining);
        tag.setInteger("GiftIntervalTicks", giftIntervalTicks);
        tag.setLong("PlacedAt", placedAt);
        tag.setInteger("GiftCooldown", giftCooldown);
        if (giftsAdopted) {
            int[] packed = new int[spawnedGifts.size() * 3];
            for (int i = 0; i < spawnedGifts.size(); i++) {
                System.arraycopy(spawnedGifts.get(i), 0, packed, i * 3, 3);
            }
            tag.setIntArray("SpawnedGifts", packed);
        }
        if (!owner.isEmpty()) {
            tag.setString("Owner", owner);
        }
        if (privateAccess) {
            tag.setBoolean("PrivateAccess", true);
        }
        if (!allowedPlayers.isEmpty()) {
            tag.setString("AllowedPlayers", joinNames(allowedPlayers));
        }
        if (!candidatePlayers.isEmpty()) {
            tag.setString("CandidatePlayers", joinNames(candidatePlayers));
        }
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        // Never tell clients where the hidden gifts are.
        tag.removeTag("SpawnedGifts");
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
    }

    @Override
    public void validate() {
        super.validate();
        YulePlannerRegistry.register(this);
    }

    @Override
    public void invalidate() {
        YulePlannerRegistry.unregister(this);
        super.invalidate();
    }

    @Override
    public void onChunkUnload() {
        YulePlannerRegistry.unregister(this);
        super.onChunkUnload();
    }

    @Override
    public net.minecraft.util.AxisAlignedBB getRenderBoundingBox() {
        // The master block is the bottom-centre cell of a 3x2 board; cover the full board for TESR culling.
        return net.minecraft.util.AxisAlignedBB
            .getBoundingBox(xCoord - 1, yCoord, zCoord - 1, xCoord + 2, yCoord + 2, zCoord + 2);
    }
}
