/*
 * This file is part of Volare, licensed under the GNU GPL-3.0.
 * Copyright (c) Phosphor <https://github.com/Ph0sphorW>
 */
package org.icarus.volare.mixin.core;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.icarus.volare.mixin.ElytraAeronauticsPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 巡航模式下跳过 Paper 的高速移动校验
 */
@Mixin(value = ServerGamePacketListenerImpl.class)
public abstract class MixinServerGamePacketListenerImpl {

    @Shadow
    public ServerPlayer player;

    @Unique
    private boolean volare$isCruising() {
        return this.player instanceof final ElytraAeronauticsPlayer aeronauticsPlayer
            && aeronauticsPlayer.volare$isElytraAeronauticsNoChunk();
    }

    @WrapOperation(
        method = "handleMovePlayer",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;shouldCheckPlayerMovement(Z)Z")
    )
    private boolean volare$shouldCheckPlayerMovement(final ServerGamePacketListenerImpl instance,
                                                     final boolean isFallFlying,
                                                     final Operation<Boolean> original) {
        if (this.volare$isCruising()) {
            return false;
        }
        return original.call(instance, isFallFlying);
    }

    /**
     * 对不起哥，但是我算不来偏移我也不想整个重写，我只能委屈一下你了😭
     */
    @WrapOperation(
        method = "handleMovePlayer",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isInPostImpulseGraceTime()Z")
    )
    private boolean volare$isInPostImpulseGraceTime(final ServerPlayer player, final Operation<Boolean> original) {
        if (this.volare$isCruising()) {
            return true;
        }
        return original.call(player);
    }
}
