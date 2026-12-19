package tests.core.base;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.FjLoader;
import space.sunqian.fj.base.exception.UnknownTypeException;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FjLoaderTest {

    @Test
    public void testLoadImplBase() {
        assertEquals("XService.J8", FjLoader.loadImpl(XService.class).doSomething());
        assertEquals("XService.J8", FjLoader.loadImpl(XService.class, 8).doSomething());
    }

    @Test
    public void testLoadImplRejectsInvalidImplementation() {
        {
            // no implementation class exists
            assertThrows(UnknownTypeException.class, () -> FjLoader.loadImpl(XXService.class, 8));
        }
        {
            // the implementation class is not an enum with an INST constant
            assertThrows(UnknownTypeException.class, () -> FjLoader.loadImpl(ZService.class));
        }
        {
            // the implementation does not implement the service
            assertThrows(UnknownTypeException.class, () -> FjLoader.loadImpl(WService.class));
        }
    }

    @Test
    public void testTryLoadClassWithDependency() {
        assertEquals(String.class, FjLoader.tryLoadClass("java.lang.String", "java.lang.String"));
        assertNull(FjLoader.tryLoadClass("java.lang.String", "666"));
        assertNull(FjLoader.tryLoadClass("does.not.Exist", "java.lang.String"));
    }

    @Test
    public void testTryLoadClassForJdk() {
        assertEquals(String.class, FjLoader.tryLoadClass("java.lang.String", 8));
        assertNull(FjLoader.tryLoadClass("java.lang.String", 18));
        assertNull(FjLoader.tryLoadClass("does.not.Exist", 8));
    }

    @Test
    public void testLoadInstances() {
        assertEquals(
            Arrays.asList("", "123"),
            FjLoader.loadInstances(String.class, null, NoLoad.class, "123")
        );
    }

    private interface XService {
        String doSomething();
    }

    private enum XServiceImpl implements XService {
        INST;

        @Override
        public String doSomething() {
            return "XService.J8";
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

    private static class NoLoad {
        private NoLoad() {
        }
    }
}
