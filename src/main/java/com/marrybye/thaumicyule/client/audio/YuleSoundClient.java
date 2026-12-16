package com.marrybye.thaumicyule.client.audio;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.block.ModBlocks;
import com.marrybye.thaumicyule.common.game.YuleSounds;

/** Client-side music-box playback with per-block track replacement and stop handling. */
public final class YuleSoundClient {

    private static final class ActiveTrack {

        final ISound sound;
        final int x;
        final int y;
        final int z;
        int ticksLeft;

        ActiveTrack(ISound sound, int x, int y, int z, int ticksLeft) {
            this.sound = sound;
            this.x = x;
            this.y = y;
            this.z = z;
            this.ticksLeft = ticksLeft;
        }
    }

    private static final Map<String, ActiveTrack> ACTIVE = new HashMap<String, ActiveTrack>();

    private YuleSoundClient() {}

    private static String key(int x, int y, int z) {
        return x + ":" + y + ":" + z;
    }

    public static void playMusicBox(int x, int y, int z, int songIndex) {
        stopAt(x, y, z);
        String event = YuleSounds.musicBoxTrack(songIndex);
        ISound sound = new PositionedSoundRecord(new ResourceLocation(event), 1.0F, 1.0F, x + 0.5F, y + 0.5F, z + 0.5F);
        Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(sound);
        ACTIVE.put(key(x, y, z), new ActiveTrack(sound, x, y, z, YuleSounds.musicBoxDurationTicks(songIndex)));
    }

    public static void stopAt(int x, int y, int z) {
        ActiveTrack active = ACTIVE.remove(key(x, y, z));
        if (active != null) {
            Minecraft.getMinecraft()
                .getSoundHandler()
                .stopSound(active.sound);
        }
    }

    public static void stopAll() {
        for (ActiveTrack active : ACTIVE.values()) {
            Minecraft.getMinecraft()
                .getSoundHandler()
                .stopSound(active.sound);
        }
        ACTIVE.clear();
    }

    /** Called every client tick to expire tracks and stop music if its music box was broken. */
    public static void tick() {
        if (ACTIVE.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        World world = mc.theWorld;
        Iterator<Map.Entry<String, ActiveTrack>> iterator = ACTIVE.entrySet()
            .iterator();
        while (iterator.hasNext()) {
            ActiveTrack active = iterator.next()
                .getValue();
            active.ticksLeft--;
            boolean gone = active.ticksLeft <= 0 || world == null;
            if (!gone) {
                gone = world.getBlock(active.x, active.y, active.z) != ModBlocks.yuleDecorFestive
                    || world.getBlockMetadata(active.x, active.y, active.z) != 15;
            }
            if (gone) {
                mc.getSoundHandler()
                    .stopSound(active.sound);
                iterator.remove();
            }
        }
    }
}
