package tests.core.collect;

import internal.test.throwing.ThrowingMap;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.collect.ListEx;
import space.sunqian.fj.collect.MapEx;
import space.sunqian.fj.collect.MapKit;
import space.sunqian.fj.object.convert.ObjectConvertException;
import space.sunqian.fj.object.convert.ObjectConverter;
import space.sunqian.fj.reflect.TypeRef;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MapExTest {

    private static final @Nonnull ObjectConverter NULL_CONVERTER =
        (src, srcType, targetType, converter, options) -> null;

    private Map<String, Object> backing;
    private MapEx<String, Object> mapEx;

    @BeforeEach
    public void setUp() {
        backing = new LinkedHashMap<>();
        mapEx = MapEx.wrap(backing);
    }

    @Test
    public void testWrap() {
        assertSame(ObjectConverter.defaultConverter(), mapEx.converter());
        mapEx.put("k", "v");
        assertEquals("v", backing.get("k"));
        backing.put("k2", "v2");
        assertEquals("v2", mapEx.get("k2"));

        ObjectConverter custom = ObjectConverter.newConverter(ObjectConverter.defaultConverter());
        MapEx<String, Object> wrapped = MapEx.wrap(backing, custom);
        assertSame(custom, wrapped.converter());
        wrapped.put("k3", "v3");
        assertEquals("v3", backing.get("k3"));
    }

    @Test
    public void testMapDelegation() {
        assertTrue(mapEx.isEmpty());
        assertEquals(0, mapEx.size());
        assertNull(mapEx.put("a", 1));
        assertFalse(mapEx.isEmpty());
        assertEquals(1, mapEx.size());
        assertTrue(mapEx.containsKey("a"));
        assertTrue(mapEx.containsValue(1));
        assertEquals(1, mapEx.get("a"));
        assertEquals(1, mapEx.getOrDefault("a", 2));
        assertEquals(2, mapEx.getOrDefault("z", 2));
        mapEx.putAll(MapKit.toMap("b", 2));
        assertEquals(2, mapEx.get("b"));
        assertEquals(1, mapEx.putIfAbsent("a", 9));
        assertNull(mapEx.putIfAbsent("c", 3));
        assertTrue(mapEx.replace("a", 1, 10));
        assertFalse(mapEx.replace("a", 1, 11));
        assertEquals(10, mapEx.replace("a", 12));
        assertTrue(mapEx.remove("c", 3));
        assertFalse(mapEx.remove("c", 3));
        assertEquals(12, mapEx.remove("a"));
        assertEquals(4, mapEx.computeIfAbsent("d", key -> 4));
        assertEquals(4, mapEx.computeIfAbsent("d", key -> 5));
        assertEquals(40, mapEx.computeIfPresent("d", (key, value) -> 40));
        assertNull(mapEx.computeIfPresent("missing", (key, value) -> 40));
        assertEquals(5, mapEx.compute("d", (key, value) -> 5));
        assertEquals(6, mapEx.merge("d", 1, (oldValue, value) -> (Integer) oldValue + (Integer) value));

        AtomicInteger visited = new AtomicInteger();
        mapEx.forEach((key, value) -> visited.incrementAndGet());
        assertEquals(mapEx.size(), visited.get());
        mapEx.replaceAll((key, value) -> value);

        Set<String> keys = mapEx.keySet();
        Collection<Object> values = mapEx.values();
        Set<Map.Entry<String, Object>> entries = mapEx.entrySet();
        assertEquals(mapEx.size(), keys.size());
        assertEquals(mapEx.size(), values.size());
        assertEquals(mapEx.size(), entries.size());
        assertEquals(backing.toString(), mapEx.toString());
        assertTrue(mapEx.equals(backing));
        assertTrue(backing.equals(mapEx));
        assertFalse(mapEx.equals(""));
        assertEquals(backing.hashCode(), mapEx.hashCode());

        mapEx.clear();
        assertTrue(mapEx.isEmpty());
    }

    @Test
    public void testGetObjectOverloads() {
        backing.put("str", "42");
        backing.put("nullValue", null);
        backing.put("list", new ArrayList<>(Arrays.asList(1, 2)));
        backing.put("map", MapKit.toMap("a", 1));

        assertEquals("42", mapEx.getObject("str", String.class));
        assertNull(mapEx.getObject("missing", String.class));
        assertEquals("42", mapEx.getObject("str", String.class, "d"));
        assertEquals("d", mapEx.getObject("missing", String.class, "d"));
        assertEquals("d", mapEx.getObject("nullValue", String.class, "d"));

        assertEquals(Arrays.asList(1, 2), mapEx.getObject("list", new TypeRef<List<Integer>>() {}));
        assertNull(mapEx.getObject("missing", new TypeRef<String>() {}));
        assertEquals("42", mapEx.getObject("str", new TypeRef<String>() {}, "d"));
        assertEquals("d", mapEx.getObject("missing", new TypeRef<String>() {}, "d"));

        MapEx<String, Object> nullConverterMap = MapEx.wrap(backing, NULL_CONVERTER);
        assertNull(nullConverterMap.getObject("str", String.class));
        assertEquals("d", nullConverterMap.getObject("str", String.class, "d"));
        assertEquals("d", nullConverterMap.getObject("str", new TypeRef<String>() {}, "d"));

        backing.put("bad", "abc");
        assertThrows(ObjectConvertException.class, () -> mapEx.getInt("bad"));
        assertThrows(
            UnsupportedOperationException.class,
            () -> MapEx.wrap(new ThrowingMap<>()).getInt("key")
        );
    }

    @Test
    public void testPrimitiveGetters() {
        backing.put("str", "text");
        backing.put("nullValue", null);
        backing.put("int", 7);
        backing.put("long", 8L);
        backing.put("float", 1.5F);
        backing.put("double", 2.5);
        backing.put("decimal", "3.5");
        backing.put("bool", true);

        assertEquals("text", mapEx.getString("str"));
        assertNull(mapEx.getString("missing"));
        assertEquals("text", mapEx.getString("str", "d"));
        assertEquals("d", mapEx.getString("missing", "d"));
        assertEquals("d", mapEx.getString("nullValue", "d"));

        assertEquals(7, mapEx.getInt("int"));
        assertEquals(0, mapEx.getInt("missing"));
        assertEquals(7, mapEx.getInt("int", 9));
        assertEquals(9, mapEx.getInt("missing", 9));

        assertEquals(8L, mapEx.getLong("long"));
        assertEquals(0L, mapEx.getLong("missing"));
        assertEquals(8L, mapEx.getLong("long", 9L));
        assertEquals(9L, mapEx.getLong("missing", 9L));

        assertEquals(1.5F, mapEx.getFloat("float"));
        assertEquals(0.0F, mapEx.getFloat("missing"));
        assertEquals(1.5F, mapEx.getFloat("float", 9.0F));
        assertEquals(9.0F, mapEx.getFloat("missing", 9.0F));

        assertEquals(2.5, mapEx.getDouble("double"));
        assertEquals(0.0, mapEx.getDouble("missing"));
        assertEquals(2.5, mapEx.getDouble("double", 9.0));
        assertEquals(9.0, mapEx.getDouble("missing", 9.0));

        assertEquals(new BigDecimal("3.5"), mapEx.getBigDecimal("decimal"));
        assertNull(mapEx.getBigDecimal("missing"));
        assertEquals(new BigDecimal("3.5"), mapEx.getBigDecimal("decimal", BigDecimal.ONE));
        assertEquals(BigDecimal.ONE, mapEx.getBigDecimal("missing", BigDecimal.ONE));

        assertTrue(mapEx.getBoolean("bool"));
        assertFalse(mapEx.getBoolean("missing"));
        assertTrue(mapEx.getBoolean("bool", false));
        assertTrue(mapEx.getBoolean("missing", true));
    }

    @Test
    public void testGetMapExOverloads() {
        backing.put("m", MapKit.toMap("a", "1"));
        backing.put("nullValue", null);
        MapEx<Object, Object> defaultMap = MapEx.wrap(new LinkedHashMap<>());
        MapEx<String, Integer> defaultTyped = MapEx.wrap(new LinkedHashMap<>());
        Class<? extends Map<String, Integer>> mapClass = StringIntegerMap.class;

        MapEx<Object, Object> byClass = mapEx.getMapEx("m", ObjectMap.class);
        assertEquals("1", byClass.getString("a"));
        assertSame(mapEx.converter(), byClass.converter());
        assertNull(mapEx.getMapEx("missing", ObjectMap.class));
        assertNull(mapEx.getMapEx("nullValue", ObjectMap.class));
        assertSame(defaultMap, mapEx.getMapEx("missing", ObjectMap.class, defaultMap));
        MapEx<String, Integer> typedByClass = mapEx.getMapEx("m", mapClass);
        assertEquals(1, typedByClass.get("a"));
        assertSame(defaultTyped, mapEx.getMapEx("missing", mapClass, defaultTyped));

        TypeRef<Map<String, Integer>> typeRef = new TypeRef<Map<String, Integer>>() {};
        MapEx<String, Integer> typed = mapEx.getMapEx("m", typeRef);
        assertEquals(1, typed.get("a"));
        assertSame(mapEx.converter(), typed.converter());
        assertNull(mapEx.getMapEx("missing", typeRef));
        assertSame(defaultTyped, mapEx.getMapEx("missing", typeRef, defaultTyped));

        MapEx<String, Object> nullConverterMap = MapEx.wrap(backing, NULL_CONVERTER);
        assertNull(nullConverterMap.getMapEx("m", ObjectMap.class));
        assertSame(defaultMap, nullConverterMap.getMapEx("m", ObjectMap.class, defaultMap));
        assertSame(defaultTyped, nullConverterMap.getMapEx("m", typeRef, defaultTyped));
    }

    @Test
    public void testGetListExOverloads() {
        backing.put("l", new ArrayList<>(Arrays.asList("1", "2")));
        backing.put("nullValue", null);
        ListEx<Object> defaultList = ListEx.wrap(new ArrayList<>());
        ListEx<Integer> defaultTyped = ListEx.wrap(new ArrayList<>());
        Class<? extends List<Integer>> listClass = IntegerArrayList.class;

        ListEx<Object> byClass = mapEx.getListEx("l", ObjectList.class);
        assertEquals(1, byClass.getInt(0));
        assertSame(mapEx.converter(), byClass.converter());
        assertNull(mapEx.getListEx("missing", ObjectList.class));
        assertNull(mapEx.getListEx("nullValue", ObjectList.class));
        assertSame(defaultList, mapEx.getListEx("missing", ObjectList.class, defaultList));
        ListEx<Integer> typedByClass = mapEx.getListEx("l", listClass);
        assertEquals(1, typedByClass.get(0));
        assertSame(defaultTyped, mapEx.getListEx("missing", listClass, defaultTyped));

        TypeRef<List<Integer>> typeRef = new TypeRef<List<Integer>>() {};
        ListEx<Integer> typed = mapEx.getListEx("l", typeRef);
        assertEquals(1, typed.get(0));
        assertSame(mapEx.converter(), typed.converter());
        assertNull(mapEx.getListEx("missing", typeRef));
        assertSame(defaultTyped, mapEx.getListEx("missing", typeRef, defaultTyped));

        MapEx<String, Object> nullConverterMap = MapEx.wrap(backing, NULL_CONVERTER);
        assertNull(nullConverterMap.getListEx("l", ObjectList.class));
        assertSame(defaultList, nullConverterMap.getListEx("l", ObjectList.class, defaultList));
        assertSame(defaultTyped, nullConverterMap.getListEx("l", typeRef, defaultTyped));
    }

    @Test
    public void testUnsupportedCollectionSubtypeConversion() {
        backing.put("m", MapKit.toMap("a", "1"));
        backing.put("l", new ArrayList<>(Arrays.asList("1", "2")));
        assertThrows(ObjectConvertException.class, () -> mapEx.getMapEx("m", IntOnlyMap.class));
        assertThrows(
            ObjectConvertException.class,
            () -> mapEx.getObject("l", new TypeRef<IntOnlyList>() {})
        );
    }

    @Test
    public void testToObject() {
        backing.put("str111", "1111");
        ObjectConverter custom = ObjectConverter.newConverter(ObjectConverter.defaultConverter());

        assertEquals(new Cls("1111"), mapEx.toObject(Cls.class));
        assertEquals(new Cls("1111"), mapEx.toObject(Cls.class, custom));
        assertEquals(new Cls("1111"), mapEx.toObject(new TypeRef<Cls>() {}));
        assertEquals(new Cls("1111"), mapEx.toObject(new TypeRef<Cls>() {}, custom));
        assertThrows(
            ObjectConvertException.class,
            () -> MapEx.wrap(new ThrowingMap<>()).toObject(Cls.class)
        );
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Cls {
        private String str111;
    }

    public static class StringIntegerMap extends LinkedHashMap<String, Integer> {
    }

    public static class ObjectMap extends LinkedHashMap<Object, Object> {
    }

    public static class ObjectList extends ArrayList<Object> {
    }

    public static class IntOnlyMap extends LinkedHashMap<String, Integer> {
        public IntOnlyMap(int initialCapacity) {
            super(initialCapacity);
        }
    }

    public static class IntegerArrayList extends ArrayList<Integer> {
    }

    public static class IntOnlyList extends ArrayList<Integer> {
        public IntOnlyList(int initialCapacity) {
            super(initialCapacity);
        }
    }
}
