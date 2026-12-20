package tests.core.cache;

import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.lang.Val;
import space.sunqian.fj.base.lang.Var;
import space.sunqian.fj.cache.AbstractSimpleCache;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.collect.MapKit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CacheTest {

    @Test
    public void testPutAndGet() {
        SimpleCache<Integer, Integer> cache = SimpleCache.ofStrong();
        assertNull(cache.get(1));
        assertNull(cache.getVal(1));
        cache.put(1, 1);
        assertEquals(1, cache.get(1));
        assertEquals(1, cache.getVal(1).get());
        cache.put(1, 2);
        assertEquals(2, cache.get(1));
        assertEquals(2, cache.getVal(1).get());
        assertNull(cache.getVal(2));
        cache.put(1, null);
        assertNull(cache.get(1));
        assertNotNull(cache.getVal(1));
        assertNull(cache.getVal(1).get());
        assertEquals(1, cache.size());
    }

    @Test
    public void testCopyEntries() {
        SimpleCache<Integer, Integer> cache = SimpleCache.ofStrong();
        cache.put(1, 1);
        cache.put(2, null);
        Map<Integer, Integer> copy = cache.copyEntries();
        assertEquals(MapKit.toMap(1, 1, 2, null), copy);
        assertNotSame(copy, cache.copyEntries());
        copy.put(3, 3);
        copy.remove(1);
        assertEquals(1, cache.get(1));
        assertNull(cache.getVal(3));
        assertEquals(2, cache.size());
        assertEquals(MapKit.toMap(1, 1, 2, null), cache.copyEntries());
    }

    @Test
    public void testRemove() {
        SimpleCache<Integer, Integer> cache = SimpleCache.ofStrong();
        cache.remove(0);
        assertNull(cache.get(0));
        assertNull(cache.getVal(0));
        cache.put(1, 1);
        cache.remove(1);
        assertNull(cache.get(1));
        assertNull(cache.getVal(1));
        assertEquals(0, cache.size());
        assertEquals(MapKit.toMap(), cache.copyEntries());
    }

    @Test
    public void testGetWithLoader() {
        {
            // loader returns a value
            SimpleCache<Integer, Integer> cache = SimpleCache.ofStrong();
            assertNull(cache.getVal(2));
            assertEquals(2, cache.get(2, k -> 2));
            assertEquals(2, cache.get(2));
            assertEquals(2, cache.get(2, k -> 3));
            assertEquals(2, cache.getVal(2).get());
            assertEquals(1, cache.size());
            assertEquals(MapKit.toMap(2, 2), cache.copyEntries());
        }
        {
            // loader returns null; null is cached
            SimpleCache<Integer, Integer> cache = SimpleCache.ofStrong();
            assertNull(cache.get(4, k -> null));
            assertNotNull(cache.getVal(4));
            assertNull(cache.getVal(4).get());
            assertNull(cache.get(4, k -> 3));
            assertEquals(1, cache.size());
            assertEquals(MapKit.toMap(4, null), cache.copyEntries());
        }
    }

    @Test
    public void testGetValWithLoader() {
        {
            // loader returns a wrapped value
            SimpleCache<Integer, Integer> cache = SimpleCache.ofStrong();
            assertNull(cache.getVal(3));
            assertEquals(3, cache.getVal(3, k -> Val.of(3)).get());
            assertEquals(3, cache.get(3));
            assertEquals(3, cache.getVal(3, k -> Val.of(4)).get());
            assertEquals(1, cache.size());
        }
        {
            // loader returns null; nothing is cached
            SimpleCache<Integer, Integer> cache = SimpleCache.ofStrong();
            assertNull(cache.getVal(4, k -> null));
            assertNull(cache.getVal(4));
            assertEquals(0, cache.size());
        }
        {
            // loader returns a null value; null is cached
            SimpleCache<Integer, Integer> cache = SimpleCache.ofStrong();
            assertNotNull(cache.getVal(5, k -> Val.of(null)));
            assertNull(cache.getVal(5).get());
            assertEquals(1, cache.size());
            assertEquals(MapKit.toMap(5, null), cache.copyEntries());
        }
    }

    @Test
    public void testClear() {
        SimpleCache<Integer, Integer> cache = SimpleCache.ofStrong();
        cache.put(1, 1);
        cache.put(2, null);
        assertNotNull(cache.getVal(2));
        cache.clear();
        assertNull(cache.getVal(1));
        assertNull(cache.getVal(2));
        assertEquals(0, cache.size());
        assertEquals(MapKit.toMap(), cache.copyEntries());
    }

    @Test
    public void testLoaderException() {
        SimpleCache<Integer, Integer> cache = SimpleCache.ofStrong();
        IllegalStateException failure = new IllegalStateException("loader failure");
        assertSame(failure, assertThrows(IllegalStateException.class, () -> cache.get(1, k -> {
            throw failure;
        })));
        assertNull(cache.getVal(1));
        assertSame(failure, assertThrows(IllegalStateException.class, () -> cache.getVal(2, k -> {
            throw failure;
        })));
        assertNull(cache.getVal(2));
        assertEquals(0, cache.size());
        assertEquals(MapKit.toMap(), cache.copyEntries());
    }

    @Test
    public void testAbstractCacheUsesLoaderForInvalidValue() throws Exception {
        Var<Boolean> bv = Var.of(false);
        String hello = "hello";
        class XCache extends AbstractSimpleCache<Object, Object> {

            private XCache() {
                super(new ConcurrentHashMap<>());
            }

            @Override
            public void clean() {
            }

            @Override
            protected @Nonnull Value<Object> wrapValue(@Nonnull Object key, @Nonnull Object value) {
                return new Value<Object>() {
                    @Override
                    public @Nonnull Object key() {
                        return key;
                    }

                    @Override
                    public @Nullable Object rawValue() {
                        if (getAndToggle(bv)) {
                            return hello;
                        }
                        return null;
                    }

                    @Override
                    public void invalidate() {
                    }
                };
            }
        }
        XCache xc = new XCache();
        xc.put(1, 1);
        assertSame(hello, xc.get(1, k -> 2));
        assertSame(hello, xc.getVal(1, k -> Val.of(2)).get());
    }

    @Test
    public void testPhantomValuesAreNotRetrievable() {
        {
            // get after put
            SimpleCache<Integer, Integer> cache = SimpleCache.ofPhantom();
            cache.put(1, 1);
            assertNull(cache.get(1));
            assertNull(cache.getVal(1));
            assertEquals(
                MapKit.toMap(),
                cache.copyEntries()
            );
            assertEquals(1, cache.size());
        }
        {
            // loader-backed access
            SimpleCache<Integer, Integer> cache = SimpleCache.ofPhantom();
            assertNull(cache.getVal(2));
            assertEquals(2, cache.get(2, k -> 2));
            assertEquals(3, cache.get(2, k -> 3));
            assertNull(cache.get(2));
            assertNull(cache.getVal(2));
            assertNull(cache.getVal(3));
            assertEquals(2, cache.getVal(3, k -> Val.of(2)).get());
            assertEquals(3, cache.getVal(3, k -> Val.of(3)).get());
            assertNull(cache.get(3));
            assertNull(cache.getVal(3));
            assertEquals(
                MapKit.toMap(),
                cache.copyEntries()
            );
            assertEquals(2, cache.size());
        }
    }

    @Test
    public void testPhantomClear() {
        SimpleCache<Integer, Integer> cache = SimpleCache.ofPhantom();
        cache.put(1, 1);
        assertEquals(1, cache.size());
        cache.clear();
        assertEquals(0, cache.size());
        assertEquals(
            MapKit.toMap(),
            cache.copyEntries()
        );
    }

    @Test
    public void testWeakAndSoft() {
        for (SimpleCache<Integer, Integer> cache : newWeakAndSoftCaches()) {
            cache.put(1, 1);
            assertEquals(1, cache.get(1));
            cache.remove(1);
            cache.clean();
            assertNull(cache.get(1));
            assertEquals(0, cache.size());
            assertEquals(6, cache.get(6, k -> 6));
            assertNull(cache.get(7, k -> null));
            assertEquals(8, cache.getVal(8, k -> Val.of(8)).get());
            assertNull(cache.getVal(9, k -> null));
        }
    }

    private static List<SimpleCache<Integer, Integer>> newWeakAndSoftCaches() {
        return Arrays.asList(SimpleCache.ofWeak(), SimpleCache.ofSoft());
    }

    @Test
    public void testConcurrentReplacement() throws Exception {
        testConcurrentReplacement(SimpleCache.ofWeak());
        testConcurrentReplacement(SimpleCache.ofSoft());
        testConcurrentReplacement(SimpleCache.ofPhantom());
        testConcurrentReplacement(SimpleCache.ofStrong());
    }

    private void testConcurrentReplacement(SimpleCache<Integer, Object> cache) throws Exception {
        int keyCount = 16;
        int threadCount = 8;
        Object value = new Object();
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            List<Future<?>> futures = new ArrayList<>(threadCount);
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> {
                    for (int j = 0; j < 10000; j++) {
                        cache.remove(j % keyCount);
                        cache.put(j % keyCount, value);
                        cache.clean();
                    }
                }));
            }
            for (Future<?> future : futures) {
                future.get(120, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }
        assertEquals(keyCount, cache.size());
        cache.clear();
        assertEquals(0, cache.size());
    }

    @Test
    public void testThreads() throws Exception {
        int keyCount = 100000;
        testThreads(SimpleCache.ofWeak(), 10, keyCount);
        testThreads(SimpleCache.ofSoft(), 10, keyCount);
        testThreads(SimpleCache.ofPhantom(), 10, 10 * keyCount);
        testThreads(SimpleCache.ofStrong(), 10, keyCount);
        testThreads(SimpleCache.ofWeak(), 20, keyCount);
        testThreads(SimpleCache.ofSoft(), 20, keyCount);
        testThreads(SimpleCache.ofPhantom(), 20, 20 * keyCount);
        testThreads(SimpleCache.ofStrong(), 20, keyCount);
    }

    private void testThreads(SimpleCache<Integer, Integer> cache, int threadNum, int expectedLoads) throws Exception {
        List<Future<?>> futures = new ArrayList<>(threadNum);
        AtomicInteger[] counters = new AtomicInteger[threadNum];
        for (int i = 0; i < counters.length; i++) {
            counters[i] = new AtomicInteger();
        }
        AtomicInteger loads = new AtomicInteger();
        ExecutorService executor = Executors.newFixedThreadPool(threadNum);
        try {
            for (int i = 0; i < threadNum; i++) {
                int value = i;
                futures.add(executor.submit(() -> {
                    for (int j = 0; j < 100000; j++) {
                        int actualValue = cache.get(j, k -> {
                            loads.incrementAndGet();
                            return value;
                        });
                        counters[actualValue].incrementAndGet();
                    }
                }));
            }
            for (Future<?> future : futures) {
                future.get(120, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }
        assertEquals(
            threadNum * 100000,
            Arrays.stream(counters).mapToInt(AtomicInteger::get).sum()
        );
        assertEquals(expectedLoads, loads.get());
    }

    private static boolean getAndToggle(Var<Boolean> ref) {
        boolean value = ref.get();
        ref.set(!value);
        return value;
    }

    @Test
    public void testSentinelValue() {
        String sentinel = "(╯‵□′)╯︵┻━┻";
        SimpleCache<Integer, String> cache = SimpleCache.ofStrong();
        cache.put(1, sentinel);
        assertEquals(sentinel, cache.get(1));
        assertSame(sentinel, cache.getVal(1).get());
        assertEquals(sentinel, cache.getVal(2, k -> Val.of(sentinel)).get());
        assertEquals(sentinel, cache.getVal(3, k -> Val.of(sentinel)).get());
    }
}
