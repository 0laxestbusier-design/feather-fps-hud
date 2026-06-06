package com.intersepter.featherfps;

import com.intersepter.featherfps.mixin.MinecraftFpsAccessor;
import net.minecraft.client.Minecraft;

final class MinecraftFpsAccess {
	private MinecraftFpsAccess() {
	}

	static int getRawFps(Minecraft client) {
		return accessor(client).featherfps$getRawFps();
	}

	static void setRawFps(Minecraft client, int fps) {
		accessor(client).featherfps$setRawFps(fps);
	}

	static long getFrameTimeNs(Minecraft client) {
		return accessor(client).featherfps$getFrameTimeNs();
	}

	private static MinecraftFpsAccessor accessor(Minecraft client) {
		return (MinecraftFpsAccessor) (Object) client;
	}
}
