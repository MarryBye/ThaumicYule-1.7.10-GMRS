package com.marrybye.thaumicyule.common.tile;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.game.YuleFestival;
import com.marrybye.thaumicyule.common.game.YuleHangingCategory;
import com.marrybye.thaumicyule.common.game.YuleHangingRegistry;
import com.marrybye.thaumicyule.common.game.YuleHangingVariant;

import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.common.tiles.TileJarFillable;
import thaumcraft.common.tiles.TileJarFillableVoid;

/**
 * The Thaum-Yolka. Stage 0 is a frozen sapling; each stage is awakened by passively draining matching essentia from
 * Thaumcraft jars placed around the tree. The tree keeps three ornament slots whose tier cannot exceed its stage; the
 * planning table region reads the tree's mood contribution and applies region effects.
 */
public class TileEntityYuleTree extends TileEntity implements IYuleSyncable, IInventory {

    public static final int MAX_STAGE = 5;
    public static final float[] TREE_HEIGHTS = { 2.5F, 6.0F, 10.5F, 15.5F, 21.5F, 28.0F };

    private static final Aspect[][] STAGE_ASPECTS = { { Aspect.COLD, Aspect.LIGHT }, { Aspect.TREE, Aspect.PLANT },
        { Aspect.ORDER, Aspect.CRYSTAL }, { Aspect.FIRE, Aspect.ENERGY }, { Aspect.MAGIC, Aspect.AURA, Aspect.GREED } };

    private static final int[][] STAGE_AMOUNTS = { { 8, 8 }, { 12, 8 }, { 12, 8 }, { 12, 8 }, { 12, 8, 8 } };

    private int stage;
    private final AspectList fed = new AspectList();
    private int jarsFound;
    private int voidJarsFound;
    private int feedCooldown;

    private final ItemStack[] ornaments = new ItemStack[YuleHangingCategory.values().length];

    public int getStage() {
        return stage;
    }

    public int getJarsFound() {
        return jarsFound;
    }

    /** Void jars found in range; they are ignored because they destroy essentia instead of storing it for draining. */
    public int getVoidJarsFound() {
        return voidJarsFound;
    }

    public int getFedAmount(Aspect aspect) {
        return fed.getAmount(aspect);
    }

    public int getTreeMoodPoints() {
        return YuleFestival.getTreePoints(stage);
    }

    /** Mood points contributed by ornaments that fit the current tree level. */
    public int getOrnamentMoodPoints() {
        int points = 0;
        for (int i = 0; i < ornaments.length; i++) {
            YuleHangingVariant variant = YuleHangingRegistry.byItemStack(ornaments[i]);
            if (variant != null && variant.getCategory() == YuleHangingCategory.values()[i]
                && stage >= variant.getTier()) {
                points += variant.getMoodPoints();
            }
        }
        return points;
    }

    public ItemStack getOrnamentStack(YuleHangingCategory category) {
        int index = category.ordinal();
        return index >= 0 && index < ornaments.length ? ornaments[index] : null;
    }

    public YuleHangingVariant getOrnamentVariant(YuleHangingCategory category) {
        return YuleHangingRegistry.byItemStack(getOrnamentStack(category));
    }

    public boolean hasGlowingGarland() {
        YuleHangingVariant garland = getOrnamentVariant(YuleHangingCategory.GARLAND);
        return garland != null && garland.isEmissive() && stage >= garland.getTier();
    }

    public static int getRequiredAspectCount(int stage) {
        if (stage < 0 || stage >= MAX_STAGE) {
            return 0;
        }
        return STAGE_ASPECTS[stage].length;
    }

    public static Aspect getRequiredAspect(int stage, int index) {
        return STAGE_ASPECTS[stage][index];
    }

    public static int getRequiredAmount(int stage, int index) {
        return STAGE_AMOUNTS[stage][index];
    }

