package tests.core.base;

import internal.annotations.J17Also;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.FjLoader;
import space.sunqian.fj.base.exception.UnknownTypeException;
import space.sunqian.fj.base.system.JvmKit;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FjLoaderTest {

    @J17Also
    @Test
    public void testLoadImplByJvm() {
        int jvmVersion = JvmKit.javaMajorVersion();
        if (jvmVersion <= 8) {
            testLoadImplByJvmForJ8();
        } else {
            testLoadImplByJvmForJ9Plus();
        }
        testLoadImplByJvmWithUnknownService();
    }

    private void testLoadImplByJvmForJ8() {
        // Test XService for J8
        XService service8 = FjLoader.loadImplByJvm(XService.class, 8);
        assertEquals("XService.J8", service8.doSomething());
        XService service9 = FjLoader.loadImplByJvm(XService.class, 9);
        assertEquals("XService.J8", service9.doSomething());
        XService service17 = FjLoader.loadImplByJvm(XService.class, 17);
        assertEquals("XService.J8", service17.doSomething());

        // Test YService for J8
        YService yService8 = FjLoader.loadImplByJvm(YService.class, 8);
        assertEquals("YService.J8", yService8.doSomething());
        YService yService9 = FjLoader.loadImplByJvm(YService.class, 9);
        assertEquals("YService.J8", yService9.doSomething());
        YService yService17 = FjLoader.loadImplByJvm(YService.class, 17);
        assertEquals("YService.J8", yService17.doSomething());
    }

    private void testLoadImplByJvmForJ9Plus() {
        // Test XService for J9+
        XService service8 = FjLoader.loadImplByJvm(XService.class, 8);
        assertEquals("XService.J8", service8.doSomething());
        XService service17 = FjLoader.loadImplByJvm(XService.class, 17);
        assertEquals("XService.J17", service17.doSomething());

        // Test YService for J9+
        YService yService8 = FjLoader.loadImplByJvm(YService.class, 8);
        assertEquals("YService.J8", yService8.doSomething());
        YService yService9 = FjLoader.loadImplByJvm(YService.class, 9);
        assertEquals("YService.J8", yService9.doSomething());
        YService yService17 = FjLoader.loadImplByJvm(YService.class, 17);
        assertEquals("YService.J8", yService17.doSomething());
    }

    private void testLoadImplByJvmWithUnknownService() {
        assertThrows(UnknownTypeException.class, () -> FjLoader.loadImplByJvm(XXService.class, 8));
    }

    private interface XService {
        String doSomething();
    }

    private enum XServiceImpl implements XService {
        INST;

        @Override
        public String doSomething() {
            System.out.println("current jvm: " + JvmKit.javaMajorVersion());
            return "XService.J8";
        }
    }

    private enum XServiceImplByJ17 implements XService {
        INST;

        @Override
        public String doSomething() {
            System.out.println("current jvm: " + JvmKit.javaMajorVersion());
            return "XService.J17";
        }
    }

    private interface YService {
        String doSomething();
    }

    private enum YServiceImpl implements YService {
        INST;

        @Override
        public String doSomething() {
            System.out.println("current jvm: " + JvmKit.javaMajorVersion());
            return "YService.J8";
        }
    }

    private interface XXService {
        String doSomething();
    }

    @Test
    public void testLoadClassByDependent() {
        testLoadClassByDependentWithExistingClass();
        testLoadClassByDependentWithNonExistingClass();
    }

    private void testLoadClassByDependentWithExistingClass() {
        assertEquals(
            String.class,
            FjLoader.loadClassByDependent("java.lang.String", "java.lang.String")
        );
    }

    private void testLoadClassByDependentWithNonExistingClass() {
        assertNull(FjLoader.loadClassByDependent("java.lang.String", "666"));
    }

    @Test
    public void testLoadInstanceByDependent() {
        testLoadInstanceByDependentWithExistingClass();
        testLoadInstanceByDependentWithNonExistingClass();
    }

    private void testLoadInstanceByDependentWithExistingClass() {
        assertEquals(
            String.class,
            FjLoader.supplyByDependent(() -> String.class, "java.lang.String")
        );
    }

    private void testLoadInstanceByDependentWithNonExistingClass() {
        assertNull(FjLoader.supplyByDependent(() -> "java.lang.String", "666"));
    }

    @Test
    public void testLoadInstances() {
        assertEquals(
            Arrays.asList("", "123"),
            FjLoader.loadInstances(String.class, null, NoLoad.class, "123")
        );
    }

    private static class NoLoad {
        private NoLoad() {
        }
    }
}
