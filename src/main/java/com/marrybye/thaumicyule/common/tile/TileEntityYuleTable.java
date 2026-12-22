package com.marrybye.thaumicyule.common.tile;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleAnim;
import com.marrybye.thaumicyule.common.game.YuleDishes;
import com.marrybye.thaumicyule.common.game.YuleSounds;

/**
 * One block of the 2x2 holiday table multiblock. The lower-x/lower-z corner is the origin and owns the delivered food
 * counts and active state; the other three blocks resolve their origin dynamically. A table becomes active once all
 * eight dish requirements are delivered through the table screen's dish buttons and then offers a timed meal to every
 * player.
 */
public class TileEntityYuleTable extends TileEntity {

    /** Total servings a freshly activated table offers before it has to be set again. */
    public static final int MAX_SERVINGS = 10;

    private final int[] delivered = new int[YuleDishes.COUNT];
    private boolean active;
    private int servingsLeft;
    private final Map<String, Long> lastEatTimes = new HashMap<String, Long>();
    private int structureCheckCounter;
    /** The 2x2 square this block belongs to; assigned once so neighbouring tables never re-tile each other. */
    private boolean formed;
    private int originX;
    private int originZ;
    private int animType;
    private int animParam;
    private int animTicks;

    // ---- multiblock structure ----

    /** Server only: whether every cell of the square is in a loaded chunk. */
    private boolean isSquareLoaded(int ox, int oz) {
        return worldObj.blockExists(ox, yCoord, oz) && worldObj.blockExists(ox + 1, yCoord, oz)
            && worldObj.blockExists(ox, yCoord, oz + 1)
            && worldObj.blockExists(ox + 1, yCoord, oz + 1);
    }

    /** The table tile at the given loaded position on this height, or null. */
    private TileEntityYuleTable tableAt(int x, int z) {
        if (!worldObj.blockExists(x, yCoord, z) || worldObj.getBlock(x, yCoord, z) != ModBlocks.yuleTable) {
            return null;
        }
        TileEntity tile = worldObj.getTileEntity(x, yCoord, z);
        return tile instanceof TileEntityYuleTable ? (TileEntityYuleTable) tile : null;
    }

    private boolean belongsTo(int ox, int oz) {
        return formed && originX == ox && originZ == oz;
    }

    /** Whether four table blocks that are not part of another table form the given square. */
    private boolean isFreeSquare(int ox, int oz) {
        for (int i = 0; i < 4; i++) {
            TileEntityYuleTable cell = tableAt(ox + (i & 1), oz + (i >> 1));
            if (cell == null || cell.formed) {
                return false;
            }
        }
        return true;
    }

    /** Forms a new table with this block as its lower-x/lower-z corner. */
    private void tryForm() {
        if (!isFreeSquare(xCoord, zCoord)) {
            return;
        }
        if (!hasState()) {
            // A block that already holds dishes keeps its own square; otherwise the lowest corner goes first.
            for (int i = 1; i < 4; i++) {
                if (tableAt(xCoord + (i & 1), zCoord + (i >> 1)).hasState()) {
                    return;
                }
            }
            if (isFreeSquare(xCoord - 1, zCoord) || isFreeSquare(xCoord - 1, zCoord - 1)
                || isFreeSquare(xCoord, zCoord - 1)
                || isFreeSquare(xCoord + 1, zCoord - 1)) {
                return;
            }
        }
        for (int i = 0; i < 4; i++) {
            TileEntityYuleTable cell = tableAt(xCoord + (i & 1), zCoord + (i >> 1));
            cell.formed = true;
            cell.originX = xCoord;
            cell.originZ = zCoord;
            cell.sync();
        }
    }

    private boolean isAssignmentIntact() {
        if (!isSquareLoaded(originX, originZ)) {
            return true;
        }
        for (int i = 0; i < 4; i++) {
            TileEntityYuleTable cell = tableAt(originX + (i & 1), originZ + (i >> 1));
            if (cell == null || !cell.belongsTo(originX, originZ)) {
                return false;
            }
        }
        return true;
    }

    private void clearState() {
        for (int i = 0; i < delivered.length; i++) {
            delivered[i] = 0;
        }
        active = false;
        servingsLeft = 0;
        lastEatTimes.clear();
    }

    public boolean isOriginTile() {
        return belongsTo(xCoord, zCoord);
    }

