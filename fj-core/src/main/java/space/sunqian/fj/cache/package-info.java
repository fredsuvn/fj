/**
 * Provides simple cache interfaces and implementations.
 * <p>
 * Public types:
 * <ul>
 *     <li>{@link SimpleCache}: the cache interface;</li>
 *     <li>{@link CacheFunction}: a functional interface for get-or-load caching;</li>
 *     <li>{@link AbstractSimpleCache}: a skeletal implementation for custom caches.</li>
 * </ul>
 * <p>
 * Example usage:
 * <pre>{@code
 * SimpleCache<String, Object> soft = SimpleCache.ofSoft();
 * SimpleCache<String, Object> weak = SimpleCache.ofWeak();
 * SimpleCache<String, Object> strong = SimpleCache.ofStrong();
 * SimpleCache<String, Object> map = SimpleCache.ofMap(new ConcurrentHashMap<>());
 * }</pre>
 * <p>
 * The phantom-reference cache is primarily intended for testing PhantomReference lifecycle behavior; its values
 * cannot be retrieved through {@link SimpleCache#get(Object)}.
 * <p>
 * Null keys are not supported. Weak and soft reference caches may release entries, including entries whose cached
 * value is {@code null}, when the garbage collector runs. The map-backed cache treats {@code null} values as absent.
 * <p>
 * Cache functions:
 * <pre>{@code
 * CacheFunction<Integer, String> cache = CacheFunction.ofMap(new HashMap<>());
 * }</pre>
 */
package space.sunqian.fj.cache;
