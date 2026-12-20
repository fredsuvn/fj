/**
 * Simple cache interfaces, implementations, and get-or-load caching.
 * <p>
 * The package contains:
 * <ul>
 *     <li>{@link SimpleCache}: the cache interface and its implementations;</li>
 *     <li>{@link CacheFunction}: a functional interface for get-or-load caching;</li>
 *     <li>{@link AbstractSimpleCache}: a skeletal implementation for custom caches.</li>
 * </ul>
 *
 * <h2>Simple caches</h2>
 * <p>
 * {@link SimpleCache} provides get, put, remove, clean, size, and entry-copy operations. Strong, weak, soft, and
 * phantom implementations are available:
 * <pre>{@code
 * SimpleCache<String, Object> strong = SimpleCache.ofStrong();
 * SimpleCache<String, Object> weak = SimpleCache.ofWeak();
 * SimpleCache<String, Object> soft = SimpleCache.ofSoft();
 * }</pre>
 *
 * <h2>Get-or-load caching</h2>
 * <p>
 * {@link CacheFunction} maps a key to a value, loading the value through a function when the key is absent:
 * <pre>{@code
 * CacheFunction<Integer, String> cache = CacheFunction.ofMap(new ConcurrentHashMap<>());
 * String value = cache.get(1, key -> "value-" + key);
 * }</pre>
 *
 * <h2>Reference caches</h2>
 * <p>
 * Weak and soft reference caches may release entries, including entries whose cached value is {@code null}, when the
 * garbage collector runs. The phantom-reference cache is primarily intended for testing {@code PhantomReference}
 * lifecycle behavior; its values cannot be retrieved through {@link SimpleCache#get(Object)} or
 * {@link SimpleCache#getVal(Object)}, and {@link SimpleCache#copyEntries()} omits them.
 * <p>
 * Null keys are not supported.
 *
 * @author sunqian
 */
package space.sunqian.fj.cache;
