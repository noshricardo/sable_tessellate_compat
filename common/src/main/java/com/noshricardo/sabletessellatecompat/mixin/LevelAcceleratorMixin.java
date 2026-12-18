package com.noshricardo.sabletessellatecompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ryanhcode.sable.util.LevelAccelerator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LevelAccelerator.class, remap = false)
public abstract class LevelAcceleratorMixin {
    @Shadow @Final private Level level;
    @Shadow private long cachedChunkPos;
    @Shadow private LevelChunk cachedChunkObj;
    @Shadow public abstract BlockState getBlockState(LevelChunk chunk, BlockPos pos);

    @Unique
    private synchronized @Nullable LevelChunk sabletessellatecompat$getChunkIfLoaded(final int cx, final int cz) {
        final long pos = ChunkPos.asLong(cx, cz);
        if (pos == this.cachedChunkPos && this.cachedChunkObj != null) return this.cachedChunkObj;
        final LevelChunk chunk;
        if (this.level.isClientSide) {
            chunk = this.level.getChunk(cx, cz);
        } else {
            final ChunkHolder holder = ((ServerChunkCacheInvoker) this.level.getChunkSource())
                    .sabletessellatecompat$getVisibleChunkIfPresent(pos);
            chunk = holder == null ? null
                    : holder.getFullChunkFuture().getNow(ChunkResult.error("No chunk")).orElse(null);
        }
        this.cachedChunkObj = chunk;
        this.cachedChunkPos = pos;
        return chunk;
    }

    @Inject(method = "getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At("HEAD"), cancellable = true)
    private void sabletessellatecompat$getBlockState(final BlockPos pos, final CallbackInfoReturnable<BlockState> cir) {
        final LevelChunk chunk = this.sabletessellatecompat$getChunkIfLoaded(pos.getX() >> 4, pos.getZ() >> 4);
        cir.setReturnValue(chunk == null ? Blocks.AIR.defaultBlockState() : this.getBlockState(chunk, pos));
    }

    @Inject(method = "getFluidState", at = @At("HEAD"), cancellable = true)
    private void sabletessellatecompat$getFluidState(final BlockPos pos, final CallbackInfoReturnable<FluidState> cir) {
        final LevelChunk chunk = this.sabletessellatecompat$getChunkIfLoaded(pos.getX() >> 4, pos.getZ() >> 4);
        cir.setReturnValue(chunk == null ? Fluids.EMPTY.defaultFluidState() : chunk.getFluidState(pos));
    }

    @Inject(method = "getBlockEntity", at = @At("HEAD"), cancellable = true)
    private void sabletessellatecompat$getBlockEntity(final BlockPos pos, final CallbackInfoReturnable<BlockEntity> cir) {
        final LevelChunk chunk = this.sabletessellatecompat$getChunkIfLoaded(pos.getX() >> 4, pos.getZ() >> 4);
        cir.setReturnValue(chunk == null ? null : chunk.getBlockEntity(pos));
    }

    @WrapMethod(method = "getChunk(II)Lnet/minecraft/world/level/chunk/LevelChunk;")
    private LevelChunk sabletessellatecompat$syncGetChunk(final int x, final int z, final Operation<LevelChunk> original) {
        synchronized (this) { return original.call(x, z); }
    }

    @WrapMethod(method = "clearCache")
    private void sabletessellatecompat$syncClearCache(final Operation<Void> original) {
        synchronized (this) { original.call(); }
    }
}