package com.marrybye.thaumicyule.mixins;

import net.minecraft.world.ChunkCache;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.thaumicyule.common.game.YuleTreeGlow;

/** Adds the Thaum-Yolka ornament glow while chunks bake block vertex lighting. */
@Mixin(ChunkCache.class)
public abstract class MixinChunkCacheYuleGlow {

    @Shadow
    private World worldObj;

    @Inject(method = "getLightBrightnessForSkyBlocks", at = @At("RETURN"), cancellable = true)
    private void thaumicyule$applyTreeGlowToChunk(int x, int y, int z, int minLight,
        CallbackInfoReturnable<Integer> cir) {
        int packed = cir.getReturnValue();
        int blockLight = (packed >> 4) & 15;
        int glow = YuleTreeGlow.getLight(worldObj, x, y, z);
        if (glow > blockLight) {
            cir.setReturnValue((packed & ~0xF0) | (glow << 4));
        }
    }
}
