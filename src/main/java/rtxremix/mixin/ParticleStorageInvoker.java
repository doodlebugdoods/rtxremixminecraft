package rtxremix.mixin;

import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets = "net.minecraft.client.renderer.state.level.QuadParticleRenderState$Storage")
public interface ParticleStorageInvoker {
    @Invoker("forEachParticle")
    void rtxremix$forEachParticle(QuadParticleRenderState.ParticleConsumer consumer);
}
