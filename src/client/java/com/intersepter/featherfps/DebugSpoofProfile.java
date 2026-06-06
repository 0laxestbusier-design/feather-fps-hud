package com.intersepter.featherfps;

import net.minecraft.util.Mth;

import java.util.Random;

/**
 * Fake hardware profile that matches inflated FPS readings.
 */
public final class DebugSpoofProfile {
	private static final Random RANDOM = new Random();

	private DebugSpoofProfile() {
	}

	public static double getGpuUtilizationPercent() {
		FakeFpsGenerator generator = FakeFpsHolder.getGenerator();
		if (generator == null) {
			return 22.0;
		}

		float fps = generator.getDisplayedFps();
		float load = Mth.lerp((fps - FakeFpsGenerator.MIN_FPS) / (FakeFpsGenerator.MAX_FPS - FakeFpsGenerator.MIN_FPS), 34F, 11F);
		load += randomRange(-2.5F, 2.5F);
		return Mth.clamp(load, 8.0, 42.0);
	}

	public static long getFrameDurationNanos() {
		FakeFpsGenerator generator = FakeFpsHolder.getGenerator();
		if (generator == null) {
			return 1_000_000L;
		}

		return generator.getFrameDurationNanos();
	}

	public static String[] getSystemSpecLines() {
		return new String[] {
				"Java: 21.0.5 64bit",
				"CPU: 32x AMD Ryzen 9 7950X3D",
				"Display: 2560x1440 (NVIDIA)",
				"NVIDIA GeForce RTX 4090/PCIe/SSE2",
				"GL 4.6.0 NVIDIA 566.14"
		};
	}

	public static String[] getMemoryLines() {
		long usedMb = 4096 + RANDOM.nextInt(1800);
		long maxMb = 16384;
		int percent = (int) Math.round(usedMb * 100.0 / maxMb);
		return new String[] {
				"Mem: " + percent + "% " + usedMb + "/" + maxMb + "MB",
				"Allocation rate: " + (40 + RANDOM.nextInt(35)) + "MB/s"
		};
	}

	public static String[] getSimplePerformanceLines() {
		return new String[] {
				"Graphics: fancy",
				"Render distance: 32 chunks",
				"Simulation distance: 16 chunks",
				"Biome blend: 7x7",
				"Entity shadows: true"
		};
	}

	private static float randomRange(float min, float max) {
		return min + RANDOM.nextFloat() * (max - min);
	}
}
