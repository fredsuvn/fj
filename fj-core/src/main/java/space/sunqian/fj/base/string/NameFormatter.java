package space.sunqian.fj.base.string;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.OutParam;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.base.lang.Range;

import java.util.Locale;

/**
 * Name formatter, which is used to parse or format a given name. A name formatter represents a formatting scheme, such
 * as {@code Camel Case}, {@code Snake Case}, {@code File Naming}, etc.
 * <p>
 * The camel case formatters split a name at transitions between ASCII lowercase letters ({@code a-z}), ASCII uppercase
 * letters ({@code A-Z}), ASCII digits ({@code 0-9}), and other characters. A run of uppercase letters followed by a
 * lowercase letter is split before its last uppercase letter, so {@code "AAa"} becomes {@code "A"} and {@code "Aa"},
 * while {@code "Aa"} stays one word. Runs of the same character class form words; consecutive digits or other
 * characters therefore form a word of their own.
 * <p>
 * Formatters without a custom appender are immutable and safe for concurrent use. A delimiter formatter created with a
 * custom {@link Appender} is safe for concurrent use only if that appender is.
 *
 * @author sunqian
 */
public interface NameFormatter {

    /**
     * Returns a new {@link NameFormatter} that splits the input into words based on case changes, digits, and
     * non-alphabetic characters, and then formats them in lower camel case.
     * <p>
     * For example, {@code "AbcDef123Ghj"} is split into {@code "Abc"}, {@code "Def"}, {@code "123"}, and {@code "Ghj"},
     * and formatted as {@code "abcDef123Ghj"}.
     * <p>
     * A word whose first two characters are ASCII uppercase letters is treated as an acronym and appended unchanged.
     * Otherwise, the first character of the first word is converted with {@link Character#toLowerCase(char)}, and the
     * first character of each following word with {@link Character#toUpperCase(char)}; the remaining characters are
     * appended unchanged. Characters outside {@code a-z} and {@code A-Z} still form words as described by
     * {@link #tokenize(CharSequence)}.
     *
     * @return a new {@link NameFormatter} for lower camel case
     */
    static @Nonnull NameFormatter lowerCamel() {
        return NameFormatterBack.camelCase(false);
    }

    /**
     * Returns a new {@link NameFormatter} that splits the input into words based on case changes, digits, and
     * non-alphabetic characters, and then formats them in upper camel case.
     * <p>
     * For example, {@code "abcDef123Ghj"} is split into {@code "abc"}, {@code "Def"}, {@code "123"}, and {@code "Ghj"},
     * and formatted as {@code "AbcDef123Ghj"}.
     * <p>
     * A word whose first two characters are ASCII uppercase letters is treated as an acronym and appended unchanged.
     * Otherwise, the first character of each word is converted with {@link Character#toUpperCase(char)}; the remaining
     * characters are appended unchanged. Characters outside {@code a-z} and {@code A-Z} still form words as described
     * by {@link #tokenize(CharSequence)}.
     *
     * @return a new {@link NameFormatter} for upper camel case
     */
    static @Nonnull NameFormatter upperCamel() {
        return NameFormatterBack.camelCase(true);
    }

    /**
     * Returns a new {@link NameFormatter} based on the specified delimiter, keeping the original case of each word
     * (e.g. {@code some-Name}, {@code some_Name}).
     * <p>
     * The delimiter is captured as a string when the formatter is created; later changes to the given
     * {@link CharSequence} do not affect the formatter.
     *
     * @param delimiter the specified delimiter
     * @return a new {@link NameFormatter} based on the specified delimiter, the original case is kept
     * @throws IllegalArgumentException if the delimiter is empty
     */
    static @Nonnull NameFormatter delimiter(
        @Nonnull CharSequence delimiter
    ) throws IllegalArgumentException {
        return NameFormatterBack.delimiter(delimiter);
    }

