package tests.internal.annotation;

import internal.annotation.RequireJdk;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.fail;

@RequireJdk("999")
public class RequireJdkDisabledTest {

    @Test
    public void testDisabled() {
        fail("A test that requires JDK 999 must be skipped.");
    }
}
