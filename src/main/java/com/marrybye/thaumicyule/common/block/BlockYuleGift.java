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

import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleLoot;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;
import com.marrybye.thaumicyule.common.game.YuleParticles;
import com.marrybye.thaumicyule.common.game.YulePassive;
import com.marrybye.thaumicyule.common.game.YuleSounds;
import com.marrybye.thaumicyule.common.game.YuleTreats;
import com.marrybye.thaumicyule.common.item.ModItems;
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
            if (!YuleAccess.canAccessGift(world, x, y, z, player)) {
                YuleAccess.sendDenied(player);
                return true;
            }
            YuleMailboxRarity rarity = null;
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYuleDecor) {
                rarity = ((TileEntityYuleDecor) tile).getGiftRarity();
            }
            if (rarity == null) {
                int roll = world.rand.nextInt(100);
                rarity = roll < 55 ? YuleMailboxRarity.COMMON
                    : roll < 88 ? YuleMailboxRarity.RARE
                        : roll < 98 ? YuleMailboxRarity.EPIC : YuleMailboxRarity.LEGENDARY;
            }
            ItemStack reward = YuleLoot.roll(world.rand, rarity);
            ItemStack stars = new ItemStack(ModItems.frozenStar, 1 + world.rand.nextInt(2));
            give(player, reward);
            give(player, stars);
            TileEntityYulePlanner planner = YuleFestival.findPlannerAt(world, x + 0.5D, y + 0.5D, z + 0.5D);
            boolean extraTreat = planner != null && planner.isPassiveEnabled(YulePassive.TREAT_BASKET);
            boolean starLuck = planner != null && planner.isPassiveEnabled(YulePassive.STAR_LUCK);
            List<ItemStack> treats = YuleTreats.rollGiftTreats(world.rand, rarity, extraTreat, starLuck);
            for (ItemStack treat : treats) {
                give(player, treat.copy());
            }
            player.addChatMessage(
                new ChatComponentTranslation(
                    "chat.thaumicyule.gift.opened",
                    new ChatComponentTranslation(rarity.getNameKey()),
                    reward.getDisplayName()));
            if (!treats.isEmpty()) {
                player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.gift.treats", treats.size()));
            }
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.chestopen", 0.9F, 1.25F);
            YuleSounds.playAt(world, x + 0.5D, y + 0.5D, z + 0.5D, YuleSounds.GIFT_OPEN, 0.95F, 1.0F);
            for (int i = 0; i < 14; i++) {
                YuleParticles.spawn(
                    world,
                    "fireworksSpark",
                    x + 0.5D + (world.rand.nextDouble() - 0.5D),
                    y + 0.6D + world.rand.nextDouble() * 0.5D,
                    z + 0.5D + (world.rand.nextDouble() - 0.5D),
                    (world.rand.nextDouble() - 0.5D) * 0.2D,
                    0.08D,
                    (world.rand.nextDouble() - 0.5D) * 0.2D);
            }
            world.setBlockToAir(x, y, z);
        }
        return true;
    }

    private static void give(EntityPlayer player, ItemStack stack) {
        if (stack == null || stack.stackSize <= 0) {
            return;
        }
        if (!player.inventory.addItemStackToInventory(stack)) {
            player.entityDropItem(stack, 0.5F);
        }
    }
}
