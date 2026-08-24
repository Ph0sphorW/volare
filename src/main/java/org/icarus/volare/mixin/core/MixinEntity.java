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
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.icarus.volare.mixin.ElytraAeronauticsPlayer;
import org.icarus.volare.util.ElytraAeronauticsHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 检测玩家滑翔
 */
@Mixin(value = Entity.class)
public abstract class MixinEntity {

    @WrapMethod(method = "move")
    private void volare$move(final MoverType moverType, final Vec3 movement, final Operation<Void> original) {
        if (moverType == MoverType.PLAYER
            && (Object) this instanceof final ServerPlayer player
            && player.isFallFlying()) {
            ElytraAeronauticsHelper.flightBehaviour(player, movement);
        }
        original.call(moverType, movement);
    }

    /**
     * 巡航模式下跳过 {@code isInWall} 的方块查询
     * 天坑...
     */
    @WrapMethod(method = "isInWall")
    private boolean volare$isInWall(final Operation<Boolean> original) {
        if ((Object) this instanceof final ElytraAeronauticsPlayer player
            && player.volare$isElytraAeronauticsNoChunk()) {
            return false;
        }
        return original.call();
    }

    /**
     * 巡航模式下跳过 {@code absSnapTo} 中的强制区块加载
     */
    @WrapOperation(
        method = "absSnapTo(DDD)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getChunk(II)Lnet/minecraft/world/level/chunk/LevelChunk;")
    )
    private LevelChunk volare$skipChunkLoadOnSnap(final Level level,
                                                  final int chunkX, final int chunkZ,
                                                  final Operation<LevelChunk> original) {
        if ((Object) this instanceof final ElytraAeronauticsPlayer player
            && player.volare$isElytraAeronauticsNoChunk()) {
            return null;
        }
        return original.call(level, chunkX, chunkZ);
    }

    /**
     * 巡航模式下跳过 {@code Entity.move} 中的光线投射碰撞检测
     */
    @WrapOperation(
        method = "move",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;")
    )
    private BlockHitResult volare$skipClipOnMove(final Level level,
                                                 final ClipContext context,
                                                 final Operation<BlockHitResult> original) {
        if ((Object) this instanceof final ElytraAeronauticsPlayer player
            && player.volare$isElytraAeronauticsNoChunk()) {
            return BlockHitResult.miss(context.getFrom(), Direction.DOWN, BlockPos.ZERO);
        }
        return original.call(level, context);
    }
}
