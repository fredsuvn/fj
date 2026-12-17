package tests.core;

import static internal.test.FjTester.*;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.base.exception.AwaitingException;
import space.sunqian.fj.base.exception.UnreachablePointException;
import space.sunqian.fj.base.exception.WrappedException;
import space.sunqian.fj.base.system.OSKit;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.collect.SetKit;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.object.convert.ObjectConverter;
import space.sunqian.fj.object.bean.BeanIntrospector;
import space.sunqian.fj.reflect.TypeRef;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.time.Duration;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FjTest {

    @Test
    public void testVersion() {
        printFor("Fs.LIB_VERSION: " + Fj.LIB_VERSION);
        printFor("Implementation-Version: " + Fj.class.getPackage().getImplementationVersion());
        // assertEquals(Fs.LIB_VERSION, Fs.class.getPackage().getImplementationVersion());
    }

    @Test
    public void testBaseWithLibInfo() {
        assertNotNull(Fj.LIB_NAME);
        assertNotNull(Fj.LIB_VERSION);
    }

    @Test
    public void testBaseWithNullString() {
        assertEquals(Fj.NULL_STRING, Objects.toString(null));
    }

    @Test
    public void testBaseWithAsMethod() {
        String hello = "hello";
        assertSame(hello, Fj.as(hello));
        assertSame(hello, Fj.asNonnull(hello));
    }

    @Test
    public void testBaseWithNonnullMethod() {
        assertEquals("123", Fj.nonnull("123", "456"));
        assertEquals("456", Fj.nonnull(null, "456"));
        assertEquals("123", Fj.nonnull("123", () -> "456"));
        assertEquals("456", Fj.nonnull(null, () -> "456"));
    }

    @Test
    public void testUncheckedWithNoReturn() {
        int[] i = {0};
        assertEquals(0, i[0]);
        Fj.uncheck(() -> {
            i[0]++;
        }, RuntimeException::new);
        assertEquals(1, i[0]);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> Fj.uncheck(() -> {
            i[1]++;
        }, e -> {
            assertInstanceOf(ArrayIndexOutOfBoundsException.class, e);
            return (ArrayIndexOutOfBoundsException) e;
        }));
        Exception checkedCause = new Exception();
        WrappedException checked = assertThrows(WrappedException.class, () -> Fj.uncheck(() -> {
            throw checkedCause;
        }));
        assertSame(checkedCause, checked.getCause());
        IllegalStateException runtimeCause = new IllegalStateException();
        WrappedException runtime = assertThrows(WrappedException.class, () -> Fj.uncheck(() -> {
            throw runtimeCause;
        }));
        assertSame(runtimeCause, runtime.getCause());
        assertThrows(AssertionError.class, () -> Fj.uncheck(() -> {
            throw new AssertionError();
        }));
        Fj.uncheck(() -> {
            i[0]++;
        });
        assertEquals(2, i[0]);
    }

    @Test
    public void testUncheckedWithReturn() {
        assertEquals(1, Fj.uncheck(() -> 1, RuntimeException::new));
        Exception cause = new Exception();
        assertThrows(UnreachablePointException.class, () -> Fj.uncheck(() -> {
            throw cause;
        }, e -> {
            assertSame(e, cause);
            return new UnreachablePointException(e);
        }));
        assertEquals(1, Fj.uncheck(() -> 1));
        Exception checkedCause = new Exception();
        WrappedException checked = assertThrows(
            WrappedException.class,
            () -> Fj.uncheck((Callable<Integer>) () -> {
                throw checkedCause;
            })
        );
        assertSame(checkedCause, checked.getCause());
        IllegalStateException runtimeCause = new IllegalStateException();
        WrappedException runtime = assertThrows(
            WrappedException.class,
            () -> Fj.uncheck((Callable<Integer>) () -> {
                throw runtimeCause;
            })
        );
        assertSame(runtimeCause, runtime.getCause());
    }

    @Test
    public void testCallMethod() {
        Exception cause = new Exception();
        assertEquals(1, Fj.call(() -> 1, 2));
        assertEquals(2, Fj.call(() -> throwEx(cause), 2));
        assertEquals(1, Fj.call(() -> 1).get(e -> 2));
        assertEquals(2, Fj.call(() -> throwEx(cause)).get(e -> {
            assertSame(e, cause);
            return 2;
        }));
    }

    @Test
    public void testUncheckedWithActions() {
        int[] i = {0};
        assertEquals(0, i[0]);
        Fj.uncheck(Arrays.asList(
            () -> i[0]++,
            () -> i[0]++,
            () -> i[0]++
        ), UnreachablePointException::new);
        assertEquals(3, i[0]);

        int[] j = {0};
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> Fj.uncheck(Arrays.asList(
            () -> i[1]++,
            () -> {
                j[0]++;
                i[1]++;
            },
            () -> i[1]++
        ), e -> {
            assertInstanceOf(ArrayIndexOutOfBoundsException.class, e);
            Throwable[] suppressed = e.getSuppressed();
            assertEquals(2, suppressed.length);
            assertInstanceOf(ArrayIndexOutOfBoundsException.class, suppressed[0]);
            assertInstanceOf(ArrayIndexOutOfBoundsException.class, suppressed[1]);
            return (ArrayIndexOutOfBoundsException) e;
        }));
        assertEquals(1, j[0]);
    }

    @Test
    public void testUncheckedWithActionsAndStopOnError() {
        int[] i = {0};
        Fj.uncheck(Arrays.asList(
            () -> i[0]++,
            () -> i[0]++,
            () -> i[0]++
        ), UnreachablePointException::new, true);
        assertEquals(3, i[0]);

        int[] j = {0};
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> Fj.uncheck(Arrays.asList(
                () -> i[1]++,
                () -> {
                    j[0]++;
                    i[1]++;
                },
                () -> i[1]++
            ), e -> {
                assertInstanceOf(ArrayIndexOutOfBoundsException.class, e);
                assertEquals(0, e.getSuppressed().length);
                return (ArrayIndexOutOfBoundsException) e;
            },
            true
        ));
        assertEquals(0, j[0]);
    }

    private int throwEx(Exception cause) throws Exception {
        throw cause;
    }

    @Test
    public void testUntil() {
        int[] i = {0};
        Fj.until(() -> i[0]++ >= 10);
        assertEquals(11, i[0]);
        RuntimeException cause = new RuntimeException();
        try {
            Fj.until(() -> {
                throw cause;
            });
        } catch (AwaitingException e) {
            assertSame(e.getCause(), cause);
        }
    }

    @Test
    public void testGlobalCache() {
        SimpleCache<String, String> cache1 = SimpleCache.ofStrong();
        SimpleCache<Integer, Integer> cache2 = SimpleCache.ofStrong();
        Fj.registerGlobalCache(cache1);
        assertTrue(Fj.globalCaches().contains(cache1));
        Fj.registerGlobalCache(cache2);
        assertTrue(Fj.globalCaches().containsAll(SetKit.toSet(cache1, cache2)));
        Fj.unregisterGlobalCache(cache1);
        assertTrue(Fj.globalCaches().contains(cache2));
        assertFalse(Fj.globalCaches().contains(cache1));
        Fj.unregisterGlobalCache(cache2);
        assertFalse(Fj.globalCaches().contains(cache2));
        Fj.cleanGlobalCaches();
    }

    @Test
    public void testEquals() throws Exception {
        assertTrue(Fj.equals("", ""));
        assertFalse(Fj.equals("", null));
        assertFalse(Fj.equals(null, ""));
        assertFalse(Fj.equals("1", "2"));
        assertFalse(Fj.equals(new boolean[]{true}, ""));
        assertFalse(Fj.equalsWith(new boolean[]{true}, new boolean[]{true}, false, false));
        assertTrue(Fj.equalsAll("", "", ""));
        assertFalse(Fj.equalsAll("1", "2", "3"));
        assertTrue(Fj.equalsAll());
        assertTrue(Fj.equalsAll(new Object[]{""}));
        assertTrue(Fj.equalsAll(new Object[]{"", ""}));
        assertFalse(Fj.equalsAll(new Object[]{"1", "2"}));
    }

    @Test
    public void testHashcode() throws Exception {
        String str = "str";
        assertEquals(Fj.hashCode(str), Objects.hashCode(str));
        Object[] strs = {"str1", "str2"};
        assertEquals(Fj.hashAll(strs), Arrays.hashCode(strs));
        Object[][] strss = {{"str1", "str2"}, {"str3", "str4"}};
        assertEquals(Fj.hashCode(strss), Arrays.deepHashCode(strss));
        Object[][] strss2 = {{"str1", "str2"}, {"str3", "str4"}};
        assertEquals(Fj.hashWith(strss2, true, false), Arrays.hashCode(strss2));
        assertEquals(Fj.hashWith(strss2, false, false), Objects.hashCode(strss2));
        assertEquals(Fj.hashCode(new boolean[]{true, false}), Arrays.hashCode(new boolean[]{true, false}));
        assertEquals(Fj.hashCode(new byte[]{6, 66}), Arrays.hashCode(new byte[]{6, 66}));
        assertEquals(Fj.hashCode(new short[]{6, 66}), Arrays.hashCode(new short[]{6, 66}));
        assertEquals(Fj.hashCode(new char[]{6, 66}), Arrays.hashCode(new char[]{6, 66}));
        assertEquals(Fj.hashCode(new int[]{6, 66}), Arrays.hashCode(new int[]{6, 66}));
        assertEquals(Fj.hashCode(new long[]{6, 66}), Arrays.hashCode(new long[]{6, 66}));
        assertEquals(Fj.hashCode(new float[]{6, 66}), Arrays.hashCode(new float[]{6, 66}));
        assertEquals(Fj.hashCode(new double[]{6, 66}), Arrays.hashCode(new double[]{6, 66}));
        assertEquals(Fj.id(str), System.identityHashCode(str));
    }

    @Test
    public void testToString() throws Exception {
        Object a = new Object();
        Object b = new Object();
        assertEquals(Fj.toString(a), a.toString());
        assertEquals(Fj.toString(b), b.toString());
        assertEquals(Fj.toStringAll(a, b), Arrays.toString(new Object[]{a, b}));
        assertEquals(
            Fj.toStringWith(new Object[]{a, b}, true, true),
            Arrays.toString(new Object[]{a, b})
        );
    }

    @Test
    public void testShortcutWithCollectionMethods() {
        Integer[] array = {1, 2, 3, 4};
        assertSame(Fj.array(array), array);
        assertEquals(Fj.list(array), Arrays.asList(array));
        assertEquals(Fj.asList(array), Arrays.asList(array));
        assertEquals(Fj.toList(array), Arrays.asList(array));
        {
            Integer[] writable = {1, 2};
            List<Integer> view = Fj.asList(writable);
            view.set(0, 3);
            assertEquals(3, writable[0]);
            assertThrows(UnsupportedOperationException.class, () -> view.add(4));
        }
        {
            Integer[] source = {1, 2};
            List<Integer> copy = Fj.toList(source);
            source[0] = 3;
            assertEquals(1, copy.get(0));
            assertThrows(UnsupportedOperationException.class, () -> copy.set(0, 4));
        }
        assertEquals(Fj.toSet(array), new LinkedHashSet<>(Arrays.asList(array)));
        Map<Integer, Integer> map = new LinkedHashMap<>();
        map.put(1, 2);
        map.put(3, 4);
        assertEquals(Fj.toMap(1, 2, 3, 4), map);
        assertEquals(Fj.stream(1, 2, 3).collect(Collectors.toList()), Fj.list(1, 2, 3));
        assertEquals(Fj.stream(Fj.list(1, 2, 3)).collect(Collectors.toList()), Fj.list(1, 2, 3));
    }

    @Test
    public void testShortcutWithThreadMethods() throws Exception {
        Fj.sleep(1);
        Fj.sleep(Duration.ofMillis(1));
        // Kit.sleep() will be tested in ThreadTest
    }

    @Test
    public void testShortcutWithProcessMethods() throws Exception {
        {
            Process process;
            if (OSKit.isWindows()) {
                process = Fj.process("cmd.exe", "/c", "dir");
            } else {
                process = Fj.process("ls", "-l");
            }
            printProcess("split cmd", process);
            process.destroyForcibly();
        }
        {
            Process process;
            if (OSKit.isWindows()) {
                process = Fj.process("cmd.exe /c dir");
            } else {
                process = Fj.process("ls -l");
            }
            printProcess("one cmd", process);
            process.destroyForcibly();
        }
    }

    @Test
    public void testShortcutWithGetProperty() {
        MapProps mapProps = new MapProps(111L);
        assertEquals(111L, Fj.getValue(mapProps, "longNum"));
        assertEquals(111L, Fj.getValue(mapProps, "longNum", BeanIntrospector.defaultIntrospector()));
    }

    private void printProcess(String title, Process process) {
        InputStream in = process.getInputStream();
        printFor(title, IOKit.string(in, CharsKit.localCharset()));
    }

    @Test
    public void testCopyProperties() {
        StringProps sp = new StringProps("1", "2", "3");
        IntProps ip1 = new IntProps();
        Fj.copyProperties(sp, ip1);
        assertEquals(new IntProps(1, 2, 3), ip1);
        IntProps ip2 = new IntProps();
        Fj.copyProperties(sp, sp.getClass(), ip2, ip2.getClass());
        assertEquals(new IntProps(1, 2, 3), ip2);
        IntProps ip3 = new IntProps();
        Fj.copyProperties(sp, sp.getClass(), ip3, ip3.getClass(), ObjectConverter.defaultConverter());
        assertEquals(new IntProps(1, 2, 3), ip3);
        IntProps ip4 = new IntProps();
        Fj.copyProperties(sp, ip4, ObjectConverter.defaultConverter());
        assertEquals(new IntProps(1, 2, 3), ip4);
    }

    @Test
    public void testObjectConversion() {
        StringProps sp = new StringProps("1", "2", "3");
        assertEquals(new IntProps(1, 2, 3), Fj.convert(sp, IntProps.class));
        assertEquals(new IntProps(1, 2, 3), Fj.convert(sp, sp.getClass(), IntProps.class));
        assertEquals(new IntProps(1, 2, 3), Fj.convert(sp, new TypeRef<IntProps>() {}));
        assertEquals(new IntProps(1, 2, 3), Fj.convert(sp, sp.getClass(), new TypeRef<IntProps>() {}));
        assertEquals(new IntProps(1, 2, 3), Fj.convert(sp, (Type) IntProps.class));
        assertEquals(new IntProps(1, 2, 3), Fj.convert(sp, sp.getClass(), (Type) IntProps.class));
    }

    @Data
    @EqualsAndHashCode
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StringProps {
        private String first;
        private String second;
        private String third;
    }

    @Data
    @EqualsAndHashCode
    @AllArgsConstructor
    @NoArgsConstructor
    public static class IntProps {
        private Integer first;
        private Integer second;
        private Integer third;
    }

    @Data
    @EqualsAndHashCode
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MapProps {
        private long longNum;
    }
}