    /** Returns the authoritative origin tile, or null when the 2x2 structure is incomplete. */
    public TileEntityYuleTable resolveOriginTile() {
        if (!formed || worldObj == null) {
            return null;
        }
        if (isOriginTile()) {
            return this;
        }
        TileEntityYuleTable origin = tableAt(originX, originZ);
        return origin != null && origin.isOriginTile() ? origin : null;
    }

    public boolean isStructureComplete() {
        return resolveOriginTile() != null;
    }

    /** Splits the table and drops its dishes, activation and servings once one of its four blocks is gone. */
    public void clearIfStructureBroken() {
        if (worldObj == null || worldObj.isRemote || !formed || isAssignmentIntact()) {
            return;
        }
        int ox = originX;
        int oz = originZ;
        for (int i = 0; i < 4; i++) {
            TileEntityYuleTable cell = tableAt(ox + (i & 1), oz + (i >> 1));
            if (cell != null && cell.belongsTo(ox, oz)) {
                cell.formed = false;
                cell.clearState();
                cell.sync();
            }
        }
    }

    // ---- table state (read on the origin tile) ----

    public int getDelivered(int index) {
        return index >= 0 && index < delivered.length ? delivered[index] : 0;
    }

    public boolean isActiveState() {
        return active;
    }

    public int getServingsLeft() {
        return Math.max(0, Math.min(MAX_SERVINGS, servingsLeft));
    }

    public boolean isActive() {
        TileEntityYuleTable origin = resolveOriginTile();
        return origin != null && origin.active;
    }

    public boolean hasState() {
        if (active || servingsLeft > 0) {
            return true;
        }
        for (int value : delivered) {
            if (value > 0) {
                return true;
            }
        }
        return false;
    }

    public boolean areAllRequirementsMet() {
        for (int i = 0; i < YuleDishes.COUNT; i++) {
            if (delivered[i] < YuleDishes.getRequirement(i)) {
                return false;
            }
        }
        return true;
    }

    public void triggerAnimation(int type, int param) {
        animType = type;
        animParam = param;
        animTicks = YuleAnim.durationTicks(type, param);
    }

    public int getAnimType() {
        return animType;
    }

    public float getAnimProgress(float partialTicks) {
        if (animTicks <= 0) {
            return -1.0F;
        }
        int total = Math.max(1, YuleAnim.durationTicks(animType, animParam));
        float elapsed = total - animTicks + partialTicks;
        return Math.max(0.0F, Math.min(1.0F, elapsed / (float) total));
    }

    /**
     * GUI delivery: adds one portion of the selected dish and consumes one matching dish from the player's inventory
     * (creative mode consumes nothing). The screen sends one action per click.
     */
    public boolean deliverFromInventory(EntityPlayer player, int index) {
        if (player == null || worldObj == null || index < 0 || index >= YuleDishes.COUNT) {
            return false;
        }
        TileEntityYuleTable origin = resolveOriginTile();
        if (origin == null || origin.active) {
            return false;
        }
        int requirement = YuleDishes.getRequirement(index);
        if (origin.delivered[index] >= requirement) {
            return false;
        }
        if (!player.capabilities.isCreativeMode && !consumeDish(player, index)) {
            player.addChatMessage(
                new ChatComponentTranslation(
                    "chat.thaumicyule.table.nodish",
                    new ChatComponentTranslation(YuleDishes.getNameKey(index))));
            return false;
        }
        origin.delivered[index]++;
        if (origin.areAllRequirementsMet() && !origin.active) {
            origin.active = true;
            origin.servingsLeft = MAX_SERVINGS;
            announceReady(origin);
        } else {
            worldObj.playSoundEffect(
                origin.xCoord + 1.0D,
                origin.yCoord + 0.8D,
                origin.zCoord + 1.0D,
                "random.orb",
                0.45F,
                1.1F + worldObj.rand.nextFloat() * 0.25F);
        }
        origin.sync();
        return true;
    }

    private static boolean consumeDish(EntityPlayer player, int index) {
        Item dish = YuleDishes.getDishItem(index);
        if (dish == null) {
            return false;
        }
        ItemStack[] inventory = player.inventory.mainInventory;
        for (int slot = 0; slot < inventory.length; slot++) {
            ItemStack stack = inventory[slot];
            if (stack == null || stack.stackSize <= 0 || stack.getItem() != dish) {
                continue;
            }
            stack.stackSize--;
            if (stack.stackSize <= 0) {
                inventory[slot] = null;
            }
            player.inventory.markDirty();
            return true;
        }
        return false;
    }

