/**
 * Date and time formatting, parsing, conversion and other utilities, such as formatting instants with a pattern, zone
 * and locale.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link DateKit}: formatting, parsing and converting dates and times with the default formatter;</li>
 *     <li>{@link DateFormatter}: formatting, parsing and converting with a configured pattern, zone and locale;</li>
 *     <li>{@link DatePattern}: the date pattern, zone and locale configuration;</li>
 *     <li>{@link DateException}: thrown when a date or time operation fails.</li>
 * </ul>
 *
 * <h2>Formatting and parsing</h2>
 * <p>
 * {@link DateFormatter} formats and parses dates, instants and java.time values. A formatter created for a pattern
 * uses the configured zone when the parsed value has no zone or offset:
 *
 * <pre>{@code
 * DateFormatter formatter = DateFormatter.ofPattern("yyyy-MM-dd HH:mm", ZoneId.of("Asia/Shanghai"));
 * String text = formatter.format(Instant.now());
 * Instant instant = formatter.parseInstant(text);
 * }</pre>
 *
 * <h2>Patterns</h2>
 * <p>
 * {@link DatePattern} configures the pattern, zone and locale used by annotation-driven date conversions.
 *
 * @author sunqian
 */
package space.sunqian.fj.base.date;
