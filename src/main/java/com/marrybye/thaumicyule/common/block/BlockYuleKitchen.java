package com.marrybye.thaumicyule.common.block;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.game.YuleAccess;
import com.marrybye.thaumicyule.common.game.YuleParticles;
import com.marrybye.thaumicyule.common.game.YuleSounds;
import com.marrybye.thaumicyule.common.game.YuleTreats;
import com.marrybye.thaumicyule.common.handler.YuleGuiHandler;
import com.marrybye.thaumicyule.common.tile.TileEntityYuleCrate;

/**
 * Full-block standing kitchen furniture in oak, spruce and dark oak: counters, drawer cabinets, door cabinets,
 * hybrid drawer+door cabinets and sinks. Every variant is one block tall and fills the whole block footprint so it
 * lines up seamlessly with wooden tables, crates and vanilla furnaces.
 */
public final class BlockYuleKitchen extends BlockYuleDecor {

    public static final String[] STYLES = { "counter", "drawers", "doors", "hybrid", "sink" };
    public static final String[] WOODS = { "oak", "spruce", "dark_oak" };

    public static final String[] NAMES = { "kitchen_counter_oak", "kitchen_counter_spruce", "kitchen_counter_dark_oak",
        "kitchen_drawers_oak", "kitchen_drawers_spruce", "kitchen_drawers_dark_oak", "kitchen_doors_oak",
        "kitchen_doors_spruce", "kitchen_doors_dark_oak", "kitchen_hybrid_oak", "kitchen_hybrid_spruce",
        "kitchen_hybrid_dark_oak", "kitchen_sink_oak", "kitchen_sink_spruce", "kitchen_sink_dark_oak" };

    public static final String[] MODELS = prefixed("yule_", NAMES);

    public static final float[][] BOUNDS = fullBounds(NAMES.length);
    private static final int[] LIGHT = new int[NAMES.length];

    public BlockYuleKitchen() {
        super("yule_kitchen", NAMES, MODELS, BOUNDS, LIGHT, "furniture_");
    }

    private static String[] prefixed(String prefix, String[] names) {
        String[] out = new String[names.length];
        for (int i = 0; i < names.length; i++) {
            out[i] = prefix + names[i];
        }
        return out;
    }

    private static float[][] fullBounds(int count) {
        float[][] out = new float[count][];
        for (int i = 0; i < count; i++) {
            out[i] = new float[] { 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F };
        }
        return out;
    }

    public static int safeMeta(int meta) {
        return Math.max(0, Math.min(NAMES.length - 1, meta));
    }

    public static int getStyle(int meta) {
        return safeMeta(meta) / 3;
    }

    public static int getWoodIndex(int meta) {
        return safeMeta(meta) % 3;
    }

    public static String getVariantKey(int meta) {
        return STYLES[getStyle(meta)] + "_" + WOODS[getWoodIndex(meta)];
    }

    public static boolean isSinkMeta(int meta) {
        return getStyle(meta) == 4;
    }

    public static boolean hasDrawer(int meta) {
        int style = getStyle(meta);
        return style == 1 || style == 3;
    }

    public static boolean hasDoors(int meta) {
        int style = getStyle(meta);
        return style == 2 || style == 3 || style == 4;
    }

    public static String getBodyModel(int meta) {
        return "yule_kitchen_body_" + getVariantKey(meta);
    }

    public static String getDrawerModel(int meta) {
        return "yule_kitchen_drawer_" + getVariantKey(meta);
    }

    public static String getDoorLeftModel(int meta) {
        return "yule_kitchen_door_left_" + getVariantKey(meta);
    }

    public static String getDoorRightModel(int meta) {
        return "yule_kitchen_door_right_" + getVariantKey(meta);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityYuleCrate();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        int meta = safeMeta(world.getBlockMetadata(x, y, z));
        if (getStyle(meta) == 0) {
            return false; // Plain kitchen table: purely decorative, no storage and no click reaction.
        }
        if (world.isRemote) {
            return true;
        }
        if (!YuleAccess.canAccessAt(world, x + 0.5D, y + 0.5D, z + 0.5D, player)) {
            YuleAccess.sendDenied(player);
            return true;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TileEntityYuleCrate)) {
            return false;
        }
        if (isSinkMeta(meta)) {
            ItemStack held = player.getCurrentEquippedItem();
            ItemStack result = null;
            if (held != null && held.getItem() == Items.bucket) {
                result = new ItemStack(Items.water_bucket);
            } else if (held != null && held.getItem() == Items.glass_bottle) {
                result = new ItemStack(Items.potionitem, 1, 0);
            }
            if (result != null) {
                if (!player.capabilities.isCreativeMode) {
                    held.stackSize--;
                    if (held.stackSize <= 0) {
                        player.inventory.setInventorySlotContents(player.inventory.currentItem, result);
                    } else if (!player.inventory.addItemStackToInventory(result)) {
                        player.entityDropItem(result, 0.5F);
                    }
                    player.inventory.markDirty();
                    YuleTreats.syncInventory(player);
                }
                YuleSounds.playAt(world, x + 0.5D, y + 1.0D, z + 0.5D, YuleSounds.WATER_POUR, 0.85F, 1.0F);
                for (int i = 0; i < 8; i++) {
                    YuleParticles.spawn(
                        world,
                        "splash",
                        x + 0.5D + (world.rand.nextDouble() - 0.5D) * 0.4D,
                        y + 1.0D,
                        z + 0.5D + (world.rand.nextDouble() - 0.5D) * 0.4D,
                        (world.rand.nextDouble() - 0.5D) * 0.08D,
                        0.08D,
                        (world.rand.nextDouble() - 0.5D) * 0.08D);
                }
                return true;
            }
        }
        String sound = hasDrawer(meta) ? YuleSounds.CABINET_OPEN : YuleSounds.DOOR_CREAK;
        YuleSounds.playAt(world, x + 0.5D, y + 0.5D, z + 0.5D, YuleSounds.GUI_OPEN, 0.65F, 1.0F);
        YuleSounds.playAt(world, x + 0.5D, y + 0.5D, z + 0.5D, sound, 0.65F, 1.0F);
        player.openGui(ThaumicYule.instance, YuleGuiHandler.GUI_CRATE, world, x, y, z);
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
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (world != null && !world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof IInventory) {
                IInventory inventory = (IInventory) tile;
                for (int i = 0; i < inventory.getSizeInventory(); i++) {
                    ItemStack stack = inventory.getStackInSlot(i);
                    if (stack != null) {
                        dropBlockAsItem(world, x, y, z, stack);
                    }
                }
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }
}
