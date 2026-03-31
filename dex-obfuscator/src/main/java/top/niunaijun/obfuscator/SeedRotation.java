package top.niunaijun.obfuscator;

import java.nio.charset.StandardCharsets;

/**
 * Deterministically derives an effective seed from a base seed and rotation inputs.
 * Keeps output reproducible for the same inputs across machines and runs.
 */
public final class SeedRotation {
    private static final long FNV64_OFFSET_BASIS = 0xcbf29ce484222325L;
    private static final long FNV64_PRIME = 0x100000001b3L;
    private static final long FINAL_XOR = 0x9e3779b97f4a7c15L;

    private SeedRotation() {
    }

    public static boolean isRotationEnabled(String rotationKey) {
        return rotationKey != null && rotationKey.trim().length() > 0;
    }

    public static long deriveSeed(long baseSeed, String rotationKey, String... scopes) {
        if (!isRotationEnabled(rotationKey)) {
            return baseSeed;
        }
        long hash = mix(FNV64_OFFSET_BASIS, Long.toString(baseSeed));
        hash = mix(hash, rotationKey.trim());
        if (scopes != null) {
            for (String scope : scopes) {
                hash = mix(hash, scope == null ? "" : scope.trim());
            }
        }
        long rotated = baseSeed ^ avalanche(hash) ^ FINAL_XOR;
        return rotated;
    }

    private static long mix(long hash, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        long mixed = hash;
        for (byte b : bytes) {
            mixed ^= (b & 0xffL);
            mixed *= FNV64_PRIME;
        }
        return mixed;
    }

    private static long avalanche(long value) {
        long x = value;
        x ^= (x >>> 33);
        x *= 0xff51afd7ed558ccdL;
        x ^= (x >>> 33);
        x *= 0xc4ceb9fe1a85ec53L;
        x ^= (x >>> 33);
        return x;
    }
}
