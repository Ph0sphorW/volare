/*
 * This file is a modification of Leaves patches (aeronautics-support), licensed under the GNU GPL‑3.0.
 * Originally created by Violetc.
 * https://github.com/LeavesMC/Leaves
 *
 * This file is part of Volare, modified by PhosphorWhite, licensed under the GNU GPL‑3.0.
 * Copyright (c) PhosphorWhite <https://github.com/Ph0sphorW>
 */
package org.icarus.volare.mixin.core;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import org.icarus.volare.mixin.ElytraAeronauticsPlayer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 巡航模式下拦截 {@code ChunkMap.move}
 * From leaves, thx
 */
@Mixin(value = ChunkMap.class)
public abstract class MixinChunkMap {

    @WrapMethod(method = "move")
    private void volare$move(final ServerPlayer player, final Operation<Void> original) {
        if (player instanceof final ElytraAeronauticsPlayer aeronauticsPlayer
            && aeronauticsPlayer.volare$isElytraAeronauticsNoChunk()) {
            return;
        }
        original.call(player);
    }
}
