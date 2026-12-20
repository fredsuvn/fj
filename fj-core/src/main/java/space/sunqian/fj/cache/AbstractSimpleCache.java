package space.sunqian.fj.cache;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.lang.Val;
import space.sunqian.fj.base.lang.Var;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * This is a skeletal implementation of {@link SimpleCache} to minimize the effort required to implement the interface.
 * To implement a cache, just need to override the {@link #wrapValue(Object, Object)} and {@link #clean()}.
 * <p>
 * This implementation is based on an underlying {@link Map}, which is a protected field: {@link #cacheMap}, which
 * should be initialized in the constructor {@link #AbstractSimpleCache(Map)}. The type of {@link #cacheMap}'s value is
 * {@link Value}, which wraps the actual value to be cached. Every time this cache is invoked, {@link #clean()} is
 * executed to clear expired values. Therefore, it is necessary to correctly implement the storage and invalidation
 * behavior of cached data in {@link #wrapValue(Object, Object)} and {@link #clean()}. This implementation depends on
 * the underlying map {@link #cacheMap}, so it is required that the underlying map is thread-safe.
 *
 * @param <K> the key type
 * @param <V> the value type
 * @author sunqian
 */
@ThreadSafe
public abstract class AbstractSimpleCache<K, V> implements SimpleCache<K, V> {

    private static final @Nonnull Object NO_VALUE = new Object();

    /**
     * The underlying cache map, which is used to store the cache value.
     */
    protected final @Nonnull
    @ThreadSafe Map<@Nonnull K, @Nonnull Value<K>> cacheMap;

    /**
     * Constructs with the specified map as the underlying cache map.
     *
     * @param cacheMap the specified map as the underlying cache map; it must be thread-safe and is retained by this
     *                 cache, so the caller must not modify it afterwards
     */
    protected AbstractSimpleCache(
        @Nonnull @RetainedParam @ThreadSafe Map<@Nonnull K, @Nonnull Value<K>> cacheMap
    ) {
        this.cacheMap = cacheMap;
    }

    /**
     * Generates a cache value wrapper with the given cache key and cache value. Note the value is masked and non-null.
     *
     * @param key   the given cache key
     * @param value the given cache value which is masked and non-null
     * @return the cache value wrapper
     */
    protected abstract @Nonnull Value<K> wrapValue(@Nonnull K key, @Nonnull Object value);

    @Override
    public @Nullable V get(@Nonnull K key) {
        clean();
        @Nullable Value<K> cv = cacheMap.get(key);
        if (cv == null) {
            return null;
        }
        @Nullable Object raw = cv.rawValue();
        if (raw == null) {
            return null;
        }
        return unmaskRawValue(raw);
    }

    @Override
    public @Nullable Val<@Nullable V> getVal(@Nonnull K key) {
        clean();
        @Nullable Value<K> cv = cacheMap.get(key);
        if (cv == null) {
            return null;
        }
        @Nullable Object raw = cv.rawValue();
        if (raw == null) {
            return null;
        }
        return Val.of(unmaskRawValue(raw));
    }

    @Override
    public @Nullable V get(@Nonnull K key, @Nonnull Function<? super @Nonnull K, ? extends @Nullable V> loader) {
        clean();
        @Nullable Value<K> cv = cacheMap.get(key);
        if (cv != null) {
            @Nullable Object raw = cv.rawValue();
            if (raw != null) {
                return unmaskRawValue(raw);
            }
        }
        Var<V> value = Var.of(null);
        cacheMap.compute(key, (k, old) -> {
            if (old != null) {
                @Nullable Object raw = old.rawValue();
                if (raw != null) {
                    value.set(unmaskRawValue(raw));
                    return old;
                }
            }
            @Nullable V newV = loader.apply(key);
            value.set(newV);
            return wrapValue(key, maskValue(newV));
        });
        return Fj.as(value.get());
    }

    @Override
    public @Nullable Val<@Nullable V> getVal(
        @Nonnull K key,
        @Nonnull Function<? super @Nonnull K, ? extends @Nullable Val<? extends @Nullable V>> loader
    ) {
        clean();
        @Nullable Value<K> cv = cacheMap.get(key);
        if (cv != null) {
            @Nullable Object raw = cv.rawValue();
            if (raw != null) {
                return Val.of(unmaskRawValue(raw));
            }
        }
        Var<Object> value = Var.of(null);
        cacheMap.compute(key, (k, old) -> {
            if (old != null) {
                @Nullable Object raw = old.rawValue();
                if (raw != null) {
                    value.set(unmaskRawValue(raw));
                    return old;
                }
            }
            @Nullable Val<? extends V> newV = loader.apply(key);
            if (newV == null) {
                value.set(NO_VALUE);
                return null;
            }
            @Nullable V nv = newV.get();
            value.set(nv);
            return wrapValue(key, maskValue(nv));
        });
        @Nullable Object v = value.get();
        if (v == NO_VALUE) {
            return null;
        }
        return Val.of(Fj.as(v));
    }

    @Override
    public void put(@Nonnull K key, @Nullable V value) {
        clean();
        Value<K> newValue = wrapValue(key, maskValue(value));
        @Nullable Value<K> old = cacheMap.put(key, newValue);
        if (old != null) {
            old.invalidate();
        }
    }

    @Override
    public void remove(@Nonnull K key) {
        clean();
        @Nullable Value<K> old = cacheMap.remove(key);
        if (old != null) {
            old.invalidate();
        }
    }

    @Override
    public int size() {
        clean();
        return cacheMap.size();
    }

    @Override
    public void clear() {
        cacheMap.forEach((k, v) -> {
            v.invalidate();
        });
        clean();
    }

    @Override
    public @Nonnull Map<@Nonnull K, @Nullable V> copyEntries() {
        clean();
        Map<K, V> map = new LinkedHashMap<>(size());
        cacheMap.forEach((k, v) -> {
            Object raw = v.rawValue();
            if (raw != null) {
                map.put(k, unmaskRawValue(raw));
            }
        });
        return map;
    }

    private @Nonnull Object maskValue(@Nullable V value) {
        return value == null ? new Null() : value;
    }

    private @Nullable V unmaskRawValue(@Nonnull Object raw) {
        if (raw instanceof Null) {
            return null;
        }
        return Fj.as(raw);
    }

    private static final class Null {
        private Null() {
        }
    }

    /**
     * This interface represents the cache value, which is used to wrap the actual value to be cached.
     *
     * @param <K> the key type
     * @author sunqian
     */
    public interface Value<K> {

        /**
         * Returns the cache key.
         *
         * @return the cache key
         */
        @Nonnull
        K key();

        /**
         * Returns the raw cached value. A cached {@code null} is represented by a private marker, so this method
         * returns {@code null} only when this value is invalid.
         *
         * @return the raw cached value, or {@code null} if this value is invalid
         */
        @Nullable
        Object rawValue();

        /**
         * Invalidates the cache value, the actual cached value should be cleared.
         */
        void invalidate();
    }
}