    public boolean isStageComplete() {
        if (stage >= MAX_STAGE) {
            return true;
        }
        for (int i = 0; i < STAGE_ASPECTS[stage].length; i++) {
            if (fed.getAmount(STAGE_ASPECTS[stage][i]) < STAGE_AMOUNTS[stage][i]) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean canUpdate() {
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj == null || worldObj.isRemote || !Config.enabled) {
            return;
        }
        if (stage >= 0 && stage < MAX_STAGE) {
            if (feedCooldown > 0) {
                feedCooldown--;
            }
            if (feedCooldown <= 0) {
                feedCooldown = Math.max(5, Config.treeFeedIntervalTicks);
                feedFromJars();
            }
        }
    }

    private void feedFromJars() {
        if (stage >= MAX_STAGE) {
            return;
        }
        int radius = Math.max(2, Config.treeJarRadius);
        List<TileJarFillable> jars = new ArrayList<TileJarFillable>();
        int voidJars = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -1; dy <= radius; dy++) {
                    int tx = xCoord + dx;
                    int ty = yCoord + dy;
                    int tz = zCoord + dz;
                    if (!worldObj.blockExists(tx, ty, tz)) {
                        continue;
                    }
                    TileEntity tile = worldObj.getTileEntity(tx, ty, tz);
                    if (tile instanceof TileJarFillable && !(tile instanceof TileJarFillableVoid)) {
                        jars.add((TileJarFillable) tile);
                    } else if (tile instanceof TileJarFillableVoid) {
                        voidJars++;
                    }
                }
            }
        }
        boolean changed = false;
        if (jarsFound != jars.size()) {
            jarsFound = jars.size();
            changed = true;
        }
        if (voidJarsFound != voidJars) {
            voidJarsFound = voidJars;
            changed = true;
        }
        boolean progressed = false;
        for (int i = 0; i < STAGE_ASPECTS[stage].length; i++) {
            Aspect aspect = STAGE_ASPECTS[stage][i];
            int required = STAGE_AMOUNTS[stage][i];
            if (fed.getAmount(aspect) >= required) {
                continue;
            }
            for (TileJarFillable jar : jars) {
                if (jar.aspect == aspect && jar.amount > 0 && jar.takeFromContainer(aspect, 1)) {
                    fed.add(aspect, 1);
                    jar.markDirty();
                    worldObj.markBlockForUpdate(jar.xCoord, jar.yCoord, jar.zCoord);
                    progressed = true;
                    break;
                }
            }
        }
        if (isStageComplete()) {
            advanceStage();
            return;
        }
        if (changed || progressed) {
            if (Config.debugLogging && progressed) {
                ThaumicYule.LOG
                    .info("Yule tree at {}, {}, {} drained essentia (stage {})", xCoord, yCoord, zCoord, stage);
            }
            sync();
        }
    }

    private void advanceStage() {
        int oldStage = stage;
        stage = Math.min(MAX_STAGE, stage + 1);
        fed.aspects.clear();
        feedCooldown = Math.max(5, Config.treeFeedIntervalTicks);
        if (oldStage != stage) {
            celebrateStageUp();
        }
        sync();
    }

    private void celebrateStageUp() {
        worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, "random.levelup", 1.0F, 0.8F);
        worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, "fireworks.launch", 1.0F, 1.0F);
        float height = TREE_HEIGHTS[stage];
        for (int i = 0; i < 36; i++) {
            double angle = (Math.PI * 2.0D * i) / 36.0D;
            double radius = 0.6D + Math.random() * Math.max(1.0D, height * 0.18D);
            double px = xCoord + 0.5D + Math.cos(angle) * radius;
            double pz = zCoord + 0.5D + Math.sin(angle) * radius;
            double py = yCoord + 0.8D + Math.random() * height;
            worldObj.spawnParticle("fireworksSpark", px, py, pz, 0.0D, 0.04D, 0.0D);
            if (i % 3 == 0) {
                worldObj.spawnParticle("snowflake", px, py, pz, 0.0D, 0.02D, 0.0D);
            }
        }
        ChatComponentTranslation stageName = new ChatComponentTranslation("gui.thaumicyule.tree.stage." + stage);
        for (Object entry : worldObj.playerEntities) {
            if (!(entry instanceof EntityPlayer)) {
                continue;
            }
            EntityPlayer player = (EntityPlayer) entry;
            if (player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 40.0D * 40.0D) {
                player.addChatMessage(new ChatComponentTranslation("chat.thaumicyule.tree.stageup", stageName));
            }
        }
    }

    /** Right-clicking the tree with a Frozen Star feeds one small holiday spark into the current stage. */
    public boolean applyStarSpark() {
        if (stage >= MAX_STAGE) {
            return false;
        }
        boolean changed = false;
        for (int i = 0; i < STAGE_ASPECTS[stage].length; i++) {
            Aspect aspect = STAGE_ASPECTS[stage][i];
            int missing = STAGE_AMOUNTS[stage][i] - fed.getAmount(aspect);
            if (missing > 0) {
                fed.add(aspect, Math.min(2, missing));
                changed = true;
            }
        }
        if (!changed) {
            return false;
        }
        if (worldObj != null && !worldObj.isRemote) {
            worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, "random.orb", 0.8F, 1.5F);
            float height = TREE_HEIGHTS[stage];
            for (int i = 0; i < 18; i++) {
                double angle = (Math.PI * 2.0D * i) / 18.0D;
                double radius = 0.4D + height * 0.12D;
                worldObj.spawnParticle(
                    "happyVillager",
                    xCoord + 0.5D + Math.cos(angle) * radius,
                    yCoord + 1.0D + Math.random() * height * 0.6D,
                    zCoord + 0.5D + Math.sin(angle) * radius,
                    0.0D,
                    0.04D,
                    0.0D);
            }
        }
        if (isStageComplete()) {
            advanceStage();
        } else {
            sync();
        }
        return true;
    }

    /** Admin command helper: jump to a stage and refresh visuals and essentia state. */
    public void setStageForCommand(int newStage) {
        stage = Math.max(0, Math.min(MAX_STAGE, newStage));
        fed.aspects.clear();
        feedCooldown = Math.max(5, Config.treeFeedIntervalTicks);
        sync();
    }

    /** Admin command helper: complete the current stage's essentia requirements. */
    public void completeCurrentStageForCommand() {
        if (stage >= MAX_STAGE) {
            return;
        }
        for (int i = 0; i < STAGE_ASPECTS[stage].length; i++) {
            Aspect aspect = STAGE_ASPECTS[stage][i];
            int missing = STAGE_AMOUNTS[stage][i] - fed.getAmount(aspect);
            if (missing > 0) {
                fed.add(aspect, missing);
            }
        }
        advanceStage();
    }

    @Override
    public void sync() {
        YuleSyncHelper.sync(this);
    }

    // ---- IInventory: three hanging-decoration slots ----

    @Override
    public int getSizeInventory() {
        return ornaments.length;
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        return index >= 0 && index < ornaments.length ? ornaments[index] : null;
    }

    @Override
    public ItemStack decrStackSize(int index, int amount) {
        if (index < 0 || index >= ornaments.length || ornaments[index] == null) {
            return null;
        }
        ItemStack stack = ornaments[index];
        if (stack.stackSize <= amount) {
            ornaments[index] = null;
        } else {
            ItemStack split = stack.splitStack(amount);
            if (split.stackSize <= 0) {
                split = null;
            }
            stack = split;
        }
        onOrnamentChanged();
        return stack;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int index) {
        if (index < 0 || index >= ornaments.length) {
            return null;
        }
        ItemStack stack = ornaments[index];
        ornaments[index] = null;
        return stack;
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        if (index < 0 || index >= ornaments.length) {
            return;
        }
        if (stack != null && stack.stackSize > getInventoryStackLimit()) {
            stack.stackSize = getInventoryStackLimit();
        }
        ornaments[index] = stack;
        onOrnamentChanged();
    }

    private void onOrnamentChanged() {
        if (worldObj != null && !worldObj.isRemote) {
            sync();
        }
    }

    @Override
    public String getInventoryName() {
        return "container.thaumicyule.yule_tree";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        if (index < 0 || index >= ornaments.length) {
            return false;
        }
        YuleHangingCategory category = YuleHangingCategory.values()[index];
        YuleHangingVariant variant = YuleHangingRegistry.byItemStack(stack);
        if (variant == null || variant.getCategory() != category) {
            return false;
        }
        return stage >= variant.getTier();
    }

    @Override
    public void markDirty() {
        super.markDirty();
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        if (worldObj == null || worldObj.getTileEntity(xCoord, yCoord, zCoord) != this) {
            return false;
        }
        return player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 144.0D;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        stage = Math.max(0, Math.min(MAX_STAGE, tag.getInteger("Stage")));
        fed.aspects.clear();
        if (tag.hasKey("Fed")) {
            fed.readFromNBT(tag, "Fed");
        }
        jarsFound = tag.getInteger("Jars");
        voidJarsFound = tag.getInteger("VoidJars");

        for (int i = 0; i < ornaments.length; i++) {
            String key = "Ornament" + i;
            ornaments[i] = tag.hasKey(key) ? ItemStack.loadItemStackFromNBT(tag.getCompoundTag(key)) : null;
        }
        feedCooldown = 0;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("Stage", stage);
        fed.writeToNBT(tag, "Fed");
        tag.setInteger("Jars", jarsFound);
        tag.setInteger("VoidJars", voidJarsFound);
        for (int i = 0; i < ornaments.length; i++) {
            if (ornaments[i] != null) {
                NBTTagCompound itemTag = new NBTTagCompound();
                ornaments[i].writeToNBT(itemTag);
                tag.setTag("Ornament" + i, itemTag);
            }
        }
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(xCoord - 9, yCoord, zCoord - 9, xCoord + 10, yCoord + 36, zCoord + 10);
    }
}
