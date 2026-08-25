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
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.icarus.volare.mixin.ElytraAeronauticsPlayer;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.icarus.volare.mixin.ElytraAeronauticsPlayer;
import org.icarus.volare.util.ElytraAeronauticsHelper;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 生物每 tick 处理
 */
@Mixin(value = LivingEntity.class)
public abstract class MixinLivingEntity {

    @WrapMethod(method = "aiStep")
    private void volare$aiStep(final Operation<Void> original) {
        original.call();
        final LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof final ServerPlayer player)) {
            return;
        }
        if (player instanceof final ElytraAeronauticsPlayer aeronauticsPlayer) {
            if (aeronauticsPlayer.volare$isElytraAeronauticsNoChunk()) {
                if (aeronauticsPlayer.volare$getBoostTicksRemaining() > 0) {
                    ElytraAeronauticsHelper.applyBoostTick(player);
                    aeronauticsPlayer.volare$setBoostTicksRemaining(aeronauticsPlayer.volare$getBoostTicksRemaining() - 1);
                    player.connection.send(new ClientboundSetEntityMotionPacket(player));
                }
            } else {
                ElytraAeronauticsHelper.handleCruiseDeactivate(player);
            }
        }
    }

    /**
     * 停止滑翔时退出巡航并归零速度
     * Man! What can I say? Manba out!
     */
    @WrapMethod(method = "stopFallFlying")
    private void volare$handleStopFallFlying(final Operation<Void> original) {
        original.call();
        final LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof final ServerPlayer player)) {
            return;
        }
        if (player instanceof final ElytraAeronauticsPlayer aeronauticsPlayer
            && aeronauticsPlayer.volare$isElytraAeronauticsNoChunk()) {
            ElytraAeronauticsHelper.handleCruiseDeactivateQuiet(player);
            player.setDeltaMovement(Vec3.ZERO);
            player.connection.send(new ClientboundSetEntityMotionPacket(player));
        }
    }
}
