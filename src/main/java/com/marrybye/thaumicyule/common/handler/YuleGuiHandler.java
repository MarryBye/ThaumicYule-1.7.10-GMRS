package com.marrybye.thaumicyule.common.handler;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.client.gui.GuiYuleAlmanac;
import com.marrybye.thaumicyule.client.gui.GuiYuleMailbox;
import com.marrybye.thaumicyule.client.gui.GuiYulePlanner;
import com.marrybye.thaumicyule.client.gui.GuiYuleTable;
import com.marrybye.thaumicyule.client.gui.GuiYuleTree;
import com.marrybye.thaumicyule.common.container.ContainerYuleDummy;
import com.marrybye.thaumicyule.common.container.ContainerYuleTree;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleCrate;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleMailbox;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTable;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

import cpw.mods.fml.common.network.IGuiHandler;

public class YuleGuiHandler implements IGuiHandler {

    public static final int GUI_TREE = 0;
    public static final int GUI_MAILBOX = 1;
    public static final int GUI_TABLE = 2;
    public static final int GUI_ALMANAC = 3;
    public static final int GUI_PLANNER = 4;
    public static final int GUI_CRATE = 5;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (player == null) {
            return null;
        }
        if (id == GUI_TREE) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYuleTree) {
                if (!YuleAccess.canAccessTree(world, (TileEntityYuleTree) tile, player)) {
                    YuleAccess.sendDenied(player);
                    return null;
                }
                return new ContainerYuleTree(player, (TileEntityYuleTree) tile);
            }
            return null;
        }
        if (id == GUI_MAILBOX) {
            if (world.getTileEntity(x, y, z) instanceof TileEntityYuleMailbox) {
                if (!YuleAccess.canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player)) {
                    YuleAccess.sendDenied(player);
                    return null;
                }
                return new ContainerYuleDummy();
            }
            return null;
        }
        if (id == GUI_TABLE) {
            return world.getTileEntity(x, y, z) instanceof TileEntityYuleTable ? new ContainerYuleDummy() : null;
        }
        if (id == GUI_PLANNER) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYulePlanner) {
                if (!YuleAccess.canAccessPlanner((TileEntityYulePlanner) tile, player)) {
                    YuleAccess.sendDenied(player);
                    return null;
                }
                return new ContainerYuleDummy();
            }
            return null;
        }
        if (id == GUI_ALMANAC) {
            return new ContainerYuleDummy();
        }
        if (id == GUI_CRATE) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYuleCrate) {
                if (!YuleAccess.canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player)) {
                    YuleAccess.sendDenied(player);
                    return null;
                }
                return new net.minecraft.inventory.ContainerChest(player.inventory, (TileEntityYuleCrate) tile);
            }
            return null;
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        switch (id) {
            case GUI_TREE:
                TileEntity tile = world.getTileEntity(x, y, z);
                if (tile instanceof TileEntityYuleTree) {
                    return new GuiYuleTree(new ContainerYuleTree(player, (TileEntityYuleTree) tile));
                }
                return null;
            case GUI_MAILBOX:
                return new GuiYuleMailbox(x, y, z);
            case GUI_TABLE:
                return new GuiYuleTable(x, y, z);
            case GUI_ALMANAC:
                return new GuiYuleAlmanac();
            case GUI_PLANNER:
                return new GuiYulePlanner(x, y, z);
            case GUI_CRATE:
                TileEntity crateTile = world.getTileEntity(x, y, z);
                if (crateTile instanceof net.minecraft.inventory.IInventory) {
                    return new net.minecraft.client.gui.inventory.GuiChest(
                        player.inventory,
                        (net.minecraft.inventory.IInventory) crateTile);
                }
                return null;
            default:
                return null;
        }
    }
}
