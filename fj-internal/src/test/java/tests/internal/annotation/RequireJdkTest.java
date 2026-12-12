package tests.internal.annotation;

import internal.FjInternal;
import internal.annotation.RequireJdk;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@RequireJdk
public class RequireJdkTest {

    @RequireJdk(1)
    @Test
    public void testRequireExecute() {
        assertTrue(FjInternal.resolveJdkVersion(System.getProperty("java.specification.version")) >= 8);
    }

    @RequireJdk(Integer.MAX_VALUE)
    @Test
    public void testRequireSkip() {
        fail("A test that requires JDK " + Integer.MAX_VALUE + " must be skipped.");
    }

    @Test
    public void testWithoutRequireJdk() {
        assertTrue(FjInternal.resolveJdkVersion(System.getProperty("java.specification.version")) >= 1);
    }

    @Nested
    @RequireJdk(Integer.MAX_VALUE)
    public class ClassLevelSkip {

        @Test
        public void testClassLevelSkip() {
            fail("A class that requires JDK " + Integer.MAX_VALUE + " must be skipped.");
        }
    }
}
