package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.Unmodifiable;

import java.io.Serializable;
import java.util.AbstractList;
import java.util.Collections;
import java.util.List;
import java.util.RandomAccess;

final class ListBack {

    static @Nonnull List<@Nonnull Boolean> asList(boolean @Nonnull @RetainedParam [] array) {
        return new BooleanArrayList(array);
    }

    static @Nonnull List<@Nonnull Byte> asList(byte @Nonnull @RetainedParam [] array) {
        return new ByteArrayList(array);
    }

    static @Nonnull List<@Nonnull Short> asList(short @Nonnull @RetainedParam [] array) {
        return new ShortArrayList(array);
    }

    static @Nonnull List<@Nonnull Character> asList(char @Nonnull @RetainedParam [] array) {
        return new CharArrayList(array);
    }

    static @Nonnull List<@Nonnull Integer> asList(int @Nonnull @RetainedParam [] array) {
        return new IntArrayList(array);
    }

    static @Nonnull List<@Nonnull Long> asList(long @Nonnull @RetainedParam [] array) {
        return new LongArrayList(array);
    }

    static @Nonnull List<@Nonnull Float> asList(float @Nonnull @RetainedParam [] array) {
        return new FloatArrayList(array);
    }

    static @Nonnull List<@Nonnull Double> asList(double @Nonnull @RetainedParam [] array) {
        return new DoubleArrayList(array);
    }

