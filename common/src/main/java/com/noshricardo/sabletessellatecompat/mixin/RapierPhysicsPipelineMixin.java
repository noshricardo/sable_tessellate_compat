package com.noshricardo.sabletessellatecompat.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ryanhcode.sable.physics.impl.rapier.RapierPhysicsPipeline;
import dev.ryanhcode.sable.util.LevelAccelerator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = RapierPhysicsPipeline.class, remap = false)
public class RapierPhysicsPipelineMixin {
    @Shadow @Final private LevelAccelerator accelerator;

    @WrapOperation(method = "handleBlockChange",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState sabletessellatecompat$useAccelerator(final ServerLevel instance, final BlockPos pos,
                                                   final Operation<BlockState> original) {
        return this.accelerator.getBlockState(pos);
    }
}