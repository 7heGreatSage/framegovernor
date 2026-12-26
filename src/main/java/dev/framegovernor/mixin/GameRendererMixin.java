package dev.framegovernor.mixin;

import dev.framegovernor.Governor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.renderer.GameRenderer;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void framegovernor$start(CallbackInfo ci) { Governor.frameStart(); }

    @Inject(method = "render", at = @At("RETURN"))
    private void framegovernor$end(CallbackInfo ci) { Governor.frameEnd(); }
}
