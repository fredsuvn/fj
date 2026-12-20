package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.lang.CodingKit;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class CodingTest {

    @ParameterizedTest
    @MethodSource("nullTargetValues")
    public void testIfAddNullTarget(Object value, Object expected) {
        assertEquals(expected, CodingKit.ifAdd(null, value));
    }

    private static Stream<Arguments> nullTargetValues() {
        return Stream.of(
            Arguments.of((Object) null, (Object) null),
            Arguments.of("111", "111")
        );
    }

    @Test
    public void testIfAddNullValue() {
        assertEquals("222", CodingKit.ifAdd("222", null));
    }

    @Test
    public void testIfAddNonNullValues() {
        assertEquals(Arrays.asList("111", "222"), CodingKit.ifAdd("111", "222"));
    }

    @Test
    public void testIfAddAccumulates() {
        Object target = null;
        target = CodingKit.ifAdd(target, "111");
        target = CodingKit.ifAdd(target, "222");
        Object result = CodingKit.ifAdd(target, null);
        assertSame(target, result);
        result = CodingKit.ifAdd(target, "333");
        assertSame(target, result);
        assertEquals(Arrays.asList("111", "222", "333"), target);
    }

    @Test
    public void testIfAddNullValues() {
        Object target = null;
        target = CodingKit.ifAdd(target, null);
        target = CodingKit.ifAdd(target, null);
        assertNull(target);
    }

    @ParameterizedTest
    @MethodSource("mergeInputs")
    public void testIfMerge(Object input, List<String> expectedCollection, String expectedResult) {
        String actual = CodingKit.ifMerge(input, (Collection<String> collection) -> {
            assertEquals(expectedCollection, collection);
            return expectedResult;
        });
        assertEquals(expectedResult, actual);
    }

    private static Stream<Arguments> mergeInputs() {
        List<String> empty = Collections.emptyList();
        List<String> single = Collections.singletonList("111");
        List<String> multiple = Arrays.asList("111", "222");
        return Stream.of(
            Arguments.of((Object) null, empty, "666"),
            Arguments.of("111", single, "111"),
            Arguments.of(multiple, multiple, "111222")
        );
    }
}
