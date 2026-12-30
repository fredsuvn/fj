package space.sunqian.fj.collect.generators;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.collect.CollectionException;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Type;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.IntFunction;

final class SetGeneratorBack implements SetGenerator {

    static final @Nonnull SetGeneratorBack DEFAULT = new SetGeneratorBack();

    private static final @Nonnull Map<Class<?>, IntFunction<Set<?>>> PRESETS = presets();

    private SetGeneratorBack() {
    }

    @Override
    public <E> @Nullable Set<E> generate(
        @Nonnull Type type, int initialCapacity, @Nonnull CapacityMode capacityMode
    ) throws IllegalArgumentException, CollectionException {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("initialCapacity must not be negative");
        }
        Class<?> rawClass = TypeKit.getRawClass(type);
        if (rawClass == null) {
            return null;
        }
        IntFunction<Set<?>> preset = PRESETS.get(rawClass);
        if (preset != null) {
            return Fj.as(preset.apply(initialCapacity));
        }
        return Fj.as(GeneratorHelper.instantiate(rawClass, Set.class, initialCapacity, capacityMode));
    }

    private static @Nonnull Map<Class<?>, IntFunction<Set<?>>> presets() {
        Map<Class<?>, IntFunction<Set<?>>> map = new HashMap<>();
        map.put(Iterable.class, HashSet::new);
        map.put(Collection.class, HashSet::new);
        map.put(Set.class, HashSet::new);
        map.put(AbstractSet.class, HashSet::new);
        map.put(HashSet.class, HashSet::new);
        map.put(LinkedHashSet.class, LinkedHashSet::new);
        map.put(TreeSet.class, size -> new TreeSet<>());
        map.put(CopyOnWriteArraySet.class, size -> new CopyOnWriteArraySet<>());
        map.put(ConcurrentSkipListSet.class, size -> new ConcurrentSkipListSet<>());
        return map;
    }
}
