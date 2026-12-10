package tests.internal.annotation;

import internal.annotation.RequireJdk;
import internal.annotation.RequireJdkCondition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RequireJdkTest {

    @Test
    public void testIsSupported() {
        assertTrue(RequireJdkCondition.isSupported(17, "17"));
        assertTrue(RequireJdkCondition.isSupported(25, "17"));
        assertFalse(RequireJdkCondition.isSupported(8, "17"));
        assertThrows(NumberFormatException.class, () -> RequireJdkCondition.isSupported(17, "abc"));
    }

    @RequireJdk("1")
    @Test
    public void testMethodRequirement() {
        assertTrue(RequireJdkCondition.isSupported(RequireJdkCondition.currentVersion(), "1"));
    }
}