    /**
     * Returns a new {@link NameFormatter} based on the specified delimiter, specifying the case of each word (e.g.
     * {@code some-name}, {@code SOME_NAME}).
     * <p>
     * The delimiter is captured as a string when the formatter is created; later changes to the given
     * {@link CharSequence} do not affect the formatter. Words are converted with {@link Locale#ROOT}.
     *
     * @param delimiter the specified delimiter
     * @param lower     {@code true} to convert each word to lower case, {@code false} to upper case
     * @return a new {@link NameFormatter} based on the specified delimiter, the case is specified
     * @throws IllegalArgumentException if the delimiter is empty
     */
    static @Nonnull NameFormatter delimiter(
        @Nonnull CharSequence delimiter, boolean lower
    ) throws IllegalArgumentException {
        return NameFormatterBack.delimiter(delimiter, lower);
    }

    /**
     * Returns a new {@link NameFormatter} based on the specified delimiter (e.g. {@code some-name}, {@code some_name}).
     * <p>
     * The delimiter is captured as a string when the formatter is created; later changes to the given
     * {@link CharSequence} do not affect the formatter. The appender is used for every word, whether the words are
     * given directly to {@link #format(CharSequence[], Appendable)} or selected by word ranges. The appender is
     * retained by the returned formatter and must not be modified afterwards. The returned formatter is safe for
     * concurrent use only if the given appender is.
     *
     * @param delimiter the specified delimiter, cannot be empty
     * @param appender  the appender used to append each word to the destination appendable object
     * @return a new {@link NameFormatter} based on the specified delimiter (e.g. {@code some-name}, {@code some_name})
     * @throws IllegalArgumentException if the delimiter is empty
     */
    static @Nonnull NameFormatter delimiter(
        @Nonnull CharSequence delimiter, @Nonnull @RetainedParam NameFormatter.Appender appender
    ) throws IllegalArgumentException {
        return NameFormatterBack.delimiter(delimiter, appender);
    }

    /**
     * Returns a new {@link NameFormatter} used to separate file base name and file extension (e.g.
     * {@code some-name.txt} split to {@code some-name} and {@code txt}).
     *
     * @return a new {@link NameFormatter} used to separate file base name and file extension (e.g.
     * {@code some-name.txt} split to {@code some-name} and {@code txt})
     */
    static @Nonnull NameFormatter fileNaming() {
        return NameFormatterBack.fileNaming();
    }

    /**
     * Returns an instance of {@link NameFormatter.Appender} which simply adds the word without any modifications.
     *
     * @return an instance of {@link NameFormatter.Appender} which simply adds the word without any modifications
     */
    @CachedResult
    static @Nonnull NameFormatter.Appender simpleAppender() {
        return NameFormatterBack.simpleAppender();
    }

    /**
     * Parses the given name and splits it into an array of words by the scheme of this formatter.
     *
     * @param name the given name
     * @return an array of words split from the given name
     * @throws NameFormatException if failed to parse the given name
     */
    default @Nonnull String @Nonnull [] parse(@Nonnull CharSequence name) throws NameFormatException {
        Range[] spans = tokenize(name);
        String[] ret = new String[spans.length];
        for (int i = 0; i < spans.length; i++) {
            ret[i] = name.subSequence(spans[i].startIndex(), spans[i].endIndex()).toString();
        }
        return ret;
    }

    /**
     * Parses the given name and splits it into an array of words by the scheme of this formatter. Returns an array of
     * {@link Range}s that define the range of each word within the given name.
     *
     * @param name the given name
     * @return an array of {@link Range}s that define the range of each word within the given name
     * @throws NameFormatException if failed to parse the given name
     */
    @Nonnull
    Range @Nonnull [] tokenize(@Nonnull CharSequence name) throws NameFormatException;

