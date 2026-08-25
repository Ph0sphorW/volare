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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.icarus.volare.mixin.ElytraAeronauticsPlayer;
import org.icarus.volare.util.ElytraAeronauticsHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * 我真得 Mixin 你了
 */
@Mixin(value = ServerPlayer.class)
public abstract class MixinServerPlayer implements ElytraAeronauticsPlayer {
    @Unique
    private boolean volare$elytraAeronauticsNoChunk;

    @Unique
    private int volare$boostTicksRemaining;

    @Override
    public boolean volare$isElytraAeronauticsNoChunk() {
        return this.volare$elytraAeronauticsNoChunk;
    }

    @Override
    public void volare$setElytraAeronauticsNoChunk(final boolean value) {
        this.volare$elytraAeronauticsNoChunk = value;
    }

    @Override
    public int volare$getBoostTicksRemaining() {
        return this.volare$boostTicksRemaining;
    }

    @Override
    public void volare$setBoostTicksRemaining(final int ticks) {
        this.volare$boostTicksRemaining = ticks;
    }

    @WrapMethod(method = "disconnect")
    private void volare$disconnect(final Operation<Void> original) {
        ElytraAeronauticsHelper.handleCruiseDeactivateQuiet((ServerPlayer) (Object) this);
        original.call();
    }

    @WrapMethod(method = "teleportTo(DDD)V")
    private void volare$teleportTo(final double x, final double y, final double z,
                                   final Operation<Void> original) {
        ElytraAeronauticsHelper.handleCruiseDeactivateQuiet((ServerPlayer) (Object) this);
        original.call(x, y, z);
    }

    @WrapMethod(method = "teleportTo(DDDLorg/bukkit/event/player/PlayerTeleportEvent$TeleportCause;)V")
    private void volare$teleportToWithCause(final double x, final double y, final double z,
                                            final org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause,
                                            final Operation<Void> original) {
        ElytraAeronauticsHelper.handleCruiseDeactivateQuiet((ServerPlayer) (Object) this);
        original.call(x, y, z, cause);
    }

    @WrapMethod(method = "setServerLevel")
    private void volare$setServerLevel(final ServerLevel level,
                                       final Operation<Void> original) {
        ElytraAeronauticsHelper.handleCruiseDeactivateQuiet((ServerPlayer) (Object) this);
        original.call(level);
    }
}
