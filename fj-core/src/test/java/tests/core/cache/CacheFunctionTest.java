package tests.core.cache;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.cache.CacheFunction;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CacheFunctionTest {

    @Test
    public void testCacheFunction() throws Exception {
        Map<Integer, Integer> map = new ConcurrentHashMap<>();
        map.put(1, 1);
        CacheFunction<Integer, Integer> cacheFunction = CacheFunction.ofMap(map);
        AtomicInteger loaderCalls = new AtomicInteger();
        assertEquals(1, cacheFunction.get(1, k -> {
            loaderCalls.incrementAndGet();
            return 9;
        }));
        assertEquals(0, loaderCalls.get());
        assertEquals(3, cacheFunction.get(3, k -> {
            loaderCalls.incrementAndGet();
            return k;
        }));
        assertEquals(1, loaderCalls.get());
        assertEquals(2, map.size());
        assertEquals(3, map.get(3));
    }
}
