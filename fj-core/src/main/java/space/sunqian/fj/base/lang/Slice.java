package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Unmodifiable;

/**
 * A slice of a sliceable source object, such as a string or an array.
 * <p>
 * The slice is a view defined by {@link #range()} over the source; a modification to it is reflected in the source, and
 * vice versa.
 *
 * @param <T> the type of the source object
 * @author sunqian
 */
@Unmodifiable
public interface Slice<T> {

    /**
     * Returns the source object of this slice.
     *
     * @return the source object of this slice
     */
    @Nonnull
    T source();

    /**
     * Returns the {@link Range} of this slice within the source object.
     *
     * @return the {@link Range} of this slice within the source object
     */
    @Nonnull
    Range range();

    /**
     * Returns the length of this slice. The length comes from {@link Range#length()} and may overflow, returning a
     * negative value, for a range spanning more than {@link Integer#MAX_VALUE} values.
     *
     * @return the length of this slice; may overflow to a negative value for a very large range
     */
    default int length() {
        return range().length();
    }
}
