package top.niunaijun.obfuscator;

import org.junit.Assert;
import org.junit.Test;

public class SeedRotationTest {

    @Test
    public void deriveSeed_shouldKeepBaseSeed_whenRotationDisabled() {
        long base = 20260331L;
        Assert.assertEquals(base, SeedRotation.deriveSeed(base, null, "release"));
        Assert.assertEquals(base, SeedRotation.deriveSeed(base, "", "release"));
        Assert.assertEquals(base, SeedRotation.deriveSeed(base, "   ", "release"));
    }

    @Test
    public void deriveSeed_shouldBeDeterministic_forSameInputs() {
        long base = 20260331L;
        long a = SeedRotation.deriveSeed(base, "k-1", "variant:release");
        long b = SeedRotation.deriveSeed(base, "k-1", "variant:release");
        Assert.assertEquals(a, b);
    }

    @Test
    public void deriveSeed_shouldChange_whenKeyOrScopeChanges() {
        long base = 20260331L;
        long seedA = SeedRotation.deriveSeed(base, "k-1", "variant:release");
        long seedB = SeedRotation.deriveSeed(base, "k-2", "variant:release");
        long seedC = SeedRotation.deriveSeed(base, "k-1", "variant:debug");
        Assert.assertNotEquals(seedA, seedB);
        Assert.assertNotEquals(seedA, seedC);
    }
}
