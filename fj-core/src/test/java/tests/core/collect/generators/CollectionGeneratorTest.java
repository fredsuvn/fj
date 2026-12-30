package tests.core.collect.generators;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.collect.CollectionException;
import space.sunqian.fj.collect.generators.CapacityMode;
import space.sunqian.fj.collect.generators.ListGenerator;
import space.sunqian.fj.collect.generators.MapGenerator;
import space.sunqian.fj.collect.generators.SetGenerator;
import space.sunqian.fj.object.convert.ObjectConverter;
import space.sunqian.fj.object.convert.UnsupportedObjectConvertException;
import space.sunqian.fj.reflect.TypeRef;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Type;
import java.util.AbstractList;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CollectionGeneratorTest {

    @Test
    public void testDefaultGenerators() {
        assertSame(MapGenerator.defaultGenerator(), MapGenerator.defaultGenerator());
        assertSame(ListGenerator.defaultGenerator(), ListGenerator.defaultGenerator());
        assertSame(SetGenerator.defaultGenerator(), SetGenerator.defaultGenerator());
    }

    @ParameterizedTest
    @MethodSource("mapPresetCases")
    public void testMapPresetGeneration(Type type, Class<?> expectedClass) {
        MapGenerator generator = MapGenerator.defaultGenerator();
        Map<?, ?> withCapacity = generator.generate(type, 10);
        assertInstanceOf(expectedClass, withCapacity);
        assertTrue(withCapacity.isEmpty());
        Map<?, ?> withoutCapacity = generator.generate(type);
        assertInstanceOf(expectedClass, withoutCapacity);
        Map<?, ?> intMode = generator.generate(type, 10, CapacityMode.INT_CONSTRUCTOR);
        assertInstanceOf(expectedClass, intMode);
    }

    @ParameterizedTest
    @MethodSource("listPresetCases")
    public void testListPresetGeneration(Type type, Class<?> expectedClass) {
        ListGenerator generator = ListGenerator.defaultGenerator();
        List<?> withCapacity = generator.generate(type, 10);
        assertInstanceOf(expectedClass, withCapacity);
        assertTrue(withCapacity.isEmpty());
        List<?> withoutCapacity = generator.generate(type);
        assertInstanceOf(expectedClass, withoutCapacity);
        List<?> intMode = generator.generate(type, 10, CapacityMode.INT_CONSTRUCTOR);
        assertInstanceOf(expectedClass, intMode);
    }

    @ParameterizedTest
    @MethodSource("setPresetCases")
    public void testSetPresetGeneration(Type type, Class<?> expectedClass) {
        SetGenerator generator = SetGenerator.defaultGenerator();
        Set<?> withCapacity = generator.generate(type, 10);
        assertInstanceOf(expectedClass, withCapacity);
        assertTrue(withCapacity.isEmpty());
        Set<?> withoutCapacity = generator.generate(type);
        assertInstanceOf(expectedClass, withoutCapacity);
        Set<?> intMode = generator.generate(type, 10, CapacityMode.INT_CONSTRUCTOR);
        assertInstanceOf(expectedClass, intMode);
    }

    @Test
    public void testMapGeneratorUnsupportedTypes() {
        MapGenerator generator = MapGenerator.defaultGenerator();
        assertNull(generator.generate(Object.class));
        assertNull(generator.generate(new Type() {}));
        assertNull(generator.generate(CustomMapInterface.class));
        assertNull(generator.generate(AbstractMapSubclass.class));
        assertNull(generator.generate(HiddenMap.class));
    }

    @Test
    public void testMapGeneratorConstructors() {
        MapGenerator generator = MapGenerator.defaultGenerator();
        assertInstanceOf(CustomMap.class, generator.<String, Integer>generate(CustomMap.class));
        assertInstanceOf(CustomMap.class, generator.<String, Integer>generate(CustomMap.class, 16));
        assertInstanceOf(
            CustomMap.class,
            generator.<String, Integer>generate(CustomMap.class, 16, CapacityMode.NO_ARG)
        );
        assertInstanceOf(
            CustomMap.class,
            generator.<String, Integer>generate(CustomMap.class, 16, CapacityMode.INT_CONSTRUCTOR)
        );
        CapacityMap noArg = assertInstanceOf(
            CapacityMap.class,
            generator.<String, Integer>generate(CapacityMap.class, 16, CapacityMode.NO_ARG)
        );
        assertEquals(-1, noArg.capacity());
        CapacityMap intCapacity = assertInstanceOf(
            CapacityMap.class,
            generator.<String, Integer>generate(CapacityMap.class, 16, CapacityMode.INT_CONSTRUCTOR)
        );
        assertEquals(16, intCapacity.capacity());
        assertNull(generator.generate(IntOnlyMap.class));
        assertNull(generator.generate(IntOnlyMap.class, 16, CapacityMode.NO_ARG));
        assertInstanceOf(
            IntOnlyMap.class,
            generator.<String, Integer>generate(IntOnlyMap.class, 16, CapacityMode.INT_CONSTRUCTOR)
        );
    }

    @Test
    public void testMapGeneratorPropagatesConstructorFailure() {
        MapGenerator generator = MapGenerator.defaultGenerator();
        CollectionException noArgException = assertThrows(
            CollectionException.class, () -> generator.<String, Integer>generate(ThrowNoArgMap.class)
        );
        InvocationTargetException noArgCause = assertInstanceOf(
            InvocationTargetException.class, noArgException.getCause()
        );
        assertInstanceOf(IllegalStateException.class, noArgCause.getCause());
        assertEquals("no-arg boom", noArgCause.getCause().getMessage());
        CollectionException intException = assertThrows(
            CollectionException.class,
            () -> generator.<String, Integer>generate(
                ThrowIntMap.class, 16, CapacityMode.INT_CONSTRUCTOR
            )
        );
        InvocationTargetException intCause = assertInstanceOf(
            InvocationTargetException.class, intException.getCause()
        );
        assertInstanceOf(IllegalStateException.class, intCause.getCause());
        assertEquals("int boom", intCause.getCause().getMessage());
        assertInstanceOf(
            ThrowIntMap.class,
            generator.<String, Integer>generate(ThrowIntMap.class, 16, CapacityMode.NO_ARG)
        );
    }

    @Test
    public void testListGeneratorUnsupportedTypes() {
        ListGenerator generator = ListGenerator.defaultGenerator();
        assertNull(generator.generate(Object.class));
        assertNull(generator.generate(new Type() {}));
        assertNull(generator.generate(CustomListInterface.class));
        assertNull(generator.generate(AbstractListSubclass.class));
        assertNull(generator.generate(HiddenList.class));
    }

    @Test
    public void testListGeneratorConstructors() {
        ListGenerator generator = ListGenerator.defaultGenerator();
        assertInstanceOf(CustomList.class, generator.<String>generate(CustomList.class));
        CapacityList noArg = assertInstanceOf(
            CapacityList.class,
            generator.<String>generate(CapacityList.class, 16, CapacityMode.NO_ARG)
        );
        assertEquals(-1, noArg.capacity());
        CapacityList intCapacity = assertInstanceOf(
            CapacityList.class,
            generator.<String>generate(CapacityList.class, 16, CapacityMode.INT_CONSTRUCTOR)
        );
        assertEquals(16, intCapacity.capacity());
        assertNull(generator.generate(IntOnlyList.class));
        assertNull(generator.generate(IntOnlyList.class, 16, CapacityMode.NO_ARG));
        assertInstanceOf(
            IntOnlyList.class,
            generator.<String>generate(IntOnlyList.class, 16, CapacityMode.INT_CONSTRUCTOR)
        );
    }

    @Test
    public void testSetGeneratorUnsupportedTypes() {
        SetGenerator generator = SetGenerator.defaultGenerator();
        assertNull(generator.generate(Object.class));
        assertNull(generator.generate(new Type() {}));
        assertNull(generator.generate(CustomSetInterface.class));
        assertNull(generator.generate(AbstractSetSubclass.class));
        assertNull(generator.generate(HiddenSet.class));
    }

    @Test
    public void testSetGeneratorConstructors() {
        SetGenerator generator = SetGenerator.defaultGenerator();
        assertInstanceOf(CustomSet.class, generator.<String>generate(CustomSet.class));
        CapacitySet noArg = assertInstanceOf(
            CapacitySet.class,
            generator.<String>generate(CapacitySet.class, 16, CapacityMode.NO_ARG)
        );
        assertEquals(-1, noArg.capacity());
        CapacitySet intCapacity = assertInstanceOf(
            CapacitySet.class,
            generator.<String>generate(CapacitySet.class, 16, CapacityMode.INT_CONSTRUCTOR)
        );
        assertEquals(16, intCapacity.capacity());
        assertNull(generator.generate(IntOnlySet.class));
        assertNull(generator.generate(IntOnlySet.class, 16, CapacityMode.NO_ARG));
        assertInstanceOf(
            IntOnlySet.class,
            generator.<String>generate(IntOnlySet.class, 16, CapacityMode.INT_CONSTRUCTOR)
        );
    }

    @Test
    public void testGeneratorsRejectNegativeCapacity() {
        assertThrows(
            IllegalArgumentException.class,
            () -> MapGenerator.defaultGenerator().generate(Map.class, -1)
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> MapGenerator.defaultGenerator().generate(CustomMap.class, -1, CapacityMode.NO_ARG)
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> ListGenerator.defaultGenerator().generate(List.class, -1)
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> ListGenerator.defaultGenerator().generate(CustomList.class, -1, CapacityMode.NO_ARG)
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> SetGenerator.defaultGenerator().generate(Set.class, -1)
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> SetGenerator.defaultGenerator().generate(CustomSet.class, -1, CapacityMode.NO_ARG)
        );
    }

    @Test
    public void testConverterRejectsUncreatableCollectionSubtype() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        assertThrows(
            UnsupportedObjectConvertException.class,
            () -> converter.convert(new String[]{"1"}, new TypeRef<IntOnlyList>() {})
        );
        assertThrows(
            UnsupportedObjectConvertException.class,
            () -> converter.convert(Collections.singletonList("1"), new TypeRef<IntOnlyList>() {})
        );
    }

    private static Stream<Arguments> mapPresetCases() {
        Type hashMapType = new TypeRef<HashMap<Object, Object>>() {}.type();
        return Stream.of(
            Arguments.of(Map.class, HashMap.class),
            Arguments.of(AbstractMap.class, HashMap.class),
            Arguments.of(LinkedHashMap.class, LinkedHashMap.class),
            Arguments.of(HashMap.class, HashMap.class),
            Arguments.of(hashMapType, HashMap.class),
            Arguments.of(TreeMap.class, TreeMap.class),
            Arguments.of(ConcurrentMap.class, ConcurrentHashMap.class),
            Arguments.of(ConcurrentHashMap.class, ConcurrentHashMap.class),
            Arguments.of(Hashtable.class, Hashtable.class),
            Arguments.of(ConcurrentSkipListMap.class, ConcurrentSkipListMap.class)
        );
    }

    private static Stream<Arguments> listPresetCases() {
        Type arrayListType = new TypeRef<ArrayList<Object>>() {}.type();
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

    private static Stream<Arguments> setPresetCases() {
        Type hashSetType = new TypeRef<HashSet<Object>>() {}.type();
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

    public static class CustomMap extends HashMap<String, Integer> {
    }

    public static class CapacityMap extends HashMap<String, Integer> {

        private final int capacity;

        public CapacityMap() {
            this.capacity = -1;
        }

        public CapacityMap(int initialCapacity) {
            super(initialCapacity);
            this.capacity = initialCapacity;
        }

        int capacity() {
            return capacity;
        }
    }

    public static class ThrowNoArgMap extends HashMap<String, Integer> {
        public ThrowNoArgMap() {
            throw new IllegalStateException("no-arg boom");
        }
    }

    public static class ThrowIntMap extends HashMap<String, Integer> {
        public ThrowIntMap() {
        }

        public ThrowIntMap(int initialCapacity) {
            throw new IllegalStateException("int boom");
        }
    }

    public static class IntOnlyMap extends HashMap<String, Integer> {
        public IntOnlyMap(int initialCapacity) {
            super(initialCapacity);
        }
    }

    public interface CustomMapInterface extends Map<String, Integer> {
    }

    public abstract static class AbstractMapSubclass extends HashMap<String, Integer> {
    }

    static class HiddenMap extends HashMap<String, Integer> {
    }

    public static class CustomList extends ArrayList<String> {
    }

    public static class CapacityList extends ArrayList<String> {

        private final int capacity;

        public CapacityList() {
            this.capacity = -1;
        }

        public CapacityList(int initialCapacity) {
            super(initialCapacity);
            this.capacity = initialCapacity;
        }

        int capacity() {
            return capacity;
        }
    }

    public static class IntOnlyList extends ArrayList<String> {
        public IntOnlyList(int initialCapacity) {
            super(initialCapacity);
        }
    }

    public interface CustomListInterface extends List<String> {
    }

    public abstract static class AbstractListSubclass extends ArrayList<String> {
    }

    static class HiddenList extends ArrayList<String> {
    }

    public static class CustomSet extends HashSet<String> {
    }

    public static class CapacitySet extends HashSet<String> {

        private final int capacity;

        public CapacitySet() {
            this.capacity = -1;
        }

        public CapacitySet(int initialCapacity) {
            super(initialCapacity);
            this.capacity = initialCapacity;
        }

        int capacity() {
            return capacity;
        }
    }

    public static class IntOnlySet extends HashSet<String> {
        public IntOnlySet(int initialCapacity) {
            super(initialCapacity);
        }
    }

    public interface CustomSetInterface extends Set<String> {
    }

    public abstract static class AbstractSetSubclass extends HashSet<String> {
    }

    static class HiddenSet extends HashSet<String> {
    }
}
