package tests.core.collect;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.collect.ArrayOps;

import java.lang.reflect.Array;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ArrayOpsTest {

    @ParameterizedTest
    @MethodSource("arrayCases")
    public void testGet(Object array, Object initial, Object newValue) {
        ArrayOps ops = ArrayOps.of(array.getClass());
        assertEquals(initial, ops.get(array, 0));
    }

    @ParameterizedTest
    @MethodSource("arrayCases")
    public void testSet(Object array, Object initial, Object newValue) {
        ArrayOps ops = ArrayOps.of(array.getClass());
        ops.set(array, 0, newValue);
        assertEquals(newValue, Array.get(array, 0));
    }

    @ParameterizedTest
    @MethodSource("lengthCases")
    public void testLength(Object array, int expected) {
        ArrayOps ops = ArrayOps.of(array.getClass());
        assertEquals(expected, ops.length(array));
    }

    @ParameterizedTest
    @MethodSource("outOfBoundsCases")
    public void testGetRejectsOutOfBounds(Object array, int index) {
        ArrayOps ops = ArrayOps.of(array.getClass());
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ops.get(array, index));
    }

    @ParameterizedTest
    @MethodSource("outOfBoundsCases")
    public void testSetRejectsOutOfBounds(Object array, int index) {
        ArrayOps ops = ArrayOps.of(array.getClass());
        Object value = Array.get(array, 0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ops.set(array, index, value));
    }

    @Test
    public void testRejectsMismatchedArrayType() {
        ArrayOps ops = ArrayOps.of(int[].class);
        long[] array = new long[1];
        assertThrows(ClassCastException.class, () -> ops.length(array));
        assertThrows(ClassCastException.class, () -> ops.get(array, 0));
        assertThrows(ClassCastException.class, () -> ops.set(array, 0, 0L));
    }

    @Test
    public void testSetRejectsIncompatibleValue() {
        assertThrows(ClassCastException.class, () -> ArrayOps.of(int[].class).set(new int[1], 0, "1"));
        assertThrows(ArrayStoreException.class, () -> ArrayOps.of(String[].class).set(new String[1], 0, 1));
    }

    @ParameterizedTest
    @MethodSource("invalidArrayTypes")
    public void testOfRejectsNonArrayType(Class<?> arrayType) {
        assertThrows(IllegalArgumentException.class, () -> ArrayOps.of(arrayType));
    }

    private static Stream<Arguments> arrayCases() {
        return Stream.of(
            Arguments.of(new boolean[]{true}, true, false),
            Arguments.of(new byte[]{6}, (byte) 6, (byte) 9),
            Arguments.of(new short[]{6}, (short) 6, (short) 9),
            Arguments.of(new char[]{'a'}, 'a', 'b'),
            Arguments.of(new int[]{6}, 6, 9),
            Arguments.of(new long[]{6L}, 6L, 9L),
            Arguments.of(new float[]{6.0f}, 6.0f, 9.0f),
            Arguments.of(new double[]{6.0}, 6.0, 9.0),
            Arguments.of(new Object[]{6}, 6, 9),
            Arguments.of(new Object[]{null}, null, null),
            Arguments.of(new String[]{"a"}, "a", "b"),
            Arguments.of(new String[]{null}, null, null)
        );
    }

    private static Stream<Arguments> lengthCases() {
        return Stream.of(
            Arguments.of(new boolean[]{true}, 1),
            Arguments.of(new byte[]{6}, 1),
            Arguments.of(new short[]{6}, 1),
            Arguments.of(new char[]{'a'}, 1),
            Arguments.of(new int[]{6}, 1),
            Arguments.of(new long[]{6L}, 1),
            Arguments.of(new float[]{6.0f}, 1),
            Arguments.of(new double[]{6.0}, 1),
            Arguments.of(new Object[]{6}, 1),
            Arguments.of(new String[]{"a"}, 1),
            Arguments.of(new int[0], 0),
            Arguments.of(new Object[0], 0)
        );
    }

    private static Stream<Arguments> outOfBoundsCases() {
        return Stream.of(
            Arguments.of(new boolean[]{true}, -1),
            Arguments.of(new boolean[]{true}, 1),
            Arguments.of(new byte[]{6}, -1),
            Arguments.of(new byte[]{6}, 1),
            Arguments.of(new short[]{6}, -1),
            Arguments.of(new short[]{6}, 1),
            Arguments.of(new char[]{'a'}, -1),
            Arguments.of(new char[]{'a'}, 1),
            Arguments.of(new int[]{6}, -1),
            Arguments.of(new int[]{6}, 1),
            Arguments.of(new long[]{6L}, -1),
            Arguments.of(new long[]{6L}, 1),
            Arguments.of(new float[]{6.0f}, -1),
            Arguments.of(new float[]{6.0f}, 1),
            Arguments.of(new double[]{6.0}, -1),
            Arguments.of(new double[]{6.0}, 1),
            Arguments.of(new Object[]{6}, -1),
            Arguments.of(new Object[]{6}, 1),
            Arguments.of(new String[]{"a"}, -1),
            Arguments.of(new String[]{"a"}, 1)
        );
    }

    private static Stream<Class<?>> invalidArrayTypes() {
        return Stream.of(String.class, int.class);
    }
}
