package com.marrybye.thaumicyule.common.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleParticles;

/** The classic lump of coal for the naughty list. */
public class ItemNaughtyCoal extends Item {

    public ItemNaughtyCoal() {
        setUnlocalizedName("naughty_coal");
        setTextureName("thaumicyule:naughty_coal");
        setCreativeTab(ModCreativeTabs.TAB);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            world.playSoundEffect(
                player.posX,
                player.posY + 0.5D,
                player.posZ,
                "random.fizz",
                0.8F,
                0.6F + world.rand.nextFloat() * 0.4F);
            for (int i = 0; i < 12; i++) {
                YuleParticles.spawn(
                    world,
                    "smoke",
                    player.posX + (world.rand.nextDouble() - 0.5D) * 0.6D,
                    player.posY + 0.7D + world.rand.nextDouble() * 0.7D,
                    player.posZ + (world.rand.nextDouble() - 0.5D) * 0.6D,
                    (world.rand.nextDouble() - 0.5D) * 0.05D,
                    0.03D,
                    (world.rand.nextDouble() - 0.5D) * 0.05D);
            }
            player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.naughty_coal"));
            stack.stackSize--;
            if (stack.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
        }
        return stack;
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add("\u00A77" + StatCollector.translateToLocal("tooltip.thaumicyule.naughty_coal"));
    }
}