    private void announceReady(TileEntityYuleTable origin) {
        World world = origin.worldObj;
        if (world == null) {
            return;
        }
        double cx = origin.xCoord + 1.0D;
        double cy = origin.yCoord + 0.75D;
        double cz = origin.zCoord + 1.0D;
        world.playSoundEffect(cx, cy, cz, "random.levelup", 0.9F, 1.2F);
        YuleSounds.playAt(world, cx, cy, cz, YuleSounds.TABLE_READY, 1.0F, 1.0F);
        world.addBlockEvent(origin.xCoord, origin.yCoord, origin.zCoord, ModBlocks.yuleTable, YuleAnim.TABLE_FEAST, 0);
        for (Object entry : world.playerEntities) {
            if (entry instanceof EntityPlayer && ((EntityPlayer) entry).getDistanceSq(cx, cy, cz) <= 24.0D * 24.0D) {
                ((EntityPlayer) entry).addChatMessage(new ChatComponentTranslation("chat.thaumicyule.table.ready"));
            }
        }
    }

    public boolean eatServing(EntityPlayer player) {
        if (player == null || worldObj == null) {
            return false;
        }
        TileEntityYuleTable origin = resolveOriginTile();
        if (origin == null || !origin.active || origin.servingsLeft <= 0) {
            return false;
        }
        int cooldownTicks = Math.max(1, Config.tableEatCooldownSeconds) * 20;
        long now = worldObj.getTotalWorldTime();
        String name = player.getCommandSenderName();
        Long last = origin.lastEatTimes.get(name);
        if (last != null && now - last < cooldownTicks) {
            int remaining = (int) ((cooldownTicks - (now - last) + 19L) / 20L);
            if (remaining >= 60) {
                player.addChatMessage(
                    new ChatComponentTranslation(
                        "chat.thaumicyule.table.cooldown.min",
                        remaining / 60,
                        remaining % 60));
            } else {
                player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.table.cooldown", remaining));
            }
            return false;
        }
        Iterator<Long> times = origin.lastEatTimes.values()
            .iterator();
        while (times.hasNext()) {
            if (now - times.next() >= cooldownTicks) {
                times.remove();
            }
        }
        origin.lastEatTimes.put(name, now);
        player.getFoodStats()
            .addStats(Config.tableFeastFood, Math.max(0.0F, Config.tableFeastSaturation));
        int duration = Math.max(10, Config.tableBuffDurationSeconds) * 20;
        player.addPotionEffect(new PotionEffect(Potion.regeneration.id, duration, 0, true));
        player.addPotionEffect(new PotionEffect(Potion.resistance.id, duration, 0, true));
        player.addPotionEffect(new PotionEffect(Potion.field_76443_y.id, Math.min(duration, 200), 0, true));
        origin.servingsLeft--;
        if (origin.servingsLeft <= 0) {
            origin.servingsLeft = 0;
            origin.active = false;
            for (int i = 0; i < origin.delivered.length; i++) {
                origin.delivered[i] = 0;
            }
            announceEmpty(origin);
        }
        player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.table.eat"));
        worldObj.playSoundEffect(
            origin.xCoord + 1.0D,
            origin.yCoord + 0.8D,
            origin.zCoord + 1.0D,
            "random.eat",
            0.8F,
            1.0F);
        YuleSounds.playAt(
            worldObj,
            origin.xCoord + 1.0D,
            origin.yCoord + 0.8D,
            origin.zCoord + 1.0D,
            YuleSounds.FEAST_BLESSING,
            0.85F,
            1.0F);
        worldObj
            .addBlockEvent(origin.xCoord, origin.yCoord, origin.zCoord, ModBlocks.yuleTable, YuleAnim.TABLE_FEAST, 1);
        origin.sync();
        return true;
    }

