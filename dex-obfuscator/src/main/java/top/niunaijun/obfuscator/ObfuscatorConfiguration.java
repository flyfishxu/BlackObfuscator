package top.niunaijun.obfuscator;

import java.util.Random;

public abstract class ObfuscatorConfiguration {

	/**
	 * 混淆深度
	 */
	public int getObfDepth() {
		return getOptions().getDepth();
	}

	public ObfuscationOptions getOptions() {
		return ObfuscationOptions.defaults();
	}

	public ObfuscationReport getReport() {
		return ObfuscationReport.NO_OP;
	}

	public long getSeed() {
		return getOptions().getSeed();
	}

	public int getMaxMethodInsns() {
		return getOptions().getMaxMethodInsns();
	}

	public boolean isFailOnError() {
		return getOptions().isFailOnError();
	}

	public Random createRandom(String className, String methodName, String chainName, int passIndex) {
		long seed = getSeed();
		seed = 31L * seed + safeHash(className);
		seed = 31L * seed + safeHash(methodName);
		seed = 31L * seed + safeHash(chainName);
		seed = 31L * seed + passIndex;
		return new Random(seed);
	}

	private int safeHash(String value) {
		return value == null ? 0 : value.hashCode();
	}

	/**
	 * 是否处理此method
	 * @param className className
	 * @param methodName methodName
	 */
	public boolean accept(String className, String methodName) {
		return true;
	}
}
