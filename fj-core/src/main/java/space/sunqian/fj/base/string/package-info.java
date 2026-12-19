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
 * <p>
 * For example:
 * <pre>{@code
 * StringView view = StringView.of("Hello", " ", "World");
 * String name = NameFormatter.lowerCamel().format("SomeName", NameFormatter.delimiter("-", true));
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.base.string;
