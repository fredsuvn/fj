package tests.core.data;

import internal.test.FjTester;
import static internal.test.FjTester.*;

import internal.test.throwing.ThrowingMap;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.collect.MapKit;
import space.sunqian.fj.data.DataException;
import space.sunqian.fj.data.DataMap;
import space.sunqian.fj.reflect.TypeKit;
import space.sunqian.fj.reflect.TypeRef;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DataMapTest {

    private DataMap dataMap;

    @BeforeEach
    public void setUp() {
        dataMap = DataMap.newMap();
    }

    @Test
    public void testDataMapBasicOperations() {
        dataMap.put("1", 1111);
        testEqualityOperations();
        testToStringOperation();
    }

    @Test
    public void testDataMapConversions() {
        dataMap.put("1", 1111);
        testGetOperations();
        testTypeConversions();
        testErrorHandling();
    }

    @Test
    public void testDataMapToObject() {
        dataMap.put("str111", "1111");
        testToObjectWithClass();
        testToObjectWithTypeRef();
    }

    @Test
    public void testDataMapPureRead() {
        Map<String, Object> source = MapKit.toMap("k", "v");
        DataMap readOnly = DataMap.wrap(Collections.unmodifiableMap(source));
        assertEquals("v", readOnly.get("k", String.class, null));
        assertNull(readOnly.get("missing", String.class, null));
        assertEquals("d", readOnly.get("missing", String.class, "d"));
    }

    @Test
    public void testDataMapWrapper() throws Exception {
        Type[] mapTypes = Map.class.getTypeParameters();
        for (Method method : DataMap.class.getMethods()) {
            if (method.getDeclaringClass().equals(DataMap.class)) {
                continue;
            }
            Type[] parameters = method.getGenericParameterTypes();
            Object[] args = new Object[parameters.length];
            for (int i = 0; i < parameters.length; i++) {
                Class<?> cls;
                if (parameters[i].equals(mapTypes[0])) {
                    cls = String.class;
                } else if (parameters[i].equals(mapTypes[1])) {
                    cls = Object.class;
                } else {
                    cls = TypeKit.getRawClass(parameters[i]);
                }
                args[i] = FjTester.dummy(cls);
            }
            try {
                method.invoke(dataMap, args);
            } catch (Exception e) {
                // Ignore possible exceptions as we're just testing method invocation
            }
        }
    }

    private void testEqualityOperations() {
        assertEquals(
            DataMap.wrap(MapKit.toMap("1", 1111)),
            dataMap
        );
        assertTrue(dataMap.contentEquals(DataMap.wrap(MapKit.toMap("1", 1111))));
        assertTrue(dataMap.equals(MapKit.toMap("1", 1111)));
        assertFalse(dataMap.equals(""));
    }

    private void testToStringOperation() {
        assertEquals(
            dataMap.toString(),
            MapKit.toLinkedHashMap("1", 1111).toString()
        );
    }

    private void testGetOperations() {
        assertEquals(1111, dataMap.get("1"));
        assertEquals(2222, dataMap.get("2", 2222));
        assertNull(dataMap.get("2", null));
    }

    private void testTypeConversions() {
        assertEquals("1111", dataMap.getString("1"));
        assertEquals("2222", dataMap.getString("2", "2222"));
        assertEquals(1111, dataMap.getInt("1"));
        assertEquals(2222, dataMap.getInt("2", 2222));
        assertEquals(1111L, dataMap.getLong("1"));
        assertEquals(2222L, dataMap.getLong("2", 2222L));
        assertEquals(1111.0F, dataMap.getFloat("1"));
        assertEquals(2222.0F, dataMap.getFloat("2", 2222.0F));
        assertEquals(1111.0, dataMap.getDouble("1"));
        assertEquals(2222.0, dataMap.getDouble("2", 2222.0));
        assertEquals(new BigDecimal("1111"), dataMap.getBigDecimal("1"));
        assertEquals(new BigDecimal("1222"), dataMap.getBigDecimal("2", new BigDecimal("1222")));
    }

    private void testErrorHandling() {
        assertThrows(DataException.class, () -> {
            DataMap.wrap(new ThrowingMap<>()).getBigDecimal("2");
        });
        assertThrows(DataException.class, () -> {
            DataMap.wrap(new ThrowingMap<>()).toObject(String.class);
        });
    }

    private void testToObjectWithClass() {
        assertEquals(new Cls("1111"), dataMap.toObject(Cls.class));
    }

    private void testToObjectWithTypeRef() {
        assertEquals(new Cls("1111"), dataMap.toObject(new TypeRef<Cls>() {}));
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Cls {
        private String str111;
    }
}
