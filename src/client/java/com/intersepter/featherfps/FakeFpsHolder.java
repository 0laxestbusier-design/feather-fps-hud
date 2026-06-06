package com.intersepter.featherfps;

public final class FakeFpsHolder {
	private static FakeFpsGenerator generator;

	private FakeFpsHolder() {
	}

	public static void setGenerator(FakeFpsGenerator fpsGenerator) {
		generator = fpsGenerator;
	}

	public static FakeFpsGenerator getGenerator() {
		return generator;
	}
}
