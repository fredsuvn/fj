package tests.core.collect;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.collect.SetGenerator;
import space.sunqian.fj.collect.SetKit;
import space.sunqian.fj.reflect.TypeRef;

import java.lang.reflect.Type;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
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

    @ParameterizedTest
    @MethodSource("supportedSetTypes")
    public void testNewSetSupportedTypes(Type setType, Class<?> expectedClass) {
        Set<?> set = SetKit.newSet(setType, 10);
        assertInstanceOf(expectedClass, set);
        assertTrue(set.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("unsupportedSetTypes")
    public void testUnsupportedSetType(Type setType) {
        assertNull(SetKit.newSet(setType, 10));
        assertNull(SetKit.setGenerator(setType));
    }

    @Test
    public void testNewSetRejectsNegativeCapacity() {
        assertThrows(IllegalArgumentException.class, () -> SetKit.newSet(HashSet.class, -1));
    }

    @ParameterizedTest
    @MethodSource("supportedSetTypes")
    public void testSetGenerator(Type setType, Class<?> expectedClass) {
        SetGenerator<?> generator = SetKit.setGenerator(setType);
        assertNotNull(generator);
        assertInstanceOf(expectedClass, generator.generate(10));
        assertInstanceOf(expectedClass, generator.apply(10));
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

    private static Stream<Arguments> supportedSetTypes() {
        Type hashSetType = new TypeRef<HashSet<String>>() {}.type();
        return Stream.of(
            Arguments.of(Iterable.class, HashSet.class),
            Arguments.of(Collection.class, HashSet.class),
            Arguments.of(Set.class, HashSet.class),
            Arguments.of(AbstractSet.class, HashSet.class),
            Arguments.of(HashSet.class, HashSet.class),
            Arguments.of(hashSetType, HashSet.class),
            Arguments.of(LinkedHashSet.class, LinkedHashSet.class),
            Arguments.of(TreeSet.class, TreeSet.class),
            Arguments.of(CopyOnWriteArraySet.class, CopyOnWriteArraySet.class),
            Arguments.of(ConcurrentSkipListSet.class, ConcurrentSkipListSet.class)
        );
    }

    private static Stream<Type> unsupportedSetTypes() {
        return Stream.of(Object.class, new Type() {});
    }
}
