package tests.core.object.bean;

import internal.test.throwing.ThrowingMap;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.date.DateFormatter;
import space.sunqian.fj.base.date.DatePattern;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.base.number.NumberFormatter;
import space.sunqian.fj.base.number.NumberPattern;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.collect.MapKit;
import space.sunqian.fj.object.bean.BeanBuilder;
import space.sunqian.fj.object.bean.BeanCopier;
import space.sunqian.fj.object.bean.BeanCopyException;
import space.sunqian.fj.object.bean.BeanException;
import space.sunqian.fj.object.bean.BeanOption;
import space.sunqian.fj.object.bean.BeanType;
import space.sunqian.fj.object.bean.PropertyType;
import space.sunqian.fj.object.convert.ConvertOption;
import space.sunqian.fj.object.convert.ObjectConvertException;
import space.sunqian.fj.object.convert.ObjectConverter;
import space.sunqian.fj.reflect.TypeRef;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BeanCopierTest {

    @Test
    public void testException() {
        BeanCopyException exception = new BeanCopyException();
        assertTrue(exception instanceof BeanException);
        assertThrows(BeanCopyException.class, () -> {throw new BeanCopyException();});
        assertThrows(BeanCopyException.class, () -> {throw new BeanCopyException("");});
        assertThrows(BeanCopyException.class, () -> {
            throw new BeanCopyException("", new RuntimeException());
        });
        assertThrows(BeanCopyException.class, () -> {
            throw new BeanCopyException(new RuntimeException());
        });
    }

    @Test
    public void testDefaultOptions() {
        BeanCopier copier = BeanCopier.defaultCopier();
        BeanCopier copierOps = copier.withDefaultOptions(BeanOption.ignoreNull(true));

        assertTrue(copier.defaultOptions().isEmpty());
        assertEquals(
            Collections.singletonList(BeanOption.ignoreNull(true)),
            copierOps.defaultOptions()
        );

        ClsA source = new ClsA("1", null, "3");
        Map<String, Object> dst1 = new HashMap<>();
        copier.copyProperties(source, dst1);
        assertTrue(dst1.containsKey("second"));

        Map<String, Object> dst2 = new HashMap<>();
        copierOps.copyProperties(source, dst2);
        assertFalse(dst2.containsKey("second"));
    }

    @Test
    public void testStrictSourceType() {
        assertEquals(new ClsA("1", "2", "3"),
            ObjectConverter.defaultConverter().convert(
                MapKit.toMap("first", "1", "second", "2", "third", "3"),
                Object.class, ClsA.class));

        assertEquals(new ClsA("1", "2", "3"),
            ObjectConverter.defaultConverter().convert(
                MapKit.toMap("first", "1", "second", "2", "third", "3"),
                Object.class, ClsA.class, ConvertOption.strictSourceTypeMode(false)));

        assertEquals(new ClsA("1", "2", "3"),
            ObjectConverter.defaultConverter().convert(
                MapKit.toMap("first", "1", "second", "2", "third", "3"),
                java.util.List.class.getTypeParameters()[0], ClsA.class));

        assertEquals(new ClsA("1", "2", "3"),
            ObjectConverter.defaultConverter().convert(
                MapKit.toMap("first", "1", "second", "2", "third", "3"),
                java.util.List.class.getTypeParameters()[0], ClsA.class,
                ConvertOption.strictSourceTypeMode(false)));

        assertThrows(ObjectConvertException.class, () ->
            ObjectConverter.defaultConverter().convert(
                MapKit.toMap("first", "1", "second", "2", "third", "3"),
                Object.class, ClsA.class, ConvertOption.strictSourceTypeMode(true)));

        class XMap extends HashMap<String, String> {}
        XMap xmap = new XMap();
        xmap.put("first", "1");
        xmap.put("second", "2");
        xmap.put("third", "3");
        assertEquals(new ClsA("1", "2", "3"),
            ObjectConverter.defaultConverter().convert(xmap, Object.class, ClsA.class));

        @Data
        @EqualsAndHashCode
        @AllArgsConstructor
        @NoArgsConstructor
        class XObject {
            private Integer first;
            private Integer second;
            private Integer third;
        }
        assertThrows(ObjectConvertException.class, () ->
            ObjectConverter.defaultConverter().convert(new XObject(1, 2, 3), ClsA.class));

        assertEquals(new ClsA("1", "2", "3"),
            ObjectConverter.defaultConverter().convert(new ClsB(1, 2, 3), XObject.class, ClsA.class));

        assertThrows(ObjectConvertException.class, () ->
            ObjectConverter.defaultConverter().convert(new ClsB(1, 2, 3), XObject.class, ClsA.class,
                ConvertOption.strictSourceTypeMode(true)));

        assertThrows(BeanCopyException.class, () ->
            BeanCopier.defaultCopier().copyProperties(
                new ClsA("1", "2", "3"), ClsA.class, new ClsB(), ClsB.class,
                ConvertOption.beanIntrospector(type -> null),
                ConvertOption.strictSourceTypeMode(true)
            ));
    }

    @Test
    public void testIncludeClass() {
        BeanCopier copier = BeanCopier.defaultCopier();
        ClsA clsA = new ClsA("1", "2", "3");
        Map<String, Object> map = new HashMap<>();

        copier.copyProperties(clsA, map, BeanOption.includeClass(true));
        assertEquals(
            MapKit.toMap("first", "1", "second", "2", "third", "3", "class", ClsA.class),
            map
        );

        map.clear();
        ClsB clsB = new ClsB();
        copier.copyProperties(clsA, clsB, BeanOption.includeClass(true));
        assertEquals(new ClsB(1, 2, 3), clsB);
    }

    @Test
    public void testDefaultMethod() {
        ClsA a = new ClsA("1", "2", "3");
        ClsB b = new ClsB();
        BeanCopier.defaultCopier().copyProperties(a, b);
        assertEquals(new ClsB(1, 2, 3), b);
    }

    @Test
    public void testKeyConverter() {
        Type stringMapType = new TypeRef<Map<String, String>>() {}.type();
        Type integerMapType = new TypeRef<Map<Integer, String>>() {}.type();
        Map<String, String> renameMap = MapKit.toMap(
            "first", "first1", "second", "second1", "third", "third1"
        );
        ObjectConverter renameConverter = (value, srcType, targetType, converter, options) -> {
            if (value instanceof String) {
                String mapped = renameMap.getOrDefault(value, (String) value);
                if (String.class.equals(targetType)) {
                    return mapped;
                }
                return ObjectConverter.defaultConverter().convert(mapped, String.class, targetType, options);
            }
            return ObjectConverter.defaultConverter().convert(value, srcType, targetType, options);
        };

        ClsA clsA = new ClsA("1", "2", "3");
        ClsA3 clsA3 = new ClsA3();
        BeanCopier.defaultCopier().copyProperties(
            clsA, ClsA.class, clsA3, ClsA3.class,
            renameConverter, ObjectConverter.defaultConverter()
        );
        assertEquals(new ClsA3("1", "2", "3"), clsA3);

        Map<Integer, String> integerMap = MapKit.toMap(1, "1", 2, "2", 3, "3");
        ObjectConverter integerKeyConverter = (value, srcType, targetType, converter, options) -> {
            if (value instanceof Integer) {
                switch ((Integer) value) {
                    case 1:
                        return "first1";
                    case 2:
                        return "second1";
                    default:
                        return "third1";
                }
            }
            return ObjectConverter.defaultConverter().convert(value, srcType, targetType, options);
        };
        ClsA3 mappedBean = new ClsA3();
        BeanCopier.defaultCopier().copyProperties(
            integerMap, integerMapType, mappedBean, ClsA3.class,
            integerKeyConverter, ObjectConverter.defaultConverter()
        );
        assertEquals(new ClsA3("1", "2", "3"), mappedBean);

        Map<String, String> srcMap = MapKit.toMap("one", "1");
        Map<String, Integer> dstMap = new HashMap<>();
        ObjectConverter mapKeyConverter = (value, srcType, targetType, converter, options) -> {
            if ("one".equals(value)) {
                return ObjectConverter.defaultConverter().convert("1", String.class, targetType, options);
            }
            return ObjectConverter.defaultConverter().convert(value, srcType, targetType, options);
        };
        BeanCopier.defaultCopier().copyProperties(
            srcMap, stringMapType, dstMap, new TypeRef<Map<String, Integer>>() {}.type(),
            mapKeyConverter, ObjectConverter.defaultConverter()
        );
        assertEquals(MapKit.toMap("1", 1), dstMap);

        Map<String, String> numericMap = MapKit.toMap("first", "1", "second", "2", "third", "3");
        ObjectConverter numericKeyConverter = (value, srcType, targetType, converter, options) -> {
            if (value instanceof String) {
                String mapped = numericMap.getOrDefault(value, (String) value);
                if (String.class.equals(targetType)) {
                    return mapped;
                }
                return ObjectConverter.defaultConverter().convert(mapped, String.class, targetType, options);
            }
            return ObjectConverter.defaultConverter().convert(value, srcType, targetType, options);
        };
        Map<Integer, String> intMap = new HashMap<>();
        BeanCopier.defaultCopier().copyProperties(
            clsA, ClsA.class, intMap, integerMapType,
            numericKeyConverter, ObjectConverter.defaultConverter()
        );
        assertEquals(MapKit.toMap(1, "1", 2, "2", 3, "3"), intMap);

        ObjectConverter badConverter = (value, srcType, targetType, converter, options) -> 123;
        Map<String, String> source = MapKit.toMap("first", "1");
        assertThrows(BeanCopyException.class, () ->
            BeanCopier.defaultCopier().copyProperties(
                source, stringMapType, new ClsA(), ClsA.class,
                badConverter, ObjectConverter.defaultConverter()
            ));

        ObjectConverter nullConverter = (value, srcType, targetType, converter, options) -> null;
        ClsA nullDst = new ClsA();
        BeanCopier.defaultCopier().copyProperties(
            source, stringMapType, nullDst, ClsA.class,
            nullConverter, ObjectConverter.defaultConverter()
        );
        assertEquals(new ClsA(), nullDst);

        ClsA3 nullNameDst = new ClsA3();
        BeanCopier.defaultCopier().copyProperties(
            clsA, ClsA.class, nullNameDst, ClsA3.class,
            nullConverter, ObjectConverter.defaultConverter()
        );
        assertEquals(new ClsA3(), nullNameDst);

        Map<String, String> nullSource = new HashMap<>();
        nullSource.put(null, "value");
        ClsA nullSourceDst = new ClsA();
        BeanCopier.defaultCopier().copyProperties(
            nullSource, stringMapType, nullSourceDst, ClsA.class
        );
        assertEquals(new ClsA(), nullSourceDst);

        Map<Object, String> objectMap = new HashMap<>();
        ObjectConverter objectKeyConverter = (value, srcType, targetType, converter, options) -> {
            if (value instanceof String) {
                String mapped = "m" + value;
                if (String.class.equals(targetType)) {
                    return mapped;
                }
                return ObjectConverter.defaultConverter().convert(mapped, String.class, targetType, options);
            }
            return ObjectConverter.defaultConverter().convert(value, srcType, targetType, options);
        };
        BeanCopier.defaultCopier().copyProperties(
            clsA, ClsA.class, objectMap,
            new TypeRef<Map<Object, String>>() {}.type(),
            objectKeyConverter, ObjectConverter.defaultConverter()
        );
        assertEquals(
            MapKit.toMap("mfirst", "1", "msecond", "2", "mthird", "3"),
            objectMap
        );
    }

    @Test
    public void testValueConverter() {
        ClsA src = new ClsA("1", "2", "3");
        ObjectConverter valueConverter = (value, srcType, targetType, converter, options) -> {
            if (targetType.equals(String.class) && value != null) {
                return "v" + value;
            }
            return ObjectConverter.defaultConverter().convert(value, srcType, targetType, options);
        };
        Map<String, String> dst = new HashMap<>();
        BeanCopier.defaultCopier().copyProperties(
            src, ClsA.class, dst, new TypeRef<Map<String, String>>() {}.type(),
            ObjectConverter.defaultConverter(), valueConverter
        );
        assertEquals(
            MapKit.toMap("first", "v1", "second", "v2", "third", "v3"),
            dst
        );

        ClsB dstBean = new ClsB();
        BeanCopier.defaultCopier().copyProperties(
            src, ClsA.class, dstBean, ClsB.class,
            ObjectConverter.defaultConverter(), ObjectConverter.defaultConverter()
        );
        assertEquals(new ClsB(1, 2, 3), dstBean);

        ClsB dstBean2 = new ClsB();
        BeanCopier.defaultCopier().copyProperties(
            src, dstBean2,
            ObjectConverter.defaultConverter(), ObjectConverter.defaultConverter()
        );
        assertEquals(new ClsB(1, 2, 3), dstBean2);
    }

    @Test
    public void testMapToMap() {
        BeanCopier copier = BeanCopier.defaultCopier();
        Type typeA = new TypeRef<Map<String, String>>() {}.type();
        Type typeB = new TypeRef<Map<String, Integer>>() {}.type();
        Map<String, String> mapA = MapKit.toMap("first", "1", "second", null, "third", "3");
        Map<String, Integer> mapB = new HashMap<>();
        copier.copyProperties(mapA, typeA, mapB, typeB);
        assertEquals(MapKit.toMap("first", 1, "second", null, "third", 3), mapB);

        mapB.clear();
        copier.copyProperties(mapA, typeA, mapB, typeB, BeanOption.ignoreNull(true));
        assertEquals(MapKit.toMap("first", 1, "third", 3), mapB);

        mapB.clear();
        copier.copyProperties(mapA, typeA, mapB, typeB, BeanOption.ignoreProperties("first"));
        assertEquals(MapKit.toMap("second", null, "third", 3), mapB);
    }

    @Test
    public void testMapToObject() {
        BeanCopier copier = BeanCopier.defaultCopier();
        Type typeA = new TypeRef<Map<String, String>>() {}.type();
        Map<String, String> mapA = MapKit.toMap("first", "1", "second", null, "third", "3");
        ClsB clsB = new ClsB();
        copier.copyProperties(mapA, typeA, clsB, ClsB.class);
        assertEquals(new ClsB(1, null, 3), clsB);

        ClsA1 clsA1 = new ClsA1();
        copier.copyProperties(mapA, typeA, clsA1, ClsA1.class, BeanOption.ignoreNull(true));
        assertEquals(new ClsA1("1", null), clsA1);

        ClsA1 readOnly = new ClsA1();
        copier.copyProperties(
            MapKit.toMap("second", "2"), typeA, readOnly, ClsA1.class
        );
        assertNull(readOnly.getSecond());

        ClsA clsA = new ClsA();
        copier.copyProperties(mapA, typeA, clsA, ClsA.class, BeanOption.ignoreProperties("first"));
        assertEquals(new ClsA(null, null, "3"), clsA);

        ClsA2 clsA2 = new ClsA2();
        copier.copyProperties(mapA, typeA, clsA2, ClsA2.class);
        assertNull(clsA2.getFirst2());
        assertNull(clsA2.getSecond2());

        Map<Integer, String> nullKeyMap = new HashMap<>();
        nullKeyMap.put(null, "value");
        ClsA nullKeyTarget = new ClsA();
        copier.copyProperties(
            nullKeyMap, new TypeRef<Map<Integer, String>>() {}.type(),
            nullKeyTarget, ClsA.class
        );
        assertEquals(new ClsA(), nullKeyTarget);
    }

    @Test
    public void testObjectToMap() {
        BeanCopier copier = BeanCopier.defaultCopier();
        Type typeB = new TypeRef<Map<String, Integer>>() {}.type();
        ClsA clsA = new ClsA("1", "2", "3");
        Map<String, Integer> mapB = new HashMap<>();
        copier.copyProperties(clsA, ClsA.class, mapB, typeB);
        assertEquals(MapKit.toMap("first", 1, "second", 2, "third", 3), mapB);

        ClsA nullFrom = new ClsA("1", null, "3");
        Map<String, String> map = new HashMap<>();
        copier.copyProperties(nullFrom, ClsA.class, map, new TypeRef<Map<String, String>>() {}.type(),
            BeanOption.ignoreNull(true));
        assertEquals(MapKit.toMap("first", "1", "third", "3"), map);

        map.clear();
        copier.copyProperties(nullFrom, ClsA.class, map, new TypeRef<Map<String, String>>() {}.type(),
            BeanOption.ignoreProperties("first"));
        assertEquals(MapKit.toMap("second", null, "third", "3"), map);
    }

    @Test
    public void testObjectToObject() {
        BeanCopier copier = BeanCopier.defaultCopier();
        ClsA clsA = new ClsA("1", "2", "3");
        ClsB clsB = new ClsB();
        copier.copyProperties(clsA, ClsA.class, clsB, ClsB.class);
        assertEquals(new ClsB(1, 2, 3), clsB);

        ClsA1 clsA1 = new ClsA1();
        copier.copyProperties(clsA, ClsA.class, clsA1, ClsA1.class);
        assertEquals(new ClsA1("1", null), clsA1);

        ClsA nullFrom = new ClsA("1", null, "3");
        ClsA nullTo = new ClsA();
        copier.copyProperties(nullFrom, ClsA.class, nullTo, ClsA.class, BeanOption.ignoreNull(true));
        assertEquals(new ClsA("1", null, "3"), nullTo);

        nullTo.clear();
        copier.copyProperties(nullFrom, ClsA.class, nullTo, ClsA.class, BeanOption.ignoreProperties("first"));
        assertEquals(new ClsA(null, null, "3"), nullTo);
    }

    @Test
    public void testErrors() {
        BeanCopier copier = BeanCopier.defaultCopier();
        Type typeA = new TypeRef<Map<String, String>>() {}.type();
        Map<String, String> map = new HashMap<>();
        BeanCopyException e1 = assertThrows(BeanCopyException.class, () ->
            copier.copyProperties(new ThrowingMap<>(), typeA, map, typeA));
        assertTrue(e1.getCause() instanceof UnsupportedOperationException);

        ClsA clsA = new ClsA("1", "2", "3");
        BeanCopyException e2 = assertThrows(BeanCopyException.class, () ->
            copier.copyProperties(clsA, ClsA.class, new ThrowingMap<>(), typeA));
        assertTrue(e2.getCause() instanceof UnsupportedOperationException);

        ObjectConverter errorConverter = (value, srcType, targetType, topConverter, options) -> {
            throw new BeanCopyException();
        };
        assertThrows(BeanCopyException.class, () ->
            copier.copyProperties(
                clsA, ClsA.class, new ClsB(), ClsB.class,
                errorConverter, errorConverter
            ));
    }

    @Test
    public void testBeanBuilderDestination() {
        BeanType beanType = BeanType.of(ClsA.class);
        ClsA src = new ClsA("1", "2", "3");
        BeanCopier copier = BeanCopier.defaultCopier();
        BeanCopier copierOps = copier.withDefaultOptions(BeanOption.ignoreNull(true));

        BeanBuilder builder1 = beanType.newBuilder();
        assertNotNull(builder1);
        copier.copyProperties(src, builder1);
        assertSame(beanType, builder1.beanType());
        assertEquals(src, builder1.build());

        BeanBuilder builder2 = beanType.newBuilder();
        assertNotNull(builder2);
        copier.copyProperties(src, ClsA.class, builder2, BeanOption.ignoreNull(true));
        assertEquals(src, builder2.build());

        BeanBuilder builder3 = beanType.newBuilder();
        assertNotNull(builder3);
        copier.copyProperties(
            src, builder3,
            ObjectConverter.defaultConverter(), ObjectConverter.defaultConverter()
        );
        assertEquals(src, builder3.build());

        BeanBuilder builder4 = beanType.newBuilder();
        assertNotNull(builder4);
        copier.copyProperties(
            src, ClsA.class, builder4,
            ObjectConverter.defaultConverter(), ObjectConverter.defaultConverter(),
            BeanOption.ignoreNull(true)
        );
        assertEquals(src, builder4.build());

        BeanBuilder builder5 = beanType.newBuilder();
        assertNotNull(builder5);
        copierOps.copyProperties(src, builder5);
        assertEquals(src, builder5.build());

        BeanBuilder objectDestination = beanType.newBuilder();
        assertNotNull(objectDestination);
        assertThrows(BeanCopyException.class, () ->
            copier.copyProperties(src, ClsA.class, (Object) objectDestination, ClsA.class));
        assertEquals(new ClsA(), objectDestination.build());

        AtomicBoolean customCalled = new AtomicBoolean();
        BeanCopier custom = new BeanCopier() {

            @Override
            public void copyProperties(
                Object srcObj, Type srcType, Object dstObj, Type dstType,
                ObjectConverter keyConv, ObjectConverter valConv, Option<?, ?>... opts
            ) {
                throw new AssertionError("Object overload should not be called.");
            }

            @Override
            public void copyProperties(
                Object srcObj, Type srcType, BeanBuilder dstObj,
                ObjectConverter keyConv, ObjectConverter valConv, Option<?, ?>... opts
            ) {
                customCalled.set(true);
            }
        };
        BeanBuilder customDestination = beanType.newBuilder();
        assertNotNull(customDestination);
        custom.copyProperties(src, ClsA.class, customDestination);
        assertTrue(customCalled.get());
    }

    @Test
    public void testToRawMap() {
        BeanCopier copier = BeanCopier.defaultCopier();
        ClsB clsB = new ClsB(1, 2, 3);
        Map map = new HashMap();
        copier.copyProperties(clsB, map);
        assertEquals(MapKit.toMap("first", 1, "second", 2, "third", 3), map);
    }

    @Test
    public void testKeyConversion() {
        BeanCopier copier = BeanCopier.defaultCopier();
        Map<Object, Object> srcMap = new HashMap<>();
        K k1 = new K("k1");
        srcMap.put(k1, "value1");
        Map<Object, Object> dstMap = new HashMap<>();
        copier.copyProperties(
            srcMap, new TypeRef<Map<K, Object>>() {}.type(),
            dstMap, new TypeRef<Map<K, Object>>() {}.type()
        );
        assertSame(srcMap.keySet().iterator().next(), dstMap.keySet().iterator().next());
        dstMap.clear();
        copier.copyProperties(
            srcMap, new TypeRef<Map<Object, Object>>() {}.type(),
            dstMap, new TypeRef<Map<K, Object>>() {}.type()
        );
        assertNotSame(srcMap.keySet().iterator().next(), dstMap.keySet().iterator().next());
    }

    @Test
    public void testConverterMetadataOptions() {
        ClsA src = new ClsA("1", "2", "3");
        ClsA dst = new ClsA();
        AtomicReference<Option<?, ?>[]> captured = new AtomicReference<>();
        ObjectConverter converter = (value, srcType, targetType, topConverter, options) -> {
            captured.set(options);
            return value;
        };
        BeanCopier.defaultCopier().copyProperties(
            src, ClsA.class, dst, ClsA.class,
            ObjectConverter.defaultConverter(), converter
        );
        assertEquals(src, dst);
        Option<?, ?>[] options = captured.get();
        assertEquals(
            BeanType.of(ClsA.class),
            ConvertOption.getSourceBeanType(options)
        );
        assertEquals(
            BeanType.of(ClsA.class),
            ConvertOption.getTargetBeanType(options)
        );
        PropertyType sourceProperty = ConvertOption.getSourcePropertyType(options);
        PropertyType targetProperty = ConvertOption.getTargetPropertyType(options);
        assertTrue(sourceProperty != null);
        assertTrue(targetProperty != null);
        assertEquals(sourceProperty.name(), targetProperty.name());
    }

    @Test
    public void testDateAndNumberAnnotations() {
        Date date = new Date(0);
        DateFormatter dateFormatter = DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        PatternBean src = new PatternBean();
        src.setDate(date);
        src.setNumber(new BigDecimal("1.25"));
        Map<String, String> dst = new HashMap<>();
        BeanCopier.defaultCopier().copyProperties(
            src, PatternBean.class, dst, new TypeRef<Map<String, String>>() {}.type()
        );
        assertEquals(dateFormatter.format(date), dst.get("date"));
        assertEquals(
            space.sunqian.fj.base.number.NumberFormatter.ofPattern("#.0").format(src.getNumber()),
            dst.get("number")
        );

        Map<String, String> map = MapKit.toMap("date", dateFormatter.format(date), "number", "1.25");
        PatternBean parsed = new PatternBean();
        BeanCopier.defaultCopier().copyProperties(
            map, new TypeRef<Map<String, String>>() {}.type(), parsed, PatternBean.class
        );
        assertEquals(dateFormatter.format(parsed.getDate()), dateFormatter.format(date));
        assertEquals(new BigDecimal("1.25"), parsed.getNumber());

        Map<String, String> explicitDst = new HashMap<>();
        DateFormatter explicit = DateFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
        BeanCopier.defaultCopier().copyProperties(
            src, PatternBean.class, explicitDst, new TypeRef<Map<String, String>>() {}.type(),
            ConvertOption.dateFormatter(explicit)
        );
        assertEquals(explicit.format(date), explicitDst.get("date"));
    }

    @Test
    public void testFormatterVariantsAndBeanTypeAnnotations() {
        Date date = new Date(0);
        BigDecimal number = new BigDecimal("1.25");
        DateFormatter zoned = DateFormatter.ofPattern(
            "yyyy-MM-dd HH:mm:ss", ZoneId.of("UTC+2"), Locale.forLanguageTag("en-US")
        );
        NumberFormatter localized = NumberFormatter.ofPattern("#.0", Locale.forLanguageTag("en-US"));
        ZonePatternBean zoneBean = new ZonePatternBean(date, number);
        Map<String, String> formatted = new HashMap<>();
        BeanCopier.defaultCopier().copyProperties(
            zoneBean, ZonePatternBean.class, formatted, new TypeRef<Map<String, String>>() {}.type()
        );
        assertEquals(zoned.format(date), formatted.get("date"));
        assertEquals(localized.format(number), formatted.get("number"));

        DateFormatter defaultDate = DateFormatter.defaultFormatter();
        NumberFormatter defaultNumber = NumberFormatter.common();
        PlainPatternBean plainBean = new PlainPatternBean(date, number);
        Map<String, String> defaultFormatted = new HashMap<>();
        BeanCopier.defaultCopier().copyProperties(
            plainBean, PlainPatternBean.class, defaultFormatted,
            new TypeRef<Map<String, String>>() {}.type()
        );
        assertEquals(defaultDate.format(date), defaultFormatted.get("date"));
        assertEquals(defaultNumber.format(number), defaultFormatted.get("number"));

        NumberFormatter explicitNumber = NumberFormatter.ofPattern("0.00");
        Map<String, String> explicitFormatted = new HashMap<>();
        BeanCopier.defaultCopier().copyProperties(
            plainBean, PlainPatternBean.class, explicitFormatted,
            new TypeRef<Map<String, String>>() {}.type(),
            ConvertOption.numberFormatter(explicitNumber)
        );
        assertEquals(explicitNumber.format(number), explicitFormatted.get("number"));

        TypePatternBean typePatternBean = new TypePatternBean(date, number);
        Map<String, String> typeFormatted = new HashMap<>();
        BeanCopier.defaultCopier().copyProperties(
            typePatternBean, TypePatternBean.class, typeFormatted,
            new TypeRef<Map<String, String>>() {}.type()
        );
        assertEquals(zoned.format(date), typeFormatted.get("date"));
        assertEquals(localized.format(number), typeFormatted.get("number"));

        Map<String, String> typeMap = MapKit.toMap(
            "date", zoned.format(date),
            "number", "1.25"
        );
        TypePatternBean parsedTypeBean = new TypePatternBean();
        BeanCopier.defaultCopier().copyProperties(
            typeMap, new TypeRef<Map<String, String>>() {}.type(),
            parsedTypeBean, TypePatternBean.class
        );
        assertEquals(defaultDate.format(date), defaultDate.format(parsedTypeBean.getDate()));
        assertEquals(number, parsedTypeBean.getNumber());

        NumberSourceBean numberSource = new NumberSourceBean(number);
        NumberTargetBean numberTarget = new NumberTargetBean();
        BeanCopier.defaultCopier().copyProperties(
            numberSource, NumberSourceBean.class, numberTarget, NumberTargetBean.class
        );
        assertEquals(localized.format(number), numberTarget.getValue());
    }

    @Test
    public void testMetadataOptionsAndDefaults() {
        BeanType beanType = BeanType.of(ClsA.class);
        PropertyType propertyType = beanType.getProperty("first");
        Map<String, String> src = MapKit.toMap("first", "1");
        Map<String, String> dst = new HashMap<>();
        BeanCopier.defaultCopier().copyProperties(
            src, dst,
            ConvertOption.sourceBeanType(beanType),
            ConvertOption.targetBeanType(beanType),
            ConvertOption.sourcePropertyType(propertyType),
            ConvertOption.targetPropertyType(propertyType)
        );
        assertEquals(src, dst);

        BeanCopier custom = new BeanCopier() {

            @Override
            public void copyProperties(
                Object srcObj, Type srcType, Object dstObj, Type dstType,
                ObjectConverter keyConverter, ObjectConverter valueConverter, Option<?, ?>... options
            ) {
            }

            @Override
            public void copyProperties(
                Object srcObj, Type srcType, BeanBuilder dstObj,
                ObjectConverter keyConverter, ObjectConverter valueConverter, Option<?, ?>... options
            ) {
            }
        };
        assertTrue(custom.defaultOptions().isEmpty());
        assertEquals(
            DateFormatter.defaultFormatter(),
            ConvertOption.getDateFormatter(Option.emptyOptions())
        );
        DateFormatter dateFormatter = DateFormatter.ofPattern("yyyy-MM-dd");
        assertEquals(
            dateFormatter,
            ConvertOption.getDateFormatter(ArrayKit.array(ConvertOption.dateFormatter(dateFormatter)))
        );
        assertEquals(
            NumberFormatter.common(),
            ConvertOption.getNumberFormatter(Option.emptyOptions())
        );
        NumberFormatter numberFormatter = NumberFormatter.ofPattern("#.0");
        assertEquals(
            numberFormatter,
            ConvertOption.getNumberFormatter(ArrayKit.array(ConvertOption.numberFormatter(numberFormatter)))
        );
    }

    @Test
    public void testCustomBeanCopierOption() {
        AtomicBoolean called = new AtomicBoolean();
        BeanCopier custom = new BeanCopier() {

            @Override
            public void copyProperties(
                Object src, Type srcType, Object dst, Type dstType,
                ObjectConverter keyConverter, ObjectConverter valueConverter, Option<?, ?>... options
            ) {
                called.set(true);
            }

            @Override
            public void copyProperties(
                Object src, Type srcType, BeanBuilder dst,
                ObjectConverter keyConverter, ObjectConverter valueConverter, Option<?, ?>... options
            ) {
                called.set(true);
            }
        };
        ClsA src = new ClsA("1", "2", "3");
        ClsA dst = new ClsA();
        space.sunqian.fj.Fj.copyProperties(
            src, dst, ConvertOption.beanCopier(custom)
        );
        assertTrue(called.get());
        assertNull(dst.getFirst());
    }

    @Data
    @EqualsAndHashCode
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ClsA {
        private String first;
        private String second;
        private String third;

        public void setForth(String forth) {
        }

        public void clear() {
            first = null;
            second = null;
            third = null;
        }
    }

    @EqualsAndHashCode
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ClsA1 {
        @Getter
        @Setter
        private String first;
        @Getter
        private String second;
    }

    @EqualsAndHashCode
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ClsA2 {
        @Getter
        @Setter
        private String first2;
        @Getter
        private String second2;
    }

    @Data
    @EqualsAndHashCode
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ClsA3 {
        private String first1;
        private String second1;
        private String third1;
    }

    @Data
    @EqualsAndHashCode
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ClsB {
        private Integer first;
        private Integer second;
        private Integer third;
    }

    @Data
    @EqualsAndHashCode
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PatternBean {
        @DatePattern("yyyy-MM-dd HH:mm:ss")
        private Date date;
        @NumberPattern("#.0")
        private BigDecimal number;
    }

    @Data
    @EqualsAndHashCode
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ZonePatternBean {
        @DatePattern(value = "yyyy-MM-dd HH:mm:ss", zoneId = "UTC+2", locale = "en-US")
        private Date date;
        @NumberPattern(value = "#.0", locale = "en-US")
        private BigDecimal number;
    }

    @Data
    @EqualsAndHashCode
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlainPatternBean {
        private Date date;
        private BigDecimal number;
    }

    @Data
    @EqualsAndHashCode
    @AllArgsConstructor
    @NoArgsConstructor
    @DatePattern(value = "yyyy-MM-dd HH:mm:ss", zoneId = "UTC+2", locale = "en-US")
    @NumberPattern(value = "#.0", locale = "en-US")
    public static class TypePatternBean {
        private Date date;
        private BigDecimal number;
    }

    @Data
    @EqualsAndHashCode
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NumberSourceBean {
        private BigDecimal value;
    }

    @Data
    @EqualsAndHashCode
    @AllArgsConstructor
    @NoArgsConstructor
    @NumberPattern(value = "#.0", locale = "en-US")
    public static class NumberTargetBean {
        private String value;
    }

    @Data
    @EqualsAndHashCode
    @AllArgsConstructor
    @NoArgsConstructor
    public static class K {
        private String key;

        @Override
        public String toString() {
            return key;
        }
    }
}
