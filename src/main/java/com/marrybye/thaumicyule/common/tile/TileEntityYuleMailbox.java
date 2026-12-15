package com.marrybye.thaumicyule.common.tile;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.util.ChatComponentTranslation;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleLoot;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;
import com.marrybye.thaumicyule.common.game.YulePassive;
import com.marrybye.thaumicyule.common.game.YuleTreats;

/**
 * Santa's magical mailbox. It rolls one gift per real-time interval; the Holiday Festival level covering the mailbox
 * decides the gift rarity. The gift is stored until a player opens the mailbox GUI.
 */
public class TileEntityYuleMailbox extends net.minecraft.tileentity.TileEntity implements IYuleSyncable {

    private long nextGiftAt;
    private int pendingRarity = -1;
    private ItemStack pendingGift;
    private int festivalLevel;
    private int festivalCooldown;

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
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        long now = System.currentTimeMillis();
        boolean changed = false;
        if (nextGiftAt <= 0L) {
            nextGiftAt = now + getIntervalMillis();
            changed = true;
        }
        if (festivalCooldown > 0) {
            festivalCooldown--;
        }
        if (festivalCooldown <= 0) {
            festivalCooldown = 40;
            int found = findFestivalLevel();
            if (found != festivalLevel) {
                festivalLevel = found;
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

    private int findFestivalLevel() {
        if (worldObj == null) {
            return 0;
        }
        TileEntityYulePlanner planner = YuleFestival
            .findPlannerAt(worldObj, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D);
        return planner != null ? planner.getMoodLevel() : 0;
    }

    private void rollGift(long now) {
        if (festivalLevel <= 0) {
            festivalLevel = findFestivalLevel();
        }
        YuleMailboxRarity rarity = YuleMailboxRarity.fromFestivalLevel(festivalLevel);
        pendingRarity = rarity.ordinal();
        pendingGift = YuleLoot.roll(worldObj.rand, rarity);
    }

    public boolean claimGift(EntityPlayer player) {
        if (player == null || pendingGift == null) {
            return false;
        }
        ItemStack gift = pendingGift.copy();
        YuleMailboxRarity rarity = getPendingRarity();
        give(player, gift);
        boolean extraTreat = worldObj != null && YuleFestival
            .isPassiveAt(worldObj, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, YulePassive.TREAT_BASKET);
        boolean starLuck = worldObj != null
            && YuleFestival.isPassiveAt(worldObj, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, YulePassive.STAR_LUCK);
        if (worldObj != null) {
            List<ItemStack> treats = YuleTreats.rollGiftTreats(worldObj.rand, rarity, extraTreat, starLuck);
            for (ItemStack treat : treats) {
                give(player, treat.copy());
            }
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

    private static void give(EntityPlayer player, ItemStack stack) {
        if (stack == null || stack.stackSize <= 0) {
            return;
        }
        if (!player.inventory.addItemStackToInventory(stack)) {
            player.entityDropItem(stack, 0.5F);
        }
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
        festivalCooldown = 0;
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
