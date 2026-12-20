package tests.core.cache;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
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
import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CacheTest {

    private static final IllegalStateException LOADER_FAILURE = new IllegalStateException("loader failure");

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

    @ParameterizedTest
    @MethodSource("loaderResults")
    public void testGetWithLoader(Integer loaderResult) {
        SimpleCache<Integer, Integer> cache = SimpleCache.ofStrong();
        assertNull(cache.getVal(2));
        assertEquals(loaderResult, cache.get(2, k -> loaderResult));
        assertEquals(loaderResult, cache.get(2));
        assertEquals(loaderResult, cache.get(2, k -> 3));
        assertNotNull(cache.getVal(2));
        assertEquals(loaderResult, cache.getVal(2).get());
        assertEquals(1, cache.size());
        assertEquals(MapKit.toMap(2, loaderResult), cache.copyEntries());
    }

    private static Stream<Arguments> loaderResults() {
        return Stream.of(
            Arguments.of(2),
            Arguments.of((Object) null)
        );
    }

    @ParameterizedTest
    @MethodSource("loadedValues")
    public void testGetValWithLoaderCachesResult(Val<Integer> loaded) {
        SimpleCache<Integer, Integer> cache = SimpleCache.ofStrong();
        assertNull(cache.getVal(3));
        Val<Integer> result = cache.getVal(3, k -> loaded);
        assertNotNull(result);
        assertEquals(loaded.get(), result.get());
        assertNotNull(cache.getVal(3));
        assertEquals(loaded.get(), cache.getVal(3).get());
        assertEquals(loaded.get(), cache.get(3));
        assertEquals(loaded.get(), cache.getVal(3, k -> Val.of(99)).get());
        assertEquals(1, cache.size());
        assertEquals(MapKit.toMap(3, loaded.get()), cache.copyEntries());
    }

    private static Stream<Val<Integer>> loadedValues() {
        return Stream.of(Val.<Integer>of(3), Val.<Integer>of(null));
    }

    @Test
    public void testGetValWithLoaderReturningNullDoesNotCache() {
        SimpleCache<Integer, Integer> cache = SimpleCache.ofStrong();
        assertNull(cache.getVal(3, k -> null));
        assertNull(cache.getVal(3));
        assertEquals(0, cache.size());
        assertEquals(MapKit.toMap(), cache.copyEntries());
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

    @ParameterizedTest
    @MethodSource("loaderExceptionCalls")
    public void testLoaderException(Function<SimpleCache<Integer, Integer>, Object> call) {
        SimpleCache<Integer, Integer> cache = SimpleCache.ofStrong();
        assertSame(LOADER_FAILURE, assertThrows(IllegalStateException.class, () -> call.apply(cache)));
        assertEquals(0, cache.size());
        assertEquals(MapKit.toMap(), cache.copyEntries());
    }

    private static Stream<Function<SimpleCache<Integer, Integer>, Object>> loaderExceptionCalls() {
        return Stream.<Function<SimpleCache<Integer, Integer>, Object>>of(
            cache -> cache.get(1, k -> {
                throw LOADER_FAILURE;
            }),
            cache -> cache.getVal(2, k -> {
                throw LOADER_FAILURE;
            })
        );
    }

    @ParameterizedTest
    @MethodSource("invalidValueAccessors")
    public void testAbstractCacheUsesLoaderForInvalidValue(
        Function<SimpleCache<Object, Object>, Object> accessor
    ) {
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
        SimpleCache<Object, Object> cache = new XCache();
        cache.put(1, 1);
        assertSame(hello, accessor.apply(cache));
    }

    private static Stream<Function<SimpleCache<Object, Object>, Object>> invalidValueAccessors() {
        return Stream.<Function<SimpleCache<Object, Object>, Object>>of(
            cache -> cache.get(1, k -> 2),
            cache -> cache.getVal(1, k -> Val.of(2)).get()
        );
    }

    @Test
    public void testPhantomValuesAreNotRetrievable() {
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

    @Test
    public void testPhantomLoaderIsCalledForEachLookup() {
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

    @ParameterizedTest
    @MethodSource("weakAndSoftCaches")
    public void testWeakAndSoft(SimpleCache<Integer, Integer> cache) {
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

    private static Stream<SimpleCache<Integer, Integer>> weakAndSoftCaches() {
        return Stream.of(
            SimpleCache.<Integer, Integer>ofWeak(),
            SimpleCache.<Integer, Integer>ofSoft()
        );
    }

    @ParameterizedTest
    @MethodSource("replacementCaches")
    public void testConcurrentReplacement(SimpleCache<Integer, Object> cache) throws Exception {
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

    private static Stream<SimpleCache<Integer, Object>> replacementCaches() {
        return Stream.of(
            SimpleCache.<Integer, Object>ofWeak(),
            SimpleCache.<Integer, Object>ofSoft(),
            SimpleCache.<Integer, Object>ofPhantom(),
            SimpleCache.<Integer, Object>ofStrong()
        );
    }

    @ParameterizedTest
    @MethodSource("threadCases")
    public void testThreads(SimpleCache<Integer, Integer> cache, int threadNum, int expectedLoads) throws Exception {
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

    private static Stream<Arguments> threadCases() {
        int keyCount = 100000;
        return Stream.of(
            Arguments.of(SimpleCache.<Integer, Integer>ofWeak(), 10, keyCount),
            Arguments.of(SimpleCache.<Integer, Integer>ofSoft(), 10, keyCount),
            Arguments.of(SimpleCache.<Integer, Integer>ofPhantom(), 10, 10 * keyCount),
            Arguments.of(SimpleCache.<Integer, Integer>ofStrong(), 10, keyCount),
            Arguments.of(SimpleCache.<Integer, Integer>ofWeak(), 20, keyCount),
            Arguments.of(SimpleCache.<Integer, Integer>ofSoft(), 20, keyCount),
            Arguments.of(SimpleCache.<Integer, Integer>ofPhantom(), 20, 20 * keyCount),
            Arguments.of(SimpleCache.<Integer, Integer>ofStrong(), 20, keyCount)
        );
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
