package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.CheckKit;
import space.sunqian.fj.object.convert.ObjectConverter;
import space.sunqian.fj.reflect.ClassKit;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

final class ListExBack {

    static <E> @Nonnull ListEx<E> wrap(
        @Nonnull @RetainedParam List<E> list, @Nonnull @RetainedParam ObjectConverter converter
    ) {
        return new ListExImpl<>(list, converter);
    }

    static @Nullable Object valueAt(@Nonnull List<?> list, int index) {
        return CheckKit.isInBounds(index, 0, list.size()) ? list.get(index) : null;
    }

    static <T> @Nullable T convertValue(
        @Nonnull ListEx<?> list,
        int index,
        @Nonnull Type type,
        @Nullable T defaultValue,
        @Nonnull ObjectConverter converter
    ) {
        return ExHelper.<T>convertValue(valueAt(list, index), type, defaultValue, converter);
    }

    static <E> @Nullable ListEx<E> getTypedListEx(
        @Nullable Object value,
        @Nonnull Type type,
        @Nullable ListEx<E> defaultValue,
        @Nonnull ObjectConverter converter
    ) {
        Object converted = ExHelper.convertValue(value, type, null, converter);
        if (converted == null) {
            return defaultValue;
        }
        List<E> list = Fj.as(List.class.cast(converted));
        return wrap(list, converter);
    }

    static <E> @Nonnull List<E> toTypedList(
        @Nonnull List<?> source, @Nonnull Type type, @Nonnull ObjectConverter converter
    ) {
        List<E> result = new ArrayList<>(source.size());
        for (Object element : source) {
            result.add(ExHelper.convertValue(element, type, null, converter));
        }
        return result;
    }

    static <E> @Nonnull E[] toTypedArray(
        @Nonnull List<?> source, @Nonnull Type type, @Nonnull ObjectConverter converter
    ) {
        List<E> typed = toTypedList(source, type, converter);
        Class<?> raw = TypeKit.getRawClass(type);
        Class<?> componentType = raw == null ? Object.class : ClassKit.wrapperClass(raw);
        return typed.toArray(ArrayKit.newArray(componentType, 0));
    }

    private static final class ListExImpl<E> implements ListEx<E> {

        private final @Nonnull List<E> delegate;
        private final @Nonnull ObjectConverter converter;

        private ListExImpl(
            @Nonnull @RetainedParam List<E> delegate, @Nonnull @RetainedParam ObjectConverter converter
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
        public boolean contains(@Nullable Object o) {
            return delegate.contains(o);
        }

        @Override
        public @Nonnull Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public @Nonnull Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <E2> @Nonnull E2[] toArray(@Nonnull E2[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean add(@Nullable E element) {
            return delegate.add(element);
        }

        @Override
        public boolean remove(@Nullable Object o) {
            return delegate.remove(o);
        }

        @Override
        public boolean containsAll(@Nonnull Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean addAll(@Nonnull Collection<? extends E> c) {
            return delegate.addAll(c);
        }

        @Override
        public boolean addAll(int index, @Nonnull Collection<? extends E> c) {
            return delegate.addAll(index, c);
        }

        @Override
        public boolean removeAll(@Nonnull Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public boolean retainAll(@Nonnull Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public void replaceAll(@Nonnull UnaryOperator<E> operator) {
            delegate.replaceAll(operator);
        }

        @Override
        public void sort(@Nullable Comparator<? super E> c) {
            delegate.sort(c);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public @Nullable E get(int index) {
            return delegate.get(index);
        }

        @Override
        public @Nullable E set(int index, @Nullable E element) {
            return delegate.set(index, element);
        }

        @Override
        public void add(int index, @Nullable E element) {
            delegate.add(index, element);
        }

        @Override
        public @Nullable E remove(int index) {
            return delegate.remove(index);
        }

        @Override
        public int indexOf(@Nullable Object o) {
            return delegate.indexOf(o);
        }

        @Override
        public int lastIndexOf(@Nullable Object o) {
            return delegate.lastIndexOf(o);
        }

        @Override
        public @Nonnull ListIterator<E> listIterator() {
            return delegate.listIterator();
        }

        @Override
        public @Nonnull ListIterator<E> listIterator(int index) {
            return delegate.listIterator(index);
        }

        @Override
        public @Nonnull List<E> subList(int fromIndex, int toIndex) {
            return delegate.subList(fromIndex, toIndex);
        }

        @Override
        public @Nonnull Spliterator<E> spliterator() {
            return delegate.spliterator();
        }

        @Override
        public boolean removeIf(@Nonnull Predicate<? super E> filter) {
            return delegate.removeIf(filter);
        }

        @Override
        public @Nonnull Stream<E> stream() {
            return delegate.stream();
        }

        @Override
        public @Nonnull Stream<E> parallelStream() {
            return delegate.parallelStream();
        }

        @Override
        public void forEach(@Nonnull Consumer<? super E> action) {
            delegate.forEach(action);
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

    private ListExBack() {
    }
}
