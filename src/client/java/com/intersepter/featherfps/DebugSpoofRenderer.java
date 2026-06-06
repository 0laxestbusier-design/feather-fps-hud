package com.intersepter.featherfps;

import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;

public final class DebugSpoofRenderer {
	private DebugSpoofRenderer() {
	}

	public static void renderSystemSpecs(DebugScreenDisplayer displayer) {
		for (String line : DebugSpoofProfile.getSystemSpecLines()) {
			displayer.addToGroup(DebugScreenEntries.SYSTEM_SPECS, line);
		}
	}

	public static void renderMemory(DebugScreenDisplayer displayer) {
		for (String line : DebugSpoofProfile.getMemoryLines()) {
			displayer.addToGroup(DebugScreenEntries.MEMORY, line);
		}
	}

	public static void renderSimplePerformance(DebugScreenDisplayer displayer) {
		for (String line : DebugSpoofProfile.getSimplePerformanceLines()) {
			displayer.addToGroup(DebugScreenEntries.SIMPLE_PERFORMANCE_IMPACTORS, line);
		}
	}

	public static void renderGpuUtilization(DebugScreenDisplayer displayer) {
		int gpu = (int) Math.round(DebugSpoofProfile.getGpuUtilizationPercent());
		displayer.addToGroup(DebugScreenEntries.GPU_UTILIZATION, "GPU: " + gpu + "%");
	}
}
