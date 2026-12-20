package space.sunqian.fj.cache;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.base.lang.Val;

import java.lang.ref.PhantomReference;
import java.lang.ref.SoftReference;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.function.Function;

/**
 * A simplified key-value cache interface. Implementations must be thread-safe. It supports {@code null} values but
 * does not allow {@code null} keys.
 * <p>
 * Implementations may invalidate entries automatically; call {@link #clean()} to remove invalid entries. It is suitable
 * for scenarios that require simple cache operations and do not need to manage the cache lifecycle.
 * <p>
 * There is a skeletal implementation: {@link AbstractSimpleCache}.
 *
 * @param <K> the key type
 * @param <V> the value type
 * @author sunqian
 * @implNote Although the default implementations (based on {@link AbstractSimpleCache}) will call {@link #clean()}
 * every time they execute other methods, it is recommended to take measures to ensure that {@link #clean()} is called
 * regularly to clean up invalid entries.
 * @see AbstractSimpleCache
 */
@ThreadSafe
public interface SimpleCache<K, V> extends CacheFunction<K, V> {

    /**
     * Returns a new {@link SimpleCache} based on {@link WeakReference}. The values in the returned cache will be
     * automatically collected by garbage collection according to the semantics of {@link WeakReference}. Its
     * {@link #clean()} method releases all entries whose values have been collected, and this method is automatically
     * invoked each time any other method is executed.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new {@link SimpleCache} based on {@link WeakReference}
     */
    static <K, V> @Nonnull SimpleCache<K, V> ofWeak() {
        return SimpleCacheBack.ofWeak();
    }

    /**
     * Returns a new {@link SimpleCache} based on {@link SoftReference}. The values in the returned cache will be
     * automatically collected by garbage collection based on the semantics of {@link SoftReference}. Its
     * {@link #clean()} method releases all entries whose values have been collected, and this method is automatically
     * invoked each time any other method is executed.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new {@link SimpleCache} based on {@link SoftReference}
     */
    static <K, V> @Nonnull SimpleCache<K, V> ofSoft() {
        return SimpleCacheBack.ofSoft();
    }

    /**
     * Returns a new {@link SimpleCache} based on {@link PhantomReference}. The values in the returned cache will be
     * automatically collected by garbage collection based on the semantics of {@link PhantomReference}. Its
     * {@link #clean()} method releases all entries whose values have been collected, and this method is automatically
     * invoked each time any other method is executed.
     * <p>
     * This implementation is primarily intended for testing the lifecycle behavior of {@link PhantomReference}. Because
     * {@link PhantomReference#get()} always returns {@code null}, values cannot be retrieved through this cache.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new {@link SimpleCache} based on {@link PhantomReference}
     */
    static <K, V> @Nonnull SimpleCache<K, V> ofPhantom() {
        return SimpleCacheBack.ofPhantom();
    }

    /**
     * Returns a new {@link SimpleCache} based on strong reference.
     * <p>
     * This is a special case of {@link SimpleCache}. The entries in the returned cache will never automatically be
     * invalid, and its {@link #clean()} method does nothing. The behavior of the returned cache is just like a regular
     * {@link Map}.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a new {@link SimpleCache} based on strong reference
     */
    static <K, V> @Nonnull SimpleCache<K, V> ofStrong() {
        return SimpleCacheBack.ofStrong();
    }

    /**
     * Returns the value for the specified key, or {@code null} if the value is invalid or is {@code null} itself. Use
     * {@link #getVal(Object)} to distinguish between these cases.
     *
     * @param key the specified key
     * @return the value for the specified key, or {@code null} if the value is invalid or is {@code null} itself
     */
    @Nullable
    V get(@Nonnull K key);

    /**
     * Returns the value wrapped by {@link Val} for the specified key, or {@code null} if the value is invalid.
     *
     * @param key the specified key
     * @return the value wrapped by {@link Val} for the specified key, or {@code null} if the value is invalid
     */
    @Nullable
    Val<@Nullable V> getVal(@Nonnull K key);

    /**
     * Returns the value for the specified key. If the value is invalid, the loader will be called to generate a new
     * value, and the new value will be cached and returned. If an exception is thrown during the generation, the
     * exception will be thrown directly. This operation is atomic.
     * <p>
     * Any value, including {@code null}, generated by the loader will be cached. To distinguish a cached {@code null}
     * explicitly, use {@link #getVal(Object, Function)}.
     *
     * @param key    the specified key
     * @param loader the function to generate new value for the specified key
     * @return the value for the specified key, including {@code null}
     */
    @Override
    @Nullable
    V get(@Nonnull K key, @Nonnull Function<? super @Nonnull K, ? extends @Nullable V> loader);

    /**
     * Returns the value wrapped by {@link Val} for the specified key. If the value is invalid, the loader will be
     * called to generate a new value wrapped by {@link Val}, and the new value will be cached and returned. If an
     * exception is thrown during the generation, the exception will be thrown directly. This operation is atomic.
     * <p>
     * If the loader returns {@code null}, no value will be cached, and this method will return {@code null}. If the
     * loader returns an instance of {@link Val} wrapping {@code null}, the null value is cached and this method
     * returns an instance of {@link Val} wrapping {@code null}.
     *
     * @param key    the specified key
     * @param loader the function to generate new value wrapped by {@link Val} for the specified key
     * @return the value wrapped by {@link Val} for the specified key, or {@code null} if the loader returns
     * {@code null}
     */
    @Nullable
    Val<@Nullable V> getVal(
        @Nonnull K key,
        @Nonnull Function<? super @Nonnull K, ? extends @Nullable Val<? extends @Nullable V>> loader
    );

    /**
     * Puts the key mapping the value into this cache.
     *
     * @param key   the key
     * @param value the value
     */
    void put(@Nonnull K key, @Nullable V value);

    /**
     * Removes the value mapped by the key from this cache.
     *
     * @param key the key
     */
    void remove(@Nonnull K key);

    /**
     * Returns the current size of this cache.
     *
     * @return the current size of this cache
     */
    int size();

    /**
     * Removes all entries from this cache.
     */
    void clear();

    /**
     * Tries to release invalid entries from this cache.
     */
    void clean();

    /**
     * Copies and returns all current entries with retrievable values in this cache. Entries whose values are invalid
     * or cannot be retrieved, such as phantom-reference entries, are omitted. The result map is independent of the
     * cache, so any changes to the cache, including status changes of this cache itself, are not reflected to the map,
     * and vice versa.
     *
     * @return a copy of the current entries with retrievable values in this cache
     */
    @Nonnull
    Map<@Nonnull K, @Nullable V> copyEntries();
}
