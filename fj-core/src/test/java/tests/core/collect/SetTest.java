package tests.core.collect;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.collect.SetKit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SetTest {

    private interface SetFactory {
        Set<Object> create(Object input);
    }

    @ParameterizedTest
    @MethodSource("toSetArrayCases")
    public void testToSetArray(Object[] elements, List<Object> expectedOrder) {
        Set<Object> set = SetKit.toSet(elements);
        assertEquals(expectedOrder, new ArrayList<>(set));
        assertEquals(new LinkedHashSet<>(expectedOrder), set);
        assertThrows(UnsupportedOperationException.class, set::clear);
        if (elements.length > 0) {
            elements[0] = "changed";
            assertEquals(expectedOrder, new ArrayList<>(set));
        }
    }

    @ParameterizedTest
    @MethodSource("toSetIterableCases")
    public void testToSetIterable(Iterable<Object> it, List<Object> expectedOrder) {
        Set<Object> set = SetKit.toSet(it);
        assertEquals(expectedOrder, new ArrayList<>(set));
        assertEquals(new LinkedHashSet<>(expectedOrder), set);
        assertThrows(UnsupportedOperationException.class, set::clear);
    }

    @ParameterizedTest
    @MethodSource("hashSetCases")
    public void testToHashSet(SetFactory factory, Object input, List<Object> expectedOrder) {
        Set<Object> set = factory.create(input);
        assertEquals(HashSet.class, set.getClass());
        assertEquals(new HashSet<>(expectedOrder), set);
    }

    @ParameterizedTest
    @MethodSource("linkedHashSetCases")
    public void testToLinkedHashSet(SetFactory factory, Object input, List<Object> expectedOrder) {
        Set<Object> set = factory.create(input);
        assertEquals(LinkedHashSet.class, set.getClass());
        assertEquals(expectedOrder, new ArrayList<>(set));
        assertEquals(new LinkedHashSet<>(expectedOrder), set);
    }

    private static Stream<Arguments> toSetArrayCases() {
        return Stream.of(
            Arguments.of(new String[]{"hello", "world", "java", "tests", "array"},
                Arrays.asList("hello", "world", "java", "tests", "array")),
            Arguments.of(new Object[]{"a", "b", "a"}, Arrays.asList("a", "b")),
            Arguments.of(new Object[]{"a", null, "a"}, Arrays.asList("a", null)),
            Arguments.of(new Object[0], Collections.emptyList())
        );
    }

    private static Stream<Arguments> toSetIterableCases() {
        Iterable<Object> iterable = () -> Arrays.<Object>asList("a", "b", "a").iterator();
        Iterable<Object> emptyIterable = () -> Collections.<Object>emptyIterator();
        return Stream.of(
            Arguments.of(Arrays.asList("a", "b", "a"), Arrays.asList("a", "b")),
            Arguments.of(iterable, Arrays.asList("a", "b")),
            Arguments.of(Collections.emptyList(), Collections.emptyList()),
            Arguments.of(emptyIterable, Collections.emptyList())
        );
    }

    private static Stream<Arguments> hashSetCases() {
        Object[] array = new Object[]{"a", "b", "a"};
        Iterable<Object> iterable = () -> Arrays.<Object>asList("a", "b", "a").iterator();
        Iterable<Object> emptyIterable = () -> Collections.<Object>emptyIterator();
        return Stream.of(
            Arguments.of((SetFactory) input -> SetKit.toHashSet((Object[]) input),
                array, Arrays.asList("a", "b")),
            Arguments.of((SetFactory) input -> SetKit.toHashSet((Object[]) input),
                new Object[0], Collections.emptyList()),
            Arguments.of((SetFactory) input -> SetKit.toHashSet((Iterable<Object>) input),
                Arrays.asList("a", "b", "a"), Arrays.asList("a", "b")),
            Arguments.of((SetFactory) input -> SetKit.toHashSet((Iterable<Object>) input),
                iterable, Arrays.asList("a", "b")),
            Arguments.of((SetFactory) input -> SetKit.toHashSet((Iterable<Object>) input),
                emptyIterable, Collections.emptyList())
        );
    }

    private static Stream<Arguments> linkedHashSetCases() {
        Object[] array = new Object[]{"a", "b", "a"};
        Iterable<Object> iterable = () -> Arrays.<Object>asList("a", "b", "a").iterator();
        Iterable<Object> emptyIterable = () -> Collections.<Object>emptyIterator();
        return Stream.of(
            Arguments.of((SetFactory) input -> SetKit.toLinkedHashSet((Object[]) input),
                array, Arrays.asList("a", "b")),
            Arguments.of((SetFactory) input -> SetKit.toLinkedHashSet((Object[]) input),
                new Object[0], Collections.emptyList()),
            Arguments.of((SetFactory) input -> SetKit.toLinkedHashSet((Iterable<Object>) input),
                Arrays.asList("a", "b", "a"), Arrays.asList("a", "b")),
            Arguments.of((SetFactory) input -> SetKit.toLinkedHashSet((Iterable<Object>) input),
                iterable, Arrays.asList("a", "b")),
            Arguments.of((SetFactory) input -> SetKit.toLinkedHashSet((Iterable<Object>) input),
                emptyIterable, Collections.emptyList())
        );
    }
}
