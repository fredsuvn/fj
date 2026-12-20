package tests.core.base;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.FjLoader;
import space.sunqian.fj.base.exception.UnknownTypeException;
import space.sunqian.fj.base.system.JvmKit;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FjLoaderTest {

    @ParameterizedTest
    @MethodSource("baseVersions")
    public void testLoadImplBase(int[] versions, String expected) {
        assertEquals(expected, FjLoader.loadImpl(XService.class, versions).doSomething());
    }

    private static Stream<Arguments> baseVersions() {
        return Stream.of(
            Arguments.of(new int[]{}, "XService.J8"),
            Arguments.of(new int[]{8}, "XService.J8")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidImplementations")
    public void testLoadImplRejectsInvalidImplementation(Executable load) {
        assertThrows(UnknownTypeException.class, load);
    }

    private static Stream<Executable> invalidImplementations() {
        return Stream.of(
            // no implementation class exists
            () -> FjLoader.loadImpl(XXService.class, 8),
            // the implementation class is not an enum with an INST constant
            () -> FjLoader.loadImpl(ZService.class),
            // the implementation does not implement the service
            () -> FjLoader.loadImpl(WService.class)
        );
    }

    @ParameterizedTest
    @MethodSource("dependencyLoads")
    public void testTryLoadClassWithDependency(
        String className, String dependencyClassName, Class<?> expected
    ) {
        assertEquals(expected, FjLoader.tryLoadClass(className, dependencyClassName));
    }

    private static Stream<Arguments> dependencyLoads() {
        return Stream.of(
            Arguments.of("java.lang.String", "java.lang.String", String.class),
            Arguments.of("java.lang.String", "666", (Class<?>) null),
            Arguments.of("does.not.Exist", "java.lang.String", (Class<?>) null)
        );
    }

    @ParameterizedTest
    @MethodSource("jdkLoads")
    public void testTryLoadClassForJdk(
        String className, int minimumJdkVersion, Class<?> expected
    ) {
        assertEquals(expected, FjLoader.tryLoadClass(className, minimumJdkVersion));
    }

    private static Stream<Arguments> jdkLoads() {
        return Stream.of(
            Arguments.of("java.lang.String", 8, String.class),
            Arguments.of("java.lang.String", JvmKit.javaMajorVersion() + 1, (Class<?>) null),
            Arguments.of("does.not.Exist", 8, (Class<?>) null)
        );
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
