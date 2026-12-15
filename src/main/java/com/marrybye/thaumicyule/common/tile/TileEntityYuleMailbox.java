package com.marrybye.thaumicyule.common.tile;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleLoot;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;

/**
 * Santa's magical mailbox. It rolls one gift per real-time interval; the number of holiday decorations within the
 * configured radius decides the gift rarity. The gift is stored until a player opens the mailbox GUI.
 */
public class TileEntityYuleMailbox extends net.minecraft.tileentity.TileEntity implements IYuleSyncable {

    private long nextGiftAt;
    private int pendingRarity = -1;
    private ItemStack pendingGift;
    private int decorations;
    private int decorationCooldown;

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

    public int getDecorations() {
        return decorations;
    }

    public long getNextGiftAt() {
        return nextGiftAt;
    }

    public long getIntervalMillis() {
        return Math.max(1, Config.mailboxIntervalMinutes) * 60_000L;
    }

    @Override
    public boolean canUpdate() {
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        long now = System.currentTimeMillis();
        boolean changed = false;
        if (nextGiftAt <= 0L) {
            nextGiftAt = now + getIntervalMillis();
            changed = true;
        }
        if (decorationCooldown > 0) {
            decorationCooldown--;
        }
        if (decorationCooldown <= 0) {
            decorationCooldown = 40;
            int found = countDecorations();
            if (found != decorations) {
                decorations = found;
                changed = true;
            }
        }
        if (pendingGift == null && now >= nextGiftAt) {
            rollGift(now);
            changed = true;
            worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "random.orb", 0.7F, 1.3F);
        }
        if (changed) {
            sync();
        }
    }

    private void rollGift(long now) {
        decorations = countDecorations();
        YuleMailboxRarity rarity = YuleMailboxRarity.fromDecorations(decorations);
        pendingRarity = rarity.ordinal();
        pendingGift = YuleLoot.roll(worldObj.rand, rarity);
    }

    public int countDecorations() {
        if (worldObj == null) {
            return 0;
        }
        int radius = Math.max(3, Config.mailboxDecorationRadius);
        int vertical = Math.min(6, radius);
        int radiusSq = radius * radius;
        int found = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radiusSq) {
                    continue;
                }
                for (int dy = -vertical; dy <= vertical; dy++) {
                    int tx = xCoord + dx;
                    int ty = yCoord + dy;
                    int tz = zCoord + dz;
                    if (!worldObj.blockExists(tx, ty, tz)) {
                        continue;
                    }
                    if (ModBlocks.isYuleDecoration(worldObj.getBlock(tx, ty, tz))) {
                        found++;
                    }
                }
            }
        }
        return found;
    }

    public boolean claimGift(EntityPlayer player) {
        if (player == null || pendingGift == null) {
            return false;
        }
        ItemStack gift = pendingGift.copy();
        YuleMailboxRarity rarity = getPendingRarity();
        player.inventory.addItemStackToInventory(gift);
        if (gift.stackSize > 0) {
            player.entityDropItem(gift, 0.5F);
        }
        player.addChatMessage(
            new ChatComponentTranslation(
                "chat.thaumicyule.mailbox.claimed",
                new ChatComponentTranslation(rarity.getNameKey())));
        if (worldObj != null) {
            worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "random.chestopen", 0.8F, 1.2F);
        }
        pendingGift = null;
        pendingRarity = -1;
        nextGiftAt = System.currentTimeMillis() + getIntervalMillis();
        sync();
        return true;
    }

    /** Admin command helper: make the next gift ready on the next tick. */
    public void makeGiftReadyForCommand() {
        nextGiftAt = System.currentTimeMillis() - 1L;
        sync();
    }

    /** Admin command helper: drop any pending gift and restart the full real-time timer. */
    public void resetForCommand() {
        pendingGift = null;
        pendingRarity = -1;
        nextGiftAt = System.currentTimeMillis() + getIntervalMillis();
        decorationCooldown = 0;
        sync();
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
        decorations = tag.getInteger("Decorations");
        decorationCooldown = 0;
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
        tag.setInteger("Decorations", decorations);
    }
}
