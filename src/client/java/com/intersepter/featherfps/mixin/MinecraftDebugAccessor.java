package com.intersepter.featherfps.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftDebugAccessor {
	@Accessor("debugEntries")
	DebugScreenEntryList featherfps$getDebugEntries();
}
