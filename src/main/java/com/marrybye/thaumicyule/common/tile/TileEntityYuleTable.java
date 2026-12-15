package com.marrybye.thaumicyule.common.tile;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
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
import com.marrybye.thaumicyule.common.game.YuleParticles;
import com.marrybye.thaumicyule.common.game.YuleSounds;

/**
 * One block of the 2x2 holiday table multiblock. The lower-x/lower-z corner is the origin and owns the delivered food
 * counts and active state; the other three blocks resolve their origin dynamically. A table becomes active once all
 * eight dish requirements are delivered (right-click the complete structure with the dish) and then offers a timed
 * meal to every player.
 */
public class TileEntityYuleTable extends TileEntity implements IYuleSyncable {

    /** Total servings a freshly activated table offers before it has to be set again. */
    public static final int MAX_SERVINGS = 10;

    private final int[] delivered = new int[YuleDishes.COUNT];
    private boolean active;
    private int servingsLeft;
    private final Map<String, Long> lastEatTimes = new HashMap<String, Long>();
    private int structureCheckCounter;
    private int animType;
    private int animParam;
    private int animTicks;
    private int clientTickCounter;

    // ---- multiblock structure ----

    public boolean isStructureCompleteAt(int ox, int oy, int oz) {
        World world = worldObj;
        if (world == null) {
            return false;
        }
        for (int dx = 0; dx < 2; dx++) {
            for (int dz = 0; dz < 2; dz++) {
                Block block = world.getBlock(ox + dx, oy, oz + dz);
                if (block != ModBlocks.yuleTable) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Origin coordinates of the 2x2 square containing this block, or null when the structure is incomplete. */
    public int[] findOrigin() {
        World world = worldObj;
        if (world == null) {
            return null;
        }
        for (int ox = xCoord - 1; ox <= xCoord; ox++) {
            for (int oz = zCoord - 1; oz <= zCoord; oz++) {
                if (isStructureCompleteAt(ox, yCoord, oz)) {
                    return new int[] { ox, oz };
                }
            }
        }
        return null;
    }

    public boolean isOriginTile() {
        int[] origin = findOrigin();
        return origin != null && origin[0] == xCoord && origin[1] == zCoord;
    }

    /** Returns the authoritative origin tile, or null when the 2x2 structure is incomplete. */
    public TileEntityYuleTable resolveOriginTile() {
        int[] origin = findOrigin();
        if (origin == null || worldObj == null) {
            return null;
        }
        if (origin[0] == xCoord && origin[1] == zCoord) {
            return this;
        }
        TileEntity tile = worldObj.getTileEntity(origin[0], yCoord, origin[1]);
        return tile instanceof TileEntityYuleTable ? (TileEntityYuleTable) tile : null;
    }

    public boolean isStructureComplete() {
        return findOrigin() != null;
    }

    /** Drops delivered dishes, activation and servings as soon as the 2x2 structure stops being complete. */
    public void clearIfStructureBroken() {
        if (worldObj == null || worldObj.isRemote || isStructureComplete() || !hasState()) {
            return;
        }
        for (int i = 0; i < delivered.length; i++) {
            delivered[i] = 0;
        }
        active = false;
        servingsLeft = 0;
        lastEatTimes.clear();
        markDirty();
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

    public boolean isRequirementMet(int index) {
        return index >= 0 && index < YuleDishes.COUNT && delivered[index] >= YuleDishes.getRequirement(index);
    }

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

    /** Right-click delivery: consumes as much of the held dish stack as this table still needs. */
    public boolean deliverHeld(EntityPlayer player, ItemStack held) {
        if (player == null || held == null || worldObj == null) {
            return false;
        }
        TileEntityYuleTable origin = resolveOriginTile();
        if (origin == null || origin.active) {
            return false;
        }
        int index = YuleDishes.indexOf(held);
        if (index < 0) {
            return false;
        }
        int requirement = YuleDishes.getRequirement(index);
        int remaining = requirement - origin.delivered[index];
        if (remaining <= 0) {
            return false;
        }
        // Creative right-click delivers one portion per click (not the whole required amount at once).
        int amount = player.capabilities.isCreativeMode ? 1 : Math.min(held.stackSize, remaining);
        if (amount <= 0) {
            return false;
        }
        origin.delivered[index] += amount;
        if (!player.capabilities.isCreativeMode) {
            held.stackSize -= amount;
            if (held.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
        }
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
        origin.syncTable();
        return true;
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
        for (int i = 0; i < 22; i++) {
            double angle = (Math.PI * 2.0D * i) / 22.0D;
            YuleParticles.spawn(
                world,
                i % 3 == 0 ? "fireworksSpark" : "happyVillager",
                cx + Math.cos(angle) * 1.15D,
                cy + 0.2D + world.rand.nextDouble() * 0.8D,
                cz + Math.sin(angle) * 1.15D,
                0.0D,
                0.045D,
                0.0D);
        }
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
        for (int i = 0; i < 8; i++) {
            YuleParticles.spawn(
                worldObj,
                i % 2 == 0 ? "magicCrit" : "happyVillager",
                origin.xCoord + 1.0D + (worldObj.rand.nextDouble() - 0.5D) * 1.2D,
                origin.yCoord + 1.2D + worldObj.rand.nextDouble() * 0.6D,
                origin.zCoord + 1.0D + (worldObj.rand.nextDouble() - 0.5D) * 1.2D,
                0.0D,
                0.04D,
                0.0D);
        }
        origin.syncTable();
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

    /** Returns a prepared dish back to the player before the table is activated. */
    public boolean clearDishes(EntityPlayer player) {
        if (player == null || worldObj == null) {
            return false;
        }
        TileEntityYuleTable origin = resolveOriginTile();
        if (origin == null || origin.active) {
            return false;
        }
        boolean refunded = false;
        for (int i = 0; i < YuleDishes.COUNT; i++) {
            int count = origin.delivered[i];
            if (count <= 0) {
                continue;
            }
            refunded = true;
            ItemStack stack = new ItemStack(YuleDishes.getDishItem(i), count);
            if (!player.inventory.addItemStackToInventory(stack)) {
                player.entityDropItem(stack, 0.5F);
            }
            origin.delivered[i] = 0;
        }
        if (refunded) {
            origin.active = false;
            origin.servingsLeft = 0;
            origin.syncTable();
        }
        return refunded;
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
        origin.syncTable();
        return true;
    }

    /** Admin command helper: empty and deactivate the table. */
    public boolean clearForCommand() {
        TileEntityYuleTable origin = resolveOriginTile();
        if (origin == null) {
            return false;
        }
        for (int i = 0; i < YuleDishes.COUNT; i++) {
            origin.delivered[i] = 0;
        }
        origin.active = false;
        origin.servingsLeft = 0;
        origin.lastEatTimes.clear();
        origin.syncTable();
        return true;
    }

    private void syncTable() {
        markDirty();
        World world = worldObj;
        if (world == null || world.isRemote) {
            return;
        }
        int[] origin = findOrigin();
        if (origin != null) {
            world.markBlockRangeForRenderUpdate(
                origin[0] - 1,
                yCoord - 1,
                origin[1] - 1,
                origin[0] + 2,
                yCoord + 2,
                origin[1] + 2);
        }
        sync();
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
            clientTickCounter++;
            if (clientTickCounter % 11 == 0) {
                TileEntityYuleTable origin = resolveOriginTile();
                if (origin != null && origin.active && origin == this) {
                    int idx = (clientTickCounter / 11) % YuleDishes.COUNT;
                    if (origin.delivered[idx] > 0) {
                        int col = idx % 4;
                        int row = idx / 4;
                        double px = xCoord + (4 + col * 8) / 16.0D;
                        double pz = zCoord + (8 + row * 16) / 16.0D;
                        worldObj.spawnParticle(
                            (clientTickCounter / 11) % 3 == 0 ? "fireworksSpark" : "magicCrit",
                            px,
                            yCoord + 1.12D + worldObj.rand.nextDouble() * 0.18D,
                            pz,
                            0.0D,
                            0.015D,
                            0.0D);
                    }
                }
            }
            return;
        }
        if (++structureCheckCounter < 10) {
            return;
        }
        structureCheckCounter = 0;
        if (!hasState() || isOriginTile()) {
            return;
        }
        // A non-origin block still holding stale state means the 2x2 structure was broken; drop the state.
        for (int i = 0; i < delivered.length; i++) {
            delivered[i] = 0;
        }
        active = false;
        servingsLeft = 0;
        lastEatTimes.clear();
        markDirty();
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(xCoord, yCoord, zCoord, xCoord + 2.0D, yCoord + 1.5D, zCoord + 2.0D);
    }

    @Override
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
        if (worldObj != null && worldObj.isRemote) {
            worldObj
                .markBlockRangeForRenderUpdate(xCoord - 2, yCoord - 1, zCoord - 2, xCoord + 2, yCoord + 2, zCoord + 2);
        }
    }
}
