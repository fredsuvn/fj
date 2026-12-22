package tests.core.collect;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.collect.MapGenerator;
import space.sunqian.fj.collect.MapKit;
import space.sunqian.fj.reflect.TypeRef;

import java.lang.reflect.Type;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MapTest {

    private interface MapFactory {
        Map<Integer, Integer> create(Object input);
    }

    @ParameterizedTest
    @MethodSource("isEmptyCases")
    public void testIsEmpty(Map<?, ?> map, boolean expected) {
        assertEquals(expected, MapKit.isEmpty(map));
    }

    @ParameterizedTest
    @MethodSource("toMapArrayCases")
    public void testToMapArray(Object[] elements, Map<Integer, Integer> expected) {
        Map<Integer, Integer> map = MapKit.toMap(elements);
        assertEquals(expected, map);
        assertThrows(UnsupportedOperationException.class, () -> map.put(7, 8));
        if (elements.length > 0) {
            elements[0] = "changed";
            assertEquals(expected, map);
        }
    }

    @ParameterizedTest
    @MethodSource("toMapIterableCases")
    public void testToMapIterable(Iterable<Object> it, Map<Integer, Integer> expected) {
        Map<Integer, Integer> map = MapKit.toMap(it);
        assertEquals(expected, map);
        assertThrows(UnsupportedOperationException.class, () -> map.put(7, 8));
    }

    @ParameterizedTest
    @MethodSource("hashMapCases")
    public void testToHashMap(MapFactory factory, Object input, Map<Integer, Integer> expected) {
        Map<Integer, Integer> map = factory.create(input);
        assertEquals(HashMap.class, map.getClass());
        assertEquals(expected, map);
    }

    @ParameterizedTest
    @MethodSource("linkedHashMapCases")
    public void testToLinkedHashMap(MapFactory factory, Object input, Map<Integer, Integer> expected) {
        Map<Integer, Integer> map = factory.create(input);
        assertEquals(LinkedHashMap.class, map.getClass());
        assertEquals(expected, map);
        assertEquals(new ArrayList<>(expected.entrySet()), new ArrayList<>(map.entrySet()));
    }

    @ParameterizedTest
    @MethodSource("toMapWithMappersCases")
    public void testToMapWithMappers(
        Map<Integer, Integer> map,
        Function<Integer, Integer> keyMapper,
        Function<Integer, Integer> valueMapper,
        Map<Integer, Integer> expected
    ) {
        Map<Integer, Integer> result = MapKit.toMap(map, keyMapper, valueMapper);
        assertEquals(expected, result);
        assertEquals(new ArrayList<>(expected.entrySet()), new ArrayList<>(result.entrySet()));
        assertThrows(UnsupportedOperationException.class, () -> result.put(0, 0));
    }

    @ParameterizedTest
    @MethodSource("putAllArrayCases")
    public void testPutAllArray(Object[] elements, Map<Integer, Integer> expected) {
        LinkedHashMap<Integer, Integer> target = new LinkedHashMap<>();
        LinkedHashMap<Integer, Integer> result = MapKit.putAll(target, elements);
        assertSame(target, result);
        assertEquals(expected, target);
    }

    @ParameterizedTest
    @MethodSource("putAllIterableCases")
    public void testPutAllIterable(Iterable<Object> it, Map<Integer, Integer> expected) {
        LinkedHashMap<Integer, Integer> target = new LinkedHashMap<>();
        LinkedHashMap<Integer, Integer> result = MapKit.putAll(target, it);
        assertSame(target, result);
        assertEquals(expected, target);
    }

    @ParameterizedTest
    @MethodSource("resolveChainValueCases")
    public void testResolveChainReturnsFinalValue(Map<Integer, Integer> map, int key, int expected) {
        assertEquals(expected, MapKit.resolveChain(map, key));
    }

    @ParameterizedTest
    @MethodSource("resolveChainNullCases")
    public void testResolveChainReturnsNull(Map<Integer, Integer> map, int key) {
        assertNull(MapKit.resolveChain(map, key));
    }

    @ParameterizedTest
    @MethodSource("supportedMapTypes")
    public void testNewMapSupportedTypes(Type mapType, Class<?> expectedClass) {
        Map<?, ?> map = MapKit.newMap(mapType, 10);
        assertInstanceOf(expectedClass, map);
        assertTrue(map.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("unsupportedMapTypes")
    public void testUnsupportedMapType(Type mapType) {
        assertNull(MapKit.newMap(mapType, 10));
        assertNull(MapKit.mapGenerator(mapType));
    }

    @Test
    public void testNewMapRejectsNegativeCapacity() {
        assertThrows(IllegalArgumentException.class, () -> MapKit.newMap(HashMap.class, -1));
    }

    @ParameterizedTest
    @MethodSource("supportedMapTypes")
    public void testMapGenerator(Type mapType, Class<?> expectedClass) {
        MapGenerator<?, ?> generator = MapKit.mapGenerator(mapType);
        assertNotNull(generator);
        assertInstanceOf(expectedClass, generator.generate(10));
        assertInstanceOf(expectedClass, generator.apply(10));
    }

    @ParameterizedTest
    @MethodSource("entryCases")
    public void testNewEntry(String key, String value) {
        Map.Entry<String, String> entry = MapKit.newEntry(key, value);
        assertEquals(key, entry.getKey());
        assertEquals(value, entry.getValue());
        Map.Entry<String, String> expected = new AbstractMap.SimpleImmutableEntry<>(key, value);
        assertEquals(expected, entry);
        assertEquals(expected.hashCode(), entry.hashCode());
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue("x"));
    }

    private static Map<Integer, Integer> linkedMap(Object... entries) {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            map.put((Integer) entries[i], (Integer) entries[i + 1]);
        }
        return map;
    }

    private static Map<Integer, Integer> chainMap() {
        Map<Integer, Integer> map = new HashMap<>();
        map.put(1, 2);
        map.put(2, 3);
        map.put(10, 11);
        map.put(11, 10);
        map.put(20, 20);
        map.put(6, 7);
        map.put(7, 8);
        map.put(8, 9);
        map.put(9, 8);
        map.put(30, null);
        return map;
    }

    private static Stream<Arguments> isEmptyCases() {
        return Stream.of(
            Arguments.of(null, true),
            Arguments.of(Collections.emptyMap(), true),
            Arguments.of(Collections.singletonMap("key", "value"), false)
        );
    }

    private static Stream<Arguments> toMapArrayCases() {
        return Stream.of(
            Arguments.of(new Object[]{1, 2, 3, 4, 5, 6}, linkedMap(1, 2, 3, 4, 5, 6)),
            Arguments.of(new Object[]{1, 2, 3}, linkedMap(1, 2, 3, null)),
            Arguments.of(new Object[0], linkedMap())
        );
    }

    private static Stream<Arguments> toMapIterableCases() {
        Iterable<Object> iterable = () -> Arrays.<Object>asList(1, 2, 3, 4, 5, 6).iterator();
        return Stream.of(
            Arguments.of(Arrays.asList(1, 2, 3, 4, 5, 6), linkedMap(1, 2, 3, 4, 5, 6)),
            Arguments.of(Arrays.asList(1, 2, 3), linkedMap(1, 2, 3, null)),
            Arguments.of(iterable, linkedMap(1, 2, 3, 4, 5, 6)),
            Arguments.of(Collections.emptyList(), linkedMap())
        );
    }

    private static Stream<Arguments> hashMapCases() {
        Object[] evenArray = {1, 2, 3, 4, 5, 6};
        Object[] oddArray = {1, 2, 3};
        Iterable<Object> iterable = () -> Arrays.<Object>asList(1, 2, 3, 4, 5, 6).iterator();
        return Stream.of(
            Arguments.of((MapFactory) input -> MapKit.toHashMap((Object[]) input),
                evenArray, linkedMap(1, 2, 3, 4, 5, 6)),
            Arguments.of((MapFactory) input -> MapKit.toHashMap((Object[]) input),
                oddArray, linkedMap(1, 2, 3, null)),
            Arguments.of((MapFactory) input -> MapKit.toHashMap((Object[]) input),
                new Object[0], linkedMap()),
            Arguments.of((MapFactory) input -> MapKit.toHashMap((Iterable<?>) input),
                Arrays.asList(1, 2, 3, 4, 5, 6), linkedMap(1, 2, 3, 4, 5, 6)),
            Arguments.of((MapFactory) input -> MapKit.toHashMap((Iterable<?>) input),
                Arrays.asList(1, 2, 3), linkedMap(1, 2, 3, null)),
            Arguments.of((MapFactory) input -> MapKit.toHashMap((Iterable<?>) input),
                iterable, linkedMap(1, 2, 3, 4, 5, 6))
        );
    }

    private static Stream<Arguments> linkedHashMapCases() {
        Object[] evenArray = {1, 2, 3, 4, 5, 6};
        Object[] oddArray = {1, 2, 3};
        Iterable<Object> iterable = () -> Arrays.<Object>asList(1, 2, 3, 4, 5, 6).iterator();
        return Stream.of(
            Arguments.of((MapFactory) input -> MapKit.toLinkedHashMap((Object[]) input),
                evenArray, linkedMap(1, 2, 3, 4, 5, 6)),
            Arguments.of((MapFactory) input -> MapKit.toLinkedHashMap((Object[]) input),
                oddArray, linkedMap(1, 2, 3, null)),
            Arguments.of((MapFactory) input -> MapKit.toLinkedHashMap((Object[]) input),
                new Object[0], linkedMap()),
            Arguments.of((MapFactory) input -> MapKit.toLinkedHashMap((Iterable<?>) input),
                Arrays.asList(1, 2, 3, 4, 5, 6), linkedMap(1, 2, 3, 4, 5, 6)),
            Arguments.of((MapFactory) input -> MapKit.toLinkedHashMap((Iterable<?>) input),
                Arrays.asList(1, 2, 3), linkedMap(1, 2, 3, null)),
            Arguments.of((MapFactory) input -> MapKit.toLinkedHashMap((Iterable<?>) input),
                iterable, linkedMap(1, 2, 3, 4, 5, 6))
        );
    }

    private static Stream<Arguments> toMapWithMappersCases() {
        Map<Integer, Integer> intMap = linkedMap(1, 2, 3, 4, 5, 6);
        Map<Integer, Integer> duplicateMap = linkedMap(1, 2, 3, 4, 5, 6);
        Map<Integer, Integer> nullValueMap = linkedMap(1, null);
        return Stream.of(
            Arguments.of(intMap, (Function<Integer, Integer>) k -> k * 10, (Function<Integer, Integer>) v -> v + 1,
                linkedMap(10, 3, 30, 5, 50, 7)),
            Arguments.of(duplicateMap, (Function<Integer, Integer>) k -> k == 5 ? 3 : k,
                (Function<Integer, Integer>) v -> v, linkedMap(1, 2, 3, 6)),
            Arguments.of(nullValueMap, (Function<Integer, Integer>) k -> k + 10,
                (Function<Integer, Integer>) v -> v, linkedMap(11, null)),
            Arguments.of(linkedMap(1, 2), (Function<Integer, Integer>) k -> null,
                (Function<Integer, Integer>) v -> v, linkedMap(null, 2))
        );
    }

    private static Stream<Arguments> putAllArrayCases() {
        return Stream.of(
            Arguments.of(new Object[]{1, 2, 3, 4, 5, 6}, linkedMap(1, 2, 3, 4, 5, 6)),
            Arguments.of(new Object[]{1, 2, 3}, linkedMap(1, 2, 3, null)),
            Arguments.of(new Object[0], linkedMap())
        );
    }

    private static Stream<Arguments> putAllIterableCases() {
        Iterable<Object> iterable = () -> Arrays.<Object>asList(1, 2, 3, 4, 5, 6).iterator();
        Iterable<Object> oddIterable = () -> Arrays.<Object>asList(1, 2, 3).iterator();
        return Stream.of(
            Arguments.of(Arrays.asList(1, 2, 3, 4, 5, 6), linkedMap(1, 2, 3, 4, 5, 6)),
            Arguments.of(Arrays.asList(1, 2, 3), linkedMap(1, 2, 3, null)),
            Arguments.of(iterable, linkedMap(1, 2, 3, 4, 5, 6)),
            Arguments.of(oddIterable, linkedMap(1, 2, 3, null)),
            Arguments.of(Collections.emptyList(), linkedMap())
        );
    }

    private static Stream<Arguments> resolveChainValueCases() {
        Map<Integer, Integer> map = chainMap();
        return Stream.of(
            Arguments.of(map, 1, 3),
            Arguments.of(map, 2, 3),
            Arguments.of(linkedMap(1, 2), 1, 2)
        );
    }

    private static Stream<Arguments> resolveChainNullCases() {
        Map<Integer, Integer> map = chainMap();
        return Stream.of(
            Arguments.of(map, 3),
            Arguments.of(map, 10),
            Arguments.of(map, 11),
            Arguments.of(map, 20),
            Arguments.of(map, 6),
            Arguments.of(map, 30),
            Arguments.of(Collections.emptyMap(), 1)
        );
    }

    private static Stream<Arguments> supportedMapTypes() {
        Type hashMapType = new TypeRef<HashMap<String, String>>() {}.type();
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

    private static Stream<Type> unsupportedMapTypes() {
        return Stream.of(Object.class, new Type() {});
    }

    private static Stream<Arguments> entryCases() {
        return Stream.of(
            Arguments.of("1", "2"),
            Arguments.of(null, null)
        );
    }
}