    static <T> @Nonnull @Unmodifiable List<T> unmodifiableList(T @Nonnull @RetainedParam [] array) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new UnmodifiableList<>(array);
    }

    static @Nonnull @Unmodifiable List<@Nonnull Boolean> unmodifiableList(boolean @Nonnull @RetainedParam [] array) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new BooleanUnmodifiableList(array);
    }

    static @Nonnull @Unmodifiable List<@Nonnull Byte> unmodifiableList(byte @Nonnull @RetainedParam [] array) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new ByteUnmodifiableList(array);
    }

    static @Nonnull @Unmodifiable List<@Nonnull Short> unmodifiableList(short @Nonnull @RetainedParam [] array) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new ShortUnmodifiableList(array);
    }

    static @Nonnull @Unmodifiable List<@Nonnull Character> unmodifiableList(char @Nonnull @RetainedParam [] array) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new CharUnmodifiableList(array);
    }

    static @Nonnull @Unmodifiable List<@Nonnull Integer> unmodifiableList(int @Nonnull @RetainedParam [] array) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new IntUnmodifiableList(array);
    }

    static @Nonnull @Unmodifiable List<@Nonnull Long> unmodifiableList(long @Nonnull @RetainedParam [] array) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new LongUnmodifiableList(array);
    }

    static @Nonnull @Unmodifiable List<@Nonnull Float> unmodifiableList(float @Nonnull @RetainedParam [] array) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new FloatUnmodifiableList(array);
    }

    static @Nonnull @Unmodifiable List<@Nonnull Double> unmodifiableList(double @Nonnull @RetainedParam [] array) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new DoubleUnmodifiableList(array);
    }

    @SafeVarargs
    static <T> @Nonnull List<T> compositeList(@Nonnull List<T> @Nonnull @RetainedParam ... lists) {
        return new CompositeListOfArray<>(lists);
    }

    static <T> @Nonnull List<T> compositeList(@Nonnull @RetainedParam List<@Nonnull List<T>> lists) {
        return new CompositeListOfList<>(lists);
    }

    private static final class BooleanArrayList
        extends AbstractList<@Nonnull Boolean> implements RandomAccess, Serializable {

        private final boolean @Nonnull [] array;

        private BooleanArrayList(boolean @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Boolean get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Boolean set(int index, @Nonnull Boolean element) {
            Boolean old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private static final class ByteArrayList
        extends AbstractList<@Nonnull Byte> implements RandomAccess, Serializable {

        private final byte @Nonnull [] array;

        private ByteArrayList(byte @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Byte get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Byte set(int index, @Nonnull Byte element) {
            Byte old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private static final class ShortArrayList
        extends AbstractList<@Nonnull Short> implements RandomAccess, Serializable {

        private final short @Nonnull [] array;

        private ShortArrayList(short @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Short get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Short set(int index, @Nonnull Short element) {
            short old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private static final class CharArrayList
        extends AbstractList<@Nonnull Character> implements RandomAccess, Serializable {

        private final char @Nonnull [] array;

        private CharArrayList(char @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Character get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Character set(int index, @Nonnull Character element) {
            Character old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private static final class IntArrayList
        extends AbstractList<@Nonnull Integer> implements RandomAccess, Serializable {

        private final int @Nonnull [] array;

        private IntArrayList(int @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Integer get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Integer set(int index, @Nonnull Integer element) {
            Integer old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private static final class LongArrayList
        extends AbstractList<@Nonnull Long> implements RandomAccess, Serializable {

        private final long @Nonnull [] array;

        private LongArrayList(long @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Long get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Long set(int index, @Nonnull Long element) {
            Long old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private static final class FloatArrayList
        extends AbstractList<@Nonnull Float> implements RandomAccess, Serializable {

        private final float @Nonnull [] array;

        private FloatArrayList(float @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Float get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Float set(int index, @Nonnull Float element) {
            Float old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private static final class DoubleArrayList
        extends AbstractList<@Nonnull Double> implements RandomAccess, Serializable {

        private final double @Nonnull [] array;

        private DoubleArrayList(double @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Double get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Double set(int index, @Nonnull Double element) {
            Double old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class UnmodifiableList<T>
        extends AbstractList<T> implements RandomAccess, Serializable {

        private final T @Nonnull [] array;

        private UnmodifiableList(T @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public T get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class BooleanUnmodifiableList
        extends AbstractList<@Nonnull Boolean> implements RandomAccess, Serializable {

        private final boolean @Nonnull [] array;

        private BooleanUnmodifiableList(boolean @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Boolean get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class ByteUnmodifiableList
        extends AbstractList<@Nonnull Byte> implements RandomAccess, Serializable {

        private final byte @Nonnull [] array;

        private ByteUnmodifiableList(byte @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Byte get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class ShortUnmodifiableList
        extends AbstractList<@Nonnull Short> implements RandomAccess, Serializable {

        private final short @Nonnull [] array;

        private ShortUnmodifiableList(short @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Short get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class CharUnmodifiableList
        extends AbstractList<@Nonnull Character> implements RandomAccess, Serializable {

        private final char @Nonnull [] array;

        private CharUnmodifiableList(char @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Character get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class IntUnmodifiableList
        extends AbstractList<@Nonnull Integer> implements RandomAccess, Serializable {

        private final int @Nonnull [] array;

        private IntUnmodifiableList(int @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Integer get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class LongUnmodifiableList
        extends AbstractList<@Nonnull Long> implements RandomAccess, Serializable {

        private final long @Nonnull [] array;

        private LongUnmodifiableList(long @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Long get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class FloatUnmodifiableList
        extends AbstractList<@Nonnull Float> implements RandomAccess, Serializable {

        private final float @Nonnull [] array;

        private FloatUnmodifiableList(float @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Float get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class DoubleUnmodifiableList
        extends AbstractList<@Nonnull Double> implements RandomAccess, Serializable {

        private final double @Nonnull [] array;

        private DoubleUnmodifiableList(double @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Double get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private static final class CompositeListOfArray<T>
        extends AbstractList<T> implements RandomAccess, Serializable {

        private final @Nonnull List<T> @Nonnull [] lists;

        private CompositeListOfArray(@Nonnull List<T> @Nonnull @RetainedParam [] lists) {
            this.lists = lists;
        }

        @Override
        public T get(int index) {
            long pos = getElementPos(index);
            int listIndex = (int) (pos >>> 32);
            int elementIndex = (int) (pos & 0x00000000ffffffffL);
            return lists[listIndex].get(elementIndex);
        }

        @Override
        public T set(int index, T element) {
            long pos = getElementPos(index);
            int listIndex = (int) (pos >>> 32);
            int elementIndex = (int) (pos & 0x00000000ffffffffL);
            return lists[listIndex].set(elementIndex, element);
        }

        private long getElementPos(final int index) {
            int x = index;
            for (int i = 0; i < lists.length; i++) {
                List<T> list = lists[i];
                if (x < list.size()) {
                    return ((long) i << 32) | (x & 0x00000000ffffffffL);
                } else {
                    x -= list.size();
                }
            }
            throw new IndexOutOfBoundsException("Index: " + index + ".");
        }

        @Override
        public int size() {
            int size = 0;
            for (List<T> list : lists) {
                size += list.size();
            }
            return size;
        }
    }

    private static final class CompositeListOfList<T>
        extends AbstractList<T> implements RandomAccess, Serializable {

        private final @Nonnull List<@Nonnull List<T>> lists;

        private CompositeListOfList(@Nonnull @RetainedParam List<@Nonnull List<T>> lists) {
            this.lists = lists;
        }

        @Override
        public T get(int index) {
            long pos = getElementPos(index);
            int listIndex = (int) (pos >>> 32);
            int elementIndex = (int) (pos & 0x00000000ffffffffL);
            return lists.get(listIndex).get(elementIndex);
        }

        @Override
        public T set(int index, T element) {
            long pos = getElementPos(index);
            int listIndex = (int) (pos >>> 32);
            int elementIndex = (int) (pos & 0x00000000ffffffffL);
            return lists.get(listIndex).set(elementIndex, element);
        }

        private long getElementPos(final int index) {
            int x = index;
            int i = 0;
            for (List<T> list : lists) {
                if (x < list.size()) {
                    return ((long) i << 32) | (x & 0x00000000ffffffffL);
                } else {
                    x -= list.size();
                }
                i++;
            }
            throw new IndexOutOfBoundsException("Index: " + index + ".");
        }

        @Override
        public int size() {
            int size = 0;
            for (List<T> list : lists) {
                size += list.size();
            }
            return size;
        }
    }

    private ListBack() {
    }
}
