package com.marrybye.thaumicyule.common.item;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleParticles;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;

/**
 * Frost's Gift Finder: its compass needle points toward the nearest holiday gift while held/in the inventory, and
 * right-click reports the nearest gift block's distance and direction.
 */
public class ItemGiftFinder extends Item {

    public interface FrameProvider {

        int getFrame(ItemStack stack);
    }

    private static final int DIRECTION_FRAMES = 32;
    private static final int OFF_FRAME = DIRECTION_FRAMES;
    private static final String[] DIRECTION_KEYS = { "north", "north_east", "east", "south_east", "south", "south_west",
        "west", "north_west" };

    private static FrameProvider frameProvider;
    private IIcon[] icons;

    public ItemGiftFinder() {
        setUnlocalizedName("gift_finder");
        setMaxStackSize(1);
        setCreativeTab(ModCreativeTabs.TAB);
    }

    public static void setFrameProvider(FrameProvider provider) {
        frameProvider = provider;
    }

    @Override
    public void registerIcons(IIconRegister register) {
        icons = new IIcon[DIRECTION_FRAMES + 1];
        for (int i = 0; i < DIRECTION_FRAMES; i++) {
            icons[i] = register.registerIcon("thaumicyule:gift_finder_" + i);
        }
        icons[OFF_FRAME] = register.registerIcon("thaumicyule:gift_finder");
    }

    @Override
    public IIcon getIconFromDamage(int meta) {
        return getFrameIcon(OFF_FRAME);
    }

    @Override
    public IIcon getIconIndex(ItemStack stack) {
        int frame = frameProvider == null ? OFF_FRAME : frameProvider.getFrame(stack);
        return getFrameIcon(frame);
    }

    private IIcon getFrameIcon(int frame) {
        if (icons == null || icons.length == 0) {
            return null;
        }
        int safe = Math.max(0, Math.min(OFF_FRAME, frame));
        return icons[safe];
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            int radiusSq = 64 * 64;
            int bestX = 0, bestY = 0, bestZ = 0;
            double bestDistSq = Double.MAX_VALUE;
            List<Object> tiles = new ArrayList<Object>(world.loadedTileEntityList);
            for (Object entry : tiles) {
                if (!(entry instanceof TileEntityYuleDecor)) {
                    continue;
                }
                TileEntity tile = (TileEntity) entry;
                if (tile.getWorldObj() != world) {
                    continue;
                }
                int x = tile.xCoord;
                int y = tile.yCoord;
                int z = tile.zCoord;
                if (world.getBlock(x, y, z) != ModBlocks.yuleGift) {
                    continue;
                }
                double dx = x + 0.5D - player.posX;
                double dy = y + 0.5D - player.posY;
                double dz = z + 0.5D - player.posZ;
                double distSq = dx * dx + dy * dy + dz * dz;
                if (distSq <= radiusSq && distSq < bestDistSq) {
                    bestDistSq = distSq;
                    bestX = x;
                    bestY = y;
                    bestZ = z;
                }
            }
            if (bestDistSq == Double.MAX_VALUE) {
                player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.finder.none"));
                world.playSoundEffect(player.posX, player.posY, player.posZ, "random.click", 0.5F, 0.5F);
                return stack;
            }
            double dx = bestX + 0.5D - player.posX;
            double dz = bestZ + 0.5D - player.posZ;
            double angle = Math.atan2(dx, -dz);
            int sector = ((int) Math.round(angle / (Math.PI / 4.0D)) % 8 + 8) % 8;
            int distance = (int) Math.round(Math.sqrt(bestDistSq));
            player.addChatMessage(
                new ChatComponentTranslation(
                    "chat.thaumicyule.finder.found",
                    distance,
                    new ChatComponentTranslation("direction.thaumicyule." + DIRECTION_KEYS[sector])));
            world.playSoundEffect(player.posX, player.posY, player.posZ, "random.orb", 0.6F, 1.6F);
            for (int i = 0; i < 8; i++) {
                double a = Math.PI * 2.0D * i / 8.0D;
                YuleParticles.spawn(
                    world,
                    "happyVillager",
                    player.posX + Math.cos(a) * 0.7D,
                    player.posY + 0.8D,
                    player.posZ + Math.sin(a) * 0.7D,
                    0.0D,
                    0.04D,
                    0.0D);
            }
        }
        return stack;
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add("\u00A77" + StatCollector.translateToLocal("tooltip.thaumicyule.gift_finder"));
    }
}
