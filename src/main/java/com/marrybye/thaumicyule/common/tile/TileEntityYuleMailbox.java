package com.marrybye.thaumicyule.common.tile;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.game.YuleAnim;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleMailManager;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;
import com.marrybye.thaumicyule.common.game.YuleParticles;
import com.marrybye.thaumicyule.common.game.YulePassive;
import com.marrybye.thaumicyule.common.game.YuleSounds;

/**
 * Santa's magical mailbox. All mailboxes in one holiday region share a single real-time timer and pending gift through
 * {@link YuleMailManager}; this tile mirrors the shared snapshot for its screen and commands.
 */
public class TileEntityYuleMailbox extends net.minecraft.tileentity.TileEntity implements IYuleSyncable {

    private long nextGiftAt;
    private int pendingRarity = -1;
    private ItemStack pendingGift;
    private int festivalLevel;
    private int festivalCooldown;
    private int animType;
    private int animParam;
    private int animTicks;
    private int clientTickCounter;

    public void triggerAnimation(int type, int param) {
        animType = type;
        animParam = param;
        animTicks = YuleAnim.durationTicks(type, param);
    }

    public int getAnimType() {
        return animType;
    }

    public int getAnimParam() {
        return animParam;
    }

    public int getAnimTicks() {
        return animTicks;
    }

    public float getAnimProgress(float partialTicks) {
        if (animTicks <= 0) {
            return -1.0F;
        }
        int total = Math.max(1, YuleAnim.durationTicks(animType, animParam));
        float elapsed = total - animTicks + partialTicks;
        return Math.max(0.0F, Math.min(1.0F, elapsed / (float) total));
    }

    public ItemStack getPendingGift() {
        return pendingGift;
    }

    public boolean hasPendingGift() {
        return pendingGift != null;
    }

    public YuleMailboxRarity getPendingRarity() {
        return YuleMailboxRarity.byIndex(pendingRarity);
    }

    public int getPendingRarityIndex() {
        return pendingRarity;
    }

    public int getFestivalLevel() {
        return festivalLevel;
    }

    public long getNextGiftAt() {
        return nextGiftAt;
    }

    public String getSharedGroupKey() {
        if (worldObj == null) {
            return "G";
        }
        return YuleMailManager.groupKey(worldObj, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D);
    }

