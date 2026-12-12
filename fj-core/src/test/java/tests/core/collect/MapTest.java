package tests.core.collect;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.Fj;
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
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MapTest {

    @Test
    public void testEmpty() {
        {
            // empty map
            assertTrue(MapKit.isEmpty(Collections.emptyMap()));
        }
        {
            // null map
            assertTrue(MapKit.isEmpty((Map<?, ?>) null));
        }
        {
            // non-empty map
            assertFalse(MapKit.isEmpty(Collections.singletonMap("key", "value")));
        }
    }

    @Test
    public void testMap() {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        map.put(1, 2);
        map.put(3, 4);
        map.put(5, 6);
        assertEquals(MapKit.toMap(1, 2, 3, 4, 5, 6), map);
        assertThrows(UnsupportedOperationException.class, () -> MapKit.toMap(1, 2, 3, 4, 5, 6).put(7, 8));
    }

    @Test
    public void testNewMap() {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        map.put(1, 2);
        map.put(3, 4);
        map.put(5, 6);
        assertEquals(MapKit.toHashMap(1, 2, 3, 4, 5, 6), new HashMap<>(map));
        assertEquals(HashMap.class, MapKit.toHashMap(1, 2, 3, 4, 5, 6).getClass());
        assertEquals(MapKit.toLinkedHashMap(1, 2, 3, 4, 5, 6), new LinkedHashMap<>(map));
        assertEquals(LinkedHashMap.class, MapKit.toLinkedHashMap(1, 2, 3, 4, 5, 6).getClass());

        // newMap
        assertInstanceOf(HashMap.class, MapKit.newMap(Map.class, 10));
        assertInstanceOf(HashMap.class, MapKit.newMap(AbstractMap.class, 10));
        assertInstanceOf(LinkedHashMap.class, MapKit.newMap(LinkedHashMap.class, 10));
        assertInstanceOf(HashMap.class, MapKit.newMap(HashMap.class, 10));
        assertInstanceOf(TreeMap.class, MapKit.newMap(TreeMap.class, 10));
        assertInstanceOf(ConcurrentHashMap.class, MapKit.newMap(ConcurrentMap.class, 10));
        assertInstanceOf(ConcurrentHashMap.class, MapKit.newMap(ConcurrentHashMap.class, 10));
        assertInstanceOf(Hashtable.class, MapKit.newMap(Hashtable.class, 10));
        assertInstanceOf(ConcurrentSkipListMap.class, MapKit.newMap(ConcurrentSkipListMap.class, 10));
        assertNull(MapKit.newMap(Object.class, 10));
        assertInstanceOf(HashMap.class, MapKit.newMap(new TypeRef<HashMap<String, String>>() {}.type(), 10));
        assertThrows(IllegalArgumentException.class, () -> MapKit.newMap(HashMap.class, -1));
        assertNull(MapKit.newMap(new Type() {}, 10));
    }

    @Test
    public void testToMap() {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        map.put(1, 2);
        map.put(3, 4);
        map.put(5, 6);
        List<Object> list = Arrays.asList(1, 2, 3, 4, 5, 6);
        assertEquals(MapKit.toMap(list), new LinkedHashMap<>(map));
        assertThrows(UnsupportedOperationException.class, () -> MapKit.toMap(list).put(7, 8));

        assertEquals(MapKit.toHashMap(list), new HashMap<>(map));
        assertNotSame(MapKit.toHashMap(list), new HashMap<>(map));
        assertEquals(HashMap.class, MapKit.toHashMap(list).getClass());
        assertEquals(MapKit.toHashMap(list::iterator), new HashMap<>(map));
        assertNotSame(MapKit.toHashMap(list::iterator), new HashMap<>(map));
        assertEquals(HashMap.class, MapKit.toHashMap(list::iterator).getClass());

        assertEquals(MapKit.toLinkedHashMap(list), new LinkedHashMap<>(map));
        assertNotSame(MapKit.toLinkedHashMap(list), new LinkedHashMap<>(map));
        assertEquals(LinkedHashMap.class, MapKit.toLinkedHashMap(list).getClass());
        assertEquals(MapKit.toLinkedHashMap(list::iterator), new LinkedHashMap<>(map));
        assertNotSame(MapKit.toLinkedHashMap(list::iterator), new LinkedHashMap<>(map));
        assertEquals(LinkedHashMap.class, MapKit.toLinkedHashMap(list::iterator).getClass());

        Map<Integer, Integer> intMap = new LinkedHashMap<>();
        intMap.put(1, 2);
        intMap.put(3, 4);
        intMap.put(5, 6);
        Map<String, String> strMap1 = MapKit.toMap(
            intMap,
            Object::toString,
            Object::toString
        );
        assertEquals(strMap1, MapKit.toMap(Arrays.asList("1", "2", "3", "4", "5", "6")));
        Map<String, String> strMap2 = MapKit.toMap(
            intMap,
            k -> Fj.equals(k, 5) ? "3" : k.toString(),
            Object::toString
        );
        assertEquals(strMap2, MapKit.toMap(Arrays.asList("1", "2", "3", "6")));
        Map<Integer, String> nullValueMap = new LinkedHashMap<>();
        nullValueMap.put(1, null);
        Map<String, String> mappedNullValue = MapKit.toMap(nullValueMap, Object::toString, v -> v);
        assertTrue(mappedNullValue.containsKey("1"));
        assertNull(mappedNullValue.get("1"));
        assertThrows(UnsupportedOperationException.class, () -> strMap2.put("", ""));
    }

    @Test
    public void testPutAll() {
        testPutAll(6);
        testPutAll(7);
    }

    private static void testPutAll(int size) {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        int i = 1;
        while (true) {
            int k = i++;
            int v = i++;
            if (v < size) {
                map.put(k, v);
            } else {
                map.put(k, v == size ? v : null);
                break;
            }
        }
        List<Object> list = new ArrayList<>();
        i = 1;
        for (int j = 0; j < size; j++) {
            list.add(i++);
        }
        assertEquals(MapKit.putAll(new LinkedHashMap<>(), list), new LinkedHashMap<>(map));
        assertEquals(MapKit.putAll(new LinkedHashMap<>(), list.toArray()), new LinkedHashMap<>(map));
        assertEquals(MapKit.putAll(new LinkedHashMap<>(), list::iterator), new LinkedHashMap<>(map));
    }

    @Test
    public void testResolveChain() {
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
        assertEquals(3, MapKit.resolveChain(map, 1));
        assertEquals(3, MapKit.resolveChain(map, 2));
        assertNull(MapKit.resolveChain(map, 3));
        assertNull(MapKit.resolveChain(map, 10));
        assertNull(MapKit.resolveChain(map, 11));
        assertEquals(null, MapKit.resolveChain(map, 20));
        assertEquals(null, MapKit.resolveChain(map, 6));
    }

    @Test
    public void testEntry() {
        Map.Entry<String, String> entry = MapKit.newEntry("1", "2");
        assertEquals("1", entry.getKey());
        assertEquals("2", entry.getValue());
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue("3"));
        assertEquals(entry, MapKit.newEntry("1", "2"));
        assertEquals(entry.hashCode(), MapKit.newEntry("1", "2").hashCode());
    }
}
