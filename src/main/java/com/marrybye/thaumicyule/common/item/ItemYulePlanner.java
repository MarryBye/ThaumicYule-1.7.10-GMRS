package com.marrybye.thaumicyule.common.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.handler.YuleGuiHandler;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

/** Holiday Planning Table item: right-click opens a readout of the festival zone covering the player. */
public class ItemYulePlanner extends Item {

    public ItemYulePlanner() {
        setUnlocalizedName("yule_planner");
        setTextureName("thaumicyule:yule_planner");
        setMaxStackSize(1);
        setCreativeTab(ModCreativeTabs.TAB);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            TileEntityYuleTree tree = YuleFestival.findFestivalTreeAt(world, player.posX, player.posY, player.posZ);
            if (tree == null) {
                player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.planner.nozone"));
                return stack;
            }
            tree.refreshFestivalNow();
            tree.sync();
            player.openGui(
                ThaumicYule.instance,
                YuleGuiHandler.GUI_PLANNER,
                world,
                tree.xCoord,
                tree.yCoord,
                tree.zCoord);
        }
        return stack;
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add("\u00A77" + StatCollector.translateToLocal("tooltip.thaumicyule.yule_planner"));
    }
}
