package space.sunqian.fj.collect;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.OutParam;
import space.sunqian.fj.Fj;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Type;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.Function;

/**
 * Utilities for {@link Map}.
 *
 * @author sunqian
 */
public final class MapKit {

    /**
     * Returns whether the given map is null or empty.
     *
     * @param map the given map
     * @return whether the given map is null or empty
     */
    public static boolean isEmpty(@Nullable Map<?, ?> map) {
        if (map == null) {
            return true;
        }
        return map.isEmpty();
    }

    /**
     * Returns a new immutable map containing the entries of the given array.
     * <p>
     * Every two elements of the array form a key-value pair: {@code array[0]} and {@code array[1]} are the first pair,
     * {@code array[2]} and {@code array[3]} are the second pair, and so on. If the array has an odd length, the last
     * key is paired with {@code null}.
     * <p>
     * The behavior of this method is equivalent to:
     * <pre>{@code
     * return Collections.unmodifiableMap(toLinkedHashMap(array));
     * }</pre>
     *
     * @param array the given array
     * @param <K>   the key type
     * @param <V>   the value type
     * @return a new immutable map initialized with the given array
     */
    public static <K, V> @Nonnull @Immutable Map<K, V> toMap(Object @Nonnull ... array) {
        return Collections.unmodifiableMap(toLinkedHashMap(array));
    }

    /**
     * Returns a new {@link HashMap} initialized with the given array.
     * <p>
     * Every two elements of the array form a key-value pair: {@code array[0]} and {@code array[1]} are the first pair,
     * {@code array[2]} and {@code array[3]} are the second pair, and so on. If the array has an odd length, the last
     * key is paired with {@code null}.
     *
     * @param array the given array
     * @param <K>   the key type
     * @param <V>   the value type
     * @return a new {@link HashMap} initialized with the given array
     */
    public static <K, V> @Nonnull HashMap<K, V> toHashMap(Object @Nonnull ... array) {
        return putAll(new HashMap<>(), array);
    }

    /**
     * Returns a new {@link LinkedHashMap} initialized with the given array.
     * <p>
     * Every two elements of the array form a key-value pair: {@code array[0]} and {@code array[1]} are the first pair,
     * {@code array[2]} and {@code array[3]} are the second pair, and so on. If the array has an odd length, the last
     * key is paired with {@code null}.
     *
     * @param array the given array
     * @param <K>   the key type
     * @param <V>   the value type
     * @return a new {@link LinkedHashMap} initialized with the given array
     */
    public static <K, V> @Nonnull LinkedHashMap<K, V> toLinkedHashMap(Object @Nonnull ... array) {
        return putAll(new LinkedHashMap<>(), array);
    }

    /**
     * Returns a new immutable map containing the entries of the given iterable.
     * <p>
     * Every two elements of the iterable form a key-value pair: {@code it[0]} and {@code it[1]} are the first pair,
     * {@code it[2]} and {@code it[3]} are the second pair, and so on. If the iterable has an odd length, the last key
     * is paired with {@code null}.
     *
     * @param it  the given iterable
     * @param <K> the key type
     * @param <V> the value type
     * @return a new immutable map initialized with the given iterable
     */
    public static <K, V> @Nonnull @Immutable Map<K, V> toMap(@Nonnull Iterable<?> it) {
        Object[] array = CollectKit.toArray(it);
        return toMap(array);
    }

