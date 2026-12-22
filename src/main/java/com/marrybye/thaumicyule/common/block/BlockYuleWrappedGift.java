package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.game.YulePlayerGift;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleWrappedGift;

/**
 * Placeable player-wrapped gift made at the Gift Wrapping Table. Right-click unwraps it with a short lid-popping
 * animation and drops the stored stack. Distinct from region-spawned gifts and decorative present blocks.
 */
public class BlockYuleWrappedGift extends BlockContainer {

    private IIcon icon;

    public BlockYuleWrappedGift() {
        super(Material.cloth);
        setBlockName("yule_wrapped_gift");
        setHardness(0.6F);
        setStepSound(soundTypeCloth);
        setCreativeTab(ModCreativeTabs.TAB);
        // Matches the generated yule_wrapped_gift model bounds (x/z 1.8..14.2, y 0..13.4).
        setBlockBounds(0.1125F, 0.0F, 0.1125F, 0.8875F, 0.8375F, 0.8875F);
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
        icon = register.registerIcon("thaumicyule:yule_wrapped_gift");
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        return icon;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityYuleWrappedGift();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (player.isSneaking()) {
            return false;
        }
        if (!world.isRemote) {
            if (!YuleAccess.canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player)) {
                YuleAccess.sendDenied(player);
                return true;
            }
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYuleWrappedGift) {
                ((TileEntityYuleWrappedGift) tile).beginUnwrap(world, x, y, z);
            }
        }
        return true;
    }

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int eventId, int eventParam) {
        if (world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYuleWrappedGift) {
                ((TileEntityYuleWrappedGift) tile).triggerUnwrap();
            }
        }
        // Returning true on the server is required for WorldServer to broadcast the S24 block event packet.
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (world != null && !world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYuleWrappedGift) {
                TileEntityYuleWrappedGift gift = (TileEntityYuleWrappedGift) tile;
                if (!gift.isOpened()) {
                    // Keep the wrapped stack intact if the placed gift is picked back up.
                    ItemStack drop = YulePlayerGift.createGift(gift.getWrappedStack());
                    if (drop != null) {
                        EntityItem entity = new EntityItem(world, x + 0.5D, y + 0.25D, z + 0.5D, drop);
                        world.spawnEntityInWorld(entity);
                    }
                }
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public void dropBlockAsItemWithChance(World world, int x, int y, int z, int meta, float chance, int fortune) {
        // The NBT-carrying gift item is spawned in breakBlock; suppress the plain block drop.
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        // Handled in breakBlock so the wrapped stack survives.
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityYuleWrappedGift) {
            ItemStack gift = YulePlayerGift.createGift(((TileEntityYuleWrappedGift) tile).getWrappedStack());
            if (gift != null) {
                return gift;
            }
        }
        return new ItemStack(this, 1, 0);
    }
}
