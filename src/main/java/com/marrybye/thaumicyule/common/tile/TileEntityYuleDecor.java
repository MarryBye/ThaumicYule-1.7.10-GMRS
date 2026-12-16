package com.marrybye.thaumicyule.common.tile;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

import com.marrybye.thaumicyule.common.block.BlockYuleDecor;
import com.marrybye.thaumicyule.common.block.BlockYuleDecorCozy;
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
    /** Music-box song selection (0..2), controlled from the music-box GUI. */
    private int musicSong;
    private boolean musicPlaying;
    private int musicTicksLeft;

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
        if (type == YuleAnim.MUSIC_BOX_STOP) {
            animType = 0;
            animParam = 0;
            animTicks = 0;
            return;
        }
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
        return Math.max(0, Math.min(YuleSounds.musicBoxSongCount() - 1, musicSong));
    }

    public boolean isMusicPlaying() {
        return musicPlaying;
    }

    public int getMusicTicksLeft() {
        return musicTicksLeft;
    }

    private int clampMusicSong(int song) {
        return Math.max(0, Math.min(YuleSounds.musicBoxSongCount() - 1, song));
    }

    /** Selects a melody in the music-box GUI; changing selection while playing is refused. */
    public void selectMusicSong(int song) {
        if (musicPlaying) {
            return;
        }
        int safe = clampMusicSong(song);
        if (musicSong == safe) {
            return;
        }
        musicSong = safe;
        syncMusicState();
    }

    public void startMusicBox(int song) {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        musicSong = clampMusicSong(song);
        musicPlaying = true;
        musicTicksLeft = YuleSounds.musicBoxDurationTicks(musicSong);
        markDirty();
        worldObj.addBlockEvent(xCoord, yCoord, zCoord, ModBlocks.yuleDecorFestive, YuleAnim.MUSIC_BOX, musicSong);
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    public void stopMusicBox() {
        stopMusicBox(true);
    }

    private void stopMusicBox(boolean sendEvent) {
        if (worldObj == null || worldObj.isRemote) {
            return;
        }
        boolean wasPlaying = musicPlaying;
        musicPlaying = false;
        musicTicksLeft = 0;
        if (sendEvent && wasPlaying) {
            worldObj.addBlockEvent(xCoord, yCoord, zCoord, ModBlocks.yuleDecorFestive, YuleAnim.MUSIC_BOX_STOP, 0);
        }
        syncMusicState();
    }

    private void syncMusicState() {
        if (worldObj != null && !worldObj.isRemote) {
            markDirty();
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        }
    }

    @Override
    public boolean canUpdate() {
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj == null) {
            return;
        }
        if (!worldObj.isRemote) {
            if (musicPlaying) {
                if (musicTicksLeft > 0) {
                    musicTicksLeft--;
                }
                if (musicTicksLeft <= 0) {
                    stopMusicBox(true);
                }
            }
            return;
        }
        Block block = worldObj.getBlock(xCoord, yCoord, zCoord);
        if (!(block instanceof BlockYuleDecor)) {
            return;
        }
        int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
        BlockYuleDecor decor = (BlockYuleDecor) block;
        if (animTicks > 0) {
            animTicks--;
        }
        // Only logically burning objects (fireplaces and candles) emit ambient fire/smoke particles.
        if (block == ModBlocks.yuleDecorCozy && BlockYuleDecorCozy.isFireplaceMeta(meta)) {
            updateFireplace(decor, meta);
        } else if (isCandle(block, meta)) {
            updateCandles(decor, meta);
        }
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
        int[] layout = BlockYuleDecorCozy.getFireplaceLayout(worldObj, xCoord, yCoord, zCoord);
        int width = 1;
        int height = 1;
        if (layout != null) {
            // Only the origin cell of a merged fireplace spawns particles, across the whole enlarged firebox.
            if (layout[0] != xCoord || layout[1] != yCoord || layout[2] != zCoord) {
                return;
            }
            width = layout[3];
            height = layout[4];
        }
        float openingLeft = 4.5F;
        float openingRight = width * 16.0F - 4.5F;
        float openingTop = height * 16.0F - 6.5F;
        if (worldObj.rand.nextInt(width <= 1 ? 3 : 2) == 0) {
            float px = openingLeft + 1.0F + worldObj.rand.nextFloat() * (openingRight - openingLeft - 2.0F);
            float py = 2.2F + worldObj.rand.nextFloat() * Math.max(1.0F, openingTop - 3.0F);
            float pz = 4.4F + worldObj.rand.nextFloat() * 2.2F;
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
                    openingLeft + 1.0F + worldObj.rand.nextFloat() * (openingRight - openingLeft - 2.0F),
                    height * 16.0F - 1.2F,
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
        musicSong = Math.max(0, Math.min(YuleSounds.musicBoxSongCount() - 1, tag.getInteger("MusicSong")));
        if (worldObj != null && worldObj.isRemote) {
            musicPlaying = tag.getBoolean("MusicPlaying");
            musicTicksLeft = tag.getInteger("MusicTicksLeft");
        } else {
            // Reloaded worlds always start with the music box stopped and remembering only the selected tune.
            musicPlaying = false;
            musicTicksLeft = 0;
        }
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
        if (musicPlaying) {
            tag.setBoolean("MusicPlaying", true);
            tag.setInteger("MusicTicksLeft", musicTicksLeft);
        }
    }

    @Override
    public net.minecraft.util.AxisAlignedBB getRenderBoundingBox() {
        // Generous box covering enlarged multi-block decorations and merged up-to-3x2 fireplaces around this cell.
        return net.minecraft.util.AxisAlignedBB
            .getBoundingBox(xCoord - 2, yCoord - 1, zCoord - 2, xCoord + 3, yCoord + 3, zCoord + 3);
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
