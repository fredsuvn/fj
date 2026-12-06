package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;

/**
 * A slice of a slice-able source object, such as a string or an array.
 * <p>
 * The slice is a view defined by a {@link #range()} over the source; a modification to it is reflected in the source,
 * and vice versa.
 *
 * @param <T> the type of the source object
 * @author sunqian
 */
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
     * Returns the length of this slice.
     *
     * @return the length of this slice
     */
    default int length() {
        return range().length();
    }
}
