/**
 * Provides utilities and interfaces for IO related, including subpackages.
 * <p>
 * Utilities:
 * <ul>
 *     <li>{@link IOKit}</li>
 *     <li>{@link BufferKit}</li>
 *     <li>{@link FileKit}</li>
 * </ul>
 * Core IO operations are provided by {@link ByteIO} and {@link CharIO}.
 * In addition, this package provides convenient data reading interfaces to simplify the complexity of reading.
 * Here are the data reading related interfaces:
 * <ul>
 *     <li>{@link ByteInput}</li>
 *     <li>{@link CharInput}</li>
 *     <li>{@link ByteChunk}</li>
 *     <li>{@link CharChunk}</li>
 * </ul>
 * This package also provides data transformation interfaces that can be used for complex data transformations:
 * <ul>
 *     <li>{@link ByteProcessor}</li>
 *     <li>{@link ByteTransformer}</li>
 *     <li>{@link CharProcessor}</li>
 *     <li>{@link CharTransformer}</li>
 *     <li>{@link ByteArrayOps}</li>
 *     <li>{@link CharArrayOps}</li>
 * </ul>
 * These abstract classes are used to implement IO streams with minimal effort.
 * <ul>
 *     <li>{@link AbstractInputStream}</li>
 *     <li>{@link AbstractReader}</li>
 *     <li>{@link AbstractOutputStream}</li>
 *     <li>{@link AbstractWriter}</li>
 *     <li>{@link AbstractByteInput}</li>
 *     <li>{@link AbstractCharInput}</li>
 * </ul>
 * Subpackages:
 * <ul>
 *     <li>{@link space.sunqian.fj.io.communicate}</li>
 * </ul>
 */
package space.sunqian.fj.io;
