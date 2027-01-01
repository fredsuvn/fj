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
 *     <li>{@link ByteReader}</li>
 *     <li>{@link CharReader}</li>
 *     <li>{@link ByteChunk}</li>
 *     <li>{@link CharChunk}</li>
 *     <li>{@link ByteRecorder}</li>
 *     <li>{@link CharRecorder}</li>
 * </ul>
 * Data writing interfaces:
 * <ul>
 *     <li>{@link ByteWriter}</li>
 *     <li>{@link CharWriter}</li>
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
 *     <li>{@link AbstractByteReader}</li>
 *     <li>{@link AbstractCharReader}</li>
 * </ul>
 * Runtime support:
 * <ul>
 *     <li>{@link RuntimeCloseable}: a closeable resource with runtime exception declaration;</li>
 *     <li>{@link IORuntimeException}: the runtime exception wrapping I/O errors.</li>
 * </ul>
 *
 * <h2>Reading data</h2>
 * <p>
 * {@link ByteReader} and {@link CharReader} read data as chunks from arrays, buffers, streams, readers or channels.
 *
 * <pre>{@code
 * ByteReader reader = ByteReader.from(new byte[]{1, 2, 3});
 * ByteChunk chunk = reader.read(2);
 * byte[] copy = chunk.copyArray();
 * }</pre>
 *
 * <h2>Recording data</h2>
 * <p>
 * {@link ByteReader#record()} and {@link CharReader#record()} return recorders that copy the data consumed by
 * subsequent read and skip operations on the reader until they are closed or the reader is closed.
 *
 * <pre>{@code
 * ByteReader reader = ByteReader.from(new byte[]{1, 2, 3, 4});
 * ByteRecorder recorder = reader.record().skipRecording(true);
 * reader.read(1);
 * reader.skip(1);
 * reader.read(2);
 * byte[] recorded = recorder.toByteArray();
 * }</pre>
 *
 * <h2>Writing data</h2>
 * <p>
 * {@link ByteWriter} and {@link CharWriter} write complete data to arrays, buffers, streams, channels, writers or
 * appendables without flushing or closing the destination automatically.
 *
 * <pre>{@code
 * ByteBuffer dst = ByteBuffer.allocate(2);
 * ByteWriter writer = ByteWriter.from(dst);
 * writer.write(new byte[]{1, 2});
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
