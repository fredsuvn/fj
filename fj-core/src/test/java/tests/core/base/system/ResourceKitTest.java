package tests.core.base.system;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.system.ResourceKit;
import space.sunqian.fj.io.IOKit;

import java.io.InputStream;
import java.net.URL;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ResourceKitTest {

    @ParameterizedTest
    @MethodSource("resources")
    public void testFindResource(String path, String expected) throws Exception {
        URL resource = ResourceKit.findResource(path);
        if (expected == null) {
            assertNull(resource);
            return;
        }
        try (InputStream in = resource.openStream()) {
            assertEquals(expected, IOKit.string(in));
        }
    }

    @ParameterizedTest
    @MethodSource("resources")
    public void testFindStream(String path, String expected) throws Exception {
        try (InputStream in = ResourceKit.findStream(path)) {
            if (expected == null) {
                assertNull(in);
                return;
            }
            assertEquals(expected, IOKit.string(in));
        }
    }

    @ParameterizedTest
    @MethodSource("resources")
    public void testFindResources(String path, String expected) throws Exception {
        Set<URL> resources = ResourceKit.findResources(path);
        if (expected == null) {
            assertTrue(resources.isEmpty());
            return;
        }
        assertEquals(1, resources.size());
        try (InputStream in = resources.iterator().next().openStream()) {
            assertEquals(expected, IOKit.string(in));
        }
    }

    private static Stream<Arguments> resources() {
        return Stream.of(
            Arguments.of("res/res1.txt", "res1"),
            Arguments.of("res/res2.txt", "res2"),
            Arguments.of("res/res11.txt", null)
        );
    }
}
