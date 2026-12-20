package space.sunqian.fj.base.lang;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.util.Objects;

/**
 * A half-open index interval: {@code [startIndex, endIndex)}.
 * <p>
 * A {@code Range} only describes bounds; it does not refer to any source object. Use {@link Slice} for a view that
 * combines a source with an instance of {@link Range}.
 *
 * @author sunqian
 */
@Immutable
public final class Range {

    private static final @Nonnull Range EMPTY = new Range(0, 0);

    /**
     * Returns a new {@link Range} with the given start index and end index.
     *
     * @param startIndex the start index, inclusive
     * @param endIndex   the end index, exclusive
     * @return a new {@link Range} with the given start index and end index
     * @throws IllegalArgumentException if {@code startIndex > endIndex}
     */
    public static @Nonnull Range of(int startIndex, int endIndex) throws IllegalArgumentException {
        if (startIndex > endIndex) {
            throw new IllegalArgumentException("startIndex must <= endIndex");
        }
        return new Range(startIndex, endIndex);
    }

    /**
     * Returns the empty {@link Range}, whose start index and end index are both {@code 0}.
     *
     * @return the empty {@link Range}
     */
    @CachedResult
    public static @Nonnull Range empty() {
        return EMPTY;
    }

    private final int startIndex;
    private final int endIndex;

    private Range(int startIndex, int endIndex) {
        this.startIndex = startIndex;
        this.endIndex = endIndex;
    }

    /**
     * Returns the start index, inclusive.
     *
     * @return the start index, inclusive
     */
    public int startIndex() {
        return startIndex;
    }

    /**
     * Returns the end index, exclusive.
     *
     * @return the end index, exclusive
     */
    public int endIndex() {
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
     * {@code int} arithmetic and may overflow, returning a negative value, if the range spans more than
     * {@link Integer#MAX_VALUE} values.
     *
     * @return the length of this range; may overflow to a negative value for a very large range
     */
    public int length() {
        return endIndex - startIndex;
    }

    /**
     * Returns whether the given object is an instance of {@link Range} with the same bounds.
     *
     * @param o the given object to compare
     * @return whether the given object is equal to this range
     */
    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Range)) {
            return false;
        }
        @SuppressWarnings("PatternVariableCanBeUsed")
        Range range = (Range) o;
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
