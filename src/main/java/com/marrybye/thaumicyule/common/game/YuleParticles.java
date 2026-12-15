package com.marrybye.thaumicyule.common.game;

import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * Spawns particles from server-side gameplay code. {@code World.spawnParticle} only reaches the client through a
 * {@code WorldServer}; calling {@code WorldServer#func_147487_a} sends the particles to nearby players (count 0 with
 * the velocity passed as offsets and speed 1.0 spawns one particle at the exact position with that velocity).
 */
public final class YuleParticles {

    private YuleParticles() {}

    public static void spawn(World world, String name, double x, double y, double z, double velocityX, double velocityY,
        double velocityZ) {
        if (world == null) {
            return;
        }
        if (world.isRemote) {
            world.spawnParticle(name, x, y, z, velocityX, velocityY, velocityZ);
        } else if (world instanceof WorldServer) {
            ((WorldServer) world).func_147487_a(name, x, y, z, 0, velocityX, velocityY, velocityZ, 1.0D);
        }
    }
}
