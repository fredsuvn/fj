package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;

import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.PrimitiveIterator;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Utilities for {@link Stream}.
 *
 * @author sunqian
 */
public final class StreamKit {

    /**
     * Returns a {@link Stream} from the given elements.
     *
     * @param elements the given elements
     * @param <T>      the type of elements
     * @return a {@link Stream} from the given elements
     */
    @SafeVarargs
    public static <T> @Nonnull Stream<T> stream(T @Nonnull @RetainedParam ... elements) {
        if (ArrayKit.isEmpty(elements)) {
            return Stream.empty();
        }
        return Arrays.stream(elements);
    }

    /**
     * Returns a {@link Stream} from the given iterable.
     *
     * @param elements the given iterable
     * @param <T>      the type of elements
     * @return a {@link Stream} from the given iterable
     */
    public static <T> @Nonnull Stream<T> stream(@Nonnull @RetainedParam Iterable<T> elements) {
        if (elements instanceof Collection) {
            return ((Collection<T>) elements).stream();
        }
        return StreamSupport.stream(elements.spliterator(), false);
    }

    /**
     * Returns a {@link Supplier} whose result is the next element of the given {@link Stream}. Note the supplier will
     * throw {@link NoSuchElementException} if the stream reaches the end.
     *
     * @param stream the given stream
     * @param <T>    the type of elements
     * @return a {@link Supplier} whose result is the next element of the given {@link Stream}
     */
    public static <T> @Nonnull Supplier<T> toSupplier(@Nonnull @RetainedParam Stream<? extends T> stream) {
        return new Supplier<T>() {

            private final @Nonnull Iterator<? extends T> iterator = stream.iterator();

            @Override
            public T get() {
                return iterator.next();
            }
        };
    }

    /**
     * Returns a {@link IntSupplier} whose result is the next element of the given {@link IntStream}. Note the supplier
     * will throw {@link NoSuchElementException} if the stream reaches the end.
     *
     * @param stream the given stream
     * @return a {@link IntSupplier} whose result is the next element of the given {@link IntStream}
     */
    public static @Nonnull IntSupplier toSupplier(@Nonnull @RetainedParam IntStream stream) {
        return new IntSupplier() {

            private final @Nonnull PrimitiveIterator.OfInt iterator = stream.iterator();

            @Override
            public int getAsInt() {
                return iterator.next();
            }
        };
    }

    /**
     * Returns a {@link LongSupplier} whose result is the next element of the given {@link LongStream}. Note the
     * supplier will throw {@link NoSuchElementException} if the stream reaches the end.
     *
     * @param stream the given stream
     * @return a {@link LongSupplier} whose result is the next element of the given {@link LongStream}
     */
    public static @Nonnull LongSupplier toSupplier(@Nonnull @RetainedParam LongStream stream) {
        return new LongSupplier() {

            private final @Nonnull PrimitiveIterator.OfLong iterator = stream.iterator();

            @Override
            public long getAsLong() {
                return iterator.next();
            }
        };
    }

    /**
     * Returns a {@link DoubleSupplier} whose result is the next element of the given {@link DoubleStream}. Note the
     * supplier will throw {@link NoSuchElementException} if the stream reaches the end.
     *
     * @param stream the given stream
     * @return a {@link DoubleSupplier} whose result is the next element of the given {@link DoubleStream}
     */
    public static @Nonnull DoubleSupplier toSupplier(@Nonnull @RetainedParam DoubleStream stream) {
        return new DoubleSupplier() {

            private final @Nonnull PrimitiveIterator.OfDouble iterator = stream.iterator();

            @Override
            public double getAsDouble() {
                return iterator.next();
            }
        };
    }

    private StreamKit() {
    }
}
