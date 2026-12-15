package com.marrybye.thaumicyule.common.tile;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChatComponentTranslation;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.game.YuleDishes;

/**
 * The Yule table. Players put the four festive dishes on it; once complete it becomes a buffet with several servings.
 * Every serving restores hunger and grants the long-lasting "Feast of Yule" blessing.
 */
public class TileEntityYuleTable extends net.minecraft.tileentity.TileEntity implements IYuleSyncable {

    private int dishMask;
    private int servings;

    public int getDishMask() {
        return dishMask;
    }

    public int getServings() {
        return servings;
    }

    public boolean hasDish(int index) {
        return index >= 0 && index < YuleDishes.COUNT && (dishMask & (1 << index)) != 0;
    }

    public boolean isComplete() {
        return dishMask == (1 << YuleDishes.COUNT) - 1;
    }

    public boolean isSetTable() {
        return servings > 0;
    }

    public boolean addDish(EntityPlayer player, ItemStack held) {
        if (player == null || held == null || isSetTable()) {
            return false;
        }
        int index = YuleDishes.indexOf(held);
        if (index < 0 || hasDish(index)) {
            return false;
        }
        dishMask |= 1 << index;
        if (!player.capabilities.isCreativeMode) {
            held.stackSize--;
            if (held.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
        }
        if (isComplete()) {
            servings = Math.max(1, Config.tableServings);
            if (worldObj != null) {
                worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "random.levelup", 0.8F, 1.2F);
            }
            for (Object entry : worldObj.playerEntities) {
                if (entry instanceof EntityPlayer
                    && ((EntityPlayer) entry).getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D)
                        <= 24.0D * 24.0D) {
                    ((EntityPlayer) entry).addChatMessage(new ChatComponentTranslation("chat.thaumicyule.table.ready"));
                }
            }
        }
        sync();
        return true;
    }

    public boolean eatServing(EntityPlayer player) {
        if (player == null || servings <= 0) {
            return false;
        }
        player.getFoodStats()
            .addStats(Config.tableFeastFood, Math.max(0.0F, Config.tableFeastSaturation));
        int duration = Math.max(10, Config.tableBuffDurationSeconds) * 20;
        player.addPotionEffect(new PotionEffect(Potion.regeneration.id, duration, 0, true));
        player.addPotionEffect(new PotionEffect(Potion.resistance.id, duration, 0, true));
        player.addPotionEffect(new PotionEffect(Potion.field_76443_y.id, Math.min(duration, 200), 0, true));
        player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.table.eat"));
        if (worldObj != null) {
            worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "random.eat", 0.8F, 1.0F);
        }
        servings--;
        if (servings <= 0) {
            dishMask = 0;
            if (worldObj != null) {
                worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "random.burp", 0.7F, 1.0F);
            }
        }
        sync();
        return true;
    }

    public boolean clearDishes(EntityPlayer player) {
        if (player == null || dishMask == 0 || isSetTable()) {
            return false;
        }
        for (int i = 0; i < YuleDishes.COUNT; i++) {
            if (!hasDish(i)) {
                continue;
            }
            ItemStack stack = YuleDishes.getDishStack(i);
            if (stack != null && !player.inventory.addItemStackToInventory(stack)) {
                player.entityDropItem(stack, 0.5F);
            }
        }
        dishMask = 0;
        sync();
        return true;
    }

    /** Admin command helper: fill every missing dish without consuming items. */
    public void fillForCommand() {
        dishMask = (1 << YuleDishes.COUNT) - 1;
        if (servings <= 0) {
            servings = Math.max(1, Config.tableServings);
        }
        sync();
    }

    /** Admin command helper: empty the table. */
    public void clearForCommand() {
        dishMask = 0;
        servings = 0;
        sync();
    }

    @Override
    public void sync() {
        YuleSyncHelper.sync(this);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        dishMask = tag.getInteger("DishMask") & ((1 << YuleDishes.COUNT) - 1);
        servings = Math.max(0, tag.getInteger("Servings"));
        if (servings > 0 && dishMask != ((1 << YuleDishes.COUNT) - 1)) {
            // A saved set table always has all dishes.
            dishMask = (1 << YuleDishes.COUNT) - 1;
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("DishMask", dishMask);
        tag.setInteger("Servings", servings);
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
