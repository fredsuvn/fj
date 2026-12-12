package tests.internal.test.io.tester;

import internal.test.io.scripted.ScriptedInputStream;
import internal.test.io.scripted.ScriptedOp;
import internal.test.io.tester.IOTester;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

import static internal.test.io.tester.IOTester.chunkSizes;
import static internal.test.io.tester.IOTester.closeable;
import static internal.test.io.tester.IOTester.dataSize;
import static internal.test.io.tester.IOTester.exactAvailable;
import static internal.test.io.tester.IOTester.offsets;
import static internal.test.io.tester.IOTester.resetWithoutMarkThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class IOTesterInputStreamTest {

    @Test
    public void testAll() throws Exception {
        {
            // ByteArrayInputStream: exact available, not closeable, reset without mark does not throw
            IOTester.testInputStream(
                ByteArrayInputStream::new,
                exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
            );
        }
        {
            // BufferedInputStream: closeable, reset without mark throws
            IOTester.testInputStream(
                data -> new BufferedInputStream(new ByteArrayInputStream(data)),
                exactAvailable(true), closeable(true), resetWithoutMarkThrows(true)
            );
        }
        {
            // small data and an offset larger than the data
            IOTester.testInputStream(
                ByteArrayInputStream::new,
                dataSize(1), chunkSizes(1, 2), offsets(7),
                exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
            );
        }
        {
            // inexact available from a scripted stream
            IOTester.testInputStream(
                data -> new ScriptedInputStream(data).nextOp(ScriptedOp.available(0), ScriptedOp.ALWAYS),
                exactAvailable(false), closeable(false), resetWithoutMarkThrows(false)
            );
        }
        {
            // closeable scripted stream
            IOTester.testInputStream(
                data -> new ScriptedInputStream(data).nextOp(ScriptedOp.closeable()),
                exactAvailable(true), closeable(true), resetWithoutMarkThrows(false)
            );
        }
        {
            // scripted stream without mark support and with a throwing reset
            IOTester.testInputStream(
                data -> new ScriptedInputStream(data)
                    .nextOp(ScriptedOp.markSupported(false), ScriptedOp.ALWAYS)
                    .nextOp(ScriptedOp.resetWithoutMarkThrows(), ScriptedOp.ALWAYS),
                exactAvailable(true), closeable(false), resetWithoutMarkThrows(true)
            );
        }
        {
            // scripted stream without mark support and without a throwing reset
            IOTester.testInputStream(
                data -> new ScriptedInputStream(data)
                    .nextOp(ScriptedOp.markSupported(false), ScriptedOp.ALWAYS),
                exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
            );
        }
    }

    @Test
    public void testDetectsViolations() {
        {
            // wrong data
            assertThrows(AssertionFailedError.class, () -> IOTester.testInputStream(
                data -> {
                    byte[] wrong = data.clone();
                    for (int i = 0; i < wrong.length; i++) {
                        wrong[i] ^= 0xFF;
                    }
                    return new ByteArrayInputStream(wrong);
                },
                exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
            ));
        }
        {
            // zero-byte array read
            assertThrows(AssertionFailedError.class, () -> IOTester.testInputStream(
                data -> new FilterInputStream(new ByteArrayInputStream(data)) {
                    @Override
                    public int read(byte[] b, int off, int len) {
                        return 0;
                    }
                },
                exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
            ));
        }
        {
            // negative skip
            assertThrows(AssertionFailedError.class, () -> IOTester.testInputStream(
                data -> new FilterInputStream(new ByteArrayInputStream(data)) {
                    @Override
                    public long skip(long n) {
                        return n <= 0 ? 0 : -1;
                    }
                },
                exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
            ));
        }
        {
            // skip beyond the request
            assertThrows(AssertionFailedError.class, () -> IOTester.testInputStream(
                data -> new FilterInputStream(new ByteArrayInputStream(data)) {
                    @Override
                    public long skip(long n) {
                        return n <= 0 ? 0 : n + 1;
                    }
                },
                exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
            ));
        }
        {
            // available beyond the remaining bytes
            assertThrows(AssertionFailedError.class, () -> IOTester.testInputStream(
                data -> new ScriptedInputStream(data).nextOp(ScriptedOp.available(1000), ScriptedOp.ALWAYS),
                exactAvailable(false), closeable(false), resetWithoutMarkThrows(false)
            ));
        }
        {
            // negative available
            assertThrows(AssertionFailedError.class, () -> IOTester.testInputStream(
                data -> new ScriptedInputStream(data).nextOp(ScriptedOp.available(-1), ScriptedOp.ALWAYS),
                exactAvailable(false), closeable(false), resetWithoutMarkThrows(false)
            ));
        }
        {
            // close does not reject later operations
            assertThrows(AssertionFailedError.class, () -> IOTester.testInputStream(
                ByteArrayInputStream::new,
                exactAvailable(true), closeable(true), resetWithoutMarkThrows(false)
            ));
        }
    }

    @Test
    public void testDetectsRangeViolation() {
        // zero-byte read only for range reads: one chunk covers all data, so plain reads use offset 0
        assertThrows(AssertionFailedError.class, () -> IOTester.testInputStream(
            data -> new FilterInputStream(new ByteArrayInputStream(data)) {
                @Override
                public int read(byte[] b, int off, int len) throws IOException {
                    return off > 0 ? 0 : super.read(b, off, len);
                }
            },
            dataSize(16), chunkSizes(16),
            exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
        ));
    }

    @Test
    public void testDetectsMixedViolations() {
        {
            // negative skip in mixed operations
            assertThrows(AssertionFailedError.class, () -> IOTester.testInputStream(
                data -> new ViolatingInputStream(data, -1, 0),
                exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
            ));
        }
        {
            // skip beyond the request in mixed operations
            assertThrows(AssertionFailedError.class, () -> IOTester.testInputStream(
                data -> new ViolatingInputStream(data, 3, 0),
                exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
            ));
        }
        {
            // negative available in mixed operations
            assertThrows(AssertionFailedError.class, () -> IOTester.testInputStream(
                data -> new ViolatingInputStream(data, 0, -1),
                exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
            ));
        }
        {
            // available beyond the remaining bytes in mixed operations
            assertThrows(AssertionFailedError.class, () -> IOTester.testInputStream(
                data -> new ViolatingInputStream(data, 0, 1000),
                exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
            ));
        }
    }

    @Test
    public void testSuppressesCloseException() {
        AssertionFailedError error = assertThrows(AssertionFailedError.class, () -> IOTester.testInputStream(
            data -> new FilterInputStream(new ByteArrayInputStream(data)) {
                @Override
                public int read() {
                    return 0;
                }

                @Override
                public void close() throws IOException {
                    throw new IOException("close");
                }
            },
            exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
        ));
        assertEquals(1, error.getSuppressed().length);
    }

    @Test
    public void testDetectsMissingExceptions() {
        {
            // a negative length does not throw
            assertSelectiveViolation(1, false, false);
        }
        {
            // a negative offset does not throw
            assertSelectiveViolation(2, false, false);
        }
        {
            // an offset and length beyond the array do not throw
            assertSelectiveViolation(3, false, false);
        }
        {
            // a length beyond the array does not throw
            assertSelectiveViolation(4, false, false);
        }
        {
            // a null array does not throw
            assertSelectiveViolation(5, false, false);
        }
        {
            // a null array with bounds does not throw
            assertSelectiveViolation(6, false, false);
        }
        {
            // reset without a mark does not throw
            assertSelectiveViolation(7, false, true);
        }
        {
            // reading an array after close does not throw
            assertSelectiveViolation(9, true, false);
        }
        {
            // reading an array range after close does not throw
            assertSelectiveViolation(10, true, false);
        }
    }

    private static void assertSelectiveViolation(
        int permissiveCase,
        boolean closeable,
        boolean resetWithoutMarkThrows
    ) {
        assertThrows(AssertionFailedError.class, () -> IOTester.testInputStream(
            data -> new SelectiveInputStream(data, permissiveCase),
            exactAvailable(true), closeable(closeable), resetWithoutMarkThrows(resetWithoutMarkThrows)
        ));
    }

    @Test
    public void testPropagatesCloseException() {
        IOException error = assertThrows(IOException.class, () -> IOTester.testInputStream(
            data -> new FilterInputStream(new ByteArrayInputStream(data)) {
                @Override
                public void close() throws IOException {
                    throw new IOException("close");
                }
            },
            exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
        ));
        assertEquals(0, error.getSuppressed().length);
    }

    /*
     * Makes one call return normally instead of throwing, so the tester's expected-exception lambda is executed:
     * 1 - read(byte[10], 2, -1) returns;
     * 2 - read(byte[10], -2, 1) returns;
     * 3 - read(byte[10], 9, 2) returns;
     * 4 - read(byte[1], 0, 2) returns;
     * 5 - read(null) returns;
     * 6 - read(null, 0, 1) returns;
     * 7 - reset() without a mark returns;
     * 9 - read(byte[]) after close returns;
     * 10 - read(byte[], 0, 1) after close returns.
     * Case 8 (read() after close) is covered by the ByteArrayInputStream scenario.
     * Every other call behaves like a correct stream.
     */
    private static final class SelectiveInputStream extends InputStream {

        private final byte[] data;
        private final int permissiveCase;
        private int position;
        private int mark;
        private boolean closed;

        private SelectiveInputStream(byte[] data, int permissiveCase) {
            this.data = data;
            this.permissiveCase = permissiveCase;
        }

        @Override
        public int read() throws IOException {
            if (closed) {
                if (permissiveCase == 8) {
                    return -1;
                }
                throw new IOException("closed");
            }
            if (position >= data.length) {
                return -1;
            }
            return data[position++] & 0xFF;
        }

        @Override
        public int read(byte[] b) throws IOException {
            if (closed) {
                if (permissiveCase == 9) {
                    return -1;
                }
                throw new IOException("closed");
            }
            if (b == null) {
                if (permissiveCase == 5) {
                    return -1;
                }
                throw new NullPointerException();
            }
            return read(b, 0, b.length);
        }

        @Override
        public int read(byte[] b, int offset, int length) throws IOException {
            if (closed) {
                if (permissiveCase == 10) {
                    return -1;
                }
                throw new IOException("closed");
            }
            if (b == null) {
                if (permissiveCase == 6) {
                    return -1;
                }
                throw new NullPointerException();
            }
            if (offset < 0 || length < 0 || offset + length > b.length) {
                if (permissiveCase == 1 && offset == 2 && length == -1) {
                    return -1;
                }
                if (permissiveCase == 2 && offset == -2 && length == 1) {
                    return -1;
                }
                if (permissiveCase == 3 && offset == 9 && length == 2) {
                    return -1;
                }
                if (permissiveCase == 4 && b.length == 1 && offset == 0 && length == 2) {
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
            System.arraycopy(data, position, b, offset, read);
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
        public int available() {
            return data.length - position;
        }

        @Override
        public boolean markSupported() {
            return permissiveCase != 7;
        }

        @Override
        public void mark(int readLimit) {
            mark = position;
        }

        @Override
        public void reset() throws IOException {
            if (permissiveCase == 7) {
                return;
            }
            position = mark;
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    private static final class ViolatingInputStream extends FilterInputStream {

        private final long invalidSkip;
        private final int invalidAvailable;
        private int readCount;
        private int skipCount;

        private ViolatingInputStream(byte[] data, long invalidSkip, int invalidAvailable) {
            super(new ByteArrayInputStream(data));
            this.invalidSkip = invalidSkip;
            this.invalidAvailable = invalidAvailable;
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

        @Override
        public int available() throws IOException {
            if (skipCount > 0 && readCount >= 2 && invalidAvailable != Integer.MIN_VALUE) {
                return invalidAvailable;
            }
            return super.available();
        }
    }
}
