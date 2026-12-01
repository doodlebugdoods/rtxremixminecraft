package rtxremix.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.feature.ParticleFeatureRenderer;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rtxremix.remix.DynamicCapture;

import java.util.Map;

@Mixin(QuadParticleRenderState.class)
abstract class QuadParticleRenderStateMixin {
    @Shadow @Final private Map<SingleQuadParticle.Layer, ?> particles;

    @Shadow protected abstract void renderRotatedQuad(VertexConsumer builder, float x, float y, float z,
            float xRot, float yRot, float zRot, float wRot, float scale,
            float u0, float u1, float v0, float v1, int color, int lightCoords);

    @Inject(method = "prepare", at = @At("HEAD"))
    private void rtxremix$capture(ParticleFeatureRenderer.ParticleBufferCache cache, boolean translucent,
            CallbackInfoReturnable<QuadParticleRenderState.PreparedBuffers> cir) {
        if (!DynamicCapture.capturing()) return;
        DynamicCapture.guard(() -> particles.forEach((layer, storage) -> {
            if (layer.translucent() == translucent) {
                DynamicCapture.particles(layer, sink -> ((ParticleStorageInvoker) storage).rtxremix$forEachParticle(
                        (x, y, z, xr, yr, zr, wr, scale, u0, u1, v0, v1, color, light) ->
                            renderRotatedQuad(sink, x, y, z, xr, yr, zr, wr, scale, u0, u1, v0, v1, color, light)));
            }
        }));
    }
}
