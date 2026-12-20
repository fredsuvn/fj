package tests.core.cache;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.cache.CacheFunction;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class CacheFunctionTest {

    @Test
    public void testGetReturnsCachedValue() {
        Map<Integer, Integer> map = new ConcurrentHashMap<>();
        map.put(1, 1);
        CacheFunction<Integer, Integer> cacheFunction = CacheFunction.ofMap(map);
        AtomicInteger loaderCalls = new AtomicInteger();
        assertEquals(1, cacheFunction.get(1, k -> {
            loaderCalls.incrementAndGet();
            return 9;
        }));
        assertEquals(0, loaderCalls.get());
        assertEquals(1, map.size());
        assertEquals(1, map.get(1));
    }

    @Test
    public void testGetLoadsAndCachesMissingValue() {
        Map<Integer, Integer> map = new ConcurrentHashMap<>();
        CacheFunction<Integer, Integer> cacheFunction = CacheFunction.ofMap(map);
        AtomicInteger loaderCalls = new AtomicInteger();
        assertEquals(3, cacheFunction.get(3, k -> {
            loaderCalls.incrementAndGet();
            return k;
        }));
        assertEquals(1, loaderCalls.get());
        assertEquals(1, map.size());
        assertEquals(3, map.get(3));
        assertEquals(3, cacheFunction.get(3, k -> {
            loaderCalls.incrementAndGet();
            return 9;
        }));
        assertEquals(1, loaderCalls.get());
    }

    @Test
    public void testGetWithNullLoaderResultDoesNotCache() {
        Map<Integer, Integer> map = new ConcurrentHashMap<>();
        CacheFunction<Integer, Integer> cacheFunction = CacheFunction.ofMap(map);
        assertNull(cacheFunction.get(3, k -> null));
        assertEquals(0, map.size());
        assertEquals(3, cacheFunction.get(3, k -> 3));
        assertEquals(3, map.get(3));
    }
}
