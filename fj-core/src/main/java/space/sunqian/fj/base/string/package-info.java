/**
 * String utilities, views, slices and naming helpers.
 * <p>
 * The package contains:
 * <ul>
 *     <li>utilities: {@link StringKit};</li>
 *     <li>string views and slices: {@link StringView} and {@link StringSlice};</li>
 *     <li>name formatting and mapping: {@link NameFormatter} and {@link NameMapper};</li>
 *     <li>exceptions: {@link NameFormatException}.</li>
 * </ul>
 *
 * <h2>Views and slices</h2>
 * <p>
 * {@link StringView} is a live view over several character sequences or a char array; changes to the sources are
 * reflected by the view. {@link StringSlice} is an immutable view over a range of a string:
 *
 * <pre>{@code
 * StringView view = StringView.of("Hello", " ", "World");
 * StringSlice slice = StringSlice.of("Hello World", 6, 11);
 * }</pre>
 *
 * <h2>Name formatting</h2>
 * <p>
 * {@link NameFormatter} formats names as camel case, delimited names or file names: camel case formatters split at
 * case, digit and non-alphabetic transitions, delimiter formatters split on the delimiter, and file naming formatters
 * split the base name and extension at the last dot. {@link NameMapper} converts between two formatters:
 *
 * <pre>{@code
 * String name = NameFormatter.lowerCamel().format("SomeName", NameFormatter.delimiter("-", true));
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.base.string;
