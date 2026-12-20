/**
 * Provides utilities and interfaces for IO, including subpackages.
 * <p>
 * Utilities:
 * <ul>
 *     <li>{@link IOKit}</li>
 *     <li>{@link BufferKit}</li>
 *     <li>{@link FileKit}</li>
 * </ul>
 * Core IO operations are provided by {@link ByteIO} and {@link CharIO}.
 * In addition, this package provides convenient data reading interfaces to simplify the complexity of reading.
 * Here are the data reading interfaces:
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
 *     <li>{@link ByteUpdater}</li>
 *     <li>{@link CharUpdater}</li>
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
 * Runtime support:
 * <ul>
 *     <li>{@link RuntimeCloseable}: a closeable resource with runtime exception declaration;</li>
 *     <li>{@link IORuntimeException}: the runtime exception wrapping I/O errors.</li>
 * </ul>
 *
 * <h2>Reading data</h2>
 * <p>
 * {@link ByteInput} and {@link CharInput} read data as chunks from arrays, buffers, streams, readers or channels.
 *
 * <pre>{@code
 * ByteInput input = ByteInput.from(new byte[]{1, 2, 3});
 * ByteChunk chunk = input.read(2);
 * byte[] copy = chunk.copyArray();
 * }</pre>
 *
 * <h2>Processing data</h2>
 * <p>
 * {@link ByteProcessor} and {@link CharProcessor} process data lazily through transformers, while
 * {@link ByteUpdater} and {@link CharUpdater} update destination arrays or buffers directly.
 *
 * <pre>{@code
 * ByteTransformer transformer = ByteTransformer.withFixedBlockSize((data, end) -> data, 2);
 * byte[] result = ByteProcessor.from(new byte[]{1, 2, 3}).transformer(transformer).toByteArray();
 * }</pre>
 *
 * Subpackages:
 * <ul>
 *     <li>{@link space.sunqian.fj.io.communicate}</li>
 * </ul>
 *
 * @author sunqian
 */
package space.sunqian.fj.io;
