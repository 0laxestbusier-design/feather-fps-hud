package com.intersepter.featherfps.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftFpsAccessor {
	@Accessor("fps")
	static int featherfps$getRawFps() {
		throw new AssertionError();
	}

	@Accessor("fps")
	@Mutable
	static void featherfps$setRawFps(int fps) {
		throw new AssertionError();
	}

	@Accessor("frameTimeNs")
	static long featherfps$getFrameTimeNs() {
		throw new AssertionError();
	}
}
