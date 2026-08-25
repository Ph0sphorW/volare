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
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.icarus.volare.config.VolareConfig;

@Mixin(value = MinecraftServer.class)
public abstract class MixinMinecraftServer {
    @Unique
    private static final org.slf4j.Logger volare$LOGGER = org.slf4j.LoggerFactory.getLogger("Volare");

    @Shadow
    public abstract Path getServerDirectory();

    @Inject(method = "<init>", at = @At("TAIL"))
    private void volare$init(final CallbackInfo callback) {
        VolareConfig.load(this.getServerDirectory());
        volare$LOGGER.info("Volare - Elytra aeronautic support mixin mod");
        volare$LOGGER.info("Made by Ph0sphorW with ❤");
    }
}