    /**
     * Returns a new immutable map containing the entries of the given map, with keys and values mapped from the old
     * types to the new types. The mapped entries are collected in encounter order; a later entry replaces an earlier
     * entry with the same mapped key. Mapped keys and values may be {@code null}.
     *
     * @param map         the given map
     * @param keyMapper   the key mapper
     * @param valueMapper the value mapper
     * @param <KO>        the old key type
     * @param <VO>        the old value type
     * @param <KN>        the new key type
     * @param <VN>        the new value type
     * @return a new immutable map containing the entries of the given map
     */
    public static <KO, VO, KN, VN> @Nonnull @Immutable Map<KN, VN> toMap(
        @Nonnull Map<KO, VO> map,
        @Nonnull Function<? super KO, ? extends KN> keyMapper,
        @Nonnull Function<? super VO, ? extends VN> valueMapper
    ) {
        Map<KN, VN> result = new LinkedHashMap<>(map.size());
        for (Map.Entry<KO, VO> entry : map.entrySet()) {
            result.put(keyMapper.apply(entry.getKey()), valueMapper.apply(entry.getValue()));
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * Returns a new {@link HashMap} initialized with the given iterable.
     * <p>
     * Every two elements of the iterable form a key-value pair: {@code it[0]} and {@code it[1]} are the first pair,
     * {@code it[2]} and {@code it[3]} are the second pair, and so on. If the iterable has an odd length, the last key
     * is paired with {@code null}.
     *
     * @param it  the given iterable
     * @param <K> the key type
     * @param <V> the value type
     * @return a new {@link HashMap} initialized with the given iterable
     */
    public static <K, V> @Nonnull HashMap<K, V> toHashMap(@Nonnull Iterable<?> it) {
        Object[] array = CollectKit.toArray(it);
        return toHashMap(array);
    }

    /**
     * Returns a new {@link LinkedHashMap} initialized with the given iterable.
     * <p>
     * Every two elements of the iterable form a key-value pair: {@code it[0]} and {@code it[1]} are the first pair,
     * {@code it[2]} and {@code it[3]} are the second pair, and so on. If the iterable has an odd length, the last key
     * is paired with {@code null}.
     *
     * @param it  the given iterable
     * @param <K> the key type
     * @param <V> the value type
     * @return a new {@link LinkedHashMap} initialized with the given iterable
     */
    public static <K, V> @Nonnull LinkedHashMap<K, V> toLinkedHashMap(@Nonnull Iterable<?> it) {
        Object[] array = CollectKit.toArray(it);
        return toLinkedHashMap(array);
    }

    /**
     * Adds the entries of the given array to the given map and returns the given map.
     * <p>
     * Every two elements of the array form a key-value pair: {@code array[0]} and {@code array[1]} are the first pair,
     * {@code array[2]} and {@code array[3]} are the second pair, and so on. If the array has an odd length, the last
     * key is paired with {@code null}.
     * <p>
     * The given map must accept {@code null} keys and values when the array contains them or has an odd length.
     *
     * @param map   the given map
     * @param array the given array
     * @param <K>   the key type
     * @param <V>   the value type
     * @param <M>   the type of the given map
     * @return the given map
     */
    public static <K, V, M extends Map<K, V>> @Nonnull M putAll(
        @Nonnull @OutParam M map,
        Object @Nonnull ... array
    ) {
        int end = array.length / 2 * 2;
        int i = 0;
        while (i < end) {
            K key = Fj.as(array[i++]);
            V value = Fj.as(array[i++]);
            map.put(key, value);
        }
        if (end < array.length) {
            map.put(Fj.as(array[end]), null);
        }
        return map;
    }

    /**
     * Adds the entries of the given iterable to the given map and returns the given map.
     * <p>
     * Every two elements of the iterable form a key-value pair: {@code it[0]} and {@code it[1]} are the first pair,
     * {@code it[2]} and {@code it[3]} are the second pair, and so on. If the iterable has an odd length, the last key
     * is paired with {@code null}.
     * <p>
     * The given map must accept {@code null} keys and values when the iterable contains them or has an odd length.
     *
     * @param map the given map
     * @param it  the given iterable
     * @param <K> the key type
     * @param <V> the value type
     * @param <M> the type of the given map
     * @return the given map
     */
    public static <K, V, M extends Map<K, V>> @Nonnull M putAll(
        @Nonnull @OutParam M map,
        @Nonnull Iterable<?> it
    ) {
        Iterator<?> iterator = it.iterator();
        while (iterator.hasNext()) {
            K key = Fj.as(iterator.next());
            V value = iterator.hasNext() ? Fj.as(iterator.next()) : null;
            map.put(key, value);
        }
        return map;
    }

    /**
     * Resolves the final value in a chain. For example, a map contains: [{@code A -> B, B -> C, C -> D}],
     * {@code resolveChain(map, A)} will return D.
     * <p>
     * This method gets the value with the given key by {@link Map#get(Object)}, and then uses that value as the next
     * key to get the next value. This loop continues until the get method returns null when a value is used as the key,
     * and that value will be returned. If the given key doesn't map a value, or the loop is infinite, it will return
     * null.
     *
     * @param map the given map
     * @param key the given key
     * @param <T> the value type
     * @return the final value in a chain
     */
    public static <T> @Nullable T resolveChain(@Nonnull Map<?, T> map, T key) {
        if (!map.containsKey(key)) {
            return null;
        }
        Set<T> visited = new HashSet<>();
        visited.add(key);
        T nextKey = map.get(key);
        while (true) {
            if (visited.contains(nextKey)) {
                return null;
            }
            if (!map.containsKey(nextKey)) {
                return nextKey;
            }
            visited.add(nextKey);
            nextKey = map.get(nextKey);
        }
    }

    /**
     * Returns a new immutable {@link Map.Entry} with the given key and value.
     *
     * @param key   the given key
     * @param value the given value
     * @param <K>   the key type
     * @param <V>   the value type
     * @return a new immutable {@link Map.Entry} with the given key and value
     */
    public static <K, V> @Immutable Map.@Nonnull Entry<K, V> newEntry(K key, V value) {
        return new AbstractMap.SimpleImmutableEntry<>(key, value);
    }

    /**
     * Returns a new map instance with the given map type and initial capacity. If the given map type is unsupported,
     * returns {@code null}. The supported map types are described by {@link #mapGenerator(Type)}. The capacity is used
     * when the map type supports an initial capacity; {@link TreeMap} and {@link ConcurrentSkipListMap} ignore it.
     *
     * @param mapType         the given map type
     * @param initialCapacity the initial capacity
     * @param <K>             the type of the map keys
     * @param <V>             the type of the map values
     * @return a new map instance, or {@code null} if the given map type is unsupported
     * @throws IllegalArgumentException if the initial capacity is negative
     */
    public static <K, V> @Nullable Map<K, V> newMap(
        @Nonnull Type mapType, int initialCapacity
    ) throws IllegalArgumentException {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("initialCapacity must not be negative");
        }
        MapGenerator<K, V> generator = mapGenerator(mapType);
        if (generator == null) {
            return null;
        }
        return generator.generate(initialCapacity);
    }

    /**
     * Returns an instance of {@link MapGenerator} that creates a new map instance with the given map type. If the given
     * map type is unsupported, returns {@code null}. The supported map types are:
     * <ul>
     *     <li>{@link Map}</li>
     *     <li>{@link AbstractMap}</li>
     *     <li>{@link LinkedHashMap}</li>
     *     <li>{@link HashMap}</li>
     *     <li>{@link TreeMap}</li>
     *     <li>{@link ConcurrentMap}</li>
     *     <li>{@link ConcurrentHashMap}</li>
     *     <li>{@link Hashtable}</li>
     *     <li>{@link ConcurrentSkipListMap}</li>
     * </ul>
     * The capacity passed to the generator is used when the map type supports an initial capacity.
     *
     * @param mapType the given map type
     * @param <K>     the type of the map keys
     * @param <V>     the type of the map values
     * @return an instance of {@link MapGenerator} that creates a new map instance with the given map type, or
     * {@code null} if the given map type is unsupported
     */
    public static <K, V> @Nullable MapGenerator<K, V> mapGenerator(@Nonnull Type mapType) {
        Class<?> rawClass = TypeKit.getRawClass(mapType);
        if (rawClass == null) {
            return null;
        }
        return Fj.as(MAP_GENERATORS.get(rawClass));
    }

    private static final @Nonnull Map<@Nonnull Type, @Nonnull MapGenerator<?, ?>> MAP_GENERATORS =
        mapGenerators();

    private static @Nonnull Map<@Nonnull Type, @Nonnull MapGenerator<?, ?>> mapGenerators() {
        Map<Type, MapGenerator<?, ?>> map = new HashMap<>();
        map.put(Map.class, HashMap::new);
        map.put(AbstractMap.class, HashMap::new);
        map.put(HashMap.class, HashMap::new);
        map.put(LinkedHashMap.class, LinkedHashMap::new);
        map.put(TreeMap.class, size -> new TreeMap<>());
        map.put(ConcurrentMap.class, ConcurrentHashMap::new);
        map.put(ConcurrentHashMap.class, ConcurrentHashMap::new);
        map.put(Hashtable.class, Hashtable::new);
        map.put(ConcurrentSkipListMap.class, size -> new ConcurrentSkipListMap<>());
        return map;
    }

    private MapKit() {
    }
}
