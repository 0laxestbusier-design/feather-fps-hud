package com.intersepter.featherfps.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftFpsAccessor {
	@Accessor("fps")
	int featherfps$getRawFps();

	@Accessor("fps")
	@Mutable
	void featherfps$setRawFps(int fps);

	@Accessor("frameTimeNs")
	long featherfps$getFrameTimeNs();
}
