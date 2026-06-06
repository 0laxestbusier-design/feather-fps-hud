package com.intersepter.featherfps;

import com.intersepter.featherfps.mixin.MinecraftFpsAccessor;
import net.minecraft.client.Minecraft;

final class MinecraftFpsAccess {
	private MinecraftFpsAccess() {
	}

	static int getRawFps(Minecraft client) {
		return MinecraftFpsAccessor.featherfps$getRawFps();
	}

	static void setRawFps(Minecraft client, int fps) {
		MinecraftFpsAccessor.featherfps$setRawFps(fps);
	}

	static long getFrameTimeNs(Minecraft client) {
		return ((MinecraftFpsAccessor) (Object) client).featherfps$getFrameTimeNs();
	}
}
