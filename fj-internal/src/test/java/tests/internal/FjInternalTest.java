package tests.internal;

import internal.FjInternal;
import internal.annotation.RequireJdk;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequireJdk
public class FjInternalTest {

    @Test
    public void testClampJdkVersion() {
        assertEquals(8, FjInternal.clampJdkVersion(1));
        assertEquals(8, FjInternal.clampJdkVersion(8));
        assertEquals(17, FjInternal.clampJdkVersion(17));
    }

    @Test
    public void testResolveJdkVersion() {
        assertEquals(8, FjInternal.resolveJdkVersion("1.8"));
        assertEquals(17, FjInternal.resolveJdkVersion("17"));
        assertThrows(NumberFormatException.class, () -> FjInternal.resolveJdkVersion("abc"));
    }
}
