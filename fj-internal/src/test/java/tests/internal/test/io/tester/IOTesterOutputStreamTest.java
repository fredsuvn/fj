package tests.internal.test.io.tester;

import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedOutputStream;
import internal.test.io.tester.IOTester;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.io.ByteArrayOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.concurrent.atomic.AtomicReference;

import static internal.test.io.tester.IOTester.closeable;
import static internal.test.io.tester.IOTester.dataSize;
import static internal.test.io.tester.IOTester.offsets;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class IOTesterOutputStreamTest {

    @Test
    public void testAll() throws Exception {
        {
            // ByteArrayOutputStream: not closeable
            AtomicReference<ByteArrayOutputStream> reference = new AtomicReference<>();
            IOTester.testOutputStream(
                () -> {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    reference.set(out);
                    return out;
                },
                () -> reference.get().toByteArray(),
                closeable(false)
            );
        }
        {
            // scripted stream: closeable
            AtomicReference<ScriptedOutputStream> reference = new AtomicReference<>();
            IOTester.testOutputStream(
                () -> {
                    ScriptedOutputStream out = new ScriptedOutputStream().nextOp(ScriptedOp.closeable());
                    reference.set(out);
                    return out;
                },
                () -> reference.get().toByteArray(),
                closeable(true)
            );
        }
        {
            // small data and an offset larger than the data
            AtomicReference<ByteArrayOutputStream> reference = new AtomicReference<>();
            IOTester.testOutputStream(
                () -> {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    reference.set(out);
                    return out;
                },
                () -> reference.get().toByteArray(),
                dataSize(1), offsets(7), closeable(false)
            );
        }
    }

    @Test
    public void testDetectsViolations() {
        {
            // written bytes are lost
            assertThrows(AssertionFailedError.class, () -> IOTester.testOutputStream(
                () -> new OutputStream() {
                    @Override
                    public void write(int b) {
                    }
                },
                () -> new byte[0],
                closeable(false)
            ));
        }
        {
            // close does not reject later writes
            AtomicReference<ByteArrayOutputStream> reference = new AtomicReference<>();
            assertThrows(AssertionFailedError.class, () -> IOTester.testOutputStream(
                () -> {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    reference.set(out);
                    return out;
                },
                () -> reference.get().toByteArray(),
                closeable(true)
            ));
        }
    }

    @Test
    public void testDetectsMissingExceptions() {
        {
            // a permissive stream accepts every invalid argument
            AtomicReference<PermissiveOutputStream> reference = new AtomicReference<>();
            assertThrows(AssertionFailedError.class, () -> IOTester.testOutputStream(
                () -> {
                    PermissiveOutputStream out = new PermissiveOutputStream();
                    reference.set(out);
                    return out;
                },
                () -> reference.get().toByteArray(),
                closeable(false)
            ));
        }
        {
            // invalid bounds are rejected, but a null array is accepted
            AtomicReference<NullPermissiveOutputStream> reference = new AtomicReference<>();
            assertThrows(AssertionFailedError.class, () -> IOTester.testOutputStream(
                () -> {
                    NullPermissiveOutputStream out = new NullPermissiveOutputStream();
                    reference.set(out);
                    return out;
                },
                () -> reference.get().toByteArray(),
                closeable(false)
            ));
        }
        {
            // a negative offset is accepted
            assertSelectiveViolation(2, false);
        }
        {
            // a length beyond the array is accepted
            assertSelectiveViolation(3, false);
        }
        {
            // a null array with bounds is accepted
            assertSelectiveViolation(5, false);
        }
        {
            // writing an array after close does not throw
            assertSelectiveViolation(6, true);
        }
        {
            // writing an array range after close does not throw
            assertSelectiveViolation(7, true);
        }
    }

    private static void assertSelectiveViolation(int permissiveCase, boolean closeable) {
        AtomicReference<SelectiveOutputStream> reference = new AtomicReference<>();
        assertThrows(AssertionFailedError.class, () -> IOTester.testOutputStream(
            () -> {
                SelectiveOutputStream out = new SelectiveOutputStream(permissiveCase);
                reference.set(out);
                return out;
            },
            () -> reference.get().toByteArray(),
            closeable(closeable)
        ));
    }

    @Test
    public void testPropagatesCloseException() {
        AtomicReference<ByteArrayOutputStream> reference = new AtomicReference<>();
        IOException error = assertThrows(IOException.class, () -> IOTester.testOutputStream(
            () -> {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                reference.set(out);
                return new FilterOutputStream(out) {
                    @Override
                    public void close() throws IOException {
                        throw new IOException("close");
                    }
                };
            },
            () -> reference.get().toByteArray(),
            closeable(false)
        ));
        assertEquals(0, error.getSuppressed().length);
    }

    @Test
    public void testSuppressesCloseException() {
        IOException error = assertThrows(IOException.class, () -> IOTester.testOutputStream(
            () -> new OutputStream() {
                @Override
                public void write(int b) throws IOException {
                    throw new IOException("write");
                }

                @Override
                public void close() throws IOException {
                    throw new IOException("close");
                }
            },
            () -> new byte[0],
            closeable(false)
        ));
        assertEquals(1, error.getSuppressed().length);
    }

    /*
     * Makes one invalid call return normally instead of throwing, so the tester's expected-exception lambda is
     * fully executed:
     * 2 - write(byte[10], -2, 1) returns;
     * 3 - write(byte[1], 0, 2) returns;
     * 5 - write(null, 0, 1) returns;
     * 6 - write(byte[]) after close returns;
     * 7 - write(byte[], 0, 1) after close returns.
     * Every other call behaves like a correct stream.
     */
    private static final class SelectiveOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private final int permissiveCase;
        private boolean closed;

        private SelectiveOutputStream(int permissiveCase) {
            this.permissiveCase = permissiveCase;
        }

        @Override
        public void write(int b) throws IOException {
            if (closed) {
                throw new IOException("closed");
            }
            delegate.write(b);
        }

        @Override
        public void write(byte[] b) throws IOException {
            if (closed) {
                if (permissiveCase == 6) {
                    // accept the write after close that the tester expects to be rejected
                    delegate.write(b, 0, b.length);
                    return;
                }
                throw new IOException("closed");
            }
            if (b == null) {
                throw new NullPointerException();
            }
            delegate.write(b, 0, b.length);
        }

        @Override
        public void write(byte[] b, int offset, int length) throws IOException {
            if (closed) {
                if (permissiveCase == 7) {
                    // accept the range write after close that the tester expects to be rejected
                    delegate.write(b, offset, length);
                    return;
                }
                throw new IOException("closed");
            }
            if (b == null) {
                if (permissiveCase == 5) {
                    // accept the null range write that the tester expects to be rejected
                    return;
                }
                throw new NullPointerException();
            }
            if (offset < 0 || length < 0 || offset + length > b.length) {
                if (permissiveCase == 2 && offset == -2 && length == 1) {
                    // accept the negative offset that the tester expects to be rejected
                    return;
                }
                if (permissiveCase == 3 && b.length == 1 && offset == 0 && length == 2) {
                    // accept the excessive length that the tester expects to be rejected
                    return;
                }
                throw new IndexOutOfBoundsException();
            }
            delegate.write(b, offset, length);
        }

        @Override
        public void close() {
            closed = true;
        }

        private byte[] toByteArray() {
            return delegate.toByteArray();
        }
    }

    private static final class NullPermissiveOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        @Override
        public void write(int b) {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b) {
            if (b != null) {
                delegate.write(b, 0, b.length);
            }
        }

        @Override
        public void write(byte[] b, int offset, int length) {
            if (offset < 0 || length < 0 || offset + length > b.length) {
                throw new IndexOutOfBoundsException();
            }
            delegate.write(b, offset, length);
        }

        private byte[] toByteArray() {
            return delegate.toByteArray();
        }
    }

    private static final class PermissiveOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        @Override
        public void write(int b) {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b) {
            if (b != null) {
                delegate.write(b, 0, b.length);
            }
        }

        @Override
        public void write(byte[] b, int offset, int length) {
            if (b != null && offset >= 0 && length >= 0 && offset + length <= b.length) {
                delegate.write(b, offset, length);
            }
        }

        private byte[] toByteArray() {
            return delegate.toByteArray();
        }
    }
}
