package com.marrybye.thaumicyule.common.tile;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

import com.marrybye.thaumicyule.common.block.BlockYuleDecor;
import com.marrybye.thaumicyule.common.block.BlockYuleDecorCozy;
import com.marrybye.thaumicyule.common.block.BlockYuleFurniture;
import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleAnim;
import com.marrybye.thaumicyule.common.game.YuleMailboxRarity;
import com.marrybye.thaumicyule.common.game.YuleSounds;

/**
 * Marker tile entity for decoration blocks and gift boxes. Gift blocks store the rolled rarity from their tree;
 * decoration blocks store their placement mount (floor, ceiling or wall face) and 90-degree rotation so the renderer,
 * selection box and collision box all match.
 */
public class TileEntityYuleDecor extends TileEntity {

    private int giftRarity = -1;
    /** Coordinates of the planning table region that spawned this gift; used for private access checks. */
    private int giftPlannerX;
    private int giftPlannerY;
    private int giftPlannerZ;
    private boolean hasGiftPlanner;
    /** 0 floor, 1 ceiling, 2..5 wall face of this block that touches the supporting block. */
    private int mountFace;
    /** 0..3 quarter turns clockwise. */
    private int rotation;
    /** Multi-block decoration link data (enlarged sled, snowman, firewood, gingerbread house, mini spruce). */
    private boolean multiStructure;
    private int multiMasterX;
    private int multiMasterY;
    private int multiMasterZ;
    private int multiCellX;
    private int multiCellY;
    private int multiCellZ;
    private boolean multiPart;
    /** Client-side reaction animation state triggered by block events. */
    private int animType;
    private int animParam;
    private int animTicks;
    /** Server-side music-box song selection (0..2) cycled by right-click. */
    private int musicSong;
    private int ambientSparkleCooldown;

    public void setGiftRarity(YuleMailboxRarity rarity) {
        giftRarity = rarity == null ? -1 : rarity.ordinal();
    }

    public void setGiftPlanner(int x, int y, int z) {
        giftPlannerX = x;
        giftPlannerY = y;
        giftPlannerZ = z;
        hasGiftPlanner = true;
    }

    public boolean hasGiftPlanner() {
        return hasGiftPlanner;
    }

    public int getGiftPlannerX() {
        return giftPlannerX;
    }

    public int getGiftPlannerY() {
        return giftPlannerY;
    }

    public int getGiftPlannerZ() {
        return giftPlannerZ;
    }

    public int getGiftRarityIndex() {
        return giftRarity;
    }

    public YuleMailboxRarity getGiftRarity() {
        return giftRarity < 0 ? null : YuleMailboxRarity.byIndex(giftRarity);
    }

    public void setPlacement(int mountFace, int rotation) {
        this.mountFace = Math.max(0, Math.min(5, mountFace));
        this.rotation = rotation & 3;
    }

    public int getMountFace() {
        return mountFace;
    }

    public int getRotation() {
        return rotation;
    }

    public void setMultiData(int masterX, int masterY, int masterZ, int cellX, int cellY, int cellZ, boolean part) {
        multiStructure = true;
        multiMasterX = masterX;
        multiMasterY = masterY;
        multiMasterZ = masterZ;
        multiCellX = cellX;
        multiCellY = cellY;
        multiCellZ = cellZ;
        multiPart = part;
    }

    public boolean isMultiStructure() {
        return multiStructure;
    }

    public boolean isMultiPart() {
        return multiStructure && multiPart;
    }

    public int getMultiMasterX() {
        return multiMasterX;
    }

    public int getMultiMasterY() {
        return multiMasterY;
    }

    public int getMultiMasterZ() {
        return multiMasterZ;
    }

    public int getMultiCellX() {
        return multiCellX;
    }

    public int getMultiCellY() {
        return multiCellY;
    }

    public int getMultiCellZ() {
        return multiCellZ;
    }

    public void triggerAnimation(int type, int param) {
        animType = type;
        animParam = param;
        animTicks = YuleAnim.durationTicks(type, param);
    }

    public int getAnimType() {
        return animType;
    }

    public int getAnimParam() {
        return animParam;
    }

    public int getAnimTicks() {
        return animTicks;
    }

