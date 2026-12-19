package space.sunqian.fj.base.string;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.Unmodifiable;

import java.util.List;

/**
 * A view over zero or more {@link CharSequence} instances or over a range of a {@code char[]}. It provides a unified
 * interface to access character sequences that may be composed of one or multiple underlying sources.
 * <p>
 * This interface holds the data sources instead of copying them. Changes to an underlying {@link CharSequence} or
 * {@code char[]}, including changes to the length of {@link CharSequence} instances, are reflected by this view.
 * A view over no sources is empty.
 *
 * @author sunqian
 */
@Unmodifiable
public interface StringView extends CharSequence {

    /**
     * Returns a new {@link StringView} that is composed of the specified {@link CharSequence} instances.
     *
     * @param strings the character sequences to compose; may be empty
     * @return a new {@link StringView} composed of the specified character sequences
     */
    static @Nonnull StringView of(@Nonnull CharSequence @Nonnull @RetainedParam ... strings) {
        return StringViewBack.newView(strings);
    }

    /**
     * Returns a new {@link StringView} that is composed of the specified list of {@link CharSequence}.
     *
     * @param strings the character sequences to compose
     * @return a new {@link StringView} composed of the specified character sequences
     */
    static @Nonnull StringView of(@Nonnull List<? extends @Nonnull CharSequence> strings) {
        return StringViewBack.newView(strings);
    }

    /**
     * Returns a new {@link StringView} that is composed of the specified {@code char} array.
     *
     * @param chars the specified {@code char} array to compose
     * @return a new {@link StringView} that is composed of the specified {@code char} array
     */
    static @Nonnull StringView of(char @Nonnull @RetainedParam [] chars) {
        return StringViewBack.newView(chars);
    }

    /**
     * Returns a new {@link StringView} over the specified range of the given {@code char} array.
     *
     * @param chars the specified {@code char} array to compose
     * @param start the start index of the {@code char} array to compose, inclusive
     * @param end   the end index of the {@code char} array to compose, exclusive
     * @return a new {@link StringView} over the specified range of the given {@code char} array
     * @throws IndexOutOfBoundsException if the start or end index is out of bounds
     */
    static @Nonnull StringView of(
        char @Nonnull @RetainedParam [] chars,
        int start,
        int end
    ) throws IndexOutOfBoundsException {
        return StringViewBack.newView(chars, start, end);
    }
}
