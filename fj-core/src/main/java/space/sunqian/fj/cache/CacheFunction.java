package space.sunqian.fj.cache;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;

import java.util.Map;
import java.util.function.Function;

/**
 * A functional interface which is used to get and cache the value associated with the key. Its functional method is
 * {@link #get(Object, Function)}.
 *
 * @param <K> the type of the key
 * @param <V> the type of the value
 * @author sunqian
 * @implNote The {@link SimpleCache} extends this interface and provides more caching methods.
 */
public interface CacheFunction<K, V> {

    /**
     * Creates a new {@link CacheFunction} using {@link Map#computeIfAbsent(Object, Function)} of the given map.
     * The returned function retains the given map and the caller must not modify it afterwards. The given map
     * determines how {@code null} keys and values are handled.
     *
     * @param map the given thread-safe map to cache the value
     * @param <K> the type of the key
     * @param <V> the type of the value
     * @return a new {@link CacheFunction} using the given map to cache the value
     */
    static <K, V> @Nonnull CacheFunction<K, V> ofMap(@Nonnull @RetainedParam @ThreadSafe Map<K, V> map) {
        return map::computeIfAbsent;
    }

    /**
     * Gets the value associated with the key from the current cache. If the key is not found, the loader function will
     * be called to produce a new value. A non-null value is cached in the current cache. The nullness of the key, the
     * loader and the returned value is determined by the implementation and the calling context; whether a {@code null}
     * value is supported and whether it is cached are implementation-specific.
     *
     * @param key    the key
     * @param loader the loader function
     * @return the value associated with the key
     */
    V get(K key, Function<? super K, ? extends V> loader);
}
