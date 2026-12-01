package rtxremix.mixin;

import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rtxremix.remix.RemixRenderer;

/** Keep OpenGL alive for Minecraft's off-screen UI; D3D9 presents the composed Remix frame. */
@Mixin(GpuDevice.class)
abstract class GpuDeviceMixin {
    @Inject(method = "presentFrame", at = @At("HEAD"), cancellable = true)
    private void rtxremix$present(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getMainRenderTarget() == null || mc.getMainRenderTarget().getColorTexture() == null) {
            return;
        }
        RemixRenderer.ensureStarted();
        RemixRenderer remix = RemixRenderer.get();
        if (remix != null) {
            try {
                remix.captureUi(RenderSystem.getDevice().createCommandEncoder(), mc.getMainRenderTarget().getColorTexture());
                if (remix.presentFrame()) {
                    ci.cancel();
                }
            } catch (RuntimeException e) {
                RemixRenderer.fail(e);
            }
        }
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void rtxremix$close(CallbackInfo ci) {
        RemixRenderer.shutdown();
    }
}
