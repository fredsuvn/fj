package tests.core.collect;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.collect.ListGenerator;
import space.sunqian.fj.collect.ListKit;
import space.sunqian.fj.reflect.TypeRef;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.RandomAccess;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ListTest {

    private interface CompositeFactory {
        List<Integer> create(List<Integer> first, List<Integer> second, List<Integer> third);
    }

    @ParameterizedTest
    @MethodSource("varargsCases")
    public void testToArrayListVarargs(Object[] elements, List<Object> expected) {
        ArrayList<Object> list = ListKit.toArrayList(elements);
        assertEquals(expected, list);
        if (elements.length > 0) {
            elements[0] = "changed";
            assertEquals(expected, list);
        }
    }

    @ParameterizedTest
    @MethodSource("varargsCases")
    public void testToLinkedListVarargs(Object[] elements, List<Object> expected) {
        LinkedList<Object> list = ListKit.toLinkedList(elements);
        assertEquals(expected, list);
        if (elements.length > 0) {
            elements[0] = "changed";
            assertEquals(expected, list);
        }
    }

    @ParameterizedTest
    @MethodSource("iterableCases")
    public void testToArrayListIterable(Iterable<Integer> it, List<Integer> expected, boolean distinct) {
        ArrayList<Integer> list = ListKit.toArrayList(it);
        assertEquals(expected, list);
        if (distinct) {
            assertNotSame(it, list);
        }
    }

    @ParameterizedTest
    @MethodSource("iterableCases")
    public void testToLinkedListIterable(Iterable<Integer> it, List<Integer> expected, boolean distinct) {
        LinkedList<Integer> list = ListKit.toLinkedList(it);
        assertEquals(expected, list);
        if (distinct) {
            assertNotSame(it, list);
        }
    }

    @ParameterizedTest
    @MethodSource("toListArrayCases")
    public void testToListArray(Object[] array, List<Object> expected, Object replacement) {
        List<Object> list = ListKit.toList(array);
        assertEquals(expected, list);
        assertThrows(UnsupportedOperationException.class, () -> list.add(null));
        if (array.length > 0) {
            array[0] = replacement;
            assertEquals(expected, list);
        }
    }

    @ParameterizedTest
    @MethodSource("toListIterableCases")
    public void testToListIterable(Iterable<Integer> it, List<Integer> expected, boolean distinct) {
        List<Integer> list = ListKit.toList(it);
        assertEquals(expected, list);
        assertThrows(UnsupportedOperationException.class, () -> list.add(null));
        if (distinct) {
            assertNotSame(it, list);
        }
    }

    @ParameterizedTest
    @MethodSource("compositeFactories")
    public void testCompositeViewReflectsUnderlyingChanges(CompositeFactory factory) {
        List<Integer> list123 = ListKit.toArrayList(1, 2, 3);
        List<Integer> list456 = ListKit.toArrayList(4, 5, 6);
        List<Integer> list789 = ListKit.toArrayList(7, 8, 9);
        List<Integer> view = factory.create(list123, list456, list789);
        assertEquals(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9), view);
        list456.set(1, 10);
        assertEquals(Arrays.asList(1, 2, 3, 4, 10, 6, 7, 8, 9), view);
    }

    @ParameterizedTest
    @MethodSource("compositeFactories")
    public void testCompositeViewWritesThrough(CompositeFactory factory) {
        List<Integer> list123 = ListKit.toArrayList(1, 2, 3);
        List<Integer> list456 = ListKit.toArrayList(4, 5, 6);
        List<Integer> list789 = ListKit.toArrayList(7, 8, 9);
        List<Integer> view = factory.create(list123, list456, list789);
        assertEquals(5, view.set(4, 10));
        assertEquals(Arrays.asList(4, 10, 6), list456);
        view.replaceAll(integer -> integer + 1);
        assertEquals(Arrays.asList(2, 3, 4, 5, 11, 7, 8, 9, 10), view);
        assertEquals(Arrays.asList(2, 3, 4), list123);
        assertEquals(Arrays.asList(5, 11, 7), list456);
        assertEquals(Arrays.asList(8, 9, 10), list789);
    }

    @ParameterizedTest
    @MethodSource("compositeOutOfBoundsCases")
    public void testCompositeViewGetRejectsOutOfBounds(CompositeFactory factory, int index) {
        List<Integer> view = factory.create(
            ListKit.toArrayList(1, 2, 3), ListKit.toArrayList(4, 5, 6), ListKit.toArrayList(7, 8, 9)
        );
        assertThrows(IndexOutOfBoundsException.class, () -> view.get(index));
    }

    @ParameterizedTest
    @MethodSource("compositeOutOfBoundsCases")
    public void testCompositeViewSetRejectsOutOfBounds(CompositeFactory factory, int index) {
        List<Integer> view = factory.create(
            ListKit.toArrayList(1, 2, 3), ListKit.toArrayList(4, 5, 6), ListKit.toArrayList(7, 8, 9)
        );
        assertThrows(IndexOutOfBoundsException.class, () -> view.set(index, 10));
    }

    @ParameterizedTest
    @MethodSource("compositeFactories")
    public void testCompositeViewIsFixedSize(CompositeFactory factory) {
        List<Integer> view = factory.create(
            ListKit.toArrayList(1, 2, 3), ListKit.toArrayList(4, 5, 6), ListKit.toArrayList(7, 8, 9)
        );
        assertThrows(UnsupportedOperationException.class, () -> view.add(10));
        assertThrows(UnsupportedOperationException.class, view::clear);
    }

    @ParameterizedTest
    @MethodSource("compositeFactories")
    public void testCompositeViewSkipsEmptyLists(CompositeFactory factory) {
        List<Integer> view = factory.create(
            ListKit.toArrayList(1, 2, 3), new ArrayList<>(), ListKit.toArrayList(7, 8, 9)
        );
        assertEquals(Arrays.asList(1, 2, 3, 7, 8, 9), view);
    }

    @ParameterizedTest
    @MethodSource("compositeFactories")
    public void testCompositeViewType(CompositeFactory factory) {
        List<Integer> view = factory.create(
            ListKit.toArrayList(1, 2, 3), ListKit.toArrayList(4, 5, 6), ListKit.toArrayList(7, 8, 9)
        );
        assertInstanceOf(RandomAccess.class, view);
        assertInstanceOf(Serializable.class, view);
    }

    @Test
    public void testCompositeViewEmpty() {
        List<Integer> arraysView = ListKit.compositeView();
        assertTrue(arraysView.isEmpty());
        assertEquals(0, arraysView.size());
        assertThrows(IndexOutOfBoundsException.class, () -> arraysView.get(0));
        List<Integer> listsView = ListKit.compositeView(Collections.<List<Integer>>emptyList());
        assertTrue(listsView.isEmpty());
        assertEquals(0, listsView.size());
        assertThrows(IndexOutOfBoundsException.class, () -> listsView.get(0));
    }

    @ParameterizedTest
    @MethodSource("supportedListTypes")
    public void testNewListSupportedTypes(Type listType, Class<?> expectedClass) {
        List<?> list = ListKit.newList(listType, 10);
        assertInstanceOf(expectedClass, list);
        assertTrue(list.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("unsupportedListTypes")
    public void testUnsupportedListType(Type listType) {
        assertNull(ListKit.newList(listType, 10));
        assertNull(ListKit.listGenerator(listType));
    }

    @Test
    public void testNewListRejectsNegativeCapacity() {
        assertThrows(IllegalArgumentException.class, () -> ListKit.newList(ArrayList.class, -1));
    }

    @ParameterizedTest
    @MethodSource("supportedListTypes")
    public void testListGenerator(Type listType, Class<?> expectedClass) {
        ListGenerator<?> generator = ListKit.listGenerator(listType);
        assertNotNull(generator);
        assertInstanceOf(expectedClass, generator.generate(10));
        assertInstanceOf(expectedClass, generator.apply(10));
    }

    private static Stream<Arguments> varargsCases() {
        return Stream.of(
            Arguments.of(new Object[]{1, 2, 3}, Arrays.asList(1, 2, 3)),
            Arguments.of(new Object[0], Collections.emptyList())
        );
    }

    private static Stream<Arguments> iterableCases() {
        Iterable<Integer> iterable = () -> Arrays.asList(1, 2, 3).iterator();
        Iterable<Integer> emptyIterable = () -> Collections.emptyIterator();
        return Stream.of(
            Arguments.of(Arrays.asList(1, 2, 3), Arrays.asList(1, 2, 3), true),
            Arguments.of(iterable, Arrays.asList(1, 2, 3), false),
            Arguments.of(Collections.emptyList(), Collections.emptyList(), true),
            Arguments.of(emptyIterable, Collections.emptyList(), false)
        );
    }

    private static Stream<Arguments> toListArrayCases() {
        return Stream.of(
            Arguments.of(new String[]{"a", "b"}, Arrays.asList("a", "b"), "c"),
            Arguments.of(new Integer[]{1, 2}, Arrays.asList(1, 2), 3),
            Arguments.of(new Object[0], Collections.emptyList(), new Object())
        );
    }

    private static Stream<Arguments> toListIterableCases() {
        Iterable<Integer> iterable = () -> Arrays.asList(1, 2, 3).iterator();
        Iterable<Integer> emptyIterable = () -> Collections.emptyIterator();
        return Stream.of(
            Arguments.of(Arrays.asList(1, 2, 3), Arrays.asList(1, 2, 3), true),
            Arguments.of(iterable, Arrays.asList(1, 2, 3), false),
            Arguments.of(Collections.emptyList(), Collections.emptyList(), false),
            Arguments.of(emptyIterable, Collections.emptyList(), false)
        );
    }

    private static Stream<CompositeFactory> compositeFactories() {
        return Stream.of(
            (CompositeFactory) (first, second, third) -> ListKit.compositeView(first, second, third),
            (CompositeFactory) (first, second, third) ->
                ListKit.compositeView(Arrays.asList(first, second, third))
        );
    }

    private static Stream<Arguments> compositeOutOfBoundsCases() {
        return compositeFactories().flatMap(factory -> Stream.of(
            Arguments.of(factory, -1),
            Arguments.of(factory, 100)
        ));
    }

    private static Stream<Arguments> supportedListTypes() {
        Type arrayListType = new TypeRef<ArrayList<String>>() {}.type();
        return Stream.of(
            Arguments.of(Iterable.class, ArrayList.class),
            Arguments.of(Collection.class, ArrayList.class),
            Arguments.of(List.class, ArrayList.class),
            Arguments.of(AbstractList.class, ArrayList.class),
            Arguments.of(ArrayList.class, ArrayList.class),
            Arguments.of(arrayListType, ArrayList.class),
            Arguments.of(LinkedList.class, LinkedList.class),
            Arguments.of(CopyOnWriteArrayList.class, CopyOnWriteArrayList.class)
        );
    }

    private static Stream<Type> unsupportedListTypes() {
        return Stream.of(Object.class, new Type() {});
    }
}
