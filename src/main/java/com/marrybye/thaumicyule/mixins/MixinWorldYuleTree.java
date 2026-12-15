package com.marrybye.thaumicyule.mixins;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.thaumicyule.common.block.YuleTreeCollision;

/**
 * Makes the multi-block Thaum-Yolka solid and selectable along its whole height. 1.7.10 only queries blocks in the
 * vertical slice around an entity, so the base block's tall bounds were ignored higher up the tree.
 */
@Mixin(World.class)
public abstract class MixinWorldYuleTree {

    /**
     * World.func_147447_a mutates its start/end vectors while walking the block grid, so the original camera ray must
     * be captured at HEAD before testing the tree shape at RETURN.
     */
    private static final ThreadLocal<Vec3[]> ORIGINAL_RAY = new ThreadLocal<Vec3[]>();

    @Inject(method = "getCollidingBoundingBoxes", at = @At("RETURN"))
    private void thaumicyule$addTreeCollision(Entity entity, AxisAlignedBB mask,
        CallbackInfoReturnable<List<AxisAlignedBB>> cir) {
        List<AxisAlignedBB> result = cir.getReturnValue();
        if (result != null) {
            YuleTreeCollision.addCollisionBoxes((World) (Object) this, mask, result, entity);
        }
    }

    @Inject(method = "func_147447_a", at = @At("HEAD"))
    private void thaumicyule$captureRay(Vec3 start, Vec3 end, boolean stopOnLiquid,
        boolean ignoreBlockWithoutBoundingBox, boolean returnLastUncollidableBlock,
        CallbackInfoReturnable<MovingObjectPosition> cir) {
        if (start == null || end == null) {
            ORIGINAL_RAY.remove();
            return;
        }
        ORIGINAL_RAY.set(
            new Vec3[] { Vec3.createVectorHelper(start.xCoord, start.yCoord, start.zCoord),
                Vec3.createVectorHelper(end.xCoord, end.yCoord, end.zCoord) });
    }

    @Inject(method = "func_147447_a", at = @At("RETURN"), cancellable = true)
    private void thaumicyule$rayTraceTree(Vec3 start, Vec3 end, boolean stopOnLiquid,
        boolean ignoreBlockWithoutBoundingBox, boolean returnLastUncollidableBlock,
        CallbackInfoReturnable<MovingObjectPosition> cir) {
        Vec3[] original = ORIGINAL_RAY.get();
        ORIGINAL_RAY.remove();
        if (original == null) {
            return;
        }
        World world = (World) (Object) this;
        MovingObjectPosition treeHit = YuleTreeCollision.rayTrace(world, original[0], original[1]);
        if (treeHit == null) {
            return;
        }
        MovingObjectPosition vanilla = cir.getReturnValue();
        if (vanilla == null || vanilla.hitVec == null) {
            cir.setReturnValue(treeHit);
            return;
        }
        double treeDist = squaredDistance(original[0], treeHit.hitVec);
        double vanillaDist = squaredDistance(original[0], vanilla.hitVec);
        if (treeDist < vanillaDist) {
            cir.setReturnValue(treeHit);
        }
    }

    private static double squaredDistance(Vec3 a, Vec3 b) {
        double dx = a.xCoord - b.xCoord;
        double dy = a.yCoord - b.yCoord;
        double dz = a.zCoord - b.zCoord;
        return dx * dx + dy * dy + dz * dz;
    }
}
