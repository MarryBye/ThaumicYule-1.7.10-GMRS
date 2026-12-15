package com.marrybye.thaumicyule.mixins;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.util.MathHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.marrybye.thaumicyule.common.block.BlockYuleTree;

/**
 * Vanilla rejects right-click placement/activation when the clicked block's origin is farther than reach. A giant
 * Thaum-Yolka is clicked high above its base block, so validate reach against the full tree shape instead.
 */
@Mixin(NetHandlerPlayServer.class)
public abstract class MixinNetHandlerPlayServerYuleTree {

    @Redirect(
        method = "processPlayerBlockPlacement",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayerMP;getDistanceSq(DDD)D"))
    private double thaumicyule$reachToBlockOrTree(EntityPlayerMP player, double x, double y, double z) {
        int blockX = MathHelper.floor_double(x);
        int blockY = MathHelper.floor_double(y);
        int blockZ = MathHelper.floor_double(z);
        if (player.worldObj != null) {
            Block block = player.worldObj.getBlock(blockX, blockY, blockZ);
            if (block instanceof BlockYuleTree) {
                if (((BlockYuleTree) block).isWithinInteractionReach(player.worldObj, blockX, blockY, blockZ, player)) {
                    return 0.0D;
                }
            }
        }
        return player.getDistanceSq(x, y, z);
    }
}
