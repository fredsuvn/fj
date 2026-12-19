/**
 * Number formatting, parsing, conversion and other utilities, such as pattern-based formatting, localized parsing and
 * conversion between numeric types.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link NumberKit}: formatting, parsing and conversion helpers using the common formatter;</li>
 *     <li>{@link NumberFormatter}: formatting, parsing and converting numbers with common, pattern-based or localized
 *     formats;</li>
 *     <li>{@link NumberPattern}: the number pattern and locale configuration;</li>
 *     <li>{@link NumberException}: exception thrown when a number operation fails.</li>
 * </ul>
 *
 * <h2>Formatting and parsing</h2>
 * <p>
 * {@link NumberFormatter} formats and parses numbers with a common, pattern-based or localized format. A pattern
 * formatter keeps a separate format per thread and is safe for concurrent use:
 *
 * <pre>{@code
 * NumberFormatter formatter = NumberFormatter.ofPattern("#.00");
 * String text = formatter.format(12.3);
 * double number = formatter.parseDouble(text);
 * }</pre>
 *
 * <h2>Patterns and conversion</h2>
 * <p>
 * {@link NumberPattern} configures the pattern and locale used by annotation-driven number conversions;
 * {@link NumberFormatter#toNumber(Number, Class)} and {@link NumberKit} convert between numeric types.
 *
 * @author sunqian
 */
package space.sunqian.fj.base.number;
