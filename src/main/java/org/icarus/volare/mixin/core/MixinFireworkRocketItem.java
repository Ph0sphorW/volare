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
import com.destroystokyo.paper.event.player.PlayerElytraBoostEvent;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Firework;
import org.icarus.volare.config.VolareConfig;
import org.icarus.volare.mixin.ElytraAeronauticsPlayer;
import org.icarus.volare.util.ElytraAeronauticsHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * 滑翔时使用烟花直接施加加速
 * not so vanilla!
 */
@Mixin(value = FireworkRocketItem.class)
public abstract class MixinFireworkRocketItem {

    @WrapMethod(method = "use")
    private InteractionResult volare$use(final Level level, final Player player, final InteractionHand hand,
                                         final Operation<InteractionResult> original) {
        if (!player.isFallFlying()) {
            return original.call(level, player, hand);
        }

        // 巡航特判
        if (!(player instanceof final ElytraAeronauticsPlayer aeronauticsPlayer)
            || !aeronauticsPlayer.volare$isElytraAeronauticsNoChunk()) {
            return original.call(level, player, hand);
        }

        final ItemStack itemStack = player.getItemInHand(hand);
        if (itemStack.isEmpty()) {
            return original.call(level, player, hand);
        }

        // 仅用于事件参数
        final FireworkRocketEntity firework = new FireworkRocketEntity(level, itemStack, player);
        final PlayerElytraBoostEvent event = new PlayerElytraBoostEvent(
            (org.bukkit.entity.Player) player.getBukkitEntity(),
            CraftItemStack.asCraftMirror(itemStack),
            (Firework) firework.getBukkitEntity(),
            CraftEquipmentSlot.getHand(hand));

        if (!event.callEvent()) {
            player.containerMenu.sendAllDataToRemote();
            return InteractionResult.SUCCESS;
        }

        // 嗯加速吧你就
        final int flightSeconds = volare$getFlightDurationSeconds(firework);
        final int maxSeconds = VolareConfig.get().getMaxBoostSeconds();
        final int boostTicks = Math.min(flightSeconds, maxSeconds) * 20;

        // 冲刺♿冲刺♿
        final boolean boosted = ElytraAeronauticsHelper.boostElytraPlayer(player, boostTicks);
        if (boosted) {
            aeronauticsPlayer.volare$setBoostTicksRemaining(boostTicks);
            if (player instanceof final ServerPlayer serverPlayer) {
                serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
            }
        }

        if (event.shouldConsume() && !player.hasInfiniteMaterials()) {
            itemStack.shrink(1);
        } else {
            player.containerMenu.sendAllDataToRemote();
        }
        player.awardStat(Stats.ITEM_USED.get((FireworkRocketItem) (Object) this));

        return InteractionResult.SUCCESS;
    }

    @Unique
    private int volare$getFlightDurationSeconds(final FireworkRocketEntity firework) {
        final ItemStack dataItem = firework.getEntityData().get(FireworkRocketEntity.DATA_ID_FIREWORKS_ITEM);
        final net.minecraft.world.item.component.Fireworks fireworks = dataItem.get(net.minecraft.core.component.DataComponents.FIREWORKS);
        return fireworks != null ? fireworks.flightDuration() + 1 : 1;
    }
}
