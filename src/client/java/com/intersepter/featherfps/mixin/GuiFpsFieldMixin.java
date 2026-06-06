package com.intersepter.featherfps.mixin;

import com.intersepter.featherfps.FakeFpsSpoofer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiFpsFieldMixin {
	@Inject(method = "render", at = @At("HEAD"))
	private void featherfps$spoofFpsFieldBeforeHud(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		FakeFpsSpoofer.applySpoof(Minecraft.getInstance());
	}
}
