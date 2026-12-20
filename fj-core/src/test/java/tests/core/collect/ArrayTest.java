package tests.core.collect;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.collect.ArrayKit;

import java.lang.reflect.Array;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ArrayTest {

    private interface EmptyChecker {
        boolean check(Object array);
    }

    private interface Filler {
        Object fill(Object array, Object value);
    }

    private interface Getter {
        Object get(Object array, int index, Object defaultValue);
    }

    private interface ValueSearcher {
        int search(Object array, Object value);
    }

    private interface PredicateSearcher {
        int search(Object array);
    }

    private interface ListFactory {
        List<?> create(Object array);
    }

    @ParameterizedTest
    @MethodSource("emptyCases")
    public void testIsEmpty(EmptyChecker checker, Object array, boolean expected) {
        assertEquals(expected, checker.check(array));
    }

    @ParameterizedTest
    @MethodSource("getCases")
    public void testGet(Getter getter, Object array, int index, Object defaultValue, Object expected) {
        assertEquals(expected, getter.get(array, index, defaultValue));
    }

    @ParameterizedTest
    @MethodSource("indexOfValueCases")
    public void testIndexOfValue(ValueSearcher searcher, Object array, Object value, int expected) {
        assertEquals(expected, searcher.search(array, value));
    }

    @ParameterizedTest
    @MethodSource("indexOfPredicateCases")
    public void testIndexOfPredicate(PredicateSearcher searcher, Object array, int expected) {
        assertEquals(expected, searcher.search(array));
    }

    @ParameterizedTest
    @MethodSource("lastIndexOfValueCases")
    public void testLastIndexOfValue(ValueSearcher searcher, Object array, Object value, int expected) {
        assertEquals(expected, searcher.search(array, value));
    }

    @ParameterizedTest
    @MethodSource("lastIndexOfPredicateCases")
    public void testLastIndexOfPredicate(PredicateSearcher searcher, Object array, int expected) {
        assertEquals(expected, searcher.search(array));
    }

    @ParameterizedTest
    @MethodSource("unmodifiableListCases")
    public void testUnmodifiableList(ListFactory factory, Object array, Object expected, Object newValue) {
        List<?> list = factory.create(array);
        assertEquals(5, list.size());
        assertEquals(expected, list.get(2));
        assertThrows(UnsupportedOperationException.class, list::clear);
        Array.set(array, 2, newValue);
        assertEquals(newValue, list.get(2));
    }

    @ParameterizedTest
    @MethodSource("unmodifiableListEmptyCases")
    public void testUnmodifiableListEmpty(ListFactory factory, Object array) {
        List<?> list = factory.create(array);
        assertTrue(list.isEmpty());
        assertEquals(Collections.emptyList(), list);
    }

    @ParameterizedTest
    @MethodSource("asListCases")
    public void testAsList(ListFactory factory, Object array, Object expected, Object newValue) {
        List<?> list = factory.create(array);
        assertEquals(5, list.size());
        assertEquals(expected, list.get(2));
        Object old = set(list, 2, newValue);
        assertEquals(expected, old);
        assertEquals(newValue, list.get(2));
        assertEquals(newValue, Array.get(array, 2));
        Array.set(array, 2, expected);
        assertEquals(expected, list.get(2));
    }

    @ParameterizedTest
    @MethodSource("asListCases")
    public void testAsListIsFixedSize(ListFactory factory, Object array, Object expected, Object newValue) {
        List<?> list = factory.create(array);
        assertThrows(UnsupportedOperationException.class, list::clear);
    }

    @ParameterizedTest
    @MethodSource("asListEmptyCases")
    public void testAsListEmpty(ListFactory factory, Object array) {
        List<?> list = factory.create(array);
        assertTrue(list.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("mapIntoDestCases")
    public void testMapIntoDestSameLength(
        Character[] source, Function<Character, Integer> mapper, Integer[] expected
    ) {
        Integer[] dest = new Integer[source.length];
        Integer[] result = ArrayKit.map(source, dest, mapper);
        assertSame(dest, result);
        assertArrayEquals(expected, dest);
    }

    @Test
    public void testMapIntoDestDifferentLength() {
        Character[] source = {'a', 'b', null, 'c'};
        Integer[] dest = new Integer[0];
        Integer[] result = ArrayKit.map(source, dest, c -> c == null ? null : (int) c);
        assertNotSame(dest, result);
        assertArrayEquals(new Integer[]{97, 98, null, 99}, result);
        assertEquals(0, dest.length);
    }

    @Test
    public void testMapIntoDestFailureLeavesPartialResult() {
        Integer[] source = {1, 2, 3};
        Integer[] dest = {0, 0, 0};
        assertThrows(IllegalStateException.class, () -> ArrayKit.map(source, dest, i -> {
            if (i == 2) {
                throw new IllegalStateException();
            }
            return i * 10;
        }));
        assertArrayEquals(new Integer[]{10, 0, 0}, dest);
    }

    @ParameterizedTest
    @MethodSource("mapCases")
    public void testMapCreatesArray(
        Object[] source, Function<Object, Object> mapper, Object[] expected, Class<?> expectedType
    ) {
        Object[] result = ArrayKit.map(source, mapper);
        assertEquals(expectedType, result.getClass());
        assertArrayEquals(expected, result);
    }

    @Test
    public void testMapCallsMapperOncePerElement() {
        Character[] source = {'a', 'b', null, 'c'};
        int[] calls = {0};
        ArrayKit.map(source, c -> {
            calls[0]++;
            return c;
        });
        assertEquals(source.length, calls[0]);
    }

    @ParameterizedTest
    @MethodSource("mapUnresolvableCases")
    public void testMapRejectsUnresolvableType(Character[] source) {
        assertThrows(UnsupportedOperationException.class, () -> ArrayKit.map(source, c -> (Integer) null));
    }

    @Test
    public void testMapRejectsIncompatibleResults() {
        Object[] source = {"a", 1};
        assertThrows(ArrayStoreException.class, () -> ArrayKit.map(source, x -> x));
    }

    @Test
    public void testArray() {
        Integer[] array = {1, 2, 3};
        assertSame(ArrayKit.array(array), array);
    }

    @ParameterizedTest
    @MethodSource("fillCases")
    public void testFill(Filler filler, Object array, Object value, Object expected) {
        Object result = filler.fill(array, value);
        assertSame(array, result);
        for (int i = 0; i < Array.getLength(array); i++) {
            assertEquals(expected, Array.get(array, i));
        }
    }

    @ParameterizedTest
    @MethodSource("newArrayCases")
    public void testNewArray(Class<?> componentType, int length, Class<?> expectedType) {
        Object array = ArrayKit.newArray(componentType, length);
        assertEquals(expectedType, array.getClass());
        assertEquals(length, Array.getLength(array));
    }

    @ParameterizedTest
    @MethodSource("invalidNewArrayCases")
    public void testNewArrayRejectsInvalidArguments(
        Class<?> componentType, int length, Class<? extends RuntimeException> expected
    ) {
        assertThrows(expected, () -> ArrayKit.newArray(componentType, length));
    }

    @SuppressWarnings("unchecked")
    private static Object set(List<?> list, int index, Object value) {
        // The backing array fixes the element type, so the cast is safe in this test.
        return ((List<Object>) list).set(index, value);
    }

    private static Stream<Arguments> emptyCases() {
        return Stream.of(
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((Object[]) array), null, true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((Object[]) array), new Object[0], true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((Object[]) array), new Object[]{1}, false),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((boolean[]) array), null, true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((boolean[]) array), new boolean[0], true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((boolean[]) array), new boolean[]{true}, false),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((byte[]) array), null, true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((byte[]) array), new byte[0], true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((byte[]) array), new byte[]{1}, false),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((short[]) array), null, true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((short[]) array), new short[0], true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((short[]) array), new short[]{1}, false),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((char[]) array), null, true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((char[]) array), new char[0], true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((char[]) array), new char[]{'a'}, false),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((int[]) array), null, true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((int[]) array), new int[0], true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((int[]) array), new int[]{1}, false),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((long[]) array), null, true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((long[]) array), new long[0], true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((long[]) array), new long[]{1L}, false),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((float[]) array), null, true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((float[]) array), new float[0], true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((float[]) array), new float[]{1.0f}, false),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((double[]) array), null, true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((double[]) array), new double[0], true),
            Arguments.of((EmptyChecker) array -> ArrayKit.isEmpty((double[]) array), new double[]{1.0}, false)
        );
    }

    private static Stream<Arguments> getCases() {
        Integer[] objArray = {1, 2, 3, 4, 5};
        int[] intArray = {1, 2, 3, 4, 5};
        long[] longArray = {10L, 20L, 30L, 40L, 50L};
        float[] floatArray = {1.5f, 2.5f, 3.5f, 4.5f, 5.5f};
        double[] doubleArray = {1.5, 2.5, 3.5, 4.5, 5.5};
        boolean[] booleanArray = {true, false, true, false, true};
        byte[] byteArray = {1, 2, 3, 4, 5};
        short[] shortArray = {100, 200, 300, 400, 500};
        char[] charArray = {'a', 'b', 'c', 'd', 'e'};
        return Stream.of(
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((Integer[]) a, i, (Integer) d), objArray, 2, 0, 3),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((Integer[]) a, i, (Integer) d), objArray, -1, 9, 9),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((Integer[]) a, i, (Integer) d), objArray, 5, 9, 9),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((Integer[]) a, i, (Integer) d), null, 0, 9, 9),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((Integer[]) a, i, (Integer) d),
                new Integer[]{null}, 0, 9, 9),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((int[]) a, i, (Integer) d), intArray, 2, 0, 3),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((int[]) a, i, (Integer) d), intArray, -1, 0, 0),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((int[]) a, i, (Integer) d), intArray, 5, 0, 0),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((int[]) a, i, (Integer) d), null, 0, 9, 9),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((long[]) a, i, (Long) d), longArray, 1, 0L, 20L),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((long[]) a, i, (Long) d), longArray, -1, 0L, 0L),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((long[]) a, i, (Long) d), longArray, 5, 0L, 0L),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((long[]) a, i, (Long) d), null, 0, 9L, 9L),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((float[]) a, i, (Float) d), floatArray, 3, 0.0f, 4.5f),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((float[]) a, i, (Float) d), floatArray, -1, 0.0f, 0.0f),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((float[]) a, i, (Float) d), floatArray, 5, 0.0f, 0.0f),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((float[]) a, i, (Float) d), null, 0, 9.0f, 9.0f),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((double[]) a, i, (Double) d), doubleArray, 2, 0.0, 3.5),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((double[]) a, i, (Double) d), doubleArray, -1, 0.0, 0.0),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((double[]) a, i, (Double) d), doubleArray, 5, 0.0, 0.0),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((double[]) a, i, (Double) d), null, 0, 9.0, 9.0),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((boolean[]) a, i, (Boolean) d),
                booleanArray, 0, false, true),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((boolean[]) a, i, (Boolean) d),
                booleanArray, 1, true, false),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((boolean[]) a, i, (Boolean) d),
                booleanArray, -1, false, false),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((boolean[]) a, i, (Boolean) d),
                booleanArray, 5, false, false),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((boolean[]) a, i, (Boolean) d), null, 0, true, true),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((byte[]) a, i, (Byte) d), byteArray, 4, (byte) 0, (byte) 5),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((byte[]) a, i, (Byte) d),
                byteArray, -1, (byte) 0, (byte) 0),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((byte[]) a, i, (Byte) d), byteArray, 5, (byte) 0, (byte) 0),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((byte[]) a, i, (Byte) d), null, 0, (byte) 9, (byte) 9),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((short[]) a, i, (Short) d),
                shortArray, 0, (short) 0, (short) 100),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((short[]) a, i, (Short) d),
                shortArray, -1, (short) 0, (short) 0),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((short[]) a, i, (Short) d),
                shortArray, 5, (short) 0, (short) 0),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((short[]) a, i, (Short) d),
                null, 0, (short) 9, (short) 9),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((char[]) a, i, (Character) d),
                charArray, 3, 'x', 'd'),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((char[]) a, i, (Character) d),
                charArray, -1, 'x', 'x'),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((char[]) a, i, (Character) d),
                charArray, 5, 'x', 'x'),
            Arguments.of((Getter) (a, i, d) -> ArrayKit.get((char[]) a, i, (Character) d), null, 0, '9', '9')
        );
    }

    private static Stream<Arguments> indexOfValueCases() {
        Integer[] objArray = {1, 2, 3, 4, 5, 3, 2, 1};
        int[] intArray = {1, 2, 3, 4, 5, 3, 2, 1};
        long[] longArray = {10L, 20L, 30L, 40L, 50L, 30L, 20L, 10L};
        float[] floatArray = {1.5f, 2.5f, 3.5f, 4.5f, 5.5f, 3.5f, 2.5f, 1.5f};
        double[] doubleArray = {1.5, 2.5, 3.5, 4.5, 5.5, 3.5, 2.5, 1.5};
        boolean[] booleanArray = {true, false, true, false, true, true, false, true};
        byte[] byteArray = {1, 2, 3, 4, 5, 3, 2, 1};
        short[] shortArray = {100, 200, 300, 400, 500, 300, 200, 100};
        char[] charArray = {'a', 'b', 'c', 'd', 'e', 'c', 'b', 'a'};
        return Stream.of(
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((Integer[]) a, (Integer) v), objArray, 3, 2),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((Integer[]) a, (Integer) v), objArray, 6, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((Integer[]) a, (Integer) v), objArray, 1, 0),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((int[]) a, (Integer) v), intArray, 3, 2),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((int[]) a, (Integer) v), intArray, 6, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((int[]) a, (Integer) v), intArray, 1, 0),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((long[]) a, (Long) v), longArray, 30L, 2),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((long[]) a, (Long) v), longArray, 60L, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((long[]) a, (Long) v), longArray, 10L, 0),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((float[]) a, (Float) v),
                floatArray, 3.5f, 2),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((float[]) a, (Float) v),
                floatArray, 6.5f, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((float[]) a, (Float) v),
                floatArray, 1.5f, 0),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((double[]) a, (Double) v),
                doubleArray, 3.5, 2),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((double[]) a, (Double) v),
                doubleArray, 6.5, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((double[]) a, (Double) v),
                doubleArray, 1.5, 0),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((boolean[]) a, (Boolean) v),
                booleanArray, true, 0),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((boolean[]) a, (Boolean) v),
                booleanArray, false, 1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((boolean[]) a, (Boolean) v),
                new boolean[]{false}, true, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((byte[]) a, (Byte) v), byteArray, (byte) 3, 2),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((byte[]) a, (Byte) v), byteArray, (byte) 6, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((byte[]) a, (Byte) v), byteArray, (byte) 1, 0),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((short[]) a, (Short) v),
                shortArray, (short) 300, 2),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((short[]) a, (Short) v),
                shortArray, (short) 600, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((short[]) a, (Short) v),
                shortArray, (short) 100, 0),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((char[]) a, (Character) v),
                charArray, 'c', 2),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((char[]) a, (Character) v),
                charArray, 'f', -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.indexOf((char[]) a, (Character) v),
                charArray, 'a', 0)
        );
    }

    private static Stream<Arguments> lastIndexOfValueCases() {
        Integer[] objArray = {1, 2, 3, 4, 5, 3, 2, 1};
        int[] intArray = {1, 2, 3, 4, 5, 3, 2, 1};
        long[] longArray = {10L, 20L, 30L, 40L, 50L, 30L, 20L, 10L};
        float[] floatArray = {1.5f, 2.5f, 3.5f, 4.5f, 5.5f, 3.5f, 2.5f, 1.5f};
        double[] doubleArray = {1.5, 2.5, 3.5, 4.5, 5.5, 3.5, 2.5, 1.5};
        boolean[] booleanArray = {true, false, true, false, true, true, false, true};
        byte[] byteArray = {1, 2, 3, 4, 5, 3, 2, 1};
        short[] shortArray = {100, 200, 300, 400, 500, 300, 200, 100};
        char[] charArray = {'a', 'b', 'c', 'd', 'e', 'c', 'b', 'a'};
        return Stream.of(
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((Integer[]) a, (Integer) v),
                objArray, 3, 5),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((Integer[]) a, (Integer) v),
                objArray, 6, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((Integer[]) a, (Integer) v),
                objArray, 1, 7),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((int[]) a, (Integer) v), intArray, 3, 5),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((int[]) a, (Integer) v), intArray, 6, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((int[]) a, (Integer) v), intArray, 1, 7),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((long[]) a, (Long) v),
                longArray, 30L, 5),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((long[]) a, (Long) v),
                longArray, 60L, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((long[]) a, (Long) v),
                longArray, 10L, 7),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((float[]) a, (Float) v),
                floatArray, 3.5f, 5),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((float[]) a, (Float) v),
                floatArray, 6.5f, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((float[]) a, (Float) v),
                floatArray, 1.5f, 7),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((double[]) a, (Double) v),
                doubleArray, 3.5, 5),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((double[]) a, (Double) v),
                doubleArray, 6.5, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((double[]) a, (Double) v),
                doubleArray, 1.5, 7),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((boolean[]) a, (Boolean) v),
                booleanArray, true, 7),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((boolean[]) a, (Boolean) v),
                booleanArray, false, 6),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((boolean[]) a, (Boolean) v),
                new boolean[]{false}, true, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((byte[]) a, (Byte) v),
                byteArray, (byte) 3, 5),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((byte[]) a, (Byte) v),
                byteArray, (byte) 6, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((byte[]) a, (Byte) v),
                byteArray, (byte) 1, 7),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((short[]) a, (Short) v),
                shortArray, (short) 300, 5),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((short[]) a, (Short) v),
                shortArray, (short) 600, -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((short[]) a, (Short) v),
                shortArray, (short) 100, 7),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((char[]) a, (Character) v),
                charArray, 'c', 5),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((char[]) a, (Character) v),
                charArray, 'f', -1),
            Arguments.of((ValueSearcher) (a, v) -> ArrayKit.lastIndexOf((char[]) a, (Character) v),
                charArray, 'a', 7)
        );
    }

    private static Stream<Arguments> indexOfPredicateCases() {
        Integer[] objArray = {1, 2, 3, 4, 5, 3, 2, 1};
        int[] intArray = {1, 2, 3, 4, 5, 3, 2, 1};
        long[] longArray = {10L, 20L, 30L, 40L, 50L, 30L, 20L, 10L};
        float[] floatArray = {1.5f, 2.5f, 3.5f, 4.5f, 5.5f, 3.5f, 2.5f, 1.5f};
        double[] doubleArray = {1.5, 2.5, 3.5, 4.5, 5.5, 3.5, 2.5, 1.5};
        boolean[] booleanArray = {true, false, true, false, true, true, false, true};
        byte[] byteArray = {1, 2, 3, 4, 5, 3, 2, 1};
        short[] shortArray = {100, 200, 300, 400, 500, 300, 200, 100};
        char[] charArray = {'a', 'b', 'c', 'd', 'e', 'c', 'b', 'a'};
        return Stream.of(
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((Integer[]) a, (i, t) -> i == 2 && t == 3),
                objArray, 2),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((Integer[]) a, (i, t) -> i == 0 && t == 3),
                objArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((int[]) a, (i, t) -> i == 2 && t == 3),
                intArray, 2),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((int[]) a, (i, t) -> i == 0 && t == 3),
                intArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((long[]) a, (i, t) -> i == 2 && t == 30L),
                longArray, 2),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((long[]) a, (i, t) -> i == 0 && t == 30L),
                longArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((float[]) a, (i, t) -> i == 2 && t == 3.5),
                floatArray, 2),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((float[]) a, (i, t) -> i == 0 && t == 3.5),
                floatArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((double[]) a, (i, t) -> i == 2 && t == 3.5),
                doubleArray, 2),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((double[]) a, (i, t) -> i == 0 && t == 3.5),
                doubleArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((boolean[]) a, (i, t) -> i == 0 && t == 1),
                booleanArray, 0),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((boolean[]) a, (i, t) -> i == 1 && t == 1),
                booleanArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((byte[]) a, (i, t) -> i == 2 && t == 3),
                byteArray, 2),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((byte[]) a, (i, t) -> i == 0 && t == 3),
                byteArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((short[]) a, (i, t) -> i == 2 && t == 300),
                shortArray, 2),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((short[]) a, (i, t) -> i == 0 && t == 300),
                shortArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((char[]) a, (i, t) -> i == 2 && t == 'c'),
                charArray, 2),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((char[]) a, (i, t) -> i == 0 && t == 'c'),
                charArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.indexOf((int[]) a, (i, t) -> true),
                new int[0], -1)
        );
    }

    private static Stream<Arguments> lastIndexOfPredicateCases() {
        Integer[] objArray = {1, 2, 3, 4, 5, 3, 2, 1};
        int[] intArray = {1, 2, 3, 4, 5, 3, 2, 1};
        long[] longArray = {10L, 20L, 30L, 40L, 50L, 30L, 20L, 10L};
        float[] floatArray = {1.5f, 2.5f, 3.5f, 4.5f, 5.5f, 3.5f, 2.5f, 1.5f};
        double[] doubleArray = {1.5, 2.5, 3.5, 4.5, 5.5, 3.5, 2.5, 1.5};
        boolean[] booleanArray = {true, false, true, false, true, true, false, true};
        byte[] byteArray = {1, 2, 3, 4, 5, 3, 2, 1};
        short[] shortArray = {100, 200, 300, 400, 500, 300, 200, 100};
        char[] charArray = {'a', 'b', 'c', 'd', 'e', 'c', 'b', 'a'};
        return Stream.of(
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((Integer[]) a, (i, t) -> i == 5 && t == 3),
                objArray, 5),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((Integer[]) a, (i, t) -> i == 0 && t == 3),
                objArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((int[]) a, (i, t) -> i == 5 && t == 3),
                intArray, 5),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((int[]) a, (i, t) -> i == 0 && t == 3),
                intArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((long[]) a, (i, t) -> i == 5 && t == 30L),
                longArray, 5),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((long[]) a, (i, t) -> i == 0 && t == 30L),
                longArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((float[]) a, (i, t) -> i == 5 && t == 3.5),
                floatArray, 5),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((float[]) a, (i, t) -> i == 0 && t == 3.5),
                floatArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((double[]) a, (i, t) -> i == 5 && t == 3.5),
                doubleArray, 5),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((double[]) a, (i, t) -> i == 0 && t == 3.5),
                doubleArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((boolean[]) a, (i, t) -> i == 7 && t == 1),
                booleanArray, 7),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((boolean[]) a, (i, t) -> i == 1 && t == 1),
                booleanArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((byte[]) a, (i, t) -> i == 5 && t == 3),
                byteArray, 5),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((byte[]) a, (i, t) -> i == 0 && t == 3),
                byteArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((short[]) a, (i, t) -> i == 5 && t == 300),
                shortArray, 5),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((short[]) a, (i, t) -> i == 0 && t == 300),
                shortArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((char[]) a, (i, t) -> i == 5 && t == 'c'),
                charArray, 5),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((char[]) a, (i, t) -> i == 0 && t == 'c'),
                charArray, -1),
            Arguments.of((PredicateSearcher) a -> ArrayKit.lastIndexOf((int[]) a, (i, t) -> true),
                new int[0], -1)
        );
    }

    private static Stream<Arguments> unmodifiableListCases() {
        return Stream.of(
            Arguments.of((ListFactory) a -> ArrayKit.list((String[]) a),
                new String[]{"hello", "world", "java", "tests", "array"}, "java", "modified"),
            Arguments.of((ListFactory) a -> ArrayKit.intList((int[]) a),
                new int[]{1, 2, 3, 4, 5}, 3, 10),
            Arguments.of((ListFactory) a -> ArrayKit.longList((long[]) a),
                new long[]{10L, 20L, 30L, 40L, 50L}, 30L, 100L),
            Arguments.of((ListFactory) a -> ArrayKit.floatList((float[]) a),
                new float[]{1.5f, 2.5f, 3.5f, 4.5f, 5.5f}, 3.5f, 10.5f),
            Arguments.of((ListFactory) a -> ArrayKit.doubleList((double[]) a),
                new double[]{1.5, 2.5, 3.5, 4.5, 5.5}, 3.5, 10.5),
            Arguments.of((ListFactory) a -> ArrayKit.booleanList((boolean[]) a),
                new boolean[]{true, false, true, false, true}, true, false),
            Arguments.of((ListFactory) a -> ArrayKit.byteList((byte[]) a),
                new byte[]{1, 2, 3, 4, 5}, (byte) 3, (byte) 10),
            Arguments.of((ListFactory) a -> ArrayKit.shortList((short[]) a),
                new short[]{100, 200, 300, 400, 500}, (short) 300, (short) 1000),
            Arguments.of((ListFactory) a -> ArrayKit.charList((char[]) a),
                new char[]{'a', 'b', 'c', 'd', 'e'}, 'c', 'z')
        );
    }

    private static Stream<Arguments> unmodifiableListEmptyCases() {
        return Stream.of(
            Arguments.of((ListFactory) a -> ArrayKit.list((String[]) a), new String[0]),
            Arguments.of((ListFactory) a -> ArrayKit.intList((int[]) a), new int[0]),
            Arguments.of((ListFactory) a -> ArrayKit.longList((long[]) a), new long[0]),
            Arguments.of((ListFactory) a -> ArrayKit.floatList((float[]) a), new float[0]),
            Arguments.of((ListFactory) a -> ArrayKit.doubleList((double[]) a), new double[0]),
            Arguments.of((ListFactory) a -> ArrayKit.booleanList((boolean[]) a), new boolean[0]),
            Arguments.of((ListFactory) a -> ArrayKit.byteList((byte[]) a), new byte[0]),
            Arguments.of((ListFactory) a -> ArrayKit.shortList((short[]) a), new short[0]),
            Arguments.of((ListFactory) a -> ArrayKit.charList((char[]) a), new char[0])
        );
    }

    private static Stream<Arguments> asListCases() {
        return Stream.of(
            Arguments.of((ListFactory) a -> ArrayKit.asList((int[]) a),
                new int[]{1, 2, 3, 4, 5}, 3, 10),
            Arguments.of((ListFactory) a -> ArrayKit.asList((long[]) a),
                new long[]{10L, 20L, 30L, 40L, 50L}, 30L, 100L),
            Arguments.of((ListFactory) a -> ArrayKit.asList((float[]) a),
                new float[]{1.5f, 2.5f, 3.5f, 4.5f, 5.5f}, 3.5f, 10.5f),
            Arguments.of((ListFactory) a -> ArrayKit.asList((double[]) a),
                new double[]{1.5, 2.5, 3.5, 4.5, 5.5}, 3.5, 10.5),
            Arguments.of((ListFactory) a -> ArrayKit.asList((boolean[]) a),
                new boolean[]{true, false, true, false, true}, true, false),
            Arguments.of((ListFactory) a -> ArrayKit.asList((byte[]) a),
                new byte[]{1, 2, 3, 4, 5}, (byte) 3, (byte) 10),
            Arguments.of((ListFactory) a -> ArrayKit.asList((short[]) a),
                new short[]{100, 200, 300, 400, 500}, (short) 300, (short) 1000),
            Arguments.of((ListFactory) a -> ArrayKit.asList((char[]) a),
                new char[]{'a', 'b', 'c', 'd', 'e'}, 'c', 'z')
        );
    }

    private static Stream<Arguments> asListEmptyCases() {
        return Stream.of(
            Arguments.of((ListFactory) a -> ArrayKit.asList((int[]) a), new int[0]),
            Arguments.of((ListFactory) a -> ArrayKit.asList((long[]) a), new long[0]),
            Arguments.of((ListFactory) a -> ArrayKit.asList((float[]) a), new float[0]),
            Arguments.of((ListFactory) a -> ArrayKit.asList((double[]) a), new double[0]),
            Arguments.of((ListFactory) a -> ArrayKit.asList((boolean[]) a), new boolean[0]),
            Arguments.of((ListFactory) a -> ArrayKit.asList((byte[]) a), new byte[0]),
            Arguments.of((ListFactory) a -> ArrayKit.asList((short[]) a), new short[0]),
            Arguments.of((ListFactory) a -> ArrayKit.asList((char[]) a), new char[0])
        );
    }

    private static Stream<Arguments> mapIntoDestCases() {
        Character[] source = {'a', 'b', null, 'c'};
        return Stream.of(
            Arguments.of(source, (Function<Character, Integer>) c -> c == null ? null : (int) c,
                new Integer[]{97, 98, null, 99}),
            Arguments.of(source, (Function<Character, Integer>) c -> c == null ? null : (c == 'a' ? null : (int) c),
                new Integer[]{null, 98, null, 99})
        );
    }

    private static Stream<Arguments> mapCases() {
        return Stream.of(
            Arguments.of(new Character[]{'a', 'b', null, 'c'},
                (Function<Object, Object>) c -> c == null ? null : (int) (Character) c,
                new Integer[]{97, 98, null, 99}, Integer[].class),
            Arguments.of(new Character[]{'a', 'b', null, 'c'},
                (Function<Object, Object>) c -> {
                    if (c == null) {
                        return null;
                    }
                    Character ch = (Character) c;
                    return ch == 'a' ? null : (int) ch;
                },
                new Integer[]{null, 98, null, 99}, Integer[].class),
            Arguments.of(new Object[]{"a", null, "b"},
                (Function<Object, Object>) x -> x == null ? null : x.toString(),
                new String[]{"a", null, "b"}, String[].class)
        );
    }

    private static Stream<Arguments> mapUnresolvableCases() {
        return Stream.of(
            Arguments.of((Object) new Character[0]),
            Arguments.of((Object) new Character[]{'a', 'b'})
        );
    }

    private static Stream<Arguments> fillCases() {
        return Stream.of(
            Arguments.of((Filler) (a, v) -> ArrayKit.fill((Integer[]) a, (Integer) v),
                new Integer[3], 6, 6),
            Arguments.of((Filler) (a, v) -> ArrayKit.fill((boolean[]) a, (Boolean) v),
                new boolean[3], true, true),
            Arguments.of((Filler) (a, v) -> ArrayKit.fill((byte[]) a, (Byte) v),
                new byte[3], (byte) 6, (byte) 6),
            Arguments.of((Filler) (a, v) -> ArrayKit.fill((short[]) a, (Short) v),
                new short[3], (short) 6, (short) 6),
            Arguments.of((Filler) (a, v) -> ArrayKit.fill((char[]) a, (Character) v),
                new char[3], 'x', 'x'),
            Arguments.of((Filler) (a, v) -> ArrayKit.fill((int[]) a, (Integer) v),
                new int[3], 6, 6),
            Arguments.of((Filler) (a, v) -> ArrayKit.fill((long[]) a, (Long) v),
                new long[3], 6L, 6L),
            Arguments.of((Filler) (a, v) -> ArrayKit.fill((float[]) a, (Float) v),
                new float[3], 6.0f, 6.0f),
            Arguments.of((Filler) (a, v) -> ArrayKit.fill((double[]) a, (Double) v),
                new double[3], 6.0, 6.0),
            Arguments.of((Filler) (a, v) -> ArrayKit.fill((int[]) a, (Integer) v),
                new int[0], 6, 6)
        );
    }

    private static Stream<Arguments> newArrayCases() {
        return Stream.of(
            Arguments.of(String.class, 2, String[].class),
            Arguments.of(int.class, 3, int[].class),
            Arguments.of(boolean.class, 1, boolean[].class),
            Arguments.of(Object.class, 0, Object[].class),
            Arguments.of(double.class, 2, double[].class)
        );
    }

    private static Stream<Arguments> invalidNewArrayCases() {
        return Stream.of(
            Arguments.of(int.class, -1, NegativeArraySizeException.class),
            Arguments.of(void.class, 0, IllegalArgumentException.class)
        );
    }
}