    public long getIntervalMillis() {
        long base = Math.max(1, Config.mailboxIntervalMinutes) * 60_000L;
        if (worldObj != null && YuleFestival
            .isPassiveAt(worldObj, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, YulePassive.QUICK_MAIL)) {
            return Math.max(1_000L, Math.round(base * 0.85D));
        }
        return base;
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
            if (animTicks > 0) {
                if (animType == YuleAnim.MAILBOX_OPEN && animTicks % 3 == 0) {
                    worldObj.spawnParticle(
                        "magicCrit",
                        xCoord + 0.5D + (worldObj.rand.nextDouble() - 0.5D) * 0.5D,
                        yCoord + 0.95D + worldObj.rand.nextDouble() * 0.3D,
                        zCoord + 0.5D + (worldObj.rand.nextDouble() - 0.5D) * 0.5D,
                        (worldObj.rand.nextDouble() - 0.5D) * 0.03D,
                        0.03D,
                        (worldObj.rand.nextDouble() - 0.5D) * 0.03D);
                } else if (animType == YuleAnim.MAILBOX_CLAIM && animTicks % 2 == 0) {
                    double angle = worldObj.rand.nextDouble() * Math.PI * 2.0D;
                    worldObj.spawnParticle(
                        animTicks % 4 == 0 ? "fireworksSpark" : "happyVillager",
                        xCoord + 0.5D + Math.cos(angle) * (0.25D + worldObj.rand.nextDouble() * 0.35D),
                        yCoord + 0.5D + worldObj.rand.nextDouble() * 0.7D,
                        zCoord + 0.5D + Math.sin(angle) * (0.25D + worldObj.rand.nextDouble() * 0.35D),
                        0.0D,
                        0.04D,
                        0.0D);
                }
                animTicks--;
            }
            clientTickCounter++;
            if (hasPendingGift() && clientTickCounter % 28 == 0) {
                worldObj.spawnParticle(
                    clientTickCounter % 56 == 0 ? "fireworksSpark" : "magicCrit",
                    xCoord + 0.5D + (worldObj.rand.nextDouble() - 0.5D) * 0.4D,
                    yCoord + 1.55D + worldObj.rand.nextDouble() * 0.25D,
                    zCoord + 0.5D + (worldObj.rand.nextDouble() - 0.5D) * 0.4D,
                    0.0D,
                    0.02D,
                    0.0D);
            }
            return;
        }
        String key = getSharedGroupKey();
        boolean hadPending = pendingGift != null;
        boolean changed = YuleMailManager.tickShared(worldObj, key, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D);
        if (festivalCooldown > 0) {
            festivalCooldown--;
        } else {
            festivalCooldown = 40;
            int found = findFestivalLevel();
            if (found != festivalLevel) {
                festivalLevel = found;
                changed = true;
            }
        }
        if (syncSharedFields(key)) {
            changed = true;
        }
        if (!hadPending && pendingGift != null) {
            worldObj.addBlockEvent(xCoord, yCoord, zCoord, ModBlocks.yuleMailbox, YuleAnim.BOUNCE, 0);
            YuleSounds
                .playAt(worldObj, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, YuleSounds.JINGLE_BELLS, 0.8F, 1.2F);
        }
        if (changed) {
            sync();
        }
    }

    private int findFestivalLevel() {
        if (worldObj == null) {
            return 0;
        }
        TileEntityYulePlanner planner = YuleFestival
            .findPlannerAt(worldObj, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D);
        return planner != null ? planner.getMoodLevel() : 0;
    }

    /** Copies the shared mailbox group state into this tile's synced fields; returns true when something changed. */
    private boolean syncSharedFields(String key) {
        if (worldObj == null || worldObj.isRemote) {
            return false;
        }
        YuleMailManager.Entry entry = YuleMailManager.entryFor(worldObj, key);
        if (entry == null) {
            return false;
        }
        boolean changed = false;
        if (nextGiftAt != entry.nextGiftAt) {
            nextGiftAt = entry.nextGiftAt;
            changed = true;
        }
        if (pendingRarity != entry.pendingRarity) {
            pendingRarity = entry.pendingRarity;
            changed = true;
        }
        if (!sameStack(pendingGift, entry.pendingGift)) {
            pendingGift = entry.pendingGift == null ? null : entry.pendingGift.copy();
            changed = true;
        }
        return changed;
    }

    public void syncFromShared() {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        if (syncSharedFields(getSharedGroupKey())) {
            sync();
        }
    }

    private static boolean sameStack(ItemStack a, ItemStack b) {
        if (a == null || b == null) {
            return a == b;
        }
        return ItemStack.areItemStacksEqual(a, b);
    }

    public boolean claimGift(EntityPlayer player) {
        if (worldObj == null || worldObj.isRemote || player == null) {
            return false;
        }
        if (!YuleAccess.canAccessAt(worldObj, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, player)) {
            YuleAccess.sendDenied(player);
            return false;
        }
        String key = getSharedGroupKey();
        boolean claimed = YuleMailManager.claim(worldObj, key, player, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D);
        if (claimed) {
            syncSharedFields(key);
            sync();
            worldObj.addBlockEvent(xCoord, yCoord, zCoord, ModBlocks.yuleMailbox, YuleAnim.MAILBOX_CLAIM, 0);
            YuleSounds.playAt(worldObj, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, YuleSounds.GIFT_OPEN, 0.95F, 1.0F);
            for (int i = 0; i < 16; i++) {
                double angle = (Math.PI * 2.0D * i) / 16.0D;
                YuleParticles.spawn(
                    worldObj,
                    i % 3 == 0 ? "fireworksSpark" : "happyVillager",
                    xCoord + 0.5D + Math.cos(angle) * 0.45D,
                    yCoord + 0.7D + worldObj.rand.nextDouble() * 0.55D,
                    zCoord + 0.5D + Math.sin(angle) * 0.45D,
                    Math.cos(angle) * 0.06D,
                    0.06D,
                    Math.sin(angle) * 0.06D);
            }
        }
        return claimed;
    }

    /** Admin command helper: make the shared group gift ready on the next tick. */
    public void makeGiftReadyForCommand() {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        String key = getSharedGroupKey();
        YuleMailManager.makeGiftReady(worldObj, key);
        syncFromShared();
    }

    /** Admin command helper: drop the shared group's pending gift and restart its full timer. */
    public void resetForCommand() {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        String key = getSharedGroupKey();
        YuleMailManager.resetTimer(worldObj, key);
        festivalCooldown = 0;
        syncFromShared();
    }

    @Override
    public void sync() {
        YuleSyncHelper.sync(this);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        nextGiftAt = tag.getLong("NextGiftAt");
        pendingRarity = tag.hasKey("PendingRarity") ? tag.getInteger("PendingRarity") : -1;
        pendingGift = tag.hasKey("PendingGift") ? ItemStack.loadItemStackFromNBT(tag.getCompoundTag("PendingGift"))
            : null;
        if (pendingGift == null) {
            pendingRarity = -1;
        }
        festivalLevel = tag.getInteger("FestivalLevel");
        festivalCooldown = 0;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setLong("NextGiftAt", nextGiftAt);
        tag.setInteger("PendingRarity", pendingRarity);
        if (pendingGift != null) {
            NBTTagCompound giftTag = new NBTTagCompound();
            pendingGift.writeToNBT(giftTag);
            tag.setTag("PendingGift", giftTag);
        }
        tag.setInteger("FestivalLevel", festivalLevel);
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
