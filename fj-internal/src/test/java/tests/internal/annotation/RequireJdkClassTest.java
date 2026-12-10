package tests.internal.annotation;

import internal.annotation.RequireJdk;
import internal.annotation.RequireJdkCondition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@RequireJdk("1")
public class RequireJdkClassTest {

    @Test
    public void testClassRequirement() {
        assertTrue(RequireJdkCondition.isSupported(RequireJdkCondition.currentVersion(), "1"));
    }
}
