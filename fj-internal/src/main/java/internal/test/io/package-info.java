/**
 * Testing for I/O: scriptable test doubles and contract testers.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link TestInputStream}, {@link TestReader}, {@link TestOutputStream} and {@link TestWriter}: scriptable test
 *     doubles whose next operations are controlled by {@link NextOp};</li>
 *     <li>{@link InputStreamTester}, {@link ReaderTester}, {@link OutputStreamTester} and {@link WriterTester}:
 *     contract testers for the corresponding JDK types;</li>
 *     <li>{@link TesterConfig}: the data sizes, chunk sizes, offsets and capability flags the testers use;</li>
 *     <li>{@link TestIOException}: the exception for I/O tests.</li>
 * </ul>
 *
 * @author sunqian
 */
package internal.test.io;
