package dev.framegovernor.mixin;

import dev.framegovernor.Governor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.multiplayer.ChunkBatchSizeCalculator;

@Mixin(ChunkBatchSizeCalculator.class)
public class ChunkBatchMixin {
    @Inject(method = "getDesiredChunksPerTick", at = @At("RETURN"), cancellable = true)
    private void framegovernor$cap(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(Math.min(cir.getReturnValueF(), Governor.chunkCap()));
    }
}
