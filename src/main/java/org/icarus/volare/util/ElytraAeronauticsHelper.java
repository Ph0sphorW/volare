/*
 * This file is a modification of Leaves patches, licensed under the GNU GPL‑3.0.
 * Originally created by Violetc.
 * https://github.com/LeavesMC/Leaves
 *
 * This file is part of Volare, modified by PhosphorWhite, licensed under the GNU GPL‑3.0.
 * Copyright (c) PhosphorWhite <https://github.com/Ph0sphorW>
 */
package org.icarus.volare.util;

import lombok.experimental.UtilityClass;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.icarus.volare.config.VolareConfig;
import org.icarus.volare.mixin.ElytraAeronauticsPlayer;

/**
 * 鞘翅航天巡航模式
 */
@UtilityClass
public class ElytraAeronauticsHelper {

    /**
     * 直接给滑翔玩家一次性冲刺冲
     */
    public boolean boostElytraPlayer(final Player player, final int boostTicks) {
        final VolareConfig config = VolareConfig.get();
        final Vec3 delta = player.getDeltaMovement();
        final double maxSpeed = config.getMaxBoostSpeed();
        if (maxSpeed > 0.0D && delta.lengthSqr() >= Math.pow(maxSpeed / 20.0D, 2)) {
            return false;
        }

        final Vec3 lookAngle = player.getLookAngle();
        Vec3 result = delta;
        for (int i = 0; i < boostTicks; i++) {
            result = applyBoostStep(result, lookAngle, config);
        }
        player.setDeltaMovement(result);
        player.hurtMarked = true;
        return true;
    }

    /**
     * 给滑翔玩家施加单个 tick 的加速
     */
    public boolean applyBoostTick(final Player player) {
        final VolareConfig config = VolareConfig.get();
        final Vec3 delta = player.getDeltaMovement();
        final double maxSpeed = config.getMaxBoostSpeed();
        if (maxSpeed > 0.0D && delta.lengthSqr() >= Math.pow(maxSpeed / 20.0D, 2)) {
            return false;
        }

        final Vec3 lookAngle = player.getLookAngle();
        player.setDeltaMovement(applyBoostStep(delta, lookAngle, config));
        player.hurtMarked = true;
        return true;
    }

    private static Vec3 applyBoostStep(final Vec3 delta, final Vec3 look, final VolareConfig config) {
        final double alongLook = delta.dot(look);
        final double pull = Math.max(0.0D, config.getBoostTargetSpeed() - alongLook) * 0.5D;
        final double push = config.getBoostPower();
        final double add = pull + push;
        Vec3 result = delta.add(look.x * add, look.y * add, look.z * add);

        final double maxSpeed = config.getMaxBoostSpeed();
        if (maxSpeed > 0.0D && result.lengthSqr() > maxSpeed * maxSpeed) {
            result = result.normalize().scale(maxSpeed);
        }
        return result;
    }

    /**
     * 根据速度与高度判断是否应进入/退出巡航模式
     */
    public void flightBehaviour(final ServerPlayer player, final Vec3 velocity) {
        if (!VolareConfig.get().isEnableNoChunkLoad()) {
            return;
        }
        final VolareConfig config = VolareConfig.get();
        if ((config.getNoChunkSpeed() <= 0.0D || velocity.horizontalDistanceSqr() >= config.getNoChunkSpeed())
            && (config.getNoChunkHeight() <= 0.0D || player.getY() >= config.getNoChunkHeight())) {
            handleCruiseActivate(player);
        } else {
            handleCruiseDeactivate(player);
        }
    }

    /**
     * 玩家坠机了吗
     */
    public boolean canElytraGlide(final Player player) {
        return LivingEntity.canGlideUsing(player.getItemBySlot(EquipmentSlot.CHEST), EquipmentSlot.CHEST);
    }

    public void handleCruiseActivate(final ServerPlayer player) {
        if (!canElytraGlide(player)) {
            return;
        }
        if (!((ElytraAeronauticsPlayer) player).volare$isElytraAeronauticsNoChunk()) {
            ((ElytraAeronauticsPlayer) player).volare$setElytraAeronauticsNoChunk(true);
            if (VolareConfig.get().isDoSendMessages()) {
                player.sendSystemMessage(Component.literal(VolareConfig.get().getStartMessage()), true);
            }
            try {
                ca.spottedleaf.moonrise.common.PlatformHooks.get().removePlayerFromDistanceMaps(player.level(), player);
                player.level().getChunkSource().chunkMap.getDistanceManager().removePlayer(player.getLastSectionPos(), player);
            } catch (final Exception ignored) {
            }
        }
    }

    public void handleCruiseDeactivate(final ServerPlayer player) {
        if (!handleCruiseDeactivateQuiet(player)) {
            return;
        }
        final double exitSpeed = VolareConfig.get().getExitCruiseSpeed();
        if (exitSpeed > 0.0D) {
            final Vec3 delta = player.getDeltaMovement();
            final double exitSpeedPerTick = exitSpeed / 20.0D;
            if (delta.lengthSqr() > exitSpeedPerTick * exitSpeedPerTick) {
                player.setDeltaMovement(delta.normalize().scale(exitSpeedPerTick));
                player.connection.send(new ClientboundSetEntityMotionPacket(player));
            }
        }

        if (VolareConfig.get().isDoSendMessages()) {
            player.sendSystemMessage(Component.literal(VolareConfig.get().getEndMessage()), true);
        }
    }

    /**
     * 静默退出巡航
     */
    public boolean handleCruiseDeactivateQuiet(final ServerPlayer player) {
        if (!((ElytraAeronauticsPlayer) player).volare$isElytraAeronauticsNoChunk()) {
            return false;
        }
        ((ElytraAeronauticsPlayer) player).volare$setElytraAeronauticsNoChunk(false);
        ((ElytraAeronauticsPlayer) player).volare$setBoostTicksRemaining(0);
        try {
            ca.spottedleaf.moonrise.common.PlatformHooks.get().addPlayerToDistanceMaps(player.level(), player);
            player.level().getChunkSource().chunkMap.getDistanceManager().addPlayer(SectionPos.of(player), player);
        } catch (final Exception ignored) {
        }
        return true;
    }
}