    /**
     * Joins the given words into a name by rules of this name formatter.
     *
     * @param words the given words
     * @return a name joined by the given words by rules of this name formatter
     * @throws NameFormatException if failed to join the words
     */
    default @Nonnull String format(@Nonnull CharSequence @Nonnull ... words) throws NameFormatException {
        StringBuilder sb = new StringBuilder();
        format(words, sb);
        return sb.toString();
    }

    /**
     * Joins the given words into a name by rules of this name formatter. Formatting completes before the joined name
     * is appended to the specified destination appendable in one append call.
     *
     * @param words the given words
     * @param dst   the specified destination appendable
     * @throws NameFormatException if failed to join the words
     */
    void format(
        @Nonnull CharSequence @Nonnull [] words,
        @Nonnull @OutParam Appendable dst
    ) throws NameFormatException;

    /**
     * Joins the words into a name by rules of this name formatter. The words are specified by the array of
     * {@link Range} that define the range of each word within the given original name.
     *
     * @param originalName the given original name where the word spans are derived
     * @param wordSpans    the array of {@link Range} that define the range of each word within the given original name
     * @return a name joined from the words by rules of this name formatter
     * @throws NameFormatException if failed to join the words
     */
    default @Nonnull String format(
        @Nonnull CharSequence originalName, @Nonnull Range @Nonnull [] wordSpans
    ) throws NameFormatException {
        StringBuilder sb = new StringBuilder(originalName.length());
        format(originalName, wordSpans, sb);
        return sb.toString();
    }

    /**
     * Joins the words into a name by rules of this name formatter. The words are specified by the array of
     * {@link Range} that define the range of each word within the given original name. Formatting completes before the
     * joined name is appended to the specified destination appendable in one append call.
     *
     * @param origin    the given original name where the word spans are derived
     * @param wordSpans the array of {@link Range} that define the range of each word within the given original name
     * @param dst       the specified destination appendable
     * @throws NameFormatException if failed to join the words
     */
    void format(
        @Nonnull CharSequence origin,
        @Nonnull Range @Nonnull [] wordSpans,
        @Nonnull @OutParam Appendable dst
    ) throws NameFormatException;

    /**
     * Converts the given original name from this formatter to the specified target formatter. This method is equivalent
     * to {@code target.format(origin, tokenize(origin))}; it always tokenizes and reformats the name, even when the
     * target is this formatter.
     *
     * @param origin the given original name
     * @param target the specified target formatter to convert to
     * @return the converted name
     * @throws NameFormatException if failed to convert the given name
     */
    default @Nonnull String format(
        @Nonnull CharSequence origin, @Nonnull NameFormatter target
    ) throws NameFormatException {
        return target.format(origin, tokenize(origin));
    }

    /**
     * Appender for appending each word into the specified {@link Appendable}. A word may be given directly as a
     * character sequence ({@link CharSequence}) or as a range ({@link Range}) within the original name.
     *
     * @author sunqian
     */
    interface Appender {

        /**
         * Appends the given word into the specified {@link Appendable}. The default implementation delegates to
         * {@link #append(Appendable, CharSequence, Range, int)} with the range {@code [0, word.length())}.
         *
         * @param dst   the destination appendable
         * @param word  the word to append
         * @param index the index of the word in the formatted words
         * @throws Exception if failed to append
         */
        default void append(
            @Nonnull @OutParam Appendable dst,
            @Nonnull CharSequence word,
            int index
        ) throws Exception {
            append(dst, word, Range.of(0, word.length()), index);
        }

        /**
         * Appends the word into the specified {@link Appendable}. The word is specified by the given range that defines
         * the word within the given original name.
         *
         * @param dst    the destination appendable
         * @param origin the given original name where the word range is derived
         * @param range  the range that defines the word within the given original name
         * @param index  the index of the word in the returned array of {@link #tokenize(CharSequence)}
         * @throws Exception if failed to append
         */
        void append(
            @Nonnull @OutParam Appendable dst,
            @Nonnull CharSequence origin,
            @Nonnull Range range,
            int index
        ) throws Exception;
    }
}
