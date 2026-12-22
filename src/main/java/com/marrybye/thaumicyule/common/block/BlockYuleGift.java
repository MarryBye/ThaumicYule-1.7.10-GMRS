package com.marrybye.thaumicyule.common.block;

import java.util.List;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleLoot;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;
import com.marrybye.thaumicyule.common.game.YulePassive;
import com.marrybye.thaumicyule.common.game.YuleSounds;
import com.marrybye.thaumicyule.common.game.YuleTreats;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleDecor;
import com.marrybye.thaumicyule.common.tile.TileEntityYulePlanner;

/** A wrapped gift placed around a fully awakened tree. Right-click opens it once. */
public class BlockYuleGift extends BlockContainer {

    private IIcon icon;

    public BlockYuleGift() {
        super(Material.cloth);
        setBlockName("yule_gift");
        setHardness(0.6F);
        setStepSound(soundTypeCloth);
        setCreativeTab(ModCreativeTabs.TAB);
        // Matches the present model bounds: x/z 2..14, y 0..16.
        setBlockBounds(0.125F, 0.0F, 0.125F, 0.875F, 1.0F, 0.875F);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public void registerBlockIcons(IIconRegister register) {
        icon = register.registerIcon("thaumicyule:yule_present");
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        return icon;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityYuleDecor();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (player.isSneaking()) {
            return false;
        }
        if (!world.isRemote) {
            if (!Config.enabled) {
                YuleAccess.sendDisabled(player);
                return true;
            }
            if (!YuleAccess.canAccessGift(world, x, y, z, player)) {
                YuleAccess.sendDenied(player);
                return true;
            }
            TileEntity tile = world.getTileEntity(x, y, z);
            TileEntityYulePlanner planner = findGiftPlanner(world, x, y, z, tile);
            YuleMailboxRarity rarity = null;
            if (tile instanceof TileEntityYuleDecor) {
                rarity = ((TileEntityYuleDecor) tile).getGiftRarity();
            }
            if (rarity == null) {
                int level = planner != null ? Math.max(1, planner.getMoodLevel()) : 1;
                boolean fortune = planner != null && planner.isPassiveEnabled(YulePassive.FORTUNE);
                rarity = YuleLoot.rollGiftRarity(world.rand, level, fortune);
            }
            ItemStack reward = YuleLoot.roll(world.rand, rarity);
            String rewardName = YuleLoot.displayNameWithCount(reward);
            YuleTreats.giveToPlayer(player, reward);
            boolean extraTreat = planner != null && planner.isPassiveEnabled(YulePassive.TREAT_BASKET);
            boolean starLuck = planner != null && planner.isPassiveEnabled(YulePassive.STAR_LUCK);
            List<ItemStack> treats = YuleTreats.rollGiftTreats(world.rand, rarity, extraTreat, starLuck);
            for (ItemStack treat : treats) {
                YuleTreats.giveToPlayer(player, treat.copy());
            }
            YuleTreats.syncInventory(player);
            player.addChatMessage(
                new ChatComponentTranslation(
                    "chat.thaumicyule.gift.opened",
                    new ChatComponentTranslation(rarity.getNameKey()),
                    rewardName));
            if (!treats.isEmpty()) {
                player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.gift.treats", treats.size()));
            }
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.chestopen", 0.9F, 1.25F);
            YuleSounds.playAt(world, x + 0.5D, y + 0.5D, z + 0.5D, YuleSounds.GIFT_OPEN, 0.95F, 1.0F);
            world.setBlockToAir(x, y, z);
        }
        return true;
    }

    /** Resolves the planner that spawned this gift first (gifts may sit up to 256 blocks from the table). */
    private static TileEntityYulePlanner findGiftPlanner(World world, int x, int y, int z, TileEntity tile) {
        TileEntityYulePlanner planner = null;
        if (tile instanceof TileEntityYuleDecor && ((TileEntityYuleDecor) tile).hasGiftPlanner()) {
            TileEntityYuleDecor decor = (TileEntityYuleDecor) tile;
            TileEntity owner = world
                .getTileEntity(decor.getGiftPlannerX(), decor.getGiftPlannerY(), decor.getGiftPlannerZ());
            if (owner instanceof TileEntityYulePlanner) {
                planner = (TileEntityYulePlanner) owner;
            }
        }
        if (planner == null) {
            planner = YuleFestival.findPlannerAt(world, x + 0.5D, y + 0.5D, z + 0.5D);
        }
        return planner;
    }

}
