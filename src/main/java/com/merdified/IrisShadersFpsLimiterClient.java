package com.merdified;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;

public class IrisShadersFpsLimiterClient implements ClientModInitializer {
	private static final KeyMapping.Category CATEGORY =
			KeyMapping.Category.register(IrisShadersFpsLimiter.id("general"));

	private static KeyMapping toggleKey;

	@Override
	public void onInitializeClient() {
		toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.iris-shaders-fps-limiter.toggle",
				InputConstants.Type.KEYBOARD,
				InputConstants.UNKNOWN.getValue(),
				CATEGORY));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleKey.consumeClick()) {
				if (client.player == null) {
					continue;
				}
				boolean enabled = IrisShadersFpsLimiterConfig.get().toggleEnabled();
				IrisShadersFpsLimiterConfig.get().save();
				if (enabled) {
					int cap = IrisShadersFpsLimiterConfig.clamp(IrisShadersFpsLimiterConfig.get().fpsCap);
					client.player.sendSystemMessage(
							Component.translatable("message.iris-shaders-fps-limiter.enabled", cap));
				} else {
					client.player.sendSystemMessage(
							Component.translatable("message.iris-shaders-fps-limiter.disabled"));
				}
			}
		});
	}
}
