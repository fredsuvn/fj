package tests.internal.test.io.tester;

import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedWriter;
import internal.test.io.tester.IOTester;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import java.io.CharArrayWriter;
import java.io.FilterWriter;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.concurrent.atomic.AtomicReference;

import static internal.test.io.tester.IOTester.closeable;
import static internal.test.io.tester.IOTester.dataSize;
import static internal.test.io.tester.IOTester.nullStringWriteThrows;
import static internal.test.io.tester.IOTester.offsets;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class IOTesterWriterTest {

    @Test
    public void testAll() throws Exception {
        {
            // StringWriter: not closeable, writes a null string as "null"
            AtomicReference<StringWriter> reference = new AtomicReference<>();
            IOTester.testWriter(
                () -> {
                    StringWriter writer = new StringWriter();
                    reference.set(writer);
                    return writer;
                },
                () -> reference.get().toString(),
                closeable(false), nullStringWriteThrows(false)
            );
        }
        {
            // scripted writer: closeable, null string throws
            AtomicReference<ScriptedWriter> reference = new AtomicReference<>();
            IOTester.testWriter(
                () -> {
                    ScriptedWriter writer = new ScriptedWriter().nextOp(ScriptedOp.closeable());
                    reference.set(writer);
                    return writer;
                },
                () -> reference.get().toString(),
                closeable(true), nullStringWriteThrows(true)
            );
        }
        {
            // CharArrayWriter: not closeable, null string throws
            AtomicReference<CharArrayWriter> reference = new AtomicReference<>();
            IOTester.testWriter(
                () -> {
                    CharArrayWriter writer = new CharArrayWriter();
                    reference.set(writer);
                    return writer;
                },
                () -> reference.get().toString(),
                closeable(false), nullStringWriteThrows(true)
            );
        }
        {
            // small data and an offset larger than the data
            AtomicReference<StringWriter> reference = new AtomicReference<>();
            IOTester.testWriter(
                () -> {
                    StringWriter writer = new StringWriter();
                    reference.set(writer);
                    return writer;
                },
                () -> reference.get().toString(),
                dataSize(1), offsets(7), closeable(false)
            );
        }
    }

    @Test
    public void testDetectsViolations() {
        {
            // written characters are lost
            assertThrows(AssertionFailedError.class, () -> IOTester.testWriter(
                () -> new Writer() {
                    @Override
                    public void write(char[] cbuf, int off, int len) {
                    }

                    @Override
                    public void flush() {
                    }

                    @Override
                    public void close() {
                    }
                },
                () -> "",
                closeable(false)
            ));
        }
        {
            // close does not reject later writes
            AtomicReference<StringWriter> reference = new AtomicReference<>();
            assertThrows(AssertionFailedError.class, () -> IOTester.testWriter(
                () -> {
                    StringWriter writer = new StringWriter();
                    reference.set(writer);
                    return writer;
                },
                () -> reference.get().toString(),
                closeable(true)
            ));
        }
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
            // a length beyond the array does not throw
            assertSelectiveViolation(3, false, false);
        }
        {
            // a null array does not throw
            assertSelectiveViolation(4, false, false);
        }
        {
            // a null string does not throw
            assertSelectiveViolation(5, false, true);
        }
        {
            // writing a string after close does not throw
            assertSelectiveViolation(7, true, true);
        }
        {
            // writing an array after close does not throw
            assertSelectiveViolation(8, true, true);
        }
        {
            // writing an array range after close does not throw
            assertSelectiveViolation(9, true, true);
        }
    }

    @Test
    public void testPropagatesCloseException() {
        AtomicReference<StringWriter> reference = new AtomicReference<>();
        IOException error = assertThrows(IOException.class, () -> IOTester.testWriter(
            () -> {
                StringWriter writer = new StringWriter();
                reference.set(writer);
                return new FilterWriter(writer) {
                    @Override
                    public void close() throws IOException {
                        throw new IOException("close");
                    }
                };
            },
            () -> reference.get().toString(),
            closeable(false)
        ));
        assertEquals(0, error.getSuppressed().length);
    }

    @Test
    public void testSuppressesCloseException() {
        IOException error = assertThrows(IOException.class, () -> IOTester.testWriter(
            () -> new Writer() {
                @Override
                public void write(char[] cbuf, int off, int len) throws IOException {
                    throw new IOException("write");
                }

                @Override
                public void flush() {
                }

                @Override
                public void close() throws IOException {
                    throw new IOException("close");
                }
            },
            () -> "",
            closeable(false)
        ));
        assertEquals(1, error.getSuppressed().length);
    }

    private static void assertSelectiveViolation(
        int permissiveCase,
        boolean closeable,
        boolean nullStringWriteThrows
    ) {
        AtomicReference<SelectiveWriter> reference = new AtomicReference<>();
        assertThrows(AssertionFailedError.class, () -> IOTester.testWriter(
            () -> {
                SelectiveWriter writer = new SelectiveWriter(permissiveCase);
                reference.set(writer);
                return writer;
            },
            () -> reference.get().content(),
            closeable(closeable), nullStringWriteThrows(nullStringWriteThrows)
        ));
    }

    /*
     * Makes one call return normally instead of throwing, so the tester's expected-exception lambda is executed:
     * 1 - write(char[10], 2, -1) returns;
     * 2 - write(char[10], -2, 1) returns;
     * 3 - write(char[1], 0, 2) returns;
     * 4 - write((char[]) null) returns;
     * 5 - write((String) null) returns;
     * 7 - write(String) after close returns;
     * 8 - write(char[]) after close returns;
     * 9 - write(char[], 0, 1) after close returns.
     * Case 6 (write(int) after close) is covered by the StringWriter scenario.
     * Every other call behaves like a correct writer.
     */
    private static final class SelectiveWriter extends Writer {

        private final StringBuilder content = new StringBuilder();
        private final int permissiveCase;
        private boolean closed;

        private SelectiveWriter(int permissiveCase) {
            this.permissiveCase = permissiveCase;
        }

        @Override
        public void write(int value) throws IOException {
            if (closed) {
                throw new IOException("closed");
            }
            content.append((char) value);
        }

        @Override
        public void write(char[] cbuf) throws IOException {
            if (closed) {
                if (permissiveCase == 8) {
                    return;
                }
                throw new IOException("closed");
            }
            if (cbuf == null) {
                if (permissiveCase == 4) {
                    return;
                }
                throw new NullPointerException();
            }
            content.append(cbuf);
        }

        @Override
        public void write(char[] cbuf, int offset, int length) throws IOException {
            if (closed) {
                if (permissiveCase == 9) {
                    return;
                }
                throw new IOException("closed");
            }
            if (cbuf == null) {
                throw new NullPointerException();
            }
            if (offset < 0 || length < 0 || offset + length > cbuf.length) {
                if (permissiveCase == 1 && offset == 2 && length == -1) {
                    return;
                }
                if (permissiveCase == 2 && offset == -2 && length == 1) {
                    return;
                }
                if (permissiveCase == 3 && cbuf.length == 1 && offset == 0 && length == 2) {
                    return;
                }
                throw new IndexOutOfBoundsException();
            }
            content.append(cbuf, offset, length);
        }

        @Override
        public void write(String string) throws IOException {
            if (closed) {
                if (permissiveCase == 7) {
                    return;
                }
                throw new IOException("closed");
            }
            if (string == null) {
                if (permissiveCase == 5) {
                    return;
                }
                throw new NullPointerException();
            }
            content.append(string);
        }

        @Override
        public void write(String string, int offset, int length) throws IOException {
            if (closed) {
                throw new IOException("closed");
            }
            if (string == null) {
                throw new NullPointerException();
            }
            if (offset < 0 || length < 0 || offset + length > string.length()) {
                throw new IndexOutOfBoundsException();
            }
            content.append(string, offset, offset + length);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
            closed = true;
        }

        private String content() {
            return content.toString();
        }
    }
}
