package com.merdified.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.merdified.IrisIntegration;
import com.merdified.IrisShadersFpsLimiterConfig;
import net.minecraft.client.Minecraft;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Vanilla skips FramerateLimiter.limitDisplayFPS entirely when the limit is
// unlimited (260), so capping only inside limitDisplayFPS silently does nothing
// for "Max Framerate: Unlimited" users. Cap the value read in renderFrame instead,
// which covers every path (unlimited, menu, AFK) while leaving vanilla VSync
// (GpuSurface present mode) composition untouched.
@Mixin(Minecraft.class)
public abstract class MixinMinecraft {
	@ModifyExpressionValue(
		method = "renderFrame",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/client/renderer/state/GameRenderState;framerateLimit:I",
			opcode = Opcodes.GETFIELD
		)
	)
	private int irisShadersFpsLimiter$capRenderFrameLimit(int limit) {
		return IrisShadersFpsLimiterConfig.get().effectiveLimit(limit, IrisIntegration.areShadersInUse());
	}
}
