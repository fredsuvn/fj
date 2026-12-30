package space.sunqian.fj.collect.generators;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.collect.CollectionException;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Type;
import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.IntFunction;

final class MapGeneratorBack implements MapGenerator {

    static final @Nonnull MapGeneratorBack DEFAULT = new MapGeneratorBack();

    private static final @Nonnull Map<Class<?>, IntFunction<Map<?, ?>>> PRESETS = presets();

    private MapGeneratorBack() {
    }

    @Override
    public <K, V> @Nullable Map<K, V> generate(
        @Nonnull Type type, int initialCapacity, @Nonnull CapacityMode capacityMode
    ) throws IllegalArgumentException, CollectionException {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("initialCapacity must not be negative");
        }
        Class<?> rawClass = TypeKit.getRawClass(type);
        if (rawClass == null) {
            return null;
        }
        IntFunction<Map<?, ?>> preset = PRESETS.get(rawClass);
        if (preset != null) {
            return Fj.as(preset.apply(initialCapacity));
        }
        return Fj.as(GeneratorHelper.instantiate(rawClass, Map.class, initialCapacity, capacityMode));
    }

    private static @Nonnull Map<Class<?>, IntFunction<Map<?, ?>>> presets() {
        Map<Class<?>, IntFunction<Map<?, ?>>> map = new HashMap<>();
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
}
