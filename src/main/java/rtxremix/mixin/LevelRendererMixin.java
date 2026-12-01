package rtxremix.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rtxremix.remix.DynamicCapture;
import rtxremix.remix.RemixRenderer;

/** 26.1.2 renders features inside the level graph. Run it, capture its geometry, then clear its
 * rasterized world before the hand/HUD pass so only Remix's path-traced world is visible. */
@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void rtxremix$beginCapture(CallbackInfo ci) {
        DynamicCapture.begin();
    }

    @Inject(method = "renderLevel", at = @At("RETURN"))
    private void rtxremix$renderWorld(CallbackInfo ci, @Local(argsOnly = true) CameraRenderState camera,
            @Local(argsOnly = true) DeltaTracker deltaTracker) {
        DynamicCapture.end();
        RemixRenderer remix = RemixRenderer.get();
        if (remix == null) return;
        Minecraft mc = Minecraft.getInstance();
        try {
            float partialTicks = mc.gameRenderer.getMainCamera().getCameraEntityPartialTicks(deltaTracker);
            if (remix.renderWorld(camera, partialTicks)) {
                RenderTarget main = mc.getMainRenderTarget();
                RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(
                        main.getColorTexture(), 0, main.getDepthTexture(), 1.0);
            }
        } catch (RuntimeException e) {
            RemixRenderer.fail(e);
        }
    }
}
