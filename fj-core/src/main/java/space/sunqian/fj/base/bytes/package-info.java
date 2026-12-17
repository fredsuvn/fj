/**
 * Utilities and types for byte data, such as converting integers to byte arrays and building byte arrays from
 * segments.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link BytesKit}: conversion and empty-array helpers;</li>
 *     <li>{@link BytesBuilder}: a segmented builder for byte arrays, with conversions to byte and char
 *         arrays/buffers and writes to byte and char streams.</li>
 * </ul>
 * <pre>{@code
 * BytesBuilder builder = new BytesBuilder();
 * builder.append(BytesKit.intToBytes(42));
 * byte[] bytes = builder.toByteArray();
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.base.bytes;
