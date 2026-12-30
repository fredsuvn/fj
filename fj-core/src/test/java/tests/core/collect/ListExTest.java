package tests.core.collect;

import internal.test.throwing.ThrowingList;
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
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Spliterator;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ListExTest {

    private static final @Nonnull ObjectConverter NULL_CONVERTER =
        (src, srcType, targetType, converter, options) -> null;

    private static final @Nonnull ObjectConverter IDENTITY_CONVERTER =
        (src, srcType, targetType, converter, options) -> src;

    private List<Object> backing;
    private ListEx<Object> listEx;

    @BeforeEach
    public void setUp() {
        backing = new ArrayList<>();
        listEx = ListEx.wrap(backing);
    }

    @Test
    public void testWrap() {
        assertSame(ObjectConverter.defaultConverter(), listEx.converter());
        listEx.add("v");
        assertEquals("v", backing.get(0));
        backing.add("v2");
        assertEquals("v2", listEx.get(1));

        ObjectConverter custom = ObjectConverter.newConverter(ObjectConverter.defaultConverter());
        ListEx<Object> wrapped = ListEx.wrap(backing, custom);
        assertSame(custom, wrapped.converter());
        wrapped.add("v3");
        assertEquals("v3", backing.get(2));
    }

    @Test
    public void testListDelegation() {
        assertTrue(listEx.isEmpty());
        assertEquals(0, listEx.size());
        assertTrue(listEx.add("a"));
        assertTrue(listEx.contains("a"));
        Iterator<Object> iterator = listEx.iterator();
        assertTrue(iterator.hasNext());
        assertEquals("a", iterator.next());
        assertArrayEquals(new Object[]{"a"}, listEx.toArray());
        assertArrayEquals(new String[]{"a"}, listEx.toArray(new String[0]));
        assertTrue(listEx.addAll(Arrays.asList("b", "c")));
        listEx.add(1, "x");
        assertEquals("x", listEx.get(1));
        assertEquals("x", listEx.set(1, "y"));
        listEx.add(1, "z");
        assertEquals(1, listEx.indexOf("z"));
        assertEquals(1, listEx.lastIndexOf("z"));
        assertTrue(listEx.containsAll(Arrays.asList("y", "c")));
        assertEquals(Arrays.asList("a", "z"), listEx.subList(0, 2));

        ListIterator<Object> listIterator = listEx.listIterator();
        assertTrue(listIterator.hasNext());
        ListIterator<Object> fromIndex = listEx.listIterator(0);
        assertEquals("a", fromIndex.next());
        Spliterator<Object> spliterator = listEx.spliterator();
        assertEquals(listEx.size(), spliterator.estimateSize());
        assertEquals(listEx.size(), listEx.stream().count());
        assertEquals(listEx.size(), listEx.parallelStream().count());
        AtomicInteger visited = new AtomicInteger();
        listEx.forEach(value -> visited.incrementAndGet());
        assertEquals(listEx.size(), visited.get());

        assertEquals("z", listEx.remove(1));
        assertTrue(listEx.remove("b"));
        assertFalse(listEx.remove("missing"));
        assertTrue(listEx.removeAll(Collections.singletonList("c")));
        assertFalse(listEx.retainAll(Arrays.asList("a", "y")));
        listEx.replaceAll(value -> value + "!");
        listEx.sort(Comparator.comparing(Object::toString));
        assertEquals(Arrays.asList("a!", "y!"), listEx);
        assertFalse(listEx.removeIf(value -> false));
        assertEquals(backing.toString(), listEx.toString());
        assertTrue(listEx.equals(backing));
        assertFalse(listEx.equals(""));
        assertEquals(backing.hashCode(), listEx.hashCode());
        assertTrue(listEx.removeIf(value -> true));
        assertTrue(listEx.isEmpty());

        listEx.addAll(Arrays.asList("a", "b"));
        assertTrue(listEx.addAll(1, Collections.singletonList("c")));
        listEx.clear();
        assertTrue(listEx.isEmpty());
    }

    @Test
    public void testGetObjectOverloads() {
        backing.addAll(Arrays.asList("42", null, Arrays.asList(1, 2), MapKit.toMap("a", 1)));

        assertEquals(42, listEx.getObject(0, Integer.class));
        assertNull(listEx.getObject(99, String.class));
        assertEquals(42, listEx.getObject(0, Integer.class, 7));
        assertEquals("d", listEx.getObject(99, String.class, "d"));
        assertEquals("d", listEx.getObject(1, String.class, "d"));

        assertEquals(Arrays.asList(1, 2), listEx.getObject(2, new TypeRef<List<Integer>>() {}));
        assertEquals(1, listEx.getObject(3, new TypeRef<Map<String, Object>>() {}).get("a"));
        assertNull(listEx.getObject(99, new TypeRef<String>() {}));
        assertEquals("42", listEx.getObject(0, new TypeRef<String>() {}, "d"));
        assertEquals("d", listEx.getObject(99, new TypeRef<String>() {}, "d"));

        ListEx<Object> nullConverterList = ListEx.wrap(backing, NULL_CONVERTER);
        assertNull(nullConverterList.getObject(0, String.class));
        assertEquals("d", nullConverterList.getObject(0, String.class, "d"));
        assertEquals("d", nullConverterList.getObject(0, new TypeRef<String>() {}, "d"));

        backing.add("abc");
        assertThrows(ObjectConvertException.class, () -> listEx.getInt(4));
        assertThrows(
            UnsupportedOperationException.class,
            () -> ListEx.wrap(new ThrowingList<>()).getInt(0)
        );
    }

    @Test
    public void testPrimitiveGetters() {
        backing.addAll(Arrays.asList("text", null, 7, 8L, 1.5F, 2.5, "3.5", true));

        assertEquals("text", listEx.getString(0));
        assertNull(listEx.getString(99));
        assertEquals("text", listEx.getString(0, "d"));
        assertEquals("d", listEx.getString(99, "d"));
        assertEquals("d", listEx.getString(1, "d"));

        assertEquals(7, listEx.getInt(2));
        assertEquals(0, listEx.getInt(99));
        assertEquals(7, listEx.getInt(2, 9));
        assertEquals(9, listEx.getInt(99, 9));

        assertEquals(8L, listEx.getLong(3));
        assertEquals(0L, listEx.getLong(99));
        assertEquals(8L, listEx.getLong(3, 9L));
        assertEquals(9L, listEx.getLong(99, 9L));

        assertEquals(1.5F, listEx.getFloat(4));
        assertEquals(0.0F, listEx.getFloat(99));
        assertEquals(1.5F, listEx.getFloat(4, 9.0F));
        assertEquals(9.0F, listEx.getFloat(99, 9.0F));

        assertEquals(2.5, listEx.getDouble(5));
        assertEquals(0.0, listEx.getDouble(99));
        assertEquals(2.5, listEx.getDouble(5, 9.0));
        assertEquals(9.0, listEx.getDouble(99, 9.0));

        assertEquals(new BigDecimal("3.5"), listEx.getBigDecimal(6));
        assertNull(listEx.getBigDecimal(99));
        assertEquals(new BigDecimal("3.5"), listEx.getBigDecimal(6, BigDecimal.ONE));
        assertEquals(BigDecimal.ONE, listEx.getBigDecimal(99, BigDecimal.ONE));

        assertTrue(listEx.getBoolean(7));
        assertFalse(listEx.getBoolean(99));
        assertTrue(listEx.getBoolean(7, false));
        assertTrue(listEx.getBoolean(99, true));
    }

    @Test
    public void testGetMapExOverloads() {
        backing.add(MapKit.toMap("a", "1"));
        backing.add(null);
        MapEx<Object, Object> defaultMap = MapEx.wrap(new LinkedHashMap<>());
        MapEx<String, Integer> defaultTyped = MapEx.wrap(new LinkedHashMap<>());
        Class<? extends Map<String, Integer>> mapClass = StringIntegerMap.class;

        MapEx<Object, Object> byClass = listEx.getMapEx(0, ObjectMap.class);
        assertEquals("1", byClass.getString("a"));
        assertSame(listEx.converter(), byClass.converter());
        assertNull(listEx.getMapEx(99, ObjectMap.class));
        assertNull(listEx.getMapEx(1, ObjectMap.class));
        assertSame(defaultMap, listEx.getMapEx(99, ObjectMap.class, defaultMap));
        MapEx<String, Integer> typedByClass = listEx.getMapEx(0, mapClass);
        assertEquals(1, typedByClass.get("a"));
        assertSame(defaultTyped, listEx.getMapEx(99, mapClass, defaultTyped));

        TypeRef<Map<String, Integer>> typeRef = new TypeRef<Map<String, Integer>>() {};
        MapEx<String, Integer> typed = listEx.getMapEx(0, typeRef);
        assertEquals(1, typed.get("a"));
        assertSame(listEx.converter(), typed.converter());
        assertNull(listEx.getMapEx(99, typeRef));
        assertSame(defaultTyped, listEx.getMapEx(99, typeRef, defaultTyped));

        ListEx<Object> nullConverterList = ListEx.wrap(backing, NULL_CONVERTER);
        assertNull(nullConverterList.getMapEx(0, ObjectMap.class));
        assertSame(defaultMap, nullConverterList.getMapEx(0, ObjectMap.class, defaultMap));
        assertSame(defaultTyped, nullConverterList.getMapEx(0, typeRef, defaultTyped));
    }

    @Test
    public void testGetListExOverloads() {
        backing.add(Arrays.asList("1", "2"));
        backing.add(null);
        ListEx<Object> defaultList = ListEx.wrap(new ArrayList<>());
        ListEx<Integer> defaultTyped = ListEx.wrap(new ArrayList<>());
        Class<? extends List<Integer>> listClass = IntegerArrayList.class;

        ListEx<Object> byClass = listEx.getListEx(0, ObjectList.class);
        assertEquals(1, byClass.getInt(0));
        assertSame(listEx.converter(), byClass.converter());
        assertNull(listEx.getListEx(99, ObjectList.class));
        assertNull(listEx.getListEx(1, ObjectList.class));
        assertSame(defaultList, listEx.getListEx(99, ObjectList.class, defaultList));
        ListEx<Integer> typedByClass = listEx.getListEx(0, listClass);
        assertEquals(1, typedByClass.get(0));
        assertSame(defaultTyped, listEx.getListEx(99, listClass, defaultTyped));

        TypeRef<List<Integer>> typeRef = new TypeRef<List<Integer>>() {};
        ListEx<Integer> typed = listEx.getListEx(0, typeRef);
        assertEquals(1, typed.get(0));
        assertSame(listEx.converter(), typed.converter());
        assertNull(listEx.getListEx(99, typeRef));
        assertSame(defaultTyped, listEx.getListEx(99, typeRef, defaultTyped));

        ListEx<Object> nullConverterList = ListEx.wrap(backing, NULL_CONVERTER);
        assertNull(nullConverterList.getListEx(0, ObjectList.class));
        assertSame(defaultList, nullConverterList.getListEx(0, ObjectList.class, defaultList));
        assertSame(defaultTyped, nullConverterList.getListEx(0, typeRef, defaultTyped));
    }

    @Test
    public void testToTypedList() {
        backing.add(MapKit.toMap("str111", "1111"));
        backing.add(MapKit.toMap("str111", "2222"));

        List<Cls> byClass = listEx.toTypedList(Cls.class);
        assertEquals(Arrays.asList(new Cls("1111"), new Cls("2222")), byClass);
        assertNotSame(backing, byClass);
        byClass.clear();
        assertEquals(2, backing.size());

        List<Cls> byTypeRef = listEx.toTypedList(new TypeRef<Cls>() {});
        assertEquals(Arrays.asList(new Cls("1111"), new Cls("2222")), byTypeRef);

        List<Object> withNull = new ArrayList<>(Collections.singletonList(null));
        assertEquals(Collections.singletonList(null), ListEx.wrap(withNull).toTypedList(String.class));
        assertTrue(ListEx.wrap(new ArrayList<>()).toTypedList(String.class).isEmpty());

        backing.add("abc");
        assertThrows(ObjectConvertException.class, () -> listEx.toTypedList(Integer.class));
    }

    @Test
    public void testToTypedArray() {
        backing.add(MapKit.toMap("str111", "1111"));
        backing.add(MapKit.toMap("str111", "2222"));

        Cls[] byClass = listEx.toTypedArray(Cls.class);
        assertArrayEquals(new Cls[]{new Cls("1111"), new Cls("2222")}, byClass);
        assertNotSame(backing, byClass);

        Cls[] byTypeRef = listEx.toTypedArray(new TypeRef<Cls>() {});
        assertArrayEquals(new Cls[]{new Cls("1111"), new Cls("2222")}, byTypeRef);
        assertEquals(0, ListEx.wrap(new ArrayList<>()).toTypedArray(String.class).length);

        ListEx<Object> identityList = ListEx.wrap(backing, IDENTITY_CONVERTER);
        GenericRefHolder<String> holder = new GenericRefHolder<>();
        Object[] genericArray = identityList.toTypedArray(holder.ref());
        assertInstanceOf(Object[].class, genericArray);
        assertEquals(2, genericArray.length);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Cls {
        private String str111;
    }

    private static class GenericRefHolder<T> {

        TypeRef<T> ref() {
            return new TypeRef<T>() {};
        }
    }

    public static class StringIntegerMap extends LinkedHashMap<String, Integer> {
    }

    public static class ObjectMap extends LinkedHashMap<Object, Object> {
    }

    public static class ObjectList extends ArrayList<Object> {
    }

    public static class IntegerArrayList extends ArrayList<Integer> {
    }
}
