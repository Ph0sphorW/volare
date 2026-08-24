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
import org.icarus.volare.config.VolareConfig;
import org.icarus.volare.mixin.ElytraAeronauticsPlayer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 跳过区块加载与追踪
 * From leaves, thx
 */
@Mixin(value = ChunkMap.class)
public abstract class MixinChunkMap {

    @WrapMethod(method = "skipPlayer")
    private boolean volare$skipPlayer(final ServerPlayer player, final Operation<Boolean> original) {
        if (VolareConfig.get().isEnableNoChunkLoad()
            && player instanceof final ElytraAeronauticsPlayer aeronauticsPlayer
            && aeronauticsPlayer.volare$isElytraAeronauticsNoChunk()) {
            return true;
        }
        return original.call(player);
    }

    @WrapMethod(method = "move")
    private void volare$move(final ServerPlayer player, final Operation<Void> original) {
        if (player instanceof final ElytraAeronauticsPlayer aeronauticsPlayer
            && aeronauticsPlayer.volare$isElytraAeronauticsNoChunk()) {
            return;
        }
        original.call(player);
    }
}
