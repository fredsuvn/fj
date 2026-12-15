package tests.core.object.bean;

import internal.test.FjTester;
import static internal.test.FjTester.*;

import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.object.annotation.AnnotationGroup;
import space.sunqian.fj.object.bean.BeanException;
import space.sunqian.fj.object.bean.BeanIntrospector;
import space.sunqian.fj.object.bean.BeanType;
import space.sunqian.fj.object.bean.MapType;
import space.sunqian.fj.object.bean.PropertyType;
import space.sunqian.fj.object.bean.PropertyTypeBase;
import space.sunqian.fj.reflect.TypeRef;

import java.lang.reflect.Type;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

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
        printFor("MapType toString", meta);
        assertEquals(
            meta.toString(),
            meta.genericType().getTypeName()
        );
        assertThrows(BeanException.class, () -> MapType.of(String.class));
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
        assertEquals(m1.hashCode(), m1.genericType().hashCode());
    }

    @Test
    public void testMapTypePropertyTypes() throws Exception {
        MapType meta = MapType.of(new TypeRef<Map<String, Integer>>() {}.type());
        Map<String, PropertyTypeBase> propertyTypes = meta.propertyTypes();
        assertEquals(2, propertyTypes.size());
        PropertyTypeBase keyProperty = propertyTypes.get("key");
        assertEquals("key", keyProperty.name());
        assertEquals(String.class, keyProperty.genericType());
        assertEquals(String.class, keyProperty.rawType());
        assertNull(keyProperty.getterMethod());
        assertNull(keyProperty.setterMethod());
        assertNull(keyProperty.field());
        assertNull(keyProperty.getter());
        assertNull(keyProperty.setter());
        PropertyTypeBase valueProperty = propertyTypes.get("value");
        assertEquals("value", valueProperty.name());
        assertEquals(Integer.class, valueProperty.genericType());
        assertEquals(Integer.class, valueProperty.rawType());
        assertSame(String.class, meta.getPropertyType("key").genericType());
        assertSame(Integer.class, meta.getPropertyType("value").genericType());
        assertNull(meta.getPropertyType("other"));
    }

    @Test
    public void testMapTypeCached() {
        assertSame(MapType.of(Map.class), MapType.of(Map.class));
    }

    @Test
    public void testMapTypeAsBeanType() throws Exception {
        MapType meta = MapType.of(HelloMap.class);
        assertThrows(ClassCastException.class, () -> meta.asBeanType());
    }

    @Test
    public void testMapTypeAsBeanTypeForDualType() {
        DualType dual = new DualType();
        assertSame(dual, dual.asBeanType());
        assertSame(dual, dual.asMapType());
    }

    private static class DualType implements BeanType, MapType {

        @Override
        public @Nonnull Type genericType() {
            return Object.class;
        }

        @Override
        public @Nonnull Class<?> rawType() {
            return Object.class;
        }

        @Override
        public @Nonnull BeanIntrospector introspector() {
            return BeanIntrospector.defaultIntrospector();
        }

        @Override
        public @Nonnull Map<String, PropertyType> properties() {
            return Collections.emptyMap();
        }

        @Override
        public @Nonnull AnnotationGroup annotations() {
            return AnnotationGroup.empty();
        }

        @Override
        public @Nonnull Type keyType() {
            return Object.class;
        }

        @Override
        public @Nonnull Type valueType() {
            return Object.class;
        }

        @Override
        public @Nonnull Map<String, PropertyTypeBase> propertyTypes() {
            return Collections.emptyMap();
        }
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
            return null;
        }
    }
}
