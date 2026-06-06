package com.intersepter.featherfps.mixin;

import com.intersepter.featherfps.FakeFpsSpoofer;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * FPS-Display records {@code fps} history on {@code START_CLIENT_TICK}, which reads the field
 * directly. Spoof before Fabric tick events run by hooking the start of {@code Minecraft.tick()}.
 */
@Mixin(Minecraft.class)
public class MinecraftTickFpsMixin {
	@Inject(method = "tick", at = @At("HEAD"))
	private void featherfps$spoofFpsFieldOnTick(CallbackInfo ci) {
		FakeFpsSpoofer.applySpoof((Minecraft) (Object) this);
	}
}
