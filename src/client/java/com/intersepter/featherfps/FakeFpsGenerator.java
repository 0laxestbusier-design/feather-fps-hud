package com.intersepter.featherfps;

import com.intersepter.featherfps.mixin.MinecraftFpsAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

import java.util.Random;

/**
 * Maps real frame timing to a high-end fake FPS readout with believable noise,
 * dips, and scene-dependent behavior.
 */
public final class FakeFpsGenerator {
	public static final int MIN_FPS = 300;
	public static final int MAX_FPS = 1250;

	private static final float MIN_REAL_FOR_RATIO = 30F;
	private static final float REAL_SMOOTH_SECONDS = 18F;
	private static final float PEAK_DECAY_PER_SECOND = 0.003F;
	private static final float DISPLAY_SMOOTH_SECONDS = 16F;
	private static final float FRAMETIME_SMOOTH_SECONDS = 4F;
	private static final float MIN_FAKE_RATIO = 0.82F;

	private static final float JITTER_MAX = 0.35F;
	private static final float JITTER_WALK = 0.02F;
	private static final float JITTER_DECAY = 0.99F;

	private static final float DRIFT_MAX = 6F;
	private static final float DRIFT_SMOOTH_SECONDS = 40F;
	private static final float DRIFT_TARGET_CHANCE = 0.0006F;

	private static final float DIP_CHANCE_BASE = 0.0004F;
	private static final float MAX_STEP_FPS_PER_SECOND = 0.25F;

	private final Random random = new Random();

	private float smoothedRealFps;
	private float previousSmoothedRealFps;
	private float peakRealFps;
	private float smoothedBaseFps;
	private float jitterOffset;
	private float slowDrift;
	private float slowDriftTarget;
	private float displayedFrameTimeMs;
	private long displayedFrameDurationNanos;

	private int dipFramesRemaining;
	private int dipTotalFrames;
	private float dipSeverity;

	private long lastProcessedFrameTimeNs;
	private long lastUpdateMs;
	private boolean initialized;

	public FakeFpsGenerator() {
		this.smoothedBaseFps = 1180F;
		this.displayedFrameTimeMs = fpsToFrameTimeMs(smoothedBaseFps);
		this.displayedFrameDurationNanos = frameTimeMsToNanos(displayedFrameTimeMs);
		this.lastUpdateMs = System.currentTimeMillis();
	}

	public int getDisplayedFps() {
		return Math.round(Mth.clamp(smoothedBaseFps + slowDrift + jitterOffset, MIN_FPS, MAX_FPS));
	}

	public long getFrameDurationNanos() {
		return displayedFrameDurationNanos;
	}

	public void update(Minecraft client) {
		update(client, Math.max(((MinecraftFpsAccessor) (Object) client).featherfps$getRawFps(), 0));
	}

	public void update(Minecraft client, int rawRealFps) {
		MinecraftFpsAccessor access = (MinecraftFpsAccessor) (Object) client;
		long frameTimeNs = access.featherfps$getFrameTimeNs();
		if (frameTimeNs == lastProcessedFrameTimeNs) {
			return;
		}

		lastProcessedFrameTimeNs = frameTimeNs;

		long now = System.currentTimeMillis();
		float deltaSeconds = Math.min((now - lastUpdateMs) / 1000F, 0.05F);
		lastUpdateMs = now;
		if (deltaSeconds <= 0F) {
			return;
		}

		rawRealFps = Math.max(rawRealFps, 0);
		if (!initialized && rawRealFps > 0) {
			smoothedRealFps = rawRealFps;
			previousSmoothedRealFps = rawRealFps;
			peakRealFps = rawRealFps;
			smoothedBaseFps = mapRealToFake(smoothedRealFps, peakRealFps) * sceneMultiplier(client);
			displayedFrameTimeMs = fpsToFrameTimeMs(smoothedBaseFps);
			displayedFrameDurationNanos = frameTimeMsToNanos(displayedFrameTimeMs);
			initialized = true;
			return;
		}

		if (!initialized) {
			return;
		}

		previousSmoothedRealFps = smoothedRealFps;

		float realBlend = 1F - (float) Math.exp(-deltaSeconds / REAL_SMOOTH_SECONDS);
		smoothedRealFps = Mth.lerp(realBlend, smoothedRealFps, rawRealFps);
		peakRealFps = Math.max(smoothedRealFps, peakRealFps - PEAK_DECAY_PER_SECOND * peakRealFps * deltaSeconds);

		float realDrop = Math.max(0F, (previousSmoothedRealFps - smoothedRealFps) / Math.max(previousSmoothedRealFps, 1F));
		tickDip(client, realDrop);

		float target = mapRealToFake(smoothedRealFps, peakRealFps);
		target *= sceneMultiplier(client);
		target *= dipMultiplier();
		target = Mth.clamp(target, softMinimumFake(), MAX_FPS);

		float displayBlend = 1F - (float) Math.exp(-deltaSeconds / DISPLAY_SMOOTH_SECONDS);
		smoothedBaseFps = Mth.lerp(displayBlend, smoothedBaseFps, target);

		float stepLimit = MAX_STEP_FPS_PER_SECOND * deltaSeconds;
		smoothedBaseFps = moveToward(smoothedBaseFps, target, stepLimit);
		smoothedBaseFps = Mth.clamp(smoothedBaseFps, softMinimumFake(), MAX_FPS);

		updateJitter();
		updateSlowDrift(deltaSeconds);
		updateFrameTime(deltaSeconds);
	}

