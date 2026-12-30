package space.sunqian.fj.collect.generators;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.collect.CollectionException;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Type;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.IntFunction;

final class ListGeneratorBack implements ListGenerator {

    static final @Nonnull ListGeneratorBack DEFAULT = new ListGeneratorBack();

    private static final @Nonnull Map<Class<?>, IntFunction<List<?>>> PRESETS = presets();

    private ListGeneratorBack() {
    }

    @Override
    public <E> @Nullable List<E> generate(
        @Nonnull Type type, int initialCapacity, @Nonnull CapacityMode capacityMode
    ) throws IllegalArgumentException, CollectionException {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("initialCapacity must not be negative");
        }
        Class<?> rawClass = TypeKit.getRawClass(type);
        if (rawClass == null) {
            return null;
        }
        IntFunction<List<?>> preset = PRESETS.get(rawClass);
        if (preset != null) {
            return Fj.as(preset.apply(initialCapacity));
        }
        return Fj.as(GeneratorHelper.instantiate(rawClass, List.class, initialCapacity, capacityMode));
    }

    private static @Nonnull Map<Class<?>, IntFunction<List<?>>> presets() {
        Map<Class<?>, IntFunction<List<?>>> map = new HashMap<>();
        map.put(Iterable.class, ArrayList::new);
        map.put(Collection.class, ArrayList::new);
        map.put(List.class, ArrayList::new);
        map.put(AbstractList.class, ArrayList::new);
        map.put(ArrayList.class, ArrayList::new);
        map.put(LinkedList.class, size -> new LinkedList<>());
        map.put(CopyOnWriteArrayList.class, size -> new CopyOnWriteArrayList<>());
        return map;
    }
}
