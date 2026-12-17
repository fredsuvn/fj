package tests.core.base;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.FjLoader;
import space.sunqian.fj.base.exception.UnknownTypeException;
import space.sunqian.fj.base.system.JvmKit;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FjLoaderTest {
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

    @Test
    public void testSelectVersion() {
        {
            // no version listed: the unsuffixed implementation
            assertEquals(8, FjLoader.selectVersion(17));
        }
        {
            // version 8 is not listed, it is the unsuffixed implementation
            assertEquals(8, FjLoader.selectVersion(17, 8));
        }
        {
            // the running JVM cannot run the listed version
            assertEquals(8, FjLoader.selectVersion(8, 9));
            assertEquals(8, FjLoader.selectVersion(10, 11));
            assertEquals(8, FjLoader.selectVersion(15, 16));
        }
        {
            // the running JVM can run the listed version
            assertEquals(9, FjLoader.selectVersion(9, 9));
            assertEquals(11, FjLoader.selectVersion(11, 11));
            assertEquals(17, FjLoader.selectVersion(17, 17));
            assertEquals(17, FjLoader.selectVersion(25, 17));
        }
        {
            // the highest runnable version wins
            assertEquals(9, FjLoader.selectVersion(11, 9, 12, 17));
            assertEquals(12, FjLoader.selectVersion(16, 9, 17, 12));
            assertEquals(17, FjLoader.selectVersion(21, 9, 12, 17));
            assertEquals(12, FjLoader.selectVersion(21, 12, 9));
        }
    }

    private void testLoadImplByJvmForJ8() {
        // Test XService for J8
        XService service8 = FjLoader.loadImplByJvm(XService.class, 8);
        assertEquals("XService.J8", service8.doSomething());
        XService service9 = FjLoader.loadImplByJvm(XService.class, 9);
        assertEquals("XService.J8", service9.doSomething());
        XService service17 = FjLoader.loadImplByJvm(XService.class, 17);
        assertEquals("XService.J8", service17.doSomething());
        XService service9And17 = FjLoader.loadImplByJvm(XService.class, 9, 17);
        assertEquals("XService.J8", service9And17.doSomething());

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
        XService service9And17 = FjLoader.loadImplByJvm(XService.class, 9, 17);
        assertEquals("XService.J17", service9And17.doSomething());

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

    @Test
    public void testLoadImplWithInvalidImplementation() {
        // the implementation class is not an enum with an INST constant
        assertThrows(UnknownTypeException.class, () -> FjLoader.loadImplByJvm(ZService.class));
        // the implementation does not implement the service
        assertThrows(UnknownTypeException.class, () -> FjLoader.loadImplByJvm(WService.class));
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

    private interface ZService {
        String doSomething();
    }

    private static class ZServiceImpl implements ZService {

        @Override
        public String doSomething() {
            return "ZService";
        }
    }

    private interface WService {
        String doSomething();
    }

    private enum WServiceImpl {
        INST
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
    public void testSupplyByDependentWithFailingSupplier() {
        // the supplier fails although the dependent class exists
        assertNull(FjLoader.supplyByDependent(() -> {
            throw new IllegalStateException("failure");
        }, "java.lang.String"));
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
