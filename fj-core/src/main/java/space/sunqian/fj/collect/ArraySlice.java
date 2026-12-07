package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.lang.Slice;

/**
 * This interface represents a {@link Slice} of an array, defined by a start index (inclusive) and an end index
 * (exclusive). It is a view of the original array, and any modification to the slice will be reflected in the
 * original array, and vice versa.
 * <p>
 * Subtypes:
 * <ul>
 *   <li>{@link BooleanArraySlice} - for {@code boolean[]}</li>
 *   <li>{@link ByteArraySlice} - for {@code byte[]}</li>
 *   <li>{@link CharArraySlice} - for {@code char[]}</li>
 *   <li>{@link ShortArraySlice} - for {@code short[]}</li>
 *   <li>{@link IntArraySlice} - for {@code int[]}</li>
 *   <li>{@link LongArraySlice} - for {@code long[]}</li>
 *   <li>{@link FloatArraySlice} - for {@code float[]}</li>
 *   <li>{@link DoubleArraySlice} - for {@code double[]}</li>
 *   <li>{@link ObjectArraySlice} - for {@code T[]}</li>
 * </ul>
 *
 * @param <A> the type of the array to slice
 * @author sunqian
 */
public interface ArraySlice<A> extends Slice<A> {

    /**
     * Returns the source array of the slice.
     *
     * @return the source array of the slice
     */
    @Nonnull
    A source();
}