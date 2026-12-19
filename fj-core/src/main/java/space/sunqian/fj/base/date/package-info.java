/**
 * Date and time formatting, parsing, conversion and other utilities, such as formatting instants with a pattern, zone
 * and locale.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link DateKit}: formatting, parsing and converting dates and times with the default formatter.</li>
 *     <li>{@link DateFormatter}: formatting, parsing and converting with a configured pattern, zone and locale.</li>
 *     <li>{@link DatePattern}: the date pattern, zone and locale configuration.</li>
 *     <li>{@link DateException}: thrown when a date or time operation fails.</li>
 * </ul>
 * <pre>{@code
 * DateFormatter formatter = DateFormatter.ofPattern("yyyy-MM-dd HH:mm", ZoneId.of("Asia/Shanghai"));
 * String text = formatter.format(Instant.now());
 * Instant instant = formatter.parseInstant(text);
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.base.date;