    private void announceEmpty(TileEntityYuleTable origin) {
        World world = origin.worldObj;
        if (world == null) {
            return;
        }
        double cx = origin.xCoord + 1.0D;
        double cy = origin.yCoord + 0.8D;
        double cz = origin.zCoord + 1.0D;
        world.playSoundEffect(cx, cy, cz, "random.orb", 0.7F, 0.7F);
        for (Object entry : world.playerEntities) {
            if (entry instanceof EntityPlayer && ((EntityPlayer) entry).getDistanceSq(cx, cy, cz) <= 24.0D * 24.0D) {
                ((EntityPlayer) entry).addChatMessage(new ChatComponentTranslation("chat.thaumicyule.table.empty"));
            }
        }
    }

    /** Admin command helper: fill every requirement without consuming items. */
    public boolean fillForCommand() {
        TileEntityYuleTable origin = resolveOriginTile();
        if (origin == null) {
            return false;
        }
        for (int i = 0; i < YuleDishes.COUNT; i++) {
            origin.delivered[i] = YuleDishes.getRequirement(i);
        }
        origin.active = true;
        origin.servingsLeft = MAX_SERVINGS;
        origin.sync();
        return true;
    }

    /** Admin command helper: empty and deactivate the table. */
    public boolean clearForCommand() {
        TileEntityYuleTable origin = resolveOriginTile();
        if (origin == null) {
            return false;
        }
        origin.clearState();
        origin.sync();
        return true;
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
                animTicks--;
            }
            return;
        }
        if (++structureCheckCounter < 10) {
            return;
        }
        structureCheckCounter = 0;
        clearIfStructureBroken();
        if (!formed) {
            tryForm();
            if (!formed && hasState() && isSquareLoaded(xCoord, zCoord)) {
                clearState();
                markDirty();
            }
        }
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(xCoord, yCoord, zCoord, xCoord + 2.0D, yCoord + 1.5D, zCoord + 2.0D);
    }

    public void sync() {
        YuleSyncHelper.sync(this);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        for (int i = 0; i < delivered.length; i++) {
            delivered[i] = 0;
        }
        int[] saved = tag.getIntArray("Delivered");
        if (saved != null) {
            int count = Math.min(saved.length, delivered.length);
            for (int i = 0; i < count; i++) {
                delivered[i] = Math.max(0, saved[i]);
            }
        }
        formed = tag.getBoolean("Formed");
        originX = tag.getInteger("OriginX");
        originZ = tag.getInteger("OriginZ");
        if (formed && (xCoord - originX < 0 || xCoord - originX > 1 || zCoord - originZ < 0 || zCoord - originZ > 1)) {
            // The block was moved together with its data; it has to form a table again at the new place.
            formed = false;
        }
        lastEatTimes.clear();
        NBTTagList eaters = tag.getTagList("EatTimes", 10);
        for (int i = 0; i < eaters.tagCount(); i++) {
            NBTTagCompound eater = eaters.getCompoundTagAt(i);
            lastEatTimes.put(eater.getString("Name"), eater.getLong("Time"));
        }
        active = tag.getBoolean("Active");
        if (tag.hasKey("ServingsLeft")) {
            servingsLeft = Math.max(0, Math.min(MAX_SERVINGS, tag.getInteger("ServingsLeft")));
        } else {
            servingsLeft = active ? MAX_SERVINGS : 0;
        }
        if (active && servingsLeft <= 0) {
            active = false;
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        int[] copy = new int[delivered.length];
        System.arraycopy(delivered, 0, copy, 0, delivered.length);
        tag.setIntArray("Delivered", copy);
        tag.setBoolean("Active", active);
        tag.setInteger("ServingsLeft", servingsLeft);
        if (formed) {
            tag.setBoolean("Formed", true);
            tag.setInteger("OriginX", originX);
            tag.setInteger("OriginZ", originZ);
        }
        NBTTagList eaters = new NBTTagList();
        for (Map.Entry<String, Long> entry : lastEatTimes.entrySet()) {
            NBTTagCompound eater = new NBTTagCompound();
            eater.setString("Name", entry.getKey());
            eater.setLong("Time", entry.getValue());
            eaters.appendTag(eater);
        }
        tag.setTag("EatTimes", eaters);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        // Clients only need the visible table state.
        tag.removeTag("EatTimes");
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
        if (worldObj != null && worldObj.isRemote) {
            worldObj
                .markBlockRangeForRenderUpdate(xCoord - 2, yCoord - 1, zCoord - 2, xCoord + 2, yCoord + 2, zCoord + 2);
        }
    }
}
