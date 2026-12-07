package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.lang.reflect.Type;
import java.util.AbstractList;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;

final class CollectBack {

    static @Nullable MapGenerator<?, ?> mapGenerator(@Nonnull Type target) {
        return MapClasses.CLASS_MAP.get(target);
    }

    static @Nullable SetGenerator<?> setGenerator(@Nonnull Type target) {
        return SetClasses.CLASS_MAP.get(target);
    }

    static @Nullable ListGenerator<?> listGenerator(@Nonnull Type target) {
        return ListClasses.CLASS_MAP.get(target);
    }

    private static final class MapClasses {

        private static final @Nonnull Map<@Nonnull Type, @Nonnull MapGenerator<?, ?>> CLASS_MAP;

        static {
            CLASS_MAP = new HashMap<>();
            CLASS_MAP.put(Map.class, size -> new HashMap<>());
            CLASS_MAP.put(AbstractMap.class, size -> new HashMap<>());
            CLASS_MAP.put(HashMap.class, size -> new HashMap<>());
            CLASS_MAP.put(LinkedHashMap.class, size -> new LinkedHashMap<>());
            CLASS_MAP.put(TreeMap.class, size -> new TreeMap<>());
            CLASS_MAP.put(ConcurrentMap.class, size -> new ConcurrentHashMap<>());
            CLASS_MAP.put(ConcurrentHashMap.class, size -> new ConcurrentHashMap<>());
            CLASS_MAP.put(Hashtable.class, size -> new Hashtable<>());
            CLASS_MAP.put(ConcurrentSkipListMap.class, size -> new ConcurrentSkipListMap<>());
        }
    }

    private static final class SetClasses {

        private static final @Nonnull Map<@Nonnull Type, @Nonnull SetGenerator<?>> CLASS_MAP;

        static {
            CLASS_MAP = new HashMap<>();
            CLASS_MAP.put(Iterable.class, size -> new HashSet<>());
            CLASS_MAP.put(Collection.class, size -> new HashSet<>());
            CLASS_MAP.put(Set.class, size -> new HashSet<>());
            CLASS_MAP.put(AbstractSet.class, size -> new HashSet<>());
            CLASS_MAP.put(HashSet.class, size -> new HashSet<>());
            CLASS_MAP.put(LinkedHashSet.class, size -> new LinkedHashSet<>());
            CLASS_MAP.put(TreeSet.class, size -> new TreeSet<>());
            CLASS_MAP.put(CopyOnWriteArraySet.class, size -> new CopyOnWriteArraySet<>());
            CLASS_MAP.put(ConcurrentSkipListSet.class, size -> new ConcurrentSkipListSet<>());
        }
    }

    private static final class ListClasses {

        private static final @Nonnull Map<@Nonnull Type, @Nonnull ListGenerator<?>> CLASS_MAP;

        static {
            CLASS_MAP = new HashMap<>();
            CLASS_MAP.put(Iterable.class, size -> new ArrayList<>());
            CLASS_MAP.put(Collection.class, size -> new ArrayList<>());
            CLASS_MAP.put(List.class, size -> new ArrayList<>());
            CLASS_MAP.put(AbstractList.class, size -> new ArrayList<>());
            CLASS_MAP.put(ArrayList.class, size -> new ArrayList<>());
            CLASS_MAP.put(LinkedList.class, size -> new LinkedList<>());
            CLASS_MAP.put(CopyOnWriteArrayList.class, size -> new CopyOnWriteArrayList<>());
        }
    }

    private CollectBack() {
    }
}
