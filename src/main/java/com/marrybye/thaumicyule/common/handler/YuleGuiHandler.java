package com.marrybye.thaumicyule.common.handler;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.client.gui.GuiYuleMailbox;
import com.marrybye.thaumicyule.client.gui.GuiYuleTable;
import com.marrybye.thaumicyule.client.gui.GuiYuleTree;

import cpw.mods.fml.common.network.IGuiHandler;

public class YuleGuiHandler implements IGuiHandler {

    public static final int GUI_TREE = 0;
    public static final int GUI_MAILBOX = 1;
    public static final int GUI_TABLE = 2;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        switch (id) {
            case GUI_TREE:
                return new GuiYuleTree(x, y, z);
            case GUI_MAILBOX:
                return new GuiYuleMailbox(x, y, z);
            case GUI_TABLE:
                return new GuiYuleTable(x, y, z);
            default:
                return null;
        }
    }
}
