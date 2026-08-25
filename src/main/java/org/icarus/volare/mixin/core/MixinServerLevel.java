/*
 * This file is part of Volare, licensed under the GNU GPL-3.0.
 * Copyright (c) Phosphor <https://github.com/Ph0sphorW>
 */
package org.icarus.volare.mixin.core;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 未加载区块上跳过光线投射
 * 防止玩家丢东西。
 */
@Mixin(value = Level.class)
public abstract class MixinServerLevel {

    @WrapMethod(method = "clip")
    private BlockHitResult volare$clip(final ClipContext clipContext, final Operation<BlockHitResult> original) {
        final ChunkAccess chunk = ((Level) (Object) this).getChunkIfLoadedImmediately(
            (int) Math.floor(clipContext.getFrom().x) >> 4,
            (int) Math.floor(clipContext.getFrom().z) >> 4);
        if (chunk == null) {
            return BlockHitResult.miss(clipContext.getFrom(), Direction.DOWN, BlockPos.ZERO);
        }
        return original.call(clipContext);
    }
}
