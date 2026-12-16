package com.marrybye.thaumicyule.common.game;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.marrybye.thaumicyule.common.entity.EntityYuleSeat;

/** Shared sitting helper for chairs, stools, benches and the holiday bed. */
public final class YuleSeating {

    private YuleSeating() {}

    public static boolean sit(World world, int x, int y, int z, EntityPlayer player, double seatTop, int rotation) {
        if (world == null || world.isRemote || player == null) {
            return false;
        }
        if (player.ridingEntity != null || player.isSneaking()) {
            return false;
        }
        for (Object entry : world.loadedEntityList) {
            if (!(entry instanceof EntityYuleSeat)) {
                continue;
            }
            EntityYuleSeat seat = (EntityYuleSeat) entry;
            if (!seat.isDead && seat.getSeatX() == x && seat.getSeatY() == y && seat.getSeatZ() == z) {
                if (seat.riddenByEntity != null) {
                    return false;
                }
                seat.setDead();
            }
        }
        // RenderPlayer draws the model with origin 0.5 below the seat entity (yOffset 1.62 - rider offset 1.12)
        // and the sitting hips are ~0.70 above the model origin, so seatTop - 0.20 puts the hips on the cushion.
        double seatHeight = y + seatTop - 0.20D;
        float yaw = -(rotation & 3) * 90.0F;
        EntityYuleSeat seat = new EntityYuleSeat(world, x, y, z, x + 0.5D, seatHeight, z + 0.5D, yaw, (float) seatTop);
        world.spawnEntityInWorld(seat);
        player.rotationYaw = yaw;
        player.rotationPitch = 0.0F;
        player.mountEntity(seat);
        return true;
    }
}
