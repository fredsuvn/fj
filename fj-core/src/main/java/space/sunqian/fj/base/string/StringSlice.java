package space.sunqian.fj.base.string;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.CheckKit;
import space.sunqian.fj.base.lang.Range;
import space.sunqian.fj.base.lang.Slice;

/**
 * A slice of the {@link String} type, defined by a start index inclusive and an end index exclusive. The slice
 * keeps a reference to the original string; because {@link String} is immutable, the content of the slice never
 * changes.
 *
 * @author sunqian
 */
@Immutable
public final class StringSlice implements Slice<String> {

    /**
     * Returns a new {@link StringSlice} from the specified string, start index, and end index.
     *
     * @param string     the string to slice from
     * @param startIndex the start index of the slice, inclusive
     * @param endIndex   the end index of the slice, exclusive
     * @return the new {@link StringSlice} from the specified string, start index, and end index
     * @throws IndexOutOfBoundsException if the start index or end index is out of range
     */
    public static @Nonnull StringSlice of(
        @Nonnull String string,
        int startIndex,
        int endIndex
    ) throws IndexOutOfBoundsException {
        CheckKit.checkInBounds(startIndex, endIndex, 0, string.length());
        return new StringSlice(string, startIndex, endIndex);
    }

    private final @Nonnull String string;
    private final int startIndex;
    private final int endIndex;

    private StringSlice(@Nonnull String string, int startIndex, int endIndex) {
        this.string = string;
        this.startIndex = startIndex;
        this.endIndex = endIndex;
    }

    @Override
    public @Nonnull String source() {
        return string;
    }

    @Override
    public @Nonnull Range range() {
        return Range.of(startIndex, endIndex);
    }

    @Override
    public int length() {
        return endIndex - startIndex;
    }

    /**
     * Returns the character at the specified index relative to the start index of the slice. For example, the index
     * {@code 1} is the index {@code 1 + startIndex} in the original string.
     *
     * @param index the index of the character relative to the start index of the slice
     * @return the character at the specified index relative to the start index of the slice
     * @throws IndexOutOfBoundsException if the index is out of range
     */
    public char charAt(int index) throws IndexOutOfBoundsException {
        CheckKit.checkInBounds(index, 0, length());
        return string.charAt(index + startIndex);
    }

    /**
     * Returns the content of this slice as an instance of {@link String}.
     *
     * @return the content of this slice as an instance of {@link String}
     */
    public @Nonnull String asString() {
        return string.substring(startIndex, endIndex);
    }

    /**
     * Returns the string representation of this slice, in the form {@code [startIndex, endIndex)}.
     *
     * @return the string representation of this slice
     */
    @Override
    public @Nonnull String toString() {
        return "[" + startIndex + ", " + endIndex + ")";
    }
}
