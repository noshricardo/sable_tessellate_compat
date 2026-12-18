package com.noshricardo.sabletessellatecompat.mixin;

import dev.ryanhcode.sable.sublevel.plot.PlotChunkHolder;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GenerationChunkHolder.class)
public class GenerationChunkHolderMixin {
    @Inject(method = {"getChunkIfPresentUnchecked", "getChunkIfPresent", "getLatestChunk"},
            at = @At("HEAD"), cancellable = true)
    private void sabletessellatecompat$plotChunk(final CallbackInfoReturnable<ChunkAccess> cir) {
        if ((Object) this instanceof final PlotChunkHolder holder) {
            cir.setReturnValue(holder.getChunk());
        }
    }
}