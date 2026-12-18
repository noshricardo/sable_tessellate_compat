package com.noshricardo.sabletessellatecompat.mixin;

import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerChunkCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ServerChunkCache.class)
public interface ServerChunkCacheInvoker {
    @Invoker("getVisibleChunkIfPresent")
    ChunkHolder sabletessellatecompat$getVisibleChunkIfPresent(long pos);
}
