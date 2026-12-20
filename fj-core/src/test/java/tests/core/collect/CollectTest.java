package tests.core.collect;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.collect.CollectKit;

import java.util.AbstractCollection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Vector;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CollectTest {

    private static final class WrongSizeCollection extends AbstractCollection<Object> {

        private final List<Object> values;

        private WrongSizeCollection(Object... values) {
            this.values = Arrays.asList(values);
        }

        @Override
        public Iterator<Object> iterator() {
            return values.iterator();
        }

        @Override
        public int size() {
            return 0;
        }
    }

    @ParameterizedTest
    @MethodSource("isEmptyCases")
    public void testIsEmpty(Iterable<?> iterable, boolean expected) {
        assertEquals(expected, CollectKit.isEmpty(iterable));
    }

    @ParameterizedTest
    @MethodSource("toArrayCases")
    public void testToArray(Iterable<?> it, Object[] expected) {
        assertArrayEquals(expected, CollectKit.toArray(it));
    }

    @ParameterizedTest
    @MethodSource("toArrayWithComponentTypeCases")
    public void testToArrayWithComponentType(Iterable<?> it, Class<?> componentType, Object[] expected) {
        assertArrayEquals(expected, CollectKit.toArray(it, componentType));
    }

    @Test
    public void testToArrayRejectsInvalidComponentType() {
        assertThrows(ClassCastException.class, () -> CollectKit.toArray(Arrays.asList(1, 2), int.class));
        assertThrows(ArrayStoreException.class, () -> CollectKit.toArray(Arrays.asList(1, 2), String.class));
    }

    @ParameterizedTest
    @MethodSource("addAllArrayCases")
    public void testAddAllArray(Object[] elements, List<Object> expected) {
        List<Object> target = new ArrayList<>();
        List<Object> result = CollectKit.addAll(target, elements);
        assertSame(target, result);
        assertEquals(expected, target);
    }

    @ParameterizedTest
    @MethodSource("addAllIterableCases")
    public void testAddAllIterable(Iterable<Object> it, List<Object> expected) {
        List<Object> target = new ArrayList<>();
        List<Object> result = CollectKit.addAll(target, it);
        assertSame(target, result);
        assertEquals(expected, target);
    }

    @Test
    public void testAsEnumeration() {
        Iterator<Integer> iterator = Arrays.asList(1, 2, 3).iterator();
        Enumeration<Integer> enumeration = CollectKit.asEnumeration(iterator);
        assertTrue(enumeration.hasMoreElements());
        assertEquals(1, enumeration.nextElement());
        assertTrue(enumeration.hasMoreElements());
        assertEquals(2, enumeration.nextElement());
        assertTrue(enumeration.hasMoreElements());
        assertEquals(3, enumeration.nextElement());
        assertFalse(enumeration.hasMoreElements());
        assertThrows(NoSuchElementException.class, enumeration::nextElement);
    }

    @Test
    public void testAsIterator() {
        Vector<Integer> vector = new Vector<>();
        vector.add(1);
        vector.add(2);
        vector.add(3);
        Iterator<Integer> iterator = CollectKit.asIterator(vector.elements());
        assertTrue(iterator.hasNext());
        assertEquals(1, iterator.next());
        assertTrue(iterator.hasNext());
        assertEquals(2, iterator.next());
        assertTrue(iterator.hasNext());
        assertEquals(3, iterator.next());
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    private static Stream<Arguments> isEmptyCases() {
        Iterable<Object> emptyIterable = () -> Collections.<Object>emptyIterator();
        Iterable<Object> nonEmptyIterable = () -> Arrays.<Object>asList(1, 2, 3).iterator();
        return Stream.of(
            Arguments.of((Iterable<?>) null, true),
            Arguments.of(Collections.emptyList(), true),
            Arguments.of(Arrays.asList(1, 2, 3), false),
            Arguments.of(emptyIterable, true),
            Arguments.of(nonEmptyIterable, false)
        );
    }

    private static Stream<Arguments> toArrayCases() {
        Iterable<Object> iterable = () -> Arrays.<Object>asList(1, 2, 3).iterator();
        Iterable<Object> emptyIterable = () -> Collections.<Object>emptyIterator();
        return Stream.of(
            Arguments.of(Arrays.asList(1, 2, 3), new Object[]{1, 2, 3}),
            Arguments.of(iterable, new Object[]{1, 2, 3}),
            Arguments.of(Collections.emptyList(), new Object[0]),
            Arguments.of(emptyIterable, new Object[0])
        );
    }

    private static Stream<Arguments> toArrayWithComponentTypeCases() {
        Iterable<Object> iterable = () -> Arrays.<Object>asList(1, 2, 3).iterator();
        return Stream.of(
            Arguments.of(Arrays.asList(1, 2, 3), Integer.class, new Integer[]{1, 2, 3}),
            Arguments.of(iterable, Integer.class, new Integer[]{1, 2, 3}),
            Arguments.of(new WrongSizeCollection(1, 2, 3), Integer.class, new Integer[]{1, 2, 3}),
            Arguments.of(Collections.emptyList(), Integer.class, new Integer[0]),
            Arguments.of(Arrays.asList("a", "b"), String.class, new String[]{"a", "b"})
        );
    }

    private static Stream<Arguments> addAllArrayCases() {
        return Stream.of(
            Arguments.of(new Object[]{1, 2, 3}, Arrays.asList(1, 2, 3)),
            Arguments.of(new Object[0], Collections.emptyList())
        );
    }

    private static Stream<Arguments> addAllIterableCases() {
        Iterable<Object> iterable = () -> Arrays.<Object>asList(1, 2, 3).iterator();
        Iterable<Object> emptyIterable = () -> Collections.<Object>emptyIterator();
        return Stream.of(
            Arguments.of(Arrays.asList(1, 2, 3), Arrays.asList(1, 2, 3)),
            Arguments.of(iterable, Arrays.asList(1, 2, 3)),
            Arguments.of(Collections.emptyList(), Collections.emptyList()),
            Arguments.of(emptyIterable, Collections.emptyList())
        );
    }
}
