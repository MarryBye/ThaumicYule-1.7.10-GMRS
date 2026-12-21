package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;

/**
 * Shared real-time mailbox delivery state, saved per dimension. All mailboxes inside one planning-table region share
 * one timer and one pending letter, so placing many mailboxes never multiplies the rewards. Mailboxes outside every
 * region share one fallback delivery per dimension.
 */
public class YuleMailManager extends WorldSavedData {

    public static final String DATA_NAME = "thaumicyule_mail";

    public static final class Entry {

        public long nextGiftAt;
        public int pendingRarity = -1;
        public ItemStack pendingGift;

        public boolean hasPendingGift() {
            return pendingGift != null;
        }
    }

    private final Map<String, Entry> entries = new LinkedHashMap<String, Entry>();

    public YuleMailManager(String name) {
        super(name);
    }

    public static YuleMailManager get(World world) {
        if (world == null || world.isRemote) {
            return null;
        }
        WorldSavedData data = world.loadItemData(YuleMailManager.class, DATA_NAME);
        if (!(data instanceof YuleMailManager)) {
            YuleMailManager created = new YuleMailManager(DATA_NAME);
            world.setItemData(DATA_NAME, created);
            return created;
        }
        return (YuleMailManager) data;
    }

    /** Group key for the mailbox at the given position: its covering planner, or one shared global group. */
    public static String groupKey(World world, double x, double y, double z) {
        TileEntityYulePlanner planner = YuleFestival.findPlannerAt(world, x, y, z);
        if (planner == null) {
            return "G";
        }
        return keyForPlanner(planner);
    }

    public static String keyForPlanner(TileEntityYulePlanner planner) {
        return planner == null ? "G" : "P:" + planner.xCoord + ":" + planner.yCoord + ":" + planner.zCoord;
    }

