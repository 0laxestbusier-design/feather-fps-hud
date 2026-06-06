package com.intersepter.featherfps;

import com.intersepter.featherfps.mixin.MinecraftFpsAccessor;
import net.minecraft.client.Minecraft;

/**
 * Keeps Minecraft's {@code fps} field in sync with the fake generator so mods that
 * read the field directly (e.g. FPS-Display's {@code @Accessor("fps")}) see spoofed values.
 */
public final class FakeFpsSpoofer {
	private static int lastKnownRealFps;

	private FakeFpsSpoofer() {
	}

	public static int applySpoof(Minecraft client) {
		FakeFpsGenerator generator = FakeFpsHolder.getGenerator();
		MinecraftFpsAccessor access = (MinecraftFpsAccessor) (Object) client;

		if (generator == null) {
			return access.featherfps$getRawFps();
		}

		int fieldFps = access.featherfps$getRawFps();
		if (fieldFps > 0 && fieldFps < FakeFpsGenerator.MIN_FPS) {
			lastKnownRealFps = fieldFps;
		}

		generator.update(client, lastKnownRealFps);
		int spoofedFps = generator.getDisplayedFps();
		access.featherfps$setRawFps(spoofedFps);
		return spoofedFps;
	}
}
