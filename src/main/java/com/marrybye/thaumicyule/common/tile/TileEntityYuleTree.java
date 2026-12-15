package com.marrybye.thaumicyule.common.tile;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.Config;
import com.marrybye.thaumicyule.ThaumicYule;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleBlessing;

import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.common.tiles.TileJarFillable;
import thaumcraft.common.tiles.TileJarFillableVoid;

/**
 * The Thaum-Yolka. Stage 0 is a frozen sapling; each stage is awakened by passively draining matching essentia from
 * Thaumcraft jars placed around the tree. At the higher stages it behaves like a beacon with a selectable blessing.
 */
public class TileEntityYuleTree extends TileEntity implements IYuleSyncable {

    public static final int MAX_STAGE = 5;
    public static final float[] TREE_HEIGHTS = { 2.5F, 6.0F, 10.5F, 15.5F, 21.5F, 28.0F };

    private static final Aspect[][] STAGE_ASPECTS = { { Aspect.COLD, Aspect.LIGHT }, { Aspect.TREE, Aspect.PLANT },
        { Aspect.ORDER, Aspect.CRYSTAL }, { Aspect.FIRE, Aspect.ENERGY }, { Aspect.MAGIC, Aspect.AURA, Aspect.GREED } };

    private static final int[][] STAGE_AMOUNTS = { { 8, 8 }, { 12, 8 }, { 12, 8 }, { 12, 8 }, { 12, 8, 8 } };

    private int stage;
    private final AspectList fed = new AspectList();
    private int blessing;
    private int jarsFound;
    private int feedCooldown;
    private int blessCooldown;

    public int getStage() {
        return stage;
    }

    public int getBlessingIndex() {
        return blessing;
    }

    public YuleBlessing getBlessing() {
        return YuleBlessing.byIndex(blessing);
    }

    public int getJarsFound() {
        return jarsFound;
    }

    public int getFedAmount(Aspect aspect) {
        return fed.getAmount(aspect);
    }

    public int getBlessingRadius() {
        if (stage <= 1 || !Config.enabled) {
            return 0;
        }
        return Math.max(3, (int) Math.round(Config.treeBlessingRadius * (stage - 1) / 4.0D));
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
        if (stage > 1) {
            if (blessCooldown > 0) {
                blessCooldown--;
            }
            if (blessCooldown <= 0) {
                blessCooldown = Math.max(20, Config.treeBlessingRefreshTicks);
                applyBlessing();
            }
        }
    }

    private void feedFromJars() {
        if (stage >= MAX_STAGE) {
            return;
        }
        int radius = Math.max(2, Config.treeJarRadius);
        List<TileJarFillable> jars = new ArrayList<TileJarFillable>();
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
                    }
                }
            }
        }
        boolean changed = false;
        if (jarsFound != jars.size()) {
            jarsFound = jars.size();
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
        blessCooldown = 0;
        sync();
        if (oldStage != stage) {
            celebrateStageUp();
        }
        if (stage == MAX_STAGE) {
            spawnGifts();
        }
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

    private void spawnGifts() {
        int[][] offsets = { { 3, 3 }, { -3, 3 }, { 3, -3 }, { -3, -3 }, { 4, 0 }, { 0, 4 } };
        int placed = 0;
        for (int[] offset : offsets) {
            int gx = xCoord + offset[0];
            int gz = zCoord + offset[1];
            for (int dy = 2; dy >= -2; dy--) {
                int gy = yCoord + dy;
                if (worldObj.isAirBlock(gx, gy, gz) && worldObj.isAirBlock(gx, gy + 1, gz)
                    && World.doesBlockHaveSolidTopSurface(worldObj, gx, gy - 1, gz)) {
                    worldObj.setBlock(gx, gy, gz, ModBlocks.yuleGift, 0, 3);
                    placed++;
                    break;
                }
            }
        }
        if (placed > 0) {
            worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, "random.chestopen", 0.8F, 1.2F);
        }
    }

    private void applyBlessing() {
        int radius = getBlessingRadius();
        if (radius <= 0) {
            return;
        }
        YuleBlessing active = getBlessing();
        int duration = Math.max(20, Config.treeBlessingRefreshTicks) + 40;
        double radiusSq = (double) radius * radius;
        double minY = yCoord - 4.0D;
        double maxY = yCoord + TREE_HEIGHTS[stage] + 4.0D;
        for (Object entry : worldObj.playerEntities) {
            if (!(entry instanceof EntityPlayer)) {
                continue;
            }
            EntityPlayer player = (EntityPlayer) entry;
            double dx = player.posX - (xCoord + 0.5D);
            double dz = player.posZ - (zCoord + 0.5D);
            if (dx * dx + dz * dz <= radiusSq && player.posY >= minY && player.posY <= maxY) {
                active.apply(player, stage, duration);
            }
        }
    }

    public void setBlessing(int index) {
        YuleBlessing[] values = YuleBlessing.values();
        int next = index % values.length;
        if (next < 0) {
            next += values.length;
        }
        if (next != blessing) {
            blessing = next;
            blessCooldown = 0;
            if (worldObj != null && !worldObj.isRemote) {
                worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, "random.orb", 0.7F, 1.4F);
            }
        }
        sync();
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

    /** Admin command helper: jump to a stage and refresh visuals and gifts. */
    public void setStageForCommand(int newStage) {
        int clamped = Math.max(0, Math.min(MAX_STAGE, newStage));
        stage = clamped;
        fed.aspects.clear();
        feedCooldown = Math.max(5, Config.treeFeedIntervalTicks);
        blessCooldown = 0;
        sync();
        if (clamped == MAX_STAGE) {
            spawnGifts();
        }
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

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        stage = Math.max(0, Math.min(MAX_STAGE, tag.getInteger("Stage")));
        fed.aspects.clear();
        if (tag.hasKey("Fed")) {
            fed.readFromNBT(tag, "Fed");
        }
        blessing = YuleBlessing.byIndex(tag.getInteger("Blessing"))
            .ordinal();
        jarsFound = tag.getInteger("Jars");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("Stage", stage);
        fed.writeToNBT(tag, "Fed");
        tag.setInteger("Blessing", blessing);
        tag.setInteger("Jars", jarsFound);
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(xCoord - 9, yCoord, zCoord - 9, xCoord + 10, yCoord + 36, zCoord + 10);
    }
}
