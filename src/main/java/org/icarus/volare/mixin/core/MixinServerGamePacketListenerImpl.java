/*
 * This file is a modification of Leaves patches (aeronautics-support), licensed under the GNU GPL‑3.0.
 * Originally created by Violetc.
 * https://github.com/LeavesMC/Leaves
 *
 * This file is part of Volare, modified by PhosphorWhite, licensed under the GNU GPL‑3.0.
 * Copyright (c) PhosphorWhite <https://github.com/Ph0sphorW>
 */
package org.icarus.volare.mixin.core;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.AABB;
import org.icarus.volare.mixin.ElytraAeronauticsPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Bypass Paper的高速检验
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

    @WrapOperation(
        method = "handleMovePlayer",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;noCollision(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Z")
    )
    private boolean volare$noCollision(final ServerLevel level,
                                       final Entity entity,
                                       final AABB box,
                                       final Operation<Boolean> original) {
        if (this.volare$isCruising()) {
            return false;
        }
        return original.call(level, entity, box);
    }

    @WrapOperation(
        method = "handleMovePlayer",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;isEntityCollidingWithAnythingNew(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;DDD)Z")
    )
    private boolean volare$isEntityCollidingWithAnythingNew(final ServerGamePacketListenerImpl instance,
                                                            final LevelReader levelReader,
                                                            final Entity entity,
                                                            final AABB box,
                                                            final double x,
                                                            final double y,
                                                            final double z,
                                                            final Operation<Boolean> original) {
        if (this.volare$isCruising()) {
            return false;
        }
        return original.call(instance, levelReader, entity, box, x, y, z);
    }
}
