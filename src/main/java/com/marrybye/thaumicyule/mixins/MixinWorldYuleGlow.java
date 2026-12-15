package com.marrybye.thaumicyule.mixins;

import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.thaumicyule.common.game.YuleTreeGlow;

/** Adds the Thaum-Yolka ornament glow to entity/particle light queries. */
@Mixin(World.class)
public abstract class MixinWorldYuleGlow {

    @Inject(method = "getBlockLightValue", at = @At("RETURN"), cancellable = true)
    private void thaumicyule$applyTreeGlow(int x, int y, int z, CallbackInfoReturnable<Integer> cir) {
        int glow = YuleTreeGlow.getLight((World) (Object) this, x, y, z);
        if (glow > cir.getReturnValue()) {
            cir.setReturnValue(glow);
        }
    }
}
