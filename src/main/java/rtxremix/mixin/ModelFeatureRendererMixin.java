package rtxremix.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rtxremix.remix.DynamicCapture;

@Mixin(ModelFeatureRenderer.class)
abstract class ModelFeatureRendererMixin {
    @Inject(method = "renderModel", at = @At("HEAD"))
    private void rtxremix$capture(SubmitNodeStorage.ModelSubmit<?> submit, RenderType renderType,
            VertexConsumer buffer, OutlineBufferSource outlineBufferSource,
            MultiBufferSource.BufferSource crumblingBufferSource, CallbackInfo ci) {
        DynamicCapture.guard(() -> DynamicCapture.model(submit, renderType));
    }
}
