package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.game.YuleSounds;
import com.marrybye.thaumicyule.common.handler.YuleGuiHandler;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleCrate;

/**
 * Wooden commode crates in oak, spruce and dark oak. Two adjacent crates with the same wood and facing that sit
 * side-by-side merge into one double-width 54-slot crate. Each crate fills a full block footprint and height so runs
 * of crates, kitchen counters and wooden tables share the same counter height as furnaces.
 */
public class BlockYuleCrate extends BlockContainer {

    public static final String[] NAMES = { "oak", "spruce", "dark_oak" };
    public static final String[] WOODS = { "oak", "spruce", "dark_oak" };
    public static final String[] MODELS = { "yule_crate_oak", "yule_crate_spruce", "yule_crate_dark_oak" };

    private final IIcon[] icons = new IIcon[NAMES.length];

    public BlockYuleCrate() {
        super(Material.wood);
        setBlockName("yule_crate");
        setHardness(2.0F);
        setStepSound(soundTypeWood);
        setCreativeTab(ModCreativeTabs.TAB);
        setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    public static int clampMeta(int meta) {
        return Math.max(0, Math.min(NAMES.length - 1, meta));
    }

    public static String getWoodName(int meta) {
        return WOODS[clampMeta(meta)];
    }

    public static String getModelName(int meta) {
        return MODELS[clampMeta(meta)];
    }

    public static String getBodyModel(int meta) {
        return "yule_crate_body_" + getWoodName(meta);
    }

    public static String getDrawersModel(int meta) {
        return "yule_crate_drawers_" + getWoodName(meta);
    }

    public static String getDoubleBodyModel(int meta) {
        return "yule_crate_double_body_" + getWoodName(meta);
    }

    public static String getDoubleDrawersModel(int meta) {
        return "yule_crate_double_drawers_" + getWoodName(meta);
    }

    /** World X/Z offset of the model's local +X axis for a decoration-style rotation. */
    public static int[] getLocalRight(int rotation) {
        switch (rotation & 3) {
            case 1:
                return new int[] { 0, -1 };
            case 2:
                return new int[] { -1, 0 };
            case 3:
                return new int[] { 0, 1 };
            case 0:
            default:
                return new int[] { 1, 0 };
        }
    }

    private static TileEntityYuleCrate getCrateTile(World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof TileEntityYuleCrate ? (TileEntityYuleCrate) tile : null;
    }

    /** Returns the single partner of this crate when exactly two matching crates sit side-by-side, else null. */
    public static TileEntityYuleCrate getPartner(World world, int x, int y, int z, TileEntityYuleCrate self) {
        if (world == null || self == null) {
            return null;
        }
        if (world.getBlock(x, y, z) != ModBlocks.yuleCrate) {
            return null;
        }
        int meta = world.getBlockMetadata(x, y, z);
        int rotation = self.getRotation();
        int[] right = getLocalRight(rotation);
        TileEntityYuleCrate found = null;
        int[][] offsets = { { right[0], right[1] }, { -right[0], -right[1] } };
        for (int[] offset : offsets) {
            int nx = x + offset[0];
            int nz = z + offset[1];
            if (world.getBlock(nx, y, nz) != ModBlocks.yuleCrate) {
                continue;
            }
            if (world.getBlockMetadata(nx, y, nz) != meta) {
                continue;
            }
            TileEntityYuleCrate other = getCrateTile(world, nx, y, nz);
            if (other == null || other == self || other.getRotation() != rotation) {
                continue;
            }
            if (found != null) {
                return null; // A row of three or an L-shape does not merge.
            }
            found = other;
        }
        return found;
    }

    public static TileEntityYuleCrate getPartner(World world, int x, int y, int z) {
        return getPartner(world, x, y, z, getCrateTile(world, x, y, z));
    }

    /** Whether this crate is the model master cell (its partner lies along local +X) of a double crate. */
    public static boolean isDoubleMaster(World world, int x, int y, int z, TileEntityYuleCrate self) {
        TileEntityYuleCrate partner = getPartner(world, x, y, z, self);
        if (partner == null) {
            return false;
        }
        int[] right = getLocalRight(self.getRotation());
        return partner.xCoord == x + right[0] && partner.zCoord == z + right[1];
    }

    public static boolean isDoubleMaster(World world, int x, int y, int z) {
        return isDoubleMaster(world, x, y, z, getCrateTile(world, x, y, z));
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
        for (int i = 0; i < NAMES.length; i++) {
            icons[i] = register.registerIcon("thaumicyule:furniture_crate_" + NAMES[i]);
        }
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        return icons[clampMeta(meta)];
    }

    @Override
    public int damageDropped(int meta) {
        return clampMeta(meta);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubBlocks(Item item, CreativeTabs tab, java.util.List list) {
        for (int i = 0; i < NAMES.length; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
        return new ItemStack(this, 1, clampMeta(world.getBlockMetadata(x, y, z)));
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityYuleCrate();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) {
            if (!YuleAccess.canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player)) {
                YuleAccess.sendDenied(player);
                return true;
            }
            YuleSounds.playAt(world, x + 0.5D, y + 0.5D, z + 0.5D, YuleSounds.GUI_OPEN, 0.65F, 1.0F);
            YuleSounds.playAt(
                world,
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                YuleSounds.CABINET_OPEN,
                0.65F,
                0.95F + clampMeta(world.getBlockMetadata(x, y, z)) * 0.05F);
            player.openGui(ThaumicYule.instance, YuleGuiHandler.GUI_CRATE, world, x, y, z);
        }
        return true;
    }

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int eventId, int eventParam) {
        if (world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYuleCrate) {
                ((TileEntityYuleCrate) tile).triggerAnimation(eventId, eventParam);
            }
        }
        return true;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (world != null && !world.isRemote) {
            world.markBlockRangeForRenderUpdate(x - 2, y, z - 2, x + 2, y, z + 2);
        }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof IInventory && !world.isRemote) {
            IInventory inventory = (IInventory) tile;
            for (int i = 0; i < inventory.getSizeInventory(); i++) {
                ItemStack stack = inventory.getStackInSlot(i);
                if (stack != null) {
                    dropBlockAsItem(world, x, y, z, stack);
                }
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
        if (!world.isRemote) {
            world.markBlockRangeForRenderUpdate(x - 2, y, z - 2, x + 2, y, z + 2);
        }
    }
}
