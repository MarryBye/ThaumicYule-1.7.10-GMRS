package com.marrybye.thaumicyule.common.block;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.creative.ModCreativeTabs;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.handler.YuleGuiHandler;
import com.marrybye.thaumicyule.common.item.ModItems;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleTree;

public class BlockYuleTree extends BlockContainer {

    private IIcon icon;

    public BlockYuleTree() {
        super(Material.wood);
        setBlockName("yule_tree");
        setHardness(2.0F);
        setStepSound(soundTypeWood);
        setCreativeTab(ModCreativeTabs.TAB);
        setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    /** Keep in sync with RenderYuleTree.TIERS and generate_tree.mjs: y0, y1, bottom radius, top radius. */
    private static final float[][] COLLISION_TIERS = { { 2.5F, 10.5F, 8.8F, 5.2F }, { 8.0F, 16.0F, 7.4F, 4.1F },
        { 13.5F, 21.5F, 6.0F, 3.1F }, { 19.0F, 26.5F, 4.7F, 2.2F }, { 24.0F, 32.0F, 3.3F, 0.12F } };
    /** Slight overhang of the jagged branch tips below TIERS y0 (model pixels, see generate_tree.mjs). */
    private static final float BOTTOM_DROOP = 0.35F;
    /** Model trunk half-width in pixels (1.56px wide trunk at 32px model height). */
    private static final float TRUNK_HALF_PX = 0.78F;

    private static int getTreeStage(IBlockAccess world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityYuleTree) {
            return Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, ((TileEntityYuleTree) tile).getStage()));
        }
        return 0;
    }

    private static float getTreeHeight(int stage) {
        return TileEntityYuleTree.TREE_HEIGHTS[Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, stage))];
    }

    private static float getCanopyBottom(int stage) {
        return (COLLISION_TIERS[0][0] - BOTTOM_DROOP) * getTreeHeight(stage) / 32.0F;
    }

    private static float getSelectionRadius(int stage) {
        // Bottom-tier model radius 8.8 px at scale = height / 2 and 16 px per block.
        return COLLISION_TIERS[0][2] * getTreeHeight(stage) / 32.0F;
    }

    /** Keep in sync with generate_stand_models.mjs buildStandRings: stand radius including the snow ruffle. */
    private static float getStandRadiusPx(int stage) {
        return 3.0F + stage * 0.125F + (stage >= 4 ? 0.22F : 0.0F);
    }

    /** Stand world height per stage; keep in sync with generate_stand_models.mjs STAND_HEIGHT_BLOCKS. */
    private static final float[] STAND_HEIGHT_BLOCKS = { 0.25F, 0.35F, 0.45F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F };

    /**
     * Keep in sync with generate_stand_models.mjs getStandHeightPx: low step-on stand (0.25-0.5 block world height),
     * converted back to model pixels for collision and trunk-garland placement.
     */
    public static float getStandTopPx(int stage) {
        int clamped = Math.max(0, Math.min(TileEntityYuleTree.MAX_STAGE, stage));
        return STAND_HEIGHT_BLOCKS[clamped] * 32.0F / getTreeHeight(clamped);
    }

    private static boolean hasStand(World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof TileEntityYuleTree && ((TileEntityYuleTree) tile).getStandVariant() != null;
    }

    private static AxisAlignedBB getTreeSelectionBounds(World world, int x, int y, int z, int stage) {
        float radius = getSelectionRadius(stage);
        float height = getTreeHeight(stage);
        return AxisAlignedBB
            .getBoundingBox(x + 0.5D - radius, y, z + 0.5D - radius, x + 0.5D + radius, y + height, z + 0.5D + radius);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int stage = getTreeStage(world, x, y, z);
        float radius = getSelectionRadius(stage);
        float height = getTreeHeight(stage);
        setBlockBounds(0.5F - radius, 0.0F, 0.5F - radius, 0.5F + radius, height, 0.5F + radius);
    }

    @Override
    public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
        return getTreeSelectionBounds(world, x, y, z, getTreeStage(world, x, y, z));
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        int stage = getTreeStage(world, x, y, z);
        float height = getTreeHeight(stage);
        float pixel = height / 32.0F;
        float half = Math.max(0.18F, TRUNK_HALF_PX * pixel);
        if (!hasStand(world, x, y, z)) {
            float trunkTop = Math.min(height, getCanopyBottom(stage) + 0.55F * pixel);
            return AxisAlignedBB
                .getBoundingBox(x + 0.5D - half, y, z + 0.5D - half, x + 0.5D + half, y + trunkTop, z + 0.5D + half);
        }
        float radius = Math.max(half, getStandRadiusPx(stage) * pixel);
        float baseTop = Math.min(height, getStandTopPx(stage) * pixel);
        return AxisAlignedBB
            .getBoundingBox(x + 0.5D - radius, y, z + 0.5D - radius, x + 0.5D + radius, y + baseTop, z + 0.5D + radius);
    }

    @Override
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list,
        Entity collider) {
        addTreeCollisionBoxes(world, x, y, z, mask, list, collider);
    }

    /**
     * Builds the full collision/selection shape: the solid stage stand plus slim trunk from the ground up to the
     * canopy, plus a stack of forged cone slabs approximated by three crossed boxes each. The canopy starts high
     * enough that a player can walk and jump underneath the lowest branches of a mature tree.
     */
    private void collectTreeBoxes(World world, int x, int y, int z, float radiusScale, List<AxisAlignedBB> out) {
        int stage = getTreeStage(world, x, y, z);
        float height = getTreeHeight(stage);
        float pixel = height / 32.0F;
        float half = Math.max(0.18F, TRUNK_HALF_PX * pixel);
        float trunkTop = Math.min(height, getCanopyBottom(stage) + 0.55F * pixel);
        out.add(
            AxisAlignedBB
                .getBoundingBox(x + 0.5D - half, y, z + 0.5D - half, x + 0.5D + half, y + trunkTop, z + 0.5D + half));
        // Solid placed stand base so players cannot walk inside the decorative stand model.
        if (hasStand(world, x, y, z)) {
            float standRadius = getStandRadiusPx(stage) * pixel * radiusScale;
            float standTop = Math.min(height, getStandTopPx(stage) * pixel);
            if (standRadius > 0.0F && standTop > 0.0F) {
                addRadialBoxes(x, z, y, y + standTop, standRadius, out);
            }
        }
        for (float[] tier : COLLISION_TIERS) {
            float bottom = tier[0] - BOTTOM_DROOP;
            if (bottom * pixel >= height) {
                break;
            }
            for (int step = 0; step < 3; step++) {
                float t0 = step / 3.0F;
                float t1 = (step + 1) / 3.0F;
                float y0 = bottom + (tier[1] - bottom) * t0;
                float y1 = bottom + (tier[1] - bottom) * t1;
                float radius = (tier[2] + (tier[3] - tier[2]) * t0) * pixel * radiusScale;
                double minY = y + y0 * pixel;
                double maxY = Math.min(y + height, y + y1 * pixel);
                if (minY >= y + height) {
                    continue;
                }
                addRadialBoxes(x, z, minY, maxY, radius, out);
            }
        }
    }

    /** Approximates a circular cone slice with a centre block plus two crossed bars instead of a full square. */
    private static void addRadialBoxes(int blockX, int blockZ, double minY, double maxY, float radius,
        List<AxisAlignedBB> out) {
        double cx = blockX + 0.5D;
        double cz = blockZ + 0.5D;
        double r = radius;
        out.add(
            AxisAlignedBB.getBoundingBox(cx - r * 0.64D, minY, cz - r * 0.64D, cx + r * 0.64D, maxY, cz + r * 0.64D));
        out.add(
            AxisAlignedBB.getBoundingBox(cx - r * 0.94D, minY, cz - r * 0.42D, cx + r * 0.94D, maxY, cz + r * 0.42D));
        out.add(
            AxisAlignedBB.getBoundingBox(cx - r * 0.42D, minY, cz - r * 0.94D, cx + r * 0.42D, maxY, cz + r * 0.94D));
    }

    /** Adds the full tree collision for a tree base; called both by vanilla and by the World collision mixin. */
    public void addTreeCollisionBoxes(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list,
        Entity collider) {
        List<AxisAlignedBB> boxes = new ArrayList<AxisAlignedBB>(64);
        collectTreeBoxes(world, x, y, z, 1.0F, boxes);
        for (AxisAlignedBB box : boxes) {
            if (mask.intersectsWith(box)) {
                list.add(box);
            }
        }
    }

    /** Adds the slim full-height trunk spire and the star topper region for clicking, not for collision. */
    private void collectInteractionTopBoxes(World world, int x, int y, int z, List<AxisAlignedBB> out) {
        int stage = getTreeStage(world, x, y, z);
        float height = getTreeHeight(stage);
        float pixel = height / 32.0F;
        float trunkHalf = Math.max(0.28F, 0.95F * pixel);
        out.add(
            AxisAlignedBB.getBoundingBox(
                x + 0.5D - trunkHalf,
                y,
                z + 0.5D - trunkHalf,
                x + 0.5D + trunkHalf,
                y + height,
                z + 0.5D + trunkHalf));
        if (height >= 8.0F) {
            float starRadius = 2.9F * pixel;
            out.add(
                AxisAlignedBB.getBoundingBox(
                    x + 0.5D - starRadius,
                    y + 30.6D * pixel,
                    z + 0.5D - starRadius,
                    x + 0.5D + starRadius,
                    y + 35.8D * pixel,
                    z + 0.5D + starRadius));
        }
    }

    /** Ray-traces the stepped tree boxes and returns a hit pointing at this block's base coordinates. */
    public MovingObjectPosition rayTraceTree(World world, int x, int y, int z, Vec3 start, Vec3 end) {
        List<AxisAlignedBB> boxes = new ArrayList<AxisAlignedBB>(64);
        // Slightly generous hit shape so clicking visible leaf tips everywhere on the cone works reliably.
        collectTreeBoxes(world, x, y, z, 1.1F, boxes);
        collectInteractionTopBoxes(world, x, y, z, boxes);
        MovingObjectPosition best = null;
        double bestDist = Double.MAX_VALUE;
        for (AxisAlignedBB box : boxes) {
            MovingObjectPosition hit = rayTraceBox(box, start, end, x, y, z);
            if (hit != null) {
                double dist = squaredDistance(start, hit.hitVec);
                if (dist < bestDist) {
                    bestDist = dist;
                    best = hit;
                }
            }
        }
        return best;
    }

    /** Server-side reach validation for clicking any part of the tall tree, not only its base block. */
    public boolean isWithinInteractionReach(World world, int x, int y, int z, EntityPlayer player) {
        double reach = (player.capabilities.isCreativeMode ? 5.0D : 4.5D) + 1.0D;
        double reachSq = reach * reach;
        List<AxisAlignedBB> boxes = new ArrayList<AxisAlignedBB>(64);
        collectTreeBoxes(world, x, y, z, 1.08F, boxes);
        collectInteractionTopBoxes(world, x, y, z, boxes);
        double px = player.posX;
        double py = player.posY + player.getEyeHeight();
        double pz = player.posZ;
        for (AxisAlignedBB box : boxes) {
            double dx = Math.max(box.minX - px, Math.max(0.0D, px - box.maxX));
            double dy = Math.max(box.minY - py, Math.max(0.0D, py - box.maxY));
            double dz = Math.max(box.minZ - pz, Math.max(0.0D, pz - box.maxZ));
            if (dx * dx + dy * dy + dz * dz <= reachSq) {
                return true;
            }
        }
        return false;
    }

    private static double squaredDistance(Vec3 a, Vec3 b) {
        double dx = a.xCoord - b.xCoord;
        double dy = a.yCoord - b.yCoord;
        double dz = a.zCoord - b.zCoord;
        return dx * dx + dy * dy + dz * dz;
    }

    private static MovingObjectPosition rayTraceBox(AxisAlignedBB box, Vec3 start, Vec3 end, int blockX, int blockY,
        int blockZ) {
        double dx = end.xCoord - start.xCoord;
        double dy = end.yCoord - start.yCoord;
        double dz = end.zCoord - start.zCoord;
        double tMin = 0.0D;
        double tMax = 1.0D;
        int side = -1;
        for (int axis = 0; axis < 3; axis++) {
            double origin = axis == 0 ? start.xCoord : axis == 1 ? start.yCoord : start.zCoord;
            double delta = axis == 0 ? dx : axis == 1 ? dy : dz;
            double min = axis == 0 ? box.minX : axis == 1 ? box.minY : box.minZ;
            double max = axis == 0 ? box.maxX : axis == 1 ? box.maxY : box.maxZ;
            if (Math.abs(delta) < 1.0E-7D) {
                if (origin < min || origin > max) {
                    return null;
                }
                continue;
            }
            double t1 = (min - origin) / delta;
            double t2 = (max - origin) / delta;
            int enterSide;
            if (t1 > t2) {
                double tmp = t1;
                t1 = t2;
                t2 = tmp;
            }
            if (delta > 0.0D) {
                enterSide = axis == 0 ? 4 : axis == 1 ? 0 : 2;
            } else {
                enterSide = axis == 0 ? 5 : axis == 1 ? 1 : 3;
            }
            if (t1 > tMin) {
                tMin = t1;
                side = enterSide;
            }
            if (t2 < tMax) {
                tMax = t2;
            }
            if (tMin > tMax) {
                return null;
            }
        }
        if (side < 0) {
            return null;
        }
        return new MovingObjectPosition(
            blockX,
            blockY,
            blockZ,
            side,
            Vec3.createVectorHelper(start.xCoord + dx * tMin, start.yCoord + dy * tMin, start.zCoord + dz * tMin));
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
        icon = register.registerIcon("thaumicyule:yule_tree");
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        return icon;
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityYuleTree) {
            TileEntityYuleTree tree = (TileEntityYuleTree) tile;
            return tree.getDecorationLightLevel();
        }
        return 0;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityYuleTree();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYuleTree) {
                TileEntityYuleTree tree = (TileEntityYuleTree) tile;
                if (!YuleAccess.canAccessTree(world, tree, player)) {
                    YuleAccess.sendDenied(player);
                    return true;
                }
                ItemStack held = player.getCurrentEquippedItem();
                if (held != null
                    && (held.getItem() == ModItems.yuleTreat || held.getItem() == ModItems.yuleStarTreat)) {
                    if (tree.addTreat(held, player)) {
                        if (!player.capabilities.isCreativeMode) {
                            held.stackSize--;
                            if (held.stackSize <= 0) {
                                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                            }
                            player.inventory.markDirty();
                        }
                        return true;
                    }
                    // A full bar, evolving tree or max stage still opens the tree GUI instead of swallowing the click.
                }
                tree.sync();
            }
            com.marrybye.thaumicyule.common.game.YuleSounds.playAt(
                world,
                x + 0.5D,
                y + 1.0D,
                z + 0.5D,
                com.marrybye.thaumicyule.common.game.YuleSounds.GUI_OPEN,
                0.75F,
                1.0F);
            player.openGui(ThaumicYule.instance, YuleGuiHandler.GUI_TREE, world, x, y, z);
        }
        return true;
    }

    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        // Keep the block and its tile until harvestBlock so the dropped item can store the tree's level.
        return willHarvest || super.removedByPlayer(world, player, x, y, z, false);
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        super.harvestBlock(world, player, x, y, z, meta);
        world.setBlockToAir(x, y, z);
    }

    @Override
    public void dropBlockAsItemWithChance(World world, int x, int y, int z, int meta, float chance, int fortune) {
        if (world.isRemote || !world.getGameRules()
            .getGameRuleBooleanValue("doTileDrops")) {
            return;
        }
        // Keep the tree's level/progress on the dropped item so breaking and replacing a tree does not reset it.
        ItemStack stack = new ItemStack(ModBlocks.yuleTree, 1, 0);
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityYuleTree && ((TileEntityYuleTree) tile).hasProgress()) {
            TileEntityYuleTree tree = (TileEntityYuleTree) tile;
            NBTTagCompound tag = new NBTTagCompound();
            tree.writeItemTag(tag);
            stack.setTagCompound(tag);
        }
        float f = 0.7F;
        double dx = world.rand.nextFloat() * f + (1.0F - f) * 0.5D;
        double dy = world.rand.nextFloat() * f + (1.0F - f) * 0.5D;
        double dz = world.rand.nextFloat() * f + (1.0F - f) * 0.5D;
        EntityItem entity = new EntityItem(world, x + dx, y + dy, z + dz, stack);
        entity.delayBeforeCanPickup = 10;
        world.spawnEntityInWorld(entity);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        super.onBlockPlacedBy(world, x, y, z, placer, stack);
        if (world.isRemote || stack == null || !stack.hasTagCompound()) {
            return;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityYuleTree) {
            ((TileEntityYuleTree) tile).applyItemTag(stack.getTagCompound());
        }
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityYuleTree) {
                ((TileEntityYuleTree) tile).sync();
            }
        }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityYuleTree) {
            TileEntityYuleTree tree = (TileEntityYuleTree) tile;
            for (int i = 0; i < tree.getSizeInventory(); i++) {
                ItemStack stack = tree.getStackInSlot(i);
                if (stack != null) {
                    world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, stack.copy()));
                }
            }
        }
        YuleTreeCollision.unregister(world, x, y, z);
        if (world != null) {
            com.marrybye.thaumicyule.common.game.YuleTreeGlow.remove(world, x, y, z);
        }
        super.breakBlock(world, x, y, z, block, meta);
    }
}
