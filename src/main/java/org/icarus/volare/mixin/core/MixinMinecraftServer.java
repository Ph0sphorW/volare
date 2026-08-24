/*
 * This file is a modification of Leaves patches (aeronautics-support), licensed under the GNU GPL‑3.0.
 * Originally created by Violetc.
 * https://github.com/LeavesMC/Leaves
 *
 * This file is part of Volare, modified by PhosphorWhite, licensed under the GNU GPL‑3.0.
 * Copyright (c) PhosphorWhite <https://github.com/Ph0sphorW>
 */
package org.icarus.volare.mixin.core;

import java.nio.file.Path;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.icarus.volare.config.VolareConfig;

/**
 * 脑血栓配置
 */
@Mixin(value = MinecraftServer.class)
public abstract class MixinMinecraftServer {
    @Shadow
    public abstract Path getServerDirectory();

    @Inject(method = "<init>", at = @At("TAIL"))
    private void volare$loadConfig(final CallbackInfo callback) {
        VolareConfig.load(this.getServerDirectory());
    }
}
