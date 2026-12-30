package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;
import space.sunqian.fj.object.convert.ObjectConverter;

import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

final class MapExBack {

    static <K, V> @Nonnull MapEx<K, V> wrap(
        @Nonnull @RetainedParam Map<K, V> map, @Nonnull @RetainedParam ObjectConverter converter
    ) {
        return new MapExImpl<>(map, converter);
    }

    static <K, V> @Nullable MapEx<K, V> getTypedMapEx(
        @Nullable Object value,
        @Nonnull Type type,
        @Nullable MapEx<K, V> defaultValue,
        @Nonnull ObjectConverter converter
    ) {
        Object converted = ExHelper.convertValue(value, type, null, converter);
        if (converted == null) {
            return defaultValue;
        }
        Map<K, V> map = Fj.as(converted);
        return wrap(map, converter);
    }

    static <T> @Nullable T toObject(
        @Nonnull Map<?, ?> map, @Nonnull Class<T> type, @Nonnull ObjectConverter converter
    ) {
        return Fj.<T>as(toObject(map, (Type) type, converter));
    }

    static @Nullable Object toObject(
        @Nonnull Map<?, ?> map, @Nonnull Type type, @Nonnull ObjectConverter converter
    ) {
        return converter.convert(map, ExHelper.MAP_OBJECT_TYPE, type);
    }

    private static final class MapExImpl<K, V> implements MapEx<K, V> {

        private final @Nonnull Map<K, V> delegate;
        private final @Nonnull ObjectConverter converter;

        private MapExImpl(
            @Nonnull @RetainedParam Map<K, V> delegate, @Nonnull @RetainedParam ObjectConverter converter
        ) {
            this.delegate = delegate;
            this.converter = converter;
        }

        @Override
        public @Nonnull ObjectConverter converter() {
            return converter;
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean containsKey(@Nullable Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public boolean containsValue(@Nullable Object value) {
            return delegate.containsValue(value);
        }

        @Override
        public @Nullable V get(@Nullable Object key) {
            return delegate.get(key);
        }

        @Override
        public @Nullable V put(@Nonnull K key, @Nullable V value) {
            return delegate.put(key, value);
        }

        @Override
        public @Nullable V remove(@Nullable Object key) {
            return delegate.remove(key);
        }

        @Override
        public void putAll(@Nonnull Map<? extends K, ? extends V> m) {
            delegate.putAll(m);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public @Nonnull Set<K> keySet() {
            return delegate.keySet();
        }

        @Override
        public @Nonnull Collection<V> values() {
            return delegate.values();
        }

        @Override
        public @Nonnull Set<Entry<K, V>> entrySet() {
            return delegate.entrySet();
        }

        @Override
        public @Nullable V getOrDefault(@Nullable Object key, @Nullable V defaultValue) {
            return delegate.getOrDefault(key, defaultValue);
        }

        @Override
        public void forEach(
            @Nonnull BiConsumer<? super K, ? super V> action
        ) {
            delegate.forEach(action);
        }

        @Override
        public void replaceAll(
            @Nonnull BiFunction<? super K, ? super V, ? extends V> function
        ) {
            delegate.replaceAll(function);
        }

        @Override
        public @Nullable V putIfAbsent(@Nonnull K key, @Nullable V value) {
            return delegate.putIfAbsent(key, value);
        }

        @Override
        public boolean remove(@Nullable Object key, @Nullable Object value) {
            return delegate.remove(key, value);
        }

        @Override
        public boolean replace(@Nonnull K key, @Nullable V oldValue, @Nullable V newValue) {
            return delegate.replace(key, oldValue, newValue);
        }

        @Override
        public @Nullable V replace(@Nonnull K key, @Nullable V value) {
            return delegate.replace(key, value);
        }

        @Override
        public @Nullable V computeIfAbsent(
            @Nonnull K key, @Nonnull Function<? super K, ? extends V> mappingFunction
        ) {
            return delegate.computeIfAbsent(key, mappingFunction);
        }

        @Override
        public @Nullable V computeIfPresent(
            @Nonnull K key,
            @Nonnull BiFunction<? super K, ? super V, ? extends V> remappingFunction
        ) {
            return delegate.computeIfPresent(key, remappingFunction);
        }

        @Override
        public @Nullable V compute(
            @Nonnull K key,
            @Nonnull BiFunction<? super K, ? super V, ? extends V> remappingFunction
        ) {
            return delegate.compute(key, remappingFunction);
        }

        @Override
        public @Nullable V merge(
            @Nonnull K key,
            @Nonnull V value,
            @Nonnull BiFunction<? super V, ? super V, ? extends V> remappingFunction
        ) {
            return delegate.merge(key, value, remappingFunction);
        }

        @Override
        public String toString() {
            return delegate.toString();
        }

        @Override
        public boolean equals(@Nullable Object object) {
            return delegate.equals(object);
        }

        @Override
        public int hashCode() {
            return delegate.hashCode();
        }
    }

    private MapExBack() {
    }
}
