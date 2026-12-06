package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;

/**
 * The {@code long} version of {@link Slice}: a slice of a source object defined by an instance of {@link LRange}.
 *
 * @param <T> the type of the source object
 * @author sunqian
 */
public interface LSlice<T> {

    /**
     * Returns the source object of this slice.
     *
     * @return the source object of this slice
     */
    @Nonnull
    T source();

    /**
     * Returns the {@link LRange} of this slice within the source object.
     *
     * @return the {@link LRange} of this slice within the source object
     */
    @Nonnull
    LRange range();

    /**
     * Returns the length of this slice.
     *
     * @return the length of this slice
     */
    default long length() {
        return range().length();
    }
}
