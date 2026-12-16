package com.marrybye.thaumicyule.common.game;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.block.BlockYuleCrate;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleCrate;

/**
 * Inventory facade for a single crate/cabinet or two connected crates forming one large 54-slot crate.
 */
public class YuleCrateStorage implements IInventory {

    private final List<TileEntityYuleCrate> tiles = new ArrayList<TileEntityYuleCrate>();

    private YuleCrateStorage() {}

    public static YuleCrateStorage forBlock(World world, int x, int y, int z) {
        if (world == null) {
            return null;
        }
        Block block = world.getBlock(x, y, z);
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TileEntityYuleCrate)) {
            return null;
        }
        TileEntityYuleCrate crate = (TileEntityYuleCrate) tile;
        YuleCrateStorage storage = new YuleCrateStorage();
        if (block == ModBlocks.yuleCrate) {
            TileEntity partner = BlockYuleCrate.getPartner(world, x, y, z, crate);
            if (partner instanceof TileEntityYuleCrate && partner != crate) {
                TileEntityYuleCrate other = (TileEntityYuleCrate) partner;
                if (BlockYuleCrate.isDoubleMaster(world, x, y, z, crate)) {
                    storage.tiles.add(crate);
                    storage.tiles.add(other);
                } else {
                    storage.tiles.add(other);
                    storage.tiles.add(crate);
                }
            } else {
                storage.tiles.add(crate);
            }
        } else if (block instanceof com.marrybye.thaumicyule.common.block.BlockYuleKitchen
            || block instanceof com.marrybye.thaumicyule.common.block.BlockYuleWallCabinet) {
                storage.tiles.add(crate);
            } else {
                return null;
            }
        return storage;
    }

    public int getContainerCount() {
        return tiles.size();
    }

    public TileEntityYuleCrate getFirstTile() {
        return tiles.isEmpty() ? null : tiles.get(0);
    }

    @Override
    public int getSizeInventory() {
        return tiles.size() * 27;
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        if (index < 0) {
            return null;
        }
        int tileIndex = index / 27;
        if (tileIndex >= tiles.size()) {
            return null;
        }
        return tiles.get(tileIndex)
            .getStackInSlot(index % 27);
    }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        if (index < 0) {
            return null;
        }
        int tileIndex = index / 27;
        if (tileIndex >= tiles.size()) {
            return null;
        }
        return tiles.get(tileIndex)
            .decrStackSize(index % 27, count);
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int index) {
        if (index < 0) {
            return null;
        }
        int tileIndex = index / 27;
        if (tileIndex >= tiles.size()) {
            return null;
        }
        return tiles.get(tileIndex)
            .getStackInSlotOnClosing(index % 27);
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        if (index < 0) {
            return;
        }
        int tileIndex = index / 27;
        if (tileIndex >= tiles.size()) {
            return;
        }
        tiles.get(tileIndex)
            .setInventorySlotContents(index % 27, stack);
    }

    @Override
    public String getInventoryName() {
        if (tiles.isEmpty()) {
            return "";
        }
        if (tiles.size() <= 1) {
            return tiles.get(0)
                .getInventoryName();
        }
        return StatCollector.translateToLocalFormatted(
            "container.thaumicyule.large_crate",
            tiles.get(0)
                .getInventoryName());
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        if (tiles.isEmpty()) {
            return false;
        }
        for (TileEntityYuleCrate tile : tiles) {
            if (!tile.isUseableByPlayer(player)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void openInventory() {
        for (TileEntityYuleCrate tile : tiles) {
            tile.openInventory();
        }
    }

    @Override
    public void closeInventory() {
        for (TileEntityYuleCrate tile : tiles) {
            tile.closeInventory();
        }
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return true;
    }

    @Override
    public void markDirty() {
        for (TileEntityYuleCrate tile : tiles) {
            tile.markDirty();
        }
    }
}
