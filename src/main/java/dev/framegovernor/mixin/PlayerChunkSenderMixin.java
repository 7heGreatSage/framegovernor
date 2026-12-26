package dev.framegovernor.mixin;

import dev.framegovernor.Governor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.server.network.PlayerChunkSender;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

/** Singleplayer normally ignores the chunk rate limit; this makes it obey. */
@Mixin(PlayerChunkSender.class)
public class PlayerChunkSenderMixin {
    @Shadow @Final @Mutable private boolean memoryConnection;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void framegovernor$pace(CallbackInfo ci) {
        if (Governor.chunkPacing) memoryConnection = false;
    }
}
