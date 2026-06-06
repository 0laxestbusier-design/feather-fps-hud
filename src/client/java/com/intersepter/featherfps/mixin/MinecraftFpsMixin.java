package com.intersepter.featherfps.mixin;

import com.intersepter.featherfps.FakeFpsGenerator;
import com.intersepter.featherfps.FakeFpsHolder;
import com.intersepter.featherfps.FakeFpsSpoofer;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftFpsMixin {
	@Inject(method = "getFps", at = @At("HEAD"), cancellable = true)
	private void featherfps$spoofFps(CallbackInfoReturnable<Integer> cir) {
		if (FakeFpsHolder.getGenerator() == null) {
			return;
		}

		cir.setReturnValue(FakeFpsSpoofer.applySpoof((Minecraft) (Object) this));
	}
}
