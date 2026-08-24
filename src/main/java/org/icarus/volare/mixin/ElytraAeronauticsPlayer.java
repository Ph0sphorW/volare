/*
 * This file is a modification of Leaves patches (aeronautics-support), licensed under the GNU GPL‑3.0.
 * Originally created by Violetc.
 * https://github.com/LeavesMC/Leaves
 *
 * This file is part of Volare, modified by PhosphorWhite, licensed under the GNU GPL‑3.0.
 * Copyright (c) PhosphorWhite <https://github.com/Ph0sphorW>
 */
package org.icarus.volare.mixin;

/**
 * 由 {@code ServerPlayer} 的迷信实现的巡航模式标记接口
 */
public interface ElytraAeronauticsPlayer {

    /**
     * 是否处于巡航模式
     */
    boolean volare$isElytraAeronauticsNoChunk();

    /**
     * 设置巡航模式
     */
    void volare$setElytraAeronauticsNoChunk(boolean value);

    /**
     * 剩余的直接冲刺冲 tick 数
     */
    int volare$getBoostTicksRemaining();

    /**
     * 设置剩余的直接冲刺冲 tick 数
     */
    void volare$setBoostTicksRemaining(int ticks);
}