    /** Normalised 0..1 reaction progress, or -1 when no reaction animation is active. */
    public float getAnimProgress(float partialTicks) {
        if (animTicks <= 0) {
            return -1.0F;
        }
        int total = Math.max(1, YuleAnim.durationTicks(animType, animParam));
        float elapsed = total - animTicks + partialTicks;
        return Math.max(0.0F, Math.min(1.0F, elapsed / (float) total));
    }

    public int getMusicSong() {
        return musicSong;
    }

    public int nextMusicSong() {
        musicSong = (musicSong + 1) % YuleSounds.musicBoxSongCount();
        markDirty();
        return musicSong;
    }

    @Override
    public boolean canUpdate() {
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj == null || !worldObj.isRemote) {
            return;
        }
        Block block = worldObj.getBlock(xCoord, yCoord, zCoord);
        if (!(block instanceof BlockYuleDecor)) {
            return;
        }
        int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
        BlockYuleDecor decor = (BlockYuleDecor) block;
        if (animTicks > 0) {
            updateReactionParticles(decor, block, meta);
            animTicks--;
        }
        if (ambientSparkleCooldown > 0) {
            ambientSparkleCooldown--;
        } else {
            ambientSparkleCooldown = 38 + worldObj.rand.nextInt(46);
            updateAmbientSparkles(decor, block, meta);
        }
        if (block == ModBlocks.yuleDecorCozy && BlockYuleDecorCozy.isFireplaceMeta(meta)) {
            updateFireplace(decor, meta);
        } else if (isCandle(block, meta)) {
            updateCandles(decor, meta);
        } else if (block == ModBlocks.yuleDecor && meta == 14) {
            updateLantern(decor, meta);
        }
    }

    private void updateReactionParticles(BlockYuleDecor decor, Block block, int meta) {
        switch (animType) {
            case YuleAnim.MUSIC_BOX:
                if (animTicks % 5 == 0) {
                    spawnAtLocal(
                        decor,
                        meta,
                        4.0F + worldObj.rand.nextFloat() * 8.0F,
                        12.0F + worldObj.rand.nextFloat() * 6.0F,
                        4.0F + worldObj.rand.nextFloat() * 8.0F,
                        "magicCrit",
                        0.0D,
                        0.03D,
                        0.0D);
                }
                break;
            case YuleAnim.KETTLE:
                if (animTicks % 3 == 0) {
                    spawnAtLocal(
                        decor,
                        meta,
                        10.0F,
                        9.0F,
                        8.0F,
                        "smoke",
                        (worldObj.rand.nextDouble() - 0.5D) * 0.02D,
                        0.06D,
                        (worldObj.rand.nextDouble() - 0.5D) * 0.02D);
                }
                break;
            case YuleAnim.SHAKE:
                if (animTicks % 2 == 0) {
                    spawnAtLocal(
                        decor,
                        meta,
                        5.0F + worldObj.rand.nextFloat() * 6.0F,
                        4.0F + worldObj.rand.nextFloat() * 7.0F,
                        5.0F + worldObj.rand.nextFloat() * 6.0F,
                        "snowshovel",
                        (worldObj.rand.nextDouble() - 0.5D) * 0.08D,
                        0.04D,
                        (worldObj.rand.nextDouble() - 0.5D) * 0.08D);
                }
                break;
            case YuleAnim.CHOMP:
            case YuleAnim.DANCE:
            case YuleAnim.BELL:
            case YuleAnim.SPIN:
                if (animTicks % 6 == 0) {
                    spawnAtLocal(
                        decor,
                        meta,
                        5.0F + worldObj.rand.nextFloat() * 6.0F,
                        8.0F + worldObj.rand.nextFloat() * 5.0F,
                        5.0F + worldObj.rand.nextFloat() * 6.0F,
                        animTicks % 12 == 0 ? "fireworksSpark" : "magicCrit",
                        (worldObj.rand.nextDouble() - 0.5D) * 0.05D,
                        0.045D,
                        (worldObj.rand.nextDouble() - 0.5D) * 0.05D);
                }
                break;
            default:
                if (animTicks % 7 == 0) {
                    spawnAtLocal(
                        decor,
                        meta,
                        5.0F + worldObj.rand.nextFloat() * 6.0F,
                        7.0F + worldObj.rand.nextFloat() * 6.0F,
                        5.0F + worldObj.rand.nextFloat() * 6.0F,
                        "fireworksSpark",
                        (worldObj.rand.nextDouble() - 0.5D) * 0.04D,
                        0.04D,
                        (worldObj.rand.nextDouble() - 0.5D) * 0.04D);
                }
                break;
        }
    }

    private void updateAmbientSparkles(BlockYuleDecor decor, Block block, int meta) {
        if (block == ModBlocks.yuleGift || block == ModBlocks.yuleCrate) {
            return;
        }
        if (block == ModBlocks.yuleDecorCozy && meta == 13 && worldObj.rand.nextInt(3) == 0) {
            spawnAtLocal(decor, meta, 8.0F, 4.6F, 8.0F, "smoke", 0.0D, 0.025D, 0.0D);
            return;
        }
        if (!isShiny(block, meta)) {
            return;
        }
        float py = (block == ModBlocks.yuleDecorFestive && meta <= 3) ? 9.0F : 11.0F;
        spawnAtLocal(
            decor,
            meta,
            3.0F + worldObj.rand.nextFloat() * 10.0F,
            py * 0.55F + worldObj.rand.nextFloat() * py * 0.5F,
            3.0F + worldObj.rand.nextFloat() * 10.0F,
            worldObj.rand.nextBoolean() ? "fireworksSpark" : "magicCrit",
            0.0D,
            0.015D,
            0.0D);
    }

    public static boolean isShiny(Block block, int meta) {
        if (block == ModBlocks.yuleDecorFestive) {
            return meta <= 7 || meta == 15;
        }
        if (block == ModBlocks.yuleDecor) {
            return meta == 0 || meta == 1
                || meta == 2
                || meta == 5
                || meta == 8
                || meta == 9
                || meta == 14
                || meta == 15;
        }
        if (block == ModBlocks.yuleDecorCozy) {
            return (meta >= 2 && meta <= 9) || meta == 11 || meta == 12;
        }
        if (block == ModBlocks.yuleDecorExtra) {
            return meta <= 2;
        }
        if (block == ModBlocks.yuleFurniture) {
            return BlockYuleFurniture.isTableMeta(meta);
        }
        return false;
    }

    private boolean isCandle(Block block, int meta) {
        return (block == ModBlocks.yuleDecor && (meta == 2 || meta == 5))
            || (block == ModBlocks.yuleDecorCozy && meta == 12);
    }

    private void spawnAtLocal(BlockYuleDecor decor, int meta, float px, float py, float pz, String particle, double vx,
        double vy, double vz) {
        float[] p = decor.transformPointPx(meta, px, py, pz, mountFace, rotation);
        worldObj
            .spawnParticle(particle, xCoord + p[0] / 16.0D, yCoord + p[1] / 16.0D, zCoord + p[2] / 16.0D, vx, vy, vz);
    }

    private void updateFireplace(BlockYuleDecor decor, int meta) {
        if (worldObj.rand.nextInt(3) == 0) {
            float px = 8.0F + (worldObj.rand.nextFloat() - 0.5F) * 5.5F;
            float py = 4.6F + worldObj.rand.nextFloat() * 4.6F;
            float pz = 4.4F + worldObj.rand.nextFloat() * 2.0F;
            spawnAtLocal(
                decor,
                meta,
                px,
                py,
                pz,
                "flame",
                (worldObj.rand.nextDouble() - 0.5D) * 0.02D,
                0.03D,
                (worldObj.rand.nextDouble() - 0.5D) * 0.02D);
            if (worldObj.rand.nextInt(4) == 0) {
                spawnAtLocal(
                    decor,
                    meta,
                    8.0F + (worldObj.rand.nextFloat() - 0.5F) * 4.0F,
                    14.5F,
                    4.4F,
                    "smoke",
                    (worldObj.rand.nextDouble() - 0.5D) * 0.015D,
                    0.04D,
                    (worldObj.rand.nextDouble() - 0.5D) * 0.015D);
            }
        }
        if (worldObj.rand.nextInt(140) == 0) {
            worldObj.playSoundEffect(
                xCoord + 0.5D,
                yCoord + 0.6D,
                zCoord + 0.5D,
                "fire.fire",
                0.35F,
                0.85F + worldObj.rand.nextFloat() * 0.3F);
        }
    }

    private void updateCandles(BlockYuleDecor decor, int meta) {
        if (worldObj.rand.nextInt(4) == 0) {
            float[] pts;
            if (decor == ModBlocks.yuleDecorCozy) {
                pts = worldObj.rand.nextInt(3) == 0 ? new float[] { 6.1F, 5.55F, 6.1F }
                    : worldObj.rand.nextBoolean() ? new float[] { 9.9F, 6.55F, 6.1F }
                        : new float[] { 8.0F, 4.75F, 9.6F };
            } else if (meta == 5) {
                pts = new float[] { 8.0F, 11.7F, 7.6F };
            } else {
                pts = new float[] { 8.0F, 13.1F, 8.0F };
            }
            spawnAtLocal(
                decor,
                meta,
                pts[0] + (worldObj.rand.nextFloat() - 0.5F) * 0.4F,
                pts[1],
                pts[2] + (worldObj.rand.nextFloat() - 0.5F) * 0.4F,
                "flame",
                0.0D,
                0.015D,
                0.0D);
            if (worldObj.rand.nextInt(7) == 0) {
                spawnAtLocal(decor, meta, pts[0], pts[1] + 1.2F, pts[2], "smoke", 0.0D, 0.025D, 0.0D);
            }
        }
        if (worldObj.rand.nextInt(420) == 0) {
            worldObj.playSoundEffect(
                xCoord + 0.5D,
                yCoord + 0.5D,
                zCoord + 0.5D,
                "random.fizz",
                0.12F,
                1.4F + worldObj.rand.nextFloat() * 0.4F);
        }
    }

    private void updateLantern(BlockYuleDecor decor, int meta) {
        if (worldObj.rand.nextInt(26) == 0) {
            spawnAtLocal(
                decor,
                meta,
                8.0F + (worldObj.rand.nextFloat() - 0.5F) * 2.0F,
                10.5F,
                8.0F + (worldObj.rand.nextFloat() - 0.5F) * 2.0F,
                "smoke",
                0.0D,
                0.02D,
                0.0D);
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        giftRarity = tag.hasKey("GiftRarity") ? tag.getInteger("GiftRarity") : -1;
        hasGiftPlanner = tag.getBoolean("GiftPlanner");
        giftPlannerX = tag.getInteger("GiftPlannerX");
        giftPlannerY = tag.getInteger("GiftPlannerY");
        giftPlannerZ = tag.getInteger("GiftPlannerZ");
        mountFace = Math.max(0, Math.min(5, tag.getInteger("MountFace")));
        rotation = tag.getInteger("Rotation") & 3;
        multiStructure = tag.getBoolean("Multi");
        multiMasterX = tag.getInteger("MultiMasterX");
        multiMasterY = tag.getInteger("MultiMasterY");
        multiMasterZ = tag.getInteger("MultiMasterZ");
        multiCellX = tag.getInteger("MultiCellX");
        multiCellY = tag.getInteger("MultiCellY");
        multiCellZ = tag.getInteger("MultiCellZ");
        multiPart = tag.getBoolean("MultiPart");
        musicSong = tag.getInteger("MusicSong");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (giftRarity >= 0) {
            tag.setInteger("GiftRarity", giftRarity);
        }
        if (hasGiftPlanner) {
            tag.setBoolean("GiftPlanner", true);
            tag.setInteger("GiftPlannerX", giftPlannerX);
            tag.setInteger("GiftPlannerY", giftPlannerY);
            tag.setInteger("GiftPlannerZ", giftPlannerZ);
        }
        if (mountFace != 0) {
            tag.setInteger("MountFace", mountFace);
        }
        if (rotation != 0) {
            tag.setInteger("Rotation", rotation);
        }
        if (multiStructure) {
            tag.setBoolean("Multi", true);
            tag.setInteger("MultiMasterX", multiMasterX);
            tag.setInteger("MultiMasterY", multiMasterY);
            tag.setInteger("MultiMasterZ", multiMasterZ);
            tag.setInteger("MultiCellX", multiCellX);
            tag.setInteger("MultiCellY", multiCellY);
            tag.setInteger("MultiCellZ", multiCellZ);
            tag.setBoolean("MultiPart", multiPart);
        }
        if (musicSong != 0) {
            tag.setInteger("MusicSong", musicSong);
        }
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
        if (worldObj != null && worldObj.isRemote) {
            worldObj
                .markBlockRangeForRenderUpdate(xCoord - 1, yCoord - 1, zCoord - 1, xCoord + 1, yCoord + 1, zCoord + 1);
        }
    }
}
