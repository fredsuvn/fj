package tests.internal.test.io.tester;

import internal.test.io.tester.InputStreamTester;
import internal.test.io.tester.OutputStreamTester;
import internal.test.io.tester.ReaderTester;
import internal.test.io.tester.WriterTester;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.util.concurrent.atomic.AtomicReference;

public class StreamTesterTest {

    @Test
    public void testInputStreamTester() throws Exception {
        {
            // exact available, not closeable, reset without mark does not throw
            new InputStreamTester(ByteArrayInputStream::new, true, false, false).testAll();
        }
        {
            // inexact available, closeable, reset without mark throws
            new InputStreamTester(StrictInputStream::new).testAll();
        }
        {
            // inexact available, not closeable, reset without mark does not throw
            new InputStreamTester(LenientInputStream::new, false, false, false).testAll();
        }
    }

    @Test
    public void testOutputStreamTester() throws Exception {
        {
            // not closeable
            AtomicReference<ByteArrayOutputStream> out = new AtomicReference<>();
            new OutputStreamTester(
                () -> {
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    out.set(stream);
                    return stream;
                },
                () -> out.get().toByteArray(),
                false
            ).testAll();
        }
        {
            // closeable
            AtomicReference<StrictOutputStream> out = new AtomicReference<>();
            new OutputStreamTester(
                () -> {
                    StrictOutputStream stream = new StrictOutputStream();
                    out.set(stream);
                    return stream;
                },
                () -> out.get().toByteArray()
            ).testAll();
        }
    }

    @Test
    public void testReaderTester() throws Exception {
        {
            // not exact ready, closeable, reset without mark does not throw
            new ReaderTester(data -> new StringReader(new String(data)), false, true, false).testAll();
        }
        {
            // exact ready, closeable, reset without mark throws
            new ReaderTester(StrictReader::new).testAll();
        }
        {
            // exact ready, not closeable, reset without mark does not throw
            new ReaderTester(LenientReader::new, true, false, false).testAll();
        }
    }

    @Test
    public void testWriterTester() throws Exception {
        {
            // not closeable
            AtomicReference<StringWriter> out = new AtomicReference<>();
            new WriterTester(
                () -> {
                    StringWriter writer = new StringWriter();
                    out.set(writer);
                    return writer;
                },
                () -> out.get().toString(),
                false
            ).testAll();
        }
        {
            // closeable
            AtomicReference<StrictWriter> out = new AtomicReference<>();
            new WriterTester(
                () -> {
                    StrictWriter writer = new StrictWriter();
                    out.set(writer);
                    return writer;
                },
                () -> out.get().toString()
            ).testAll();
        }
    }

    private static class StrictInputStream extends InputStream {

        private final ByteArrayInputStream delegate;
        private boolean closed;

        private StrictInputStream(byte[] data) {
            this.delegate = new ByteArrayInputStream(data);
        }

        @Override
        public int read() throws IOException {
            ensureOpen();
            return delegate.read();
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            ensureOpen();
            return delegate.read(b, off, len);
        }

        @Override
        public long skip(long n) throws IOException {
            ensureOpen();
            return delegate.skip(n);
        }

        @Override
        public int available() throws IOException {
            ensureOpen();
            return 0;
        }

        @Override
        public void close() {
            closed = true;
        }

        private void ensureOpen() throws IOException {
            if (closed) {
                throw new IOException("closed");
            }
        }
    }

    private static class LenientInputStream extends InputStream {

        private final ByteArrayInputStream delegate;

        private LenientInputStream(byte[] data) {
            this.delegate = new ByteArrayInputStream(data);
        }

        @Override
        public int read() {
            return delegate.read();
        }

        @Override
        public int read(byte[] b, int off, int len) {
            return delegate.read(b, off, len);
        }

        @Override
        public long skip(long n) {
            return delegate.skip(n);
        }

        @Override
        public int available() {
            return 0;
        }

        @Override
        public boolean markSupported() {
            return false;
        }

        @Override
        public void reset() {
        }

        @Override
        public void close() {
        }
    }

    private static class StrictOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean closed;

        @Override
        public void write(int b) throws IOException {
            ensureOpen();
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            ensureOpen();
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            ensureOpen();
            delegate.flush();
        }

        @Override
        public void close() {
            closed = true;
        }

        private byte[] toByteArray() {
            return delegate.toByteArray();
        }

        private void ensureOpen() throws IOException {
            if (closed) {
                throw new IOException("closed");
            }
        }
    }

    private static class StrictReader extends Reader {

        private final char[] data;
        private int position;
        private boolean closed;

        private StrictReader(char[] data) {
            this.data = data;
        }

        @Override
        public int read(char[] cbuf, int off, int len) throws IOException {
            ensureOpen();
            if (position >= data.length) {
                return -1;
            }
            int count = Math.min(len, data.length - position);
            System.arraycopy(data, position, cbuf, off, count);
            position += count;
            return count;
        }

        @Override
        public int read() throws IOException {
            ensureOpen();
            if (position >= data.length) {
                return -1;
            }
            return data[position++];
        }

        @Override
        public long skip(long n) throws IOException {
            ensureOpen();
            if (n <= 0) {
                return 0;
            }
            int count = (int) Math.min(n, data.length - position);
            position += count;
            return count;
        }

        @Override
        public boolean ready() throws IOException {
            ensureOpen();
            return position < data.length;
        }

        @Override
        public void close() {
            closed = true;
        }

        private void ensureOpen() throws IOException {
            if (closed) {
                throw new IOException("closed");
            }
        }
    }

    private static class LenientReader extends Reader {

        private final char[] data;
        private int position;

        private LenientReader(char[] data) {
            this.data = data;
        }

        @Override
        public int read(char[] cbuf, int off, int len) {
            if (position >= data.length) {
                return -1;
            }
            int count = Math.min(len, data.length - position);
            System.arraycopy(data, position, cbuf, off, count);
            position += count;
            return count;
        }

        @Override
        public int read() {
            if (position >= data.length) {
                return -1;
            }
            return data[position++];
        }

        @Override
        public long skip(long n) {
            if (n <= 0) {
                return 0;
            }
            int count = (int) Math.min(n, data.length - position);
            position += count;
            return count;
        }

        @Override
        public boolean ready() {
            return position < data.length;
        }

        @Override
        public boolean markSupported() {
            return false;
        }

        @Override
        public void reset() {
        }

        @Override
        public void close() {
        }
    }

    private static class StrictWriter extends Writer {

        private final StringWriter delegate = new StringWriter();
        private boolean closed;

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            ensureOpen();
            delegate.write(cbuf, off, len);
        }

        @Override
        public void write(int c) throws IOException {
            ensureOpen();
            delegate.write(c);
        }

        @Override
        public void write(String str, int off, int len) throws IOException {
            ensureOpen();
            delegate.write(str, off, len);
        }

        @Override
        public void flush() throws IOException {
            ensureOpen();
            delegate.flush();
        }

        @Override
        public void close() {
            closed = true;
        }

        @Override
        public String toString() {
            return delegate.toString();
        }

        private void ensureOpen() throws IOException {
            if (closed) {
                throw new IOException("closed");
            }
        }
    }
}
