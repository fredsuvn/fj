/**
 * Utilities and types for characters and charsets, such as Unicode escapes and segmented string building.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link CharsKit}: character, charset and Unicode helpers;</li>
 *     <li>{@link CharsBuilder}: a segmented builder for strings and char arrays, with conversions to byte and char
 *         arrays/buffers and writes to byte and char streams.</li>
 * </ul>
 * <pre>{@code
 * CharsBuilder builder = new CharsBuilder();
 * builder.append("hello");
 * String text = builder.toString();
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.base.chars;
