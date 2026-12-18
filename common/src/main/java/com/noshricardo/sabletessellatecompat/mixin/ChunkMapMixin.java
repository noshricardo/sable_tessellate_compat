package com.noshricardo.sabletessellatecompat.mixin;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkMap.class)
public class ChunkMapMixin {
    @Shadow @Final ServerLevel level;

    @Inject(method = "getVisibleChunkIfPresent", at = @At("HEAD"), cancellable = true)
    private void sabletessellatecompat$plotHolder(final long pos, final CallbackInfoReturnable<ChunkHolder> cir) {
        final SubLevelContainer container = SubLevelContainer.getContainer(this.level);
        if (container == null) return;
        final int x = ChunkPos.getX(pos);
        final int z = ChunkPos.getZ(pos);
        if (container.inBounds(x, z)) {
            cir.setReturnValue(container.getChunkHolder(new ChunkPos(x, z)));
        }
    }
}
