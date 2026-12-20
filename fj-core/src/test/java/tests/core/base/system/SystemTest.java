package tests.core.base.system;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.opentest4j.AssertionFailedError;
import space.sunqian.fj.base.system.SystemKeys;
import space.sunqian.fj.base.system.SystemKit;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static internal.test.FjTester.printFor;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SystemTest {

    @ParameterizedTest
    @MethodSource("systemKeys")
    public void testSystemKeyGetters(String key, Method getter) throws Exception {
        Object actual = getter.invoke(null);
        assertEquals(System.getProperty(key), actual);
        printFor(key, actual);
    }

    private static Stream<Arguments> systemKeys() {
        return Stream.of(SystemKeys.class.getFields())
            .map(keyField -> {
                try {
                    String key = (String) keyField.get(null);
                    String getterName = generateGetterName(keyField.getName());
                    Method getter = SystemKit.class.getMethod(getterName);
                    return Arguments.of(key, getter);
                } catch (Exception e) {
                    throw new AssertionFailedError(e.getMessage(), e);
                }
            });
    }

    @Test
    public void testGetProperties() {
        {
            // the returned map equals the current system properties
            assertEquals(System.getProperties(), SystemKit.getProperties());
        }
        {
            // the returned map is unmodifiable
            assertThrows(
                UnsupportedOperationException.class,
                () -> SystemKit.getProperties().put("system.test.key", "value")
            );
        }
        {
            // the returned map is a snapshot isolated from later property changes
            String key = "fj.test.snapshot.key";
            String previous = System.getProperty(key);
            try {
                System.clearProperty(key);
                Map<String, String> snapshot = SystemKit.getProperties();
                System.setProperty(key, "value");
                assertNull(snapshot.get(key));
            } finally {
                if (previous == null) {
                    System.clearProperty(key);
                } else {
                    System.setProperty(key, previous);
                }
            }
        }
    }

    private static String generateGetterName(String fieldName) {
        return "get" + Arrays.stream(fieldName.split("_"))
            .map(w -> {
                if (w.equals("IO")) {
                    return w;
                }
                return w.charAt(0) + w.substring(1).toLowerCase();
            })
            .collect(Collectors.joining(""));
    }
}
