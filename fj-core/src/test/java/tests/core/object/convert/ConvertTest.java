package tests.core.object.convert;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.base.date.DateFormatter;
import space.sunqian.fj.base.date.DateKit;
import space.sunqian.fj.base.exception.UnreachableCodeException;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.base.number.NumberFormatter;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.collect.MapKit;
import space.sunqian.fj.collect.SetKit;
import space.sunqian.fj.io.ByteIO;
import space.sunqian.fj.io.CharIO;
import space.sunqian.fj.base.date.DatePattern;
import space.sunqian.fj.base.number.NumberPattern;
import space.sunqian.fj.object.bean.BeanIntrospector;
import space.sunqian.fj.object.builder.BuilderManager;
import space.sunqian.fj.object.convert.ConvertOption;
import space.sunqian.fj.object.convert.ObjectConvertException;
import space.sunqian.fj.object.convert.ObjectConverter;
import space.sunqian.fj.object.convert.ObjectCopier;
import space.sunqian.fj.object.convert.UnsupportedObjectConvertException;
import space.sunqian.fj.reflect.TypeKit;
import space.sunqian.fj.reflect.TypeRef;

import java.io.ByteArrayInputStream;
import java.io.CharArrayReader;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.channels.Channels;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ConvertTest {

    @Test
    public void testObjectConverter() throws Exception {
        verifyObjectConverter(ObjectConverter.defaultConverter());
    }

    @Test
    public void testAsHandler() throws Exception {
        class X {}
        assertThrows(ObjectConvertException.class, () ->
            ObjectConverter.defaultConverter().convert(new X(), int.class));
        ObjectConverter cvt = ObjectConverter.newConverter(
            ObjectConverter.defaultConverter().asHandler(),
            (src, srcType, targetType, converter, options) -> {
                if (src instanceof X) {
                    return 666;
                }
                return null;
            }
        );
        assertEquals(666, cvt.convert(new X(), int.class));
    }

    @Test
    public void testAssignableConvertHandler() {
        ObjectConverter converter = ObjectConverter.defaultConverter();

        Map<String, ?> map = MapKit.toMap(
            "one", "1",
            "two", 2,
            "array", new long[]{1, 2, 3},
            "list", ArrayKit.list("1", "2", "3")
        );
        C expected = new C(1, "2", new int[]{1, 2, 3}, SetKit.toSet(1, 2, 3));

        C target = converter.convert(map, C.class);
        assertEquals(expected, target);

        C target2 = converter.convert(map, new TypeRef<Map<String, ?>>() {}.type(), C.class);
        assertEquals(expected, target2);

        List<? extends String> strList = ArrayKit.list("1", "2", "3");
        assertArrayEquals(
            new int[]{1, 2, 3},
            converter.convert(strList, new TypeRef<List<? extends String>>() {}.type(), int[].class)
        );

        List<? super String> superList = ArrayKit.list("1", "2", "3");
        assertArrayEquals(
            new int[]{1, 2, 3},
            converter.convert(superList, new TypeRef<List<? super String>>() {}.type(), new TypeRef<int[]>() {})
        );

        @Data
        @AllArgsConstructor
        class X<T extends String> {}
        assertEquals(111, converter.convert("111", X.class.getTypeParameters()[0], int.class));

        List<?> nullList = ArrayKit.list((Object) null);
        assertArrayEquals(
            new Object[]{null},
            converter.convert(nullList, new TypeRef<List<?>>() {}.type(), Object[].class)
        );
    }

    @Test
    public void testComplexConvert() {
        Date now = new Date();
        CA ca = new CA("1", ArrayKit.list("1", "2", "3"), createA("1", "2", "3"), DateKit.format(now));
        assertEquals(
            new CB(1, ArrayKit.list(1, 2, 3), new B(1L, 2L, 3L), DateKit.parse(ca.date, LocalDateTime.class)),
            ObjectConverter.defaultConverter().convert(
                ca, CB.class,
                ConvertOption.objectCopier(ObjectCopier.defaultCopier()),
                ConvertOption.dateFormatter(DateFormatter.defaultFormatter()),
                ConvertOption.byteIO(ByteIO.defaultIO())
            )
        );
    }

    @Test
    public void testCharIOOption() {
        assertSame(
            CharIO.defaultIO(),
            ConvertOption.getCharIO(ArrayKit.array(ConvertOption.charIO(CharIO.defaultIO())))
        );
    }

    @Test
    public void testDefaultOptions() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        ObjectConverter converterOps = converter.withDefaultOptions(ConvertOption.ignoreNull(true));

        assertEquals(Collections.emptyList(), converter.defaultOptions());
        assertEquals(ArrayKit.list(ConvertOption.ignoreNull(true)), converterOps.defaultOptions());

        DataObject source = new DataObject("code", null);
        Map<String, Object> dst1 = converter.convert(source, new TypeRef<Map<String, Object>>() {});
        assertTrue(dst1.containsKey("name"));

        Map<String, Object> dst2 = converterOps.convert(source, new TypeRef<Map<String, Object>>() {});
        assertFalse(dst2.containsKey("name"));
    }

    @Test
    public void testCollections() {
        assertEquals(
            ArrayKit.list(1, 2),
            ObjectConverter.defaultConverter().convert(
                ArrayKit.list("1", "2"),
                new TypeRef<List<Integer>>() {}.type()
            )
        );
        assertEquals(
            ArrayKit.list(new MapObject(1L), new MapObject(2L)),
            ObjectConverter.defaultConverter().convert(
                ArrayKit.list(MapKit.toMap("longNum", "1"), MapKit.toMap("longNum", "2")),
                new TypeRef<List<MapObject>>() {}.type()
            )
        );
    }

    @Test
    public void testNewInstance() {
        Object str1 = new Object();
        Object str2 = ObjectConverter.defaultConverter().convert(
            str1, Object.class, ConvertOption.newInstanceMode(true)
        );
        assertNotSame(str1, str2);
        Object str3 = ObjectConverter.defaultConverter().convert(str1, Object.class);
        assertSame(str1, str3);
        Object str4 = ObjectConverter.defaultConverter().convert(
            str1, Object.class, ConvertOption.newInstanceMode(false)
        );
        assertSame(str1, str4);

    }

    @Test
    public void testException() {
        assertThrows(ObjectConvertException.class, () -> {throw new ObjectConvertException();});
        assertThrows(ObjectConvertException.class, () -> {throw new ObjectConvertException("");});
        assertThrows(ObjectConvertException.class, () -> {
            throw new ObjectConvertException("", new RuntimeException());
        });
        assertThrows(ObjectConvertException.class, () -> {throw new ObjectConvertException(new RuntimeException());});
        assertThrows(ObjectConvertException.class, () -> {
            throw new ObjectConvertException(Object.class, String.class);
        });
        assertThrows(ObjectConvertException.class, () -> {
            throw new ObjectConvertException(Object.class, String.class, new RuntimeException());
        });
    }

    private void verifyObjectConverter(ObjectConverter converter) throws Exception {
        A a = createA("1", "2", "3");

        assertEquals(new B(1L, 2L, 3L), converter.convert(a, B.class));
        assertEquals(new B(1L, 2L, 3L), converter.convert(a, A.class, B.class));
        assertNull(converter.convert(null, B.class));

        ObjectConverter converter2 = ObjectConverter.newConverter(converter.asHandler());
        assertEquals(new B(1L, 2L, 3L), converter2.convert(a, B.class));
        assertEquals(new B(1L, 2L, 3L), converter2.convert(a, A.class, B.class));
        assertNull(converter2.convert(null, B.class));

    }

    @Test
    public void testHandlerError() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        A a = createA("1", "2", "3");
        ObjectConverter.Handler handler = (src, srcType, target, converter1, options) -> {
            throw new UnreachableCodeException();
        };
        ObjectConverter cvt = converter.withFirstHandler(handler);
        ObjectConvertException e = assertThrows(ObjectConvertException.class, () -> cvt.convert(a, B.class));
        assertTrue(e.getCause() instanceof UnreachableCodeException);
    }

    @Test
    public void testHandlerBreak() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        A a = createA("1", "2", "3");
        ObjectConverter.Handler handler = (src, srcType, target, converter1, options) ->
            ObjectConverter.Status.HANDLER_BREAK;
        ObjectConverter cvt = converter.withFirstHandler(handler);
        UnsupportedObjectConvertException e = assertThrows(UnsupportedObjectConvertException.class, () ->
            cvt.convert(a, B.class, ConvertOption.ignoreNull(true)));
        assertEquals(a, e.sourceObject());
        assertEquals(A.class, e.sourceObjectType());
        assertEquals(B.class, e.targetType());
        assertSame(cvt, e.converter());
        assertArrayEquals(ArrayKit.array(ConvertOption.ignoreNull(true)), e.options());
    }

    @Test
    public void testWithLastHandler() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        A a = createA("1", "2", "3");
        class X<T> {}
        ObjectConverter.Handler handler = (src, srcType, target, converter1, options) -> {
            throw new UnreachableCodeException();
        };
        ObjectConverter cvt = converter.withFirstHandler(handler);
        ObjectConvertException e = assertThrows(ObjectConvertException.class, () ->
            cvt.convert(a, X.class.getTypeParameters()[0], ConvertOption.strictTargetTypeMode(true)));
        assertTrue(e.getCause() instanceof UnreachableCodeException);
    }

    @Test
    public void testAssignable() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        String hello = "hello";
        CharSequence cs = converter.convert(hello, CharSequence.class);
        assertSame(hello, cs);
    }

    @Test
    public void testStrictTargetType() throws Exception {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        Type wildLower = ((ParameterizedType) (F.class.getField("l1").getGenericType()))
            .getActualTypeArguments()[0];
        Object obj = new Object();
        assertEquals(obj.toString(), converter.convert(obj, wildLower, ConvertOption.strictTargetTypeMode(false)));
        assertThrows(UnsupportedObjectConvertException.class, () ->
            converter.convert(obj, wildLower, ConvertOption.strictTargetTypeMode(true)));
        assertEquals(obj.toString(), converter.convert(obj, wildLower));

        Type upperLower = ((ParameterizedType) (F.class.getField("l2").getGenericType()))
            .getActualTypeArguments()[0];
        assertEquals(obj.toString(), converter.convert(obj, upperLower, ConvertOption.strictTargetTypeMode(false)));
        assertThrows(UnsupportedObjectConvertException.class, () ->
            converter.convert(obj, upperLower, ConvertOption.strictTargetTypeMode(true)));
        assertEquals(obj.toString(), converter.convert(obj, upperLower));

        class X<T> {}
        assertThrows(UnsupportedObjectConvertException.class, () ->
            converter.convert(obj, X.class.getTypeParameters()[0], ConvertOption.strictTargetTypeMode(true)));
        assertSame(obj, converter.convert(obj, X.class.getTypeParameters()[0]));
    }

    @Test
    public void testToEnum() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        assertEquals(E.A, converter.convert("A", E.class));
        assertNull(converter.convert("B", E.class));
    }

    @Test
    public void testToMap() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        A a = createA("1", "2", "3");
        Map<String, String> map1 = converter.convert(a, new TypeRef<Map<String, String>>() {});
        assertEquals(MapKit.toMap("first", "1", "second", "2", "third", "3"), map1);

        Map<String, String> map2 = Fj.as(converter.convert(a, A.class, new TypeRef<Map<String, String>>() {}.type()));
        assertEquals(MapKit.toMap("first", "1", "second", "2", "third", "3"), map2);

        Map<String, String> map3 = converter.convert(a, new TypeRef<Map<String, String>>() {},
            ConvertOption.builderManager(BuilderManager.newManager(
                ArrayKit.list(BuilderManager.defaultManager().asHandler()),
                SimpleCache.ofSoft()
            ))
        );
        assertEquals(MapKit.toMap("first", "1", "second", "2", "third", "3"), map3);
    }

    @Test
    public void testConversionErrors() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        A a = createA("1", "2", "3");
        class Err {}
        assertThrows(ObjectConvertException.class, () -> converter.convert(a, Err.class));
        class N {}
        assertThrows(UnsupportedObjectConvertException.class, () -> converter.convert(a, N.class));
    }

    @Test
    public void testToString() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        Date now = new Date();
        String nowDate = DateKit.format(now);
        Charset c8859 = StandardCharsets.ISO_8859_1;

        assertEquals("123", converter.convert("123".toCharArray(), String.class));
        assertEquals("123.456", converter.convert(new BigDecimal("123.456"), String.class));
        assertEquals(nowDate, converter.convert(now, String.class));
        assertEquals(nowDate, converter.convert(now.toInstant(), String.class));
        assertEquals("123", converter.convert("123".getBytes(c8859), String.class, ConvertOption.charset(c8859)));
        assertEquals("123", converter.convert(ByteBuffer.wrap("123".getBytes(c8859)), String.class));

        ByteArrayInputStream in = new ByteArrayInputStream("123".getBytes(c8859));
        assertEquals("123", converter.convert(in, String.class));
        in.reset();
        assertEquals("123", converter.convert(in, String.class));
        in.reset();
        assertEquals("123", converter.convert(Channels.newChannel(in), String.class));

        CharArrayReader reader = new CharArrayReader("123".toCharArray());
        assertEquals("123", converter.convert(reader, String.class));

        Object x = new Object();
        assertEquals(x.toString(), converter.convert(x, String.class));
    }

    @Test
    public void testStringToOtherTypes() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        assertArrayEquals("123".getBytes(CharsKit.defaultCharset()), converter.convert("123", byte[].class));
        assertEquals(
            ByteBuffer.wrap("123".getBytes(CharsKit.defaultCharset())),
            converter.convert("123", ByteBuffer.class)
        );
        assertArrayEquals("123".toCharArray(), converter.convert("123", char[].class));
        assertEquals(CharBuffer.wrap("123"), converter.convert("123", CharBuffer.class));
    }

    @Test
    public void testToNumber() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        A a = createA("1", "2", "3");
        assertEquals(123.0, converter.convert(123, double.class));
        assertEquals(123.0, converter.convert(123, int.class, Double.class));
        assertEquals(123, converter.convert("123", int.class));
        assertEquals(123L, converter.convert("123", long.class));
        assertEquals(123L, converter.convert("123", Long.class));
        assertEquals(123.123, converter.convert("123.123", double.class));
        assertEquals(
            "123.12",
            converter.convert(123.12345, String.class, ConvertOption.numberFormatter(NumberFormatter.ofPattern("#.00")))
        );

        Date now = new Date();
        assertEquals(now.getTime(), converter.convert(now, long.class));
        assertEquals(now.getTime(), converter.convert(now.toInstant(), Long.class));
        assertEquals(123L, converter.convert(123, long.class));
        assertEquals(123L, converter.convert(123, Long.class));
        assertEquals(new BigDecimal("123"), converter.convert(123, BigDecimal.class));
        assertThrows(UnsupportedObjectConvertException.class, () -> converter.convert(a, long.class));
    }

    @Test
    public void testToBoolean() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        A a = createA("1", "2", "3");
        assertTrue(converter.convert(true, boolean.class));
        assertFalse(converter.convert(false, boolean.class));
        assertTrue(converter.convert("true", Boolean.class));
        assertFalse(converter.convert("true0", Boolean.class));
        assertFalse(converter.convert(0, boolean.class));
        assertTrue(converter.convert(1, boolean.class));
        assertTrue(converter.convert(-1, boolean.class));
        assertThrows(UnsupportedObjectConvertException.class, () -> converter.convert(a, boolean.class));
    }

    @Test
    public void testToTime() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        A a = createA("1", "2", "3");
        Date now = new Date();
        assertEquals(now, converter.convert(DateKit.format(now), Date.class));
        assertEquals(now, converter.convert(now, Date.class));
        assertEquals(now, converter.convert(now.toInstant(), Date.class));
        assertEquals(now.toInstant(), converter.convert(now, Instant.class));
        assertEquals(now.toInstant(), converter.convert(now.toInstant(), Instant.class));
        assertEquals(now, converter.convert(now.getTime(), Date.class));
        assertEquals(now, converter.convert(now.getTime(), long.class, Date.class));
        assertThrows(UnsupportedObjectConvertException.class, () -> converter.convert(a, Date.class));
    }

    @Test
    public void testToArray() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        Date now = new Date();
        DateFormatter nowFormat = DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String nowStr = nowFormat.format(now);
        List<String> strList = ArrayKit.list("1", "2", "3");

        String[] strArray = new String[]{"1", "2", "3"};
        assertArrayEquals(new int[]{1, 2, 3}, converter.convert(strArray, int[].class));
        assertArrayEquals(new int[]{1, 2, 3}, converter.convert(strList, int[].class));
        assertArrayEquals(new int[]{1, 2, 3},
            Fj.as(converter.convert(strList, new TypeRef<List<String>>() {}.type(), int[].class)));
        assertArrayEquals(new int[]{1, 2, 3}, converter.convert(new IterableString(strList), int[].class));

        Date[] dateArray = new Date[]{now, now, now};
        assertArrayEquals(
            new String[]{nowStr, nowStr, nowStr},
            converter.convert(dateArray, String[].class, ConvertOption.dateFormatter(nowFormat))
        );

        List<Date> dateList = ArrayKit.list(now, now, now);
        assertArrayEquals(
            new String[]{nowStr, nowStr, nowStr},
            Fj.as(converter.convert(
                dateList, new TypeRef<List<Date>>() {}.type(), String[].class, ConvertOption.dateFormatter(nowFormat)
            ))
        );
        assertArrayEquals(
            new String[]{nowStr, nowStr, nowStr},
            Fj.as(converter.convert(
                new IterableDate(dateList), new TypeRef<Iterable<Date>>() {}.type(), String[].class,
                ConvertOption.dateFormatter(nowFormat)
            ))
        );

        assertThrows(UnsupportedObjectConvertException.class, () -> converter.convert("", int[].class));
        assertThrows(UnsupportedObjectConvertException.class, () ->
            converter.convert("", new TypeRef<List<String>>() {}.type(), int[].class));
    }

    @Test
    public void testToGenericArray() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        Date now = new Date();
        DateFormatter nowFormat = DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String nowStr = nowFormat.format(now);
        List<String> strList = ArrayKit.list("1", "2", "3");

        String[] strArray = new String[]{"1", "2", "3"};
        GenericArrayType intsType = TypeKit.arrayType(Integer.class);
        assertArrayEquals(new Integer[]{1, 2, 3}, (Integer[]) converter.convert(strArray, intsType));
        assertArrayEquals(new Integer[]{1, 2, 3}, (Integer[]) converter.convert(strList, intsType));
        assertArrayEquals(new Integer[]{1, 2, 3},
            (Integer[]) converter.convert(strList, new TypeRef<List<String>>() {}.type(), intsType));
        assertArrayEquals(new Integer[]{1, 2, 3}, (Integer[]) converter.convert(new IterableString(strList), intsType));

        GenericArrayType stringsType = TypeKit.arrayType(String.class);
        Date[] dateArray = new Date[]{now, now, now};
        assertArrayEquals(
            new String[]{nowStr, nowStr, nowStr},
            (String[]) converter.convert(dateArray, stringsType, ConvertOption.dateFormatter(nowFormat))
        );

        List<Date> dateList = ArrayKit.list(now, now, now);
        assertArrayEquals(
            new String[]{nowStr, nowStr, nowStr},
            (String[]) converter.convert(
                dateList, new TypeRef<List<Date>>() {}.type(), stringsType, ConvertOption.dateFormatter(nowFormat)
            )
        );
        assertArrayEquals(
            new String[]{nowStr, nowStr, nowStr},
            (String[]) converter.convert(
                new IterableDate(dateList), new TypeRef<Iterable<Date>>() {}.type(), stringsType,
                ConvertOption.dateFormatter(nowFormat)
            )
        );

        assertThrows(UnsupportedObjectConvertException.class, () -> converter.convert("", intsType));
        assertThrows(UnsupportedObjectConvertException.class, () ->
            converter.convert("", new TypeRef<List<String>>() {}.type(), intsType));
    }

    @Test
    public void testToCollection() {
        ObjectConverter converter = ObjectConverter.defaultConverter();
        Date now = new Date();
        DateFormatter nowFormat = DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String nowStr = nowFormat.format(now);
        List<String> strList = ArrayKit.list("1", "2", "3");

        String[] strArray = new String[]{"1", "2", "3"};
        Type intsType = new TypeRef<List<Integer>>() {}.type();
        assertEquals(ArrayKit.list(1, 2, 3), converter.convert(strArray, intsType));
        assertEquals(ArrayKit.list("1", "2", "3"), converter.convert(strList, Set.class, List.class));
        assertEquals(
            ArrayKit.list(1, 2, 3),
            converter.convert(strList, new TypeRef<List<String>>() {}.type(), intsType)
        );
        assertEquals(ArrayKit.list(1, 2, 3), converter.convert(new IterableString(strList), intsType));

        Type stringsType = new TypeRef<List<String>>() {}.type();
        Date[] dateArray = new Date[]{now, now, now};
        assertEquals(
            ArrayKit.list(nowStr, nowStr, nowStr),
            converter.convert(dateArray, stringsType, ConvertOption.dateFormatter(nowFormat))
        );

        List<Date> dateList = ArrayKit.list(now, now, now);
        assertEquals(
            ArrayKit.list(nowStr, nowStr, nowStr),
            converter.convert(
                dateList, new TypeRef<List<Date>>() {}.type(), stringsType, ConvertOption.dateFormatter(nowFormat)
            )
        );
        assertEquals(
            ArrayKit.list(nowStr, nowStr, nowStr),
            converter.convert(
                new IterableDate(dateList), new TypeRef<Iterable<Date>>() {}.type(), stringsType,
                ConvertOption.dateFormatter(nowFormat)
            )
        );

        assertThrows(UnsupportedObjectConvertException.class, () -> converter.convert("", intsType));
        assertThrows(UnsupportedObjectConvertException.class, () ->
            converter.convert("", new TypeRef<List<String>>() {}.type(), intsType));
    }

    @Test
    public void testToTreeMap() {
        DataObject dataObject = new DataObject("code", "name");
        Map<String, String> dataMap = MapKit.toMap("code", "code", "name", "name");
        Map<String, String> map = ObjectConverter.defaultConverter()
            .convert(dataObject, new TypeRef<TreeMap<String, String>>() {});
        assertEquals(dataMap, map);
    }

    @Test
    public void testToConcurrentSkipListMap() {
        DataObject dataObject = new DataObject("code", "name");
        Map<String, String> dataMap = MapKit.toMap("code", "code", "name", "name");
        Map<String, String> map = ObjectConverter.defaultConverter()
            .convert(dataObject, new TypeRef<ConcurrentSkipListMap<String, String>>() {});
        assertEquals(dataMap, map);
    }

    @Test
    public void testToList() {
        String[] array = new String[]{"code", "name"};
        assertEquals(
            ArrayKit.list("code", "name"),
            ObjectConverter.defaultConverter().convert(array, new TypeRef<LinkedList<String>>() {})
        );
        assertEquals(
            ArrayKit.list("code", "name"),
            ObjectConverter.defaultConverter().convert(array, new TypeRef<CopyOnWriteArrayList<String>>() {})
        );
        assertEquals(
            SetKit.toSet("code", "name"),
            ObjectConverter.defaultConverter().convert(array, new TypeRef<TreeSet<String>>() {})
        );
        assertEquals(
            SetKit.toSet("code", "name"),
            ObjectConverter.defaultConverter().convert(array, new TypeRef<ConcurrentSkipListSet<String>>() {})
        );
    }

    @Test
    public void testMapKV() {
        Map<String, Object> map = new HashMap<>();
        map.put("longNum", 1);
        assertEquals(1L, ObjectConverter.defaultConverter().convert(map, MapObject.class).getLongNum());
        assertEquals(1L, ObjectConverter.defaultConverter().convert(map, new TypeRef<MapObject>() {}).getLongNum());
        assertEquals(
            1L,
            ((MapObject) ObjectConverter.defaultConverter().convert(map, (Type) MapObject.class)).getLongNum()
        );
    }

    @Test
    public void testPatternAnnotation() {

        DateFormatter dateFormatter = DateFormatter.ofPattern("yyyy-MM-dd", ZoneId.systemDefault());
        Option<?, DateFormatter> df1 = ConvertOption.dateFormatter(dateFormatter);
        Option<?, DateFormatter> df2 = ConvertOption.dateFormatter(
            DateFormatter.ofPattern("yyyy-MM-dd", ZoneId.systemDefault())
        );
        Option<?, DateFormatter> df3 = ConvertOption.dateFormatter(
            DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", ZoneId.systemDefault())
        );
        assertEquals(df1, df2);
        assertNotEquals(df1, df3);
        assertNotEquals(df2, df3);

        Option<?, NumberFormatter> nf1 = ConvertOption.numberFormatter(NumberFormatter.ofPattern("#.0000"));
        Option<?, NumberFormatter> nf2 = ConvertOption.numberFormatter(NumberFormatter.ofPattern("#.0000"));
        Option<?, NumberFormatter> nf3 = ConvertOption.numberFormatter(NumberFormatter.ofPattern("#.000000"));
        assertEquals(nf1, nf2);
        assertNotEquals(nf1, nf3);
        assertNotEquals(nf2, nf3);
    }

    @Test
    public void testAnnotationObjectToObject() {
        ZonedDateTime zdt = ZonedDateTime.now();
        Ann1 ann1 = createAnn1(zdt);
        Ann2 ann2 = ObjectConverter.defaultConverter().convert(ann1, Ann2.class);

        assertEquals(
            DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN).parse(ann1.getDate1(), LocalDateTime.class),
            ann2.getDate1()
        );
        assertEquals(
            DateFormatter.newFormatter("yyyy-MM-dd HH:mm:ss", ZoneId.of("UTC+2"))
                .parse(ann1.getDate2(), LocalDateTime.class),
            ann2.getDate2()
        );
        assertEquals(DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(ann1.getDate3()), ann2.getDate3());
        assertEquals(
            DateFormatter.newFormatter("YYYY-MM-dd HH:mm:ss", ZoneId.of("Asia/Shanghai")).format(ann1.getDate4()),
            ann2.getDate4()
        );
        assertEquals(NumberFormatter.ofPattern(NumberPattern.DEFAULT_PATTERN).format(ann1.getNum1()), ann2.getNum1());
        assertEquals(NumberFormatter.ofPattern("#.000").format(ann1.getNum2()), ann2.getNum2());
        assertEquals(ann1.getNum3().toString(), ann2.getNum3());
        assertEquals(
            DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN).parse(ann1.getComplex1(), Date.class),
            ann2.getComplex1()
        );

        {
            // Test nesting
            Date now = new Date();
            ZonedDateTime zonedNow = ZonedDateTime.ofInstant(now.toInstant(), ZoneId.systemDefault());
            AnnOutSrc src = new AnnOutSrc();
            AnnInSrc in = new AnnInSrc();
            in.setDate(now);
            src.setDate(now);
            src.setInner(in);
            AnnOutDst dst = ObjectConverter.defaultConverter().convert(src, AnnOutDst.class);
            assertEquals(zonedNow.format(DateTimeFormatter.ofPattern("yyyy-MM")), dst.getDate());
            assertEquals(zonedNow.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH")), dst.getInner().getDate());
        }
    }

    @Test
    public void testAnnotationMapToObject() {
        ZonedDateTime zdt = ZonedDateTime.now();
        Map<String, Object> ann1 = createAnn1Map(zdt);
        Ann2 ann2 = ObjectConverter.defaultConverter().convert(ann1, Ann2.class);

        assertEquals(
            DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN)
                .parse((CharSequence) ann1.get("date1"), LocalDateTime.class),
            ann2.getDate1()
        );
        assertEquals(
            DateFormatter.newFormatter("yyyy-MM-dd HH:mm:ss", ZoneId.of("UTC+2"))
                .parse((CharSequence) ann1.get("date2"), LocalDateTime.class),
            ann2.getDate2()
        );
        assertEquals(
            DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format((LocalDateTime) ann1.get("date3")),
            ann2.getDate3()
        );
        assertEquals(
            DateFormatter.newFormatter("YYYY-MM-dd HH:mm:ss", ZoneId.of("Asia/Shanghai"))
                .format((Date) ann1.get("date4")),
            ann2.getDate4()
        );
        assertEquals(((BigDecimal) ann1.get("num1")).toString(), ann2.getNum1());
        assertEquals(NumberFormatter.ofPattern("#.000").format((Double) ann1.get("num2")), ann2.getNum2());
        assertEquals(((BigDecimal) ann1.get("num3")).toString(), ann2.getNum3());
        assertEquals(
            DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN).parse((CharSequence) ann1.get("complex1"), Date.class),
            ann2.getComplex1()
        );

        {
            // Test nesting
            Date now = new Date();
            ZonedDateTime zonedNow = ZonedDateTime.ofInstant(now.toInstant(), ZoneId.systemDefault());
            Map<Object, Object> src = new HashMap<>();
            AnnInSrc in = new AnnInSrc();
            in.setDate(now);
            src.put("date", now);
            src.put("inner", in);
            AnnOutDst dst = ObjectConverter.defaultConverter().convert(src, AnnOutDst.class);
            assertEquals(zonedNow.format(DateTimeFormatter.ofPattern("yyyy-MM")), dst.getDate());
            assertEquals(zonedNow.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH")), dst.getInner().getDate());
        }
    }

    @Test
    public void testAnnotationObjectToMap() {
        {
            // Test nesting
            Date now = new Date();
            ZonedDateTime zonedNow = ZonedDateTime.ofInstant(now.toInstant(), ZoneId.systemDefault());
            AnnOutSrc src = new AnnOutSrc();
            src.setDate(now);
            Map<String, String> dst = ObjectConverter.defaultConverter().convert(
                src, new TypeRef<Map<String, String>>() {}
            );
            assertEquals(zonedNow.format(DateTimeFormatter.ofPattern("yyyy")), dst.get("date"));
        }
    }

    @Test
    public void testAnnotationNullSupport() {
        Ann1 ann1 = new Ann1();
        Ann2 ann2 = ObjectConverter.defaultConverter().convert(ann1, Ann2.class);
        assertNull(ann2.getDate1());
        assertNull(ann2.getDate2());
        assertNull(ann2.getDate3());
        assertNull(ann2.getDate4());
        assertNull(ann2.getNum1());
        assertEquals(".000", ann2.getNum2());
        assertNull(ann2.getNum3());
        assertNull(ann2.getComplex1());

        Map<String, Object> ann1Map = new HashMap<>();
        Ann2 ann22 = ObjectConverter.defaultConverter().convert(ann1Map, Ann2.class);
        assertNull(ann22.getDate1());
        assertNull(ann22.getDate2());
        assertNull(ann22.getDate3());
        assertNull(ann22.getDate4());
        assertNull(ann22.getNum1());
        assertNull(ann22.getNum2());
        assertNull(ann22.getNum3());
        assertNull(ann22.getComplex1());
    }

    @Test
    public void testObjectIntrospectorOptions() {
        assertSame(
            BeanIntrospector.defaultIntrospector(),
            ConvertOption.getBeanIntrospector(ConvertOption.ignoreNull(true))
        );
        assertNotEquals(
            BeanIntrospector.defaultIntrospector(),
            ConvertOption.getBeanIntrospector(
                ConvertOption.beanIntrospector(
                    BeanIntrospector.newIntrospector(SimpleCache.ofSoft(), Collections.emptyList())
                )
            )
        );
        assertSame(
            BeanIntrospector.defaultIntrospector(),
            ConvertOption.getBeanIntrospector(ConvertOption.beanIntrospector(BeanIntrospector.defaultIntrospector()))
        );
    }

    @Test
    public void testBuilderManagerOptions() {
        assertSame(BuilderManager.defaultManager(),
            ConvertOption.getBuilderManager(ConvertOption.ignoreNull(true)));
        assertSame(BuilderManager.defaultManager(),
            ConvertOption.getBuilderManager(ConvertOption.builderManager(BuilderManager.defaultManager())));
    }

    private A createA(String first, String second, String third) {
        return new A(first, second, third);
    }

    private Ann1 createAnn1(ZonedDateTime zdt) {
        Ann1 ann1 = new Ann1();
        ann1.setDate1(DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN).format(zdt));
        ann1.setDate2(DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(zdt));
        ann1.setDate3(zdt.toLocalDateTime());
        ann1.setDate4(Date.from(zdt.toInstant()));
        ann1.setNum1(new BigDecimal("123.456789"));
        ann1.setNum2(123.456789);
        ann1.setNum3(new BigDecimal("123.456789"));
        ann1.setComplex1(DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN).format(zdt));
        return ann1;
    }

    private Map<String, Object> createAnn1Map(ZonedDateTime zdt) {
        Map<String, Object> ann1 = new HashMap<>();
        ann1.put("date1", DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN).format(zdt));
        ann1.put("date2", DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(zdt));
        ann1.put("date3", zdt.toLocalDateTime());
        ann1.put("date4", Date.from(zdt.toInstant()));
        ann1.put("num1", new BigDecimal("123.456789"));
        ann1.put("num2", 123.456789);
        ann1.put("num3", new BigDecimal("123.456789"));
        ann1.put("complex1", DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN).format(zdt));
        return ann1;
    }

    private static class IterableString implements Iterable<String> {
        private final List<String> list;

        IterableString(List<String> list) {
            this.list = list;
        }

        @Override
        public @Nonnull Iterator<String> iterator() {
            return list.iterator();
        }
    }

    private static class IterableDate implements Iterable<Date> {
        private final List<Date> list;

        IterableDate(List<Date> list) {
            this.list = list;
        }

        @Override
        public @Nonnull Iterator<Date> iterator() {
            return list.iterator();
        }
    }

    @Data
    @EqualsAndHashCode
    @NoArgsConstructor
    @AllArgsConstructor
    public static class A {
        private String first;
        private String second;
        private String third;
    }

    @Data
    @EqualsAndHashCode
    @NoArgsConstructor
    @AllArgsConstructor
    public static class B {
        private Long first;
        private Long second;
        private Long third;
    }

    @Data
    @EqualsAndHashCode
    @NoArgsConstructor
    @AllArgsConstructor
    public static class C {
        private int one;
        private String two;
        private int[] array;
        private Set<Integer> list;
    }

    public static class F {
        public List<? super String> l1;
        public List<? extends String> l2;
    }

    public enum E {
        A,
    }

    @Data
    @EqualsAndHashCode
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CA {
        private String p1;
        private List<String> p2;
        private A p3;
        private String date;
    }

    @Data
    @EqualsAndHashCode
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CB {
        private Integer p1;
        private List<Integer> p2;
        private B p3;
        private LocalDateTime date;
    }

    @Data
    @EqualsAndHashCode
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DataObject {
        private String code;
        private String name;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MapObject {
        private long longNum;
    }

    @Data
    public static class Ann1 {
        @DatePattern
        private String date1;
        @DatePattern(value = "yyyy-MM-dd HH:mm:ss", zoneId = "Asia/Shanghai")
        private String date2;
        @DatePattern("yyyy-MM-dd HH:mm:ss")
        private LocalDateTime date3;
        private Date date4;
        @NumberPattern
        private BigDecimal num1;
        @NumberPattern("#.0")
        private double num2;
        private BigDecimal num3;
        @DatePattern
        @NumberPattern
        private String complex1;
    }

    @Data
    public static class Ann2 {
        @DatePattern
        private LocalDateTime date1;
        @DatePattern(value = "yyyy-MM-dd HH:mm:ss", zoneId = "UTC+2")
        private LocalDateTime date2;
        @DatePattern("yyyy-MM-dd HH:mm:ss")
        private String date3;
        @DatePattern(value = "yyyy-MM-dd HH:mm:ss", zoneId = "Asia/Shanghai")
        private String date4;
        private String num1;
        @NumberPattern("#.000")
        private String num2;
        private String num3;
        @DatePattern
        @NumberPattern
        private Date complex1;
    }

    @Data
    public static class AnnOutSrc {
        @DatePattern("yyyy")
        private Date date;
        private AnnInSrc inner;
    }

    @Data
    public static class AnnInSrc {
        @DatePattern("yyyy-MM-dd")
        private Date date;
    }

    @Data
    public static class AnnOutDst {
        @DatePattern("yyyy-MM")
        private String date;
        private AnnInDst inner;
    }

    @Data
    public static class AnnInDst {
        @DatePattern("yyyy-MM-dd HH")
        private String date;
    }
}
