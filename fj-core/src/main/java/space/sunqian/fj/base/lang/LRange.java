package space.sunqian.fj.base.lang;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.util.Objects;

/**
 * The {@code long} version of {@link Range}: a half-open index interval {@code [startIndex, endIndex)}.
 *
 * @author sunqian
 */
@Immutable
public final class LRange {

    private static final @Nonnull LRange EMPTY = new LRange(0L, 0L);

    /**
     * Returns a new {@link LRange} with the given start index and end index.
     *
     * @param startIndex the start index, inclusive
     * @param endIndex   the end index, exclusive
     * @return a new {@link LRange} with the given start index and end index
     * @throws IllegalArgumentException if {@code startIndex > endIndex}
     */
    public static @Nonnull LRange of(long startIndex, long endIndex) throws IllegalArgumentException {
        if (startIndex > endIndex) {
            throw new IllegalArgumentException("startIndex must <= endIndex");
        }
        return new LRange(startIndex, endIndex);
    }

    /**
     * Returns the empty {@link LRange}, whose start index and end index are both {@code 0}.
     *
     * @return the empty {@link LRange}
     */
    @CachedResult
    public static @Nonnull LRange empty() {
        return EMPTY;
    }

    private final long startIndex;
    private final long endIndex;

    private LRange(long startIndex, long endIndex) {
        this.startIndex = startIndex;
        this.endIndex = endIndex;
    }

    /**
     * Returns the start index, inclusive.
     *
     * @return the start index, inclusive
     */
    public long startIndex() {
        return startIndex;
    }

    /**
     * Returns the end index, exclusive.
     *
     * @return the end index, exclusive
     */
    public long endIndex() {
        return endIndex;
    }

    /**
     * Returns whether this range is empty.
     *
     * @return whether this range is empty
     */
    public boolean isEmpty() {
        return startIndex == endIndex;
    }

    /**
     * Returns the length of this range, that is {@code endIndex - startIndex}. The subtraction is performed with
     * {@code long} arithmetic and may overflow, returning a negative value, if the range spans more than
     * {@link Long#MAX_VALUE} values.
     *
     * @return the length of this range; may overflow to a negative value for a very large range
     */
    public long length() {
        return endIndex - startIndex;
    }

    /**
     * Returns whether the given object is an instance of {@link LRange} with the same bounds.
     *
     * @param o the given object to compare
     * @return whether the given object is equal to this range
     */
    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LRange)) {
            return false;
        }
        @SuppressWarnings("PatternVariableCanBeUsed")
        LRange range = (LRange) o;
        return startIndex == range.startIndex && endIndex == range.endIndex;
    }

    /**
     * Returns the hash code of this range.
     *
     * @return the hash code of this range
     */
    @Override
    public int hashCode() {
        return Objects.hash(startIndex, endIndex);
    }

    /**
     * Returns the string representation of this range, in the form {@code [startIndex, endIndex)}.
     *
     * @return the string representation of this range
     */
    @Override
    public @Nonnull String toString() {
        return "[" + startIndex + ", " + endIndex + ")";
    }
}
