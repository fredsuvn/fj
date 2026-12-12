package tests.internal.test.io.tester;

import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedReader;
import internal.test.io.tester.IOTester;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.io.BufferedReader;
import java.io.CharArrayReader;
import java.io.FilterReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.CharBuffer;

import static internal.test.io.tester.IOTester.chunkSizes;
import static internal.test.io.tester.IOTester.closeable;
import static internal.test.io.tester.IOTester.dataSize;
import static internal.test.io.tester.IOTester.exactReady;
import static internal.test.io.tester.IOTester.negativeSkipThrows;
import static internal.test.io.tester.IOTester.offsets;
import static internal.test.io.tester.IOTester.resetWithoutMarkThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class IOTesterReaderTest {

    @Test
    public void testAll() throws Exception {
        {
            // CharArrayReader: exact ready, closeable, reset without mark does not throw
            IOTester.testReader(
                CharArrayReader::new,
                exactReady(true), closeable(true), resetWithoutMarkThrows(false), negativeSkipThrows(false)
            );
        }
        {
            // BufferedReader: reset without mark throws, negative skip throws
            IOTester.testReader(
                data -> new BufferedReader(new CharArrayReader(data)),
                exactReady(true), closeable(true), resetWithoutMarkThrows(true), negativeSkipThrows(true)
            );
        }
        {
            // StringReader: ready is always true
            IOTester.testReader(
                data -> new StringReader(new String(data)),
                exactReady(false), closeable(true), resetWithoutMarkThrows(false)
            );
        }
        {
            // small data and an offset larger than the data
            IOTester.testReader(
                CharArrayReader::new,
                dataSize(1), offsets(7),
                exactReady(true), closeable(true), resetWithoutMarkThrows(false), negativeSkipThrows(false)
            );
        }
        {
            // inexact ready from a scripted reader
            IOTester.testReader(
                data -> new ScriptedReader(data).nextOp(ScriptedOp.ready(true), ScriptedOp.ALWAYS),
                exactReady(false), closeable(false), resetWithoutMarkThrows(false)
            );
        }
        {
            // closeable scripted reader
            IOTester.testReader(
                data -> new ScriptedReader(data).nextOp(ScriptedOp.closeable()),
                exactReady(true), closeable(true), resetWithoutMarkThrows(false)
            );
        }
        {
            // scripted reader without mark support and with a throwing reset
            IOTester.testReader(
                data -> new ScriptedReader(data)
                    .nextOp(ScriptedOp.markSupported(false), ScriptedOp.ALWAYS)
                    .nextOp(ScriptedOp.resetWithoutMarkThrows(), ScriptedOp.ALWAYS),
                exactReady(true), closeable(false), resetWithoutMarkThrows(true)
            );
        }
        {
            // scripted reader without mark support and without a throwing reset
            IOTester.testReader(
                data -> new ScriptedReader(data)
                    .nextOp(ScriptedOp.markSupported(false), ScriptedOp.ALWAYS),
                exactReady(true), closeable(false), resetWithoutMarkThrows(false)
            );
        }
    }

    @Test
    public void testDetectsViolations() {
        {
            // wrong characters
            assertThrows(AssertionFailedError.class, () -> IOTester.testReader(
                data -> {
                    char[] wrong = data.clone();
                    for (int i = 0; i < wrong.length; i++) {
                        wrong[i] ^= 0xFF;
                    }
                    return new CharArrayReader(wrong);
                },
                exactReady(true), closeable(true), resetWithoutMarkThrows(false)
            ));
        }
        {
            // zero-character array read
            assertThrows(AssertionFailedError.class, () -> IOTester.testReader(
                data -> new FilterReader(new CharArrayReader(data)) {
                    @Override
                    public int read(char[] cbuf, int off, int len) {
                        return 0;
                    }
                },
                exactReady(true), closeable(true), resetWithoutMarkThrows(false)
            ));
        }
        {
            // negative skip
            assertThrows(AssertionFailedError.class, () -> IOTester.testReader(
                data -> new FilterReader(new CharArrayReader(data)) {
                    @Override
                    public long skip(long n) {
                        return n <= 0 ? 0 : -1;
                    }
                },
                exactReady(true), closeable(true), resetWithoutMarkThrows(false)
            ));
        }
        {
            // skip beyond the request
            assertThrows(AssertionFailedError.class, () -> IOTester.testReader(
                data -> new FilterReader(new CharArrayReader(data)) {
                    @Override
                    public long skip(long n) {
                        return n <= 0 ? 0 : n + 1;
                    }
                },
                exactReady(true), closeable(true), resetWithoutMarkThrows(false)
            ));
        }
        {
            // ready is never true
            assertThrows(AssertionFailedError.class, () -> IOTester.testReader(
                data -> new FilterReader(new CharArrayReader(data)) {
                    @Override
                    public boolean ready() {
                        return false;
                    }
                },
                exactReady(true), closeable(true), resetWithoutMarkThrows(false)
            ));
        }
        {
            // close does not reject later operations
            assertThrows(AssertionFailedError.class, () -> IOTester.testReader(
                data -> new FilterReader(new CharArrayReader(data)) {
                    @Override
                    public void close() {
                    }
                },
                exactReady(true), closeable(true), resetWithoutMarkThrows(false)
            ));
        }
    }

    @Test
    public void testDetectsRangeViolation() {
        // zero-character read only for range reads: one chunk covers all data, so plain reads use offset 0
        assertThrows(AssertionFailedError.class, () -> IOTester.testReader(
            data -> new FilterReader(new CharArrayReader(data)) {
                @Override
                public int read(char[] cbuf, int off, int len) throws IOException {
                    return off > 0 ? 0 : super.read(cbuf, off, len);
                }
            },
            dataSize(16), chunkSizes(16),
            exactReady(true), closeable(true), resetWithoutMarkThrows(false)
        ));
    }

    @Test
    public void testDetectsReadIntoBufferViolation() {
        // zero-character read only for buffer reads
        assertThrows(AssertionFailedError.class, () -> IOTester.testReader(
            data -> new FilterReader(new CharArrayReader(data)) {
                @Override
                public int read(CharBuffer target) {
                    return 0;
                }
            },
            exactReady(true), closeable(true), resetWithoutMarkThrows(false)
        ));
    }

    @Test
    public void testDetectsMixedViolations() {
        {
            // negative skip in mixed operations
            assertThrows(AssertionFailedError.class, () -> IOTester.testReader(
                data -> new ViolatingReader(data, -1),
                exactReady(true), closeable(true), resetWithoutMarkThrows(false)
            ));
        }
        {
            // skip beyond the request in mixed operations
            assertThrows(AssertionFailedError.class, () -> IOTester.testReader(
                data -> new ViolatingReader(data, 3),
                exactReady(true), closeable(true), resetWithoutMarkThrows(false)
            ));
        }
    }

    @Test
    public void testSuppressesCloseException() {
        AssertionFailedError error = assertThrows(AssertionFailedError.class, () -> IOTester.testReader(
            data -> new FilterReader(new CharArrayReader(data)) {
                @Override
                public int read() {
                    return 0;
                }

                @Override
                public void close() throws IOException {
                    throw new IOException("close");
                }
            },
            exactReady(true), closeable(true), resetWithoutMarkThrows(false)
        ));
        assertEquals(1, error.getSuppressed().length);
    }

    @Test
    public void testDetectsMissingExceptions() {
        {
            // a negative length does not throw
            assertSelectiveViolation(1, false, false, false);
        }
        {
            // a negative offset does not throw
            assertSelectiveViolation(2, false, false, false);
        }
        {
            // an offset and length beyond the array do not throw
            assertSelectiveViolation(3, false, false, false);
        }
        {
            // a length beyond the array does not throw
            assertSelectiveViolation(4, false, false, false);
        }
        {
            // a null array does not throw
            assertSelectiveViolation(5, false, false, false);
        }
        {
            // a null array with bounds does not throw
            assertSelectiveViolation(6, false, false, false);
        }
        {
            // a negative skip does not throw
            assertSelectiveViolation(7, false, false, true);
        }
        {
            // reset without a mark does not throw
            assertSelectiveViolation(8, false, true, false);
        }
        {
            // reading an array after close does not throw
            assertSelectiveViolation(10, true, false, false);
        }
        {
            // reading an array range after close does not throw
            assertSelectiveViolation(11, true, false, false);
        }
    }

    private static void assertSelectiveViolation(
        int permissiveCase,
        boolean closeable,
        boolean resetWithoutMarkThrows,
        boolean negativeSkipThrows
    ) {
        assertThrows(AssertionFailedError.class, () -> IOTester.testReader(
            data -> new SelectiveReader(data, permissiveCase),
            exactReady(true), closeable(closeable), resetWithoutMarkThrows(resetWithoutMarkThrows),
            negativeSkipThrows(negativeSkipThrows)
        ));
    }

    @Test
    public void testPropagatesCloseException() {
        IOException error = assertThrows(IOException.class, () -> IOTester.testReader(
            data -> new FilterReader(new CharArrayReader(data)) {
                @Override
                public void close() throws IOException {
                    throw new IOException("close");
                }
            },
            exactReady(true), closeable(true), resetWithoutMarkThrows(false)
        ));
        assertEquals(0, error.getSuppressed().length);
    }

    /*
     * Makes one call return normally instead of throwing, so the tester's expected-exception lambda is executed:
     * 1 - read(char[10], 2, -1) returns;
     * 2 - read(char[10], -2, 1) returns;
     * 3 - read(char[10], 9, 2) returns;
     * 4 - read(char[1], 0, 2) returns;
     * 5 - read((char[]) null) returns;
     * 6 - read((char[]) null, 0, 1) returns;
     * 7 - skip(-1) returns;
     * 8 - reset() without a mark returns;
     * 10 - read(char[]) after close returns;
     * 11 - read(char[], 0, 1) after close returns.
     * Case 9 (read() after close) is covered by the CharArrayReader scenario.
     * Every other call behaves like a correct reader.
     */
    private static final class SelectiveReader extends Reader {

        private final char[] data;
        private final int permissiveCase;
        private int position;
        private int mark;
        private boolean closed;

        private SelectiveReader(char[] data, int permissiveCase) {
            this.data = data;
            this.permissiveCase = permissiveCase;
        }

        @Override
        public int read() throws IOException {
            if (closed) {
                if (permissiveCase == 9) {
                    return -1;
                }
                throw new IOException("closed");
            }
            if (position >= data.length) {
                return -1;
            }
            return data[position++];
        }

        @Override
        public int read(char[] cbuf) throws IOException {
            if (closed) {
                if (permissiveCase == 10) {
                    return -1;
                }
                throw new IOException("closed");
            }
            if (cbuf == null) {
                if (permissiveCase == 5) {
                    return -1;
                }
                throw new NullPointerException();
            }
            return read(cbuf, 0, cbuf.length);
        }

        @Override
        public int read(char[] cbuf, int offset, int length) throws IOException {
            if (closed) {
                if (permissiveCase == 11) {
                    return -1;
                }
                throw new IOException("closed");
            }
            if (cbuf == null) {
                if (permissiveCase == 6) {
                    return -1;
                }
                throw new NullPointerException();
            }
            if (offset < 0 || length < 0 || offset + length > cbuf.length) {
                if (permissiveCase == 1 && offset == 2 && length == -1) {
                    return -1;
                }
                if (permissiveCase == 2 && offset == -2 && length == 1) {
                    return -1;
                }
                if (permissiveCase == 3 && offset == 9 && length == 2) {
                    return -1;
                }
                if (permissiveCase == 4 && cbuf.length == 1 && offset == 0 && length == 2) {
                    return -1;
                }
                throw new IndexOutOfBoundsException();
            }
            if (length == 0) {
                return 0;
            }
            if (position >= data.length) {
                return -1;
            }
            int read = Math.min(length, data.length - position);
            System.arraycopy(data, position, cbuf, offset, read);
            position += read;
            return read;
        }

        @Override
        public long skip(long n) {
            if (n <= 0) {
                return 0;
            }
            int skipped = (int) Math.min(n, data.length - position);
            position += skipped;
            return skipped;
        }

        @Override
        public boolean ready() {
            return position < data.length;
        }

        @Override
        public boolean markSupported() {
            return permissiveCase != 8;
        }

        @Override
        public void mark(int readAheadLimit) {
            mark = position;
        }

        @Override
        public void reset() throws IOException {
            if (permissiveCase == 8) {
                return;
            }
            position = mark;
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    private static final class ViolatingReader extends FilterReader {

        private final long invalidSkip;
        private int readCount;
        private int skipCount;

        private ViolatingReader(char[] data, long invalidSkip) {
            super(new CharArrayReader(data));
            this.invalidSkip = invalidSkip;
        }

        @Override
        public int read() throws IOException {
            readCount++;
            return super.read();
        }

        @Override
        public long skip(long n) throws IOException {
            long skipped = skipCount == 0 && readCount >= 2 && invalidSkip != 0 ? invalidSkip : super.skip(n);
            skipCount++;
            return skipped;
        }
    }
}
