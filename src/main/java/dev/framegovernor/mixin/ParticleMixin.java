package dev.framegovernor.mixin;

import dev.framegovernor.Governor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;

@Mixin(ParticleEngine.class)
public class ParticleMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void framegovernor$skipFar(ParticleOptions options, double x, double y, double z,
            double dx, double dy, double dz, CallbackInfoReturnable<Particle> cir) {
        var player = Minecraft.getInstance().player;
        double max = Governor.particleDistance();
        if (player != null && player.distanceToSqr(x, y, z) > max * max) cir.setReturnValue(null);
    }
}
