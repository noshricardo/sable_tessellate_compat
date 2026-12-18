package com.noshricardo.sabletessellatecompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = SubLevelPhysicsSystem.class, remap = false)
public class SubLevelPhysicsSystemMixin {
    @WrapMethod(method = "handleBlockChange")
    private void sabletessellatecompat$sync(final SectionPos sectionPos, final LevelChunkSection section,
                                   final int x, final int y, final int z,
                                   final BlockState oldState, final BlockState newState,
                                   final Operation<Void> original) {
        synchronized (this) {
            original.call(sectionPos, section, x, y, z, oldState, newState);
        }
    }
}