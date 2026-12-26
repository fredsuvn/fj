package tests.core.object.bean;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.object.bean.BeanException;
import space.sunqian.fj.object.bean.MapType;
import space.sunqian.fj.object.bean.ModelType;
import space.sunqian.fj.reflect.TypeRef;

import java.lang.reflect.Type;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static internal.test.FjTester.printFor;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MapTypeTest {

    @Test
    public void testMapTypeBasicProperties() throws Exception {
        MapType meta = MapType.of(HelloMap.class);
        verifyMapTypeBasic(meta, HelloMap.class, String.class, Long.class);
        assertTrue(meta instanceof ModelType);
        assertTrue(meta instanceof Type);
        assertEquals(meta.genericType().getTypeName(), meta.getTypeName());
        printFor("MapType toString", meta);
        assertEquals(
            meta.genericType().getTypeName(),
            meta.toString()
        );
        assertThrows(BeanException.class, () -> MapType.of(String.class));
        assertThrows(BeanException.class, () -> MapType.of(meta));
    }

    @Test
    public void testMapTypeEqualHashCode() throws Exception {
        MapType m1 = MapType.of(Map.class);
        MapType m2 = MapType.of(Map.class);
        assertEquals(m1, m2);
        assertTrue(m1.equals(m1));
        assertFalse(m1.equals(""));
        MapType m3 = MapType.of(new TypeRef<Map<String, Integer>>() {}.type());
        assertNotEquals(m1, m3);
        assertNotEquals(m3, m1);
        assertEquals(m1.genericType().hashCode(), m1.hashCode());
    }

    @Test
    public void testMapTypeCached() {
        assertSame(MapType.of(Map.class), MapType.of(Map.class));
    }

    private void verifyMapTypeBasic(
        MapType meta,
        Class<?> expectedType,
        Class<?> expectedKeyType,
        Class<?> expectedValueType
    ) {
        assertEquals(expectedType, meta.genericType());
        assertEquals(expectedType, meta.rawType());
        assertEquals(expectedKeyType, meta.keyType());
        assertEquals(expectedValueType, meta.valueType());
    }

    public static class HelloMap extends AbstractMap<String, Long> {
        @Override
        public Set<Entry<String, Long>> entrySet() {
            return Collections.emptySet();
        }
    }
}