    public static TileEntityYulePlanner plannerForKey(World world, String key) {
        if (world == null || key == null || !key.startsWith("P:")) {
            return null;
        }
        String[] parts = key.split(":");
        if (parts.length != 4) {
            return null;
        }
        try {
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            int z = Integer.parseInt(parts[3]);
            TileEntity tile = world.getTileEntity(x, y, z);
            return tile instanceof TileEntityYulePlanner ? (TileEntityYulePlanner) tile : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static long intervalMillis(World world, String key) {
        long base = Math.max(1, Config.mailboxIntervalMinutes) * 60_000L;
        TileEntityYulePlanner planner = plannerForKey(world, key);
        if (planner != null && planner.isPassiveEnabled(YulePassive.QUICK_MAIL)) {
            return Math.max(1_000L, Math.round(base * 0.85D));
        }
        return base;
    }

    /** Server-side live entry, creating it on demand. Returns null on the client. */
    public static Entry entryFor(World world, String key) {
        YuleMailManager manager = get(world);
        if (manager == null) {
            return null;
        }
        return manager.getOrCreate(key);
    }

    private Entry getOrCreate(String key) {
        Entry entry = entries.get(key);
        if (entry == null) {
            entry = new Entry();
            entries.put(key, entry);
        }
        return entry;
    }

    /** Advances the shared timer once per mailbox tick; idempotent for multiple mailboxes in the same group. */
    public static boolean tickShared(World world, String key, double soundX, double soundY, double soundZ) {
        YuleMailManager manager = get(world);
        if (manager == null || world == null || key == null) {
            return false;
        }
        Entry entry = manager.getOrCreate(key);
        long now = System.currentTimeMillis();
        boolean changed = false;
        if (entry.nextGiftAt <= 0L) {
            entry.nextGiftAt = now + intervalMillis(world, key);
            changed = true;
        }
        if (entry.pendingGift == null && now >= entry.nextGiftAt) {
            TileEntityYulePlanner planner = plannerForKey(world, key);
            int level = planner != null ? Math.max(1, planner.getMoodLevel()) : 1;
            YuleMailboxRarity rarity = YuleLoot.rollMailboxRarity(world.rand, level);
            entry.pendingRarity = rarity.ordinal();
            entry.pendingGift = YuleLoot.roll(world.rand, rarity);
            com.marrybye.thaumicyule.ThaumicYule
                .debug("Mailbox group {} prepared a {} gift at mood level {}", key, rarity.name(), level);
            changed = true;
            world.playSoundEffect(soundX, soundY, soundZ, "random.orb", 0.7F, 1.3F);
        }
        if (changed) {
            manager.markDirty();
        }
        return changed;
    }

    public static boolean claim(World world, String key, EntityPlayer player, double soundX, double soundY,
        double soundZ) {
        YuleMailManager manager = get(world);
        if (manager == null || world == null || key == null || player == null) {
            return false;
        }
        Entry entry = manager.entries.get(key);
        if (entry == null || entry.pendingGift == null) {
            return false;
        }
        YuleMailboxRarity rarity = YuleMailboxRarity.byIndex(entry.pendingRarity);
        ItemStack gift = entry.pendingGift.copy();
        String giftName = YuleLoot.displayNameWithCount(gift);
        YuleTreats.giveToPlayer(player, gift);
        TileEntityYulePlanner planner = plannerForKey(world, key);
        boolean extraTreat = planner != null && planner.isPassiveEnabled(YulePassive.TREAT_BASKET);
        boolean starLuck = planner != null && planner.isPassiveEnabled(YulePassive.STAR_LUCK);
        List<ItemStack> treats = YuleTreats.rollGiftTreats(world.rand, rarity, extraTreat, starLuck);
        for (ItemStack treat : treats) {
            YuleTreats.giveToPlayer(player, treat.copy());
        }
        YuleTreats.syncInventory(player);
        player.addChatMessage(
            new ChatComponentTranslation(
                "chat.thaumicyule.mailbox.claimed",
                new ChatComponentTranslation(rarity.getNameKey()),
                giftName));
        if (!treats.isEmpty()) {
            player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.gift.treats", treats.size()));
        }
        world.playSoundEffect(soundX, soundY, soundZ, "random.chestopen", 0.8F, 1.2F);
        entry.pendingGift = null;
        entry.pendingRarity = -1;
        entry.nextGiftAt = System.currentTimeMillis() + intervalMillis(world, key);
        manager.markDirty();
        syncGroup(world, key);
        return true;
    }

    public static void makeGiftReady(World world, String key) {
        YuleMailManager manager = get(world);
        if (manager == null || world == null || key == null) {
            return;
        }
        Entry entry = manager.getOrCreate(key);
        entry.nextGiftAt = System.currentTimeMillis() - 1L;
        manager.markDirty();
        syncGroup(world, key);
    }

    public static void resetTimer(World world, String key) {
        YuleMailManager manager = get(world);
        if (manager == null || world == null || key == null) {
            return;
        }
        Entry entry = manager.getOrCreate(key);
        entry.pendingGift = null;
        entry.pendingRarity = -1;
        entry.nextGiftAt = System.currentTimeMillis() + intervalMillis(world, key);
        manager.markDirty();
        syncGroup(world, key);
    }

    /** Pushes the shared state into every loaded mailbox tile of this group so clients update their screens. */
    public static void syncGroup(World world, String key) {
        if (world == null || world.isRemote || key == null) {
            return;
        }
        List<Object> tiles;
        try {
            tiles = new ArrayList<Object>(world.loadedTileEntityList);
        } catch (RuntimeException e) {
            return;
        }
        for (int i = 0; i < tiles.size(); i++) {
            Object entry = tiles.get(i);
            if (!(entry instanceof TileEntityYuleMailbox)) {
                continue;
            }
            TileEntityYuleMailbox mailbox = (TileEntityYuleMailbox) entry;
            if (mailbox.getWorldObj() != world) {
                continue;
            }
            if (key.equals(mailbox.getSharedGroupKey())) {
                mailbox.syncFromShared();
            }
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        entries.clear();
        NBTTagList list = tag.getTagList("Entries", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound item = list.getCompoundTagAt(i);
            String key = item.getString("Key");
            if (key.isEmpty()) {
                continue;
            }
            Entry entry = new Entry();
            entry.nextGiftAt = item.getLong("NextGiftAt");
            entry.pendingRarity = item.hasKey("PendingRarity") ? item.getInteger("PendingRarity") : -1;
            entry.pendingGift = item.hasKey("PendingGift")
                ? ItemStack.loadItemStackFromNBT(item.getCompoundTag("PendingGift"))
                : null;
            if (entry.pendingGift == null) {
                entry.pendingRarity = -1;
            }
            entries.put(key, entry);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (Map.Entry<String, Entry> mapEntry : entries.entrySet()) {
            Entry entry = mapEntry.getValue();
            NBTTagCompound item = new NBTTagCompound();
            item.setString("Key", mapEntry.getKey());
            item.setLong("NextGiftAt", entry.nextGiftAt);
            if (entry.pendingRarity >= 0) {
                item.setInteger("PendingRarity", entry.pendingRarity);
            }
            if (entry.pendingGift != null) {
                NBTTagCompound giftTag = new NBTTagCompound();
                entry.pendingGift.writeToNBT(giftTag);
                item.setTag("PendingGift", giftTag);
            }
            list.appendTag(item);
        }
        tag.setTag("Entries", list);
    }
}
