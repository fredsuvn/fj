/**
 * Provides utilities and interfaces for IO related, including subpackages.
 * <p>
 * Utilities:
 * <ul>
 *     <li>{@link IOKit}</li>
 *     <li>{@link BufferKit}</li>
 * </ul>
 * The {@code IOKit} is based on the core I/O operator interface: {@link IOOperator}.
 * In addition, this package provides convenient data reading interfaces to simplify the complexity of reading.
 * Here are data reading related interfaces:
 * <ul>
 *     <li>{@link ByteReader}</li>
 *     <li>{@link CharReader}</li>
 *     <li>{@link ByteSegment}</li>
 *     <li>{@link CharSegment}</li>
 * </ul>
 * This package also provides data transformation interfaces that can be used for complex data transformations:
 * <ul>
 *     <li>{@link ByteProcessor}</li>
 *     <li>{@link ByteTransformer}</li>
 *     <li>{@link CharProcessor}</li>
 *     <li>{@link CharTransformer}</li>
 * </ul>
 * These abstract classes are used to implement IO streams with minimal effort.
 * <ul>
 *     <li>{@link DoReadStream}</li>
 *     <li>{@link DoReadReader}</li>
 *     <li>{@link DoWriteStream}</li>
 *     <li>{@link DoWriteWriter}</li>
 * </ul>
 * Subpackages:
 * <ul>
 *     <li>{@link space.sunqian.fs.io.file}</li>
 *     <li>{@link space.sunqian.fs.io.communicate}</li>
 * </ul>
 */
package space.sunqian.fj.io;

