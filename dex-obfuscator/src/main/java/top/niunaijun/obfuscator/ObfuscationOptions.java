package top.niunaijun.obfuscator;

public class ObfuscationOptions {
    private final int depth;
    private final long seed;
    private final int maxMethodInsns;
    private final boolean failOnError;

    public ObfuscationOptions(int depth, long seed, int maxMethodInsns, boolean failOnError) {
        this.depth = Math.max(1, depth);
        this.seed = seed;
        this.maxMethodInsns = maxMethodInsns <= 0 ? 8000 : maxMethodInsns;
        this.failOnError = failOnError;
    }

    public static ObfuscationOptions defaults() {
        return new ObfuscationOptions(1, 20260331L, 8000, true);
    }

    public int getDepth() {
        return depth;
    }

    public long getSeed() {
        return seed;
    }

    public int getMaxMethodInsns() {
        return maxMethodInsns;
    }

    public boolean isFailOnError() {
        return failOnError;
    }
}