	private void updateJitter() {
		jitterOffset += (random.nextFloat() - 0.5F) * JITTER_WALK * 2F;
		jitterOffset *= JITTER_DECAY;
		jitterOffset = Mth.clamp(jitterOffset, -JITTER_MAX, JITTER_MAX);
	}

	private void updateSlowDrift(float deltaSeconds) {
		if (random.nextFloat() < DRIFT_TARGET_CHANCE) {
			slowDriftTarget = (random.nextFloat() - 0.5F) * 2F * DRIFT_MAX;
		}

		float driftBlend = 1F - (float) Math.exp(-deltaSeconds / DRIFT_SMOOTH_SECONDS);
		slowDrift = Mth.lerp(driftBlend, slowDrift, slowDriftTarget);
	}

	private void tickDip(Minecraft client, float realDropSignal) {
		if (dipFramesRemaining > 0) {
			dipFramesRemaining--;
			return;
		}

		float chance = DIP_CHANCE_BASE;
		chance += realDropSignal * 0.02F;
		if (client.screen != null) {
			chance += 0.004F;
		}

		if (random.nextFloat() >= chance) {
			return;
		}

		dipTotalFrames = 5 + random.nextInt(42);
		dipFramesRemaining = dipTotalFrames;
		dipSeverity = 0.05F + random.nextFloat() * 0.16F;
	}

	private float dipMultiplier() {
		if (dipFramesRemaining <= 0 || dipTotalFrames <= 0) {
			return 1F;
		}

		float elapsed = 1F - dipFramesRemaining / (float) dipTotalFrames;
		float attackEnd = Math.min(0.12F, 3F / dipTotalFrames);
		float releaseStart = Math.max(0.35F, 1F - 12F / dipTotalFrames);

		if (elapsed < attackEnd) {
			return 1F - dipSeverity * (elapsed / attackEnd);
		}

		if (elapsed < releaseStart) {
			return 1F - dipSeverity;
		}

		float releaseProgress = (elapsed - releaseStart) / Math.max(1F - releaseStart, 0.01F);
		return 1F - dipSeverity * (1F - releaseProgress);
	}

	private float sceneMultiplier(Minecraft client) {
		if (client.level == null) {
			return 1.05F;
		}

		if (client.screen != null) {
			return 0.90F;
		}

		if (client.isPaused()) {
			return 1.03F;
		}

		if (client.player == null) {
			return 0.93F;
		}

		if (client.player.isSprinting()) {
			return 0.97F;
		}

		return 1F;
	}

	private void updateFrameTime(float deltaSeconds) {
		float displayFps = Math.max(getDisplayedFps(), 1);
		float targetMs = fpsToFrameTimeMs(displayFps);
		targetMs += (random.nextFloat() - 0.5F) * 0.08F;
		targetMs = Mth.clamp(targetMs, fpsToFrameTimeMs(MAX_FPS + 5), fpsToFrameTimeMs(MIN_FPS - 5));

		float frameBlend = 1F - (float) Math.exp(-deltaSeconds / FRAMETIME_SMOOTH_SECONDS);
		displayedFrameTimeMs = Mth.lerp(frameBlend, displayedFrameTimeMs, targetMs);
		displayedFrameDurationNanos = frameTimeMsToNanos(displayedFrameTimeMs);
	}

	private static float fpsToFrameTimeMs(float fps) {
		return 1000F / Math.max(fps, 1F);
	}

	private static long frameTimeMsToNanos(float frameTimeMs) {
		return (long) (frameTimeMs * 1_000_000L);
	}

	private static float moveToward(float current, float target, float maxDelta) {
		float diff = target - current;
		if (Math.abs(diff) <= maxDelta) {
			return target;
		}

		return current + Math.signum(diff) * maxDelta;
	}

	private float mapRealToFake(float realFps, float peakRealFps) {
		float safePeak = Math.max(peakRealFps, MIN_REAL_FOR_RATIO);
		float safeReal = Math.max(realFps, MIN_REAL_FOR_RATIO);
		float realRatio = Mth.clamp(safeReal / safePeak, MIN_FAKE_RATIO, 1.02F);
		return MIN_FPS + realRatio * (MAX_FPS - MIN_FPS);
	}

	private float softMinimumFake() {
		float peakMapped = mapRealToFake(peakRealFps, peakRealFps);
		return Math.max(MIN_FPS, peakMapped * MIN_FAKE_RATIO);
	}
}
