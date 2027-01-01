package tests.core.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.CharChunk;
import space.sunqian.fj.io.CharReader;
import space.sunqian.fj.io.CharRecorder;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.CharArrayReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.CharBuffer;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CharRecorderTest {

    @Test
    public void testDefaultsAndSwitches() {
        CharReader reader = CharReader.from(new char[]{'a', 'b'});
        CharRecorder recorder = reader.record();
        assertTrue(recorder.recording());
        assertTrue(recorder.readRecording());
        assertFalse(recorder.skipRecording());
        assertEquals(0, recorder.length());
        assertArrayEquals(new char[0], recorder.toCharArray());
        assertEquals("", recorder.toString());
        CharBuffer buffer = recorder.toCharBuffer();
        assertEquals(0, buffer.position());
        assertEquals(0, buffer.limit());

        assertSame(recorder, recorder.recording(false));
        assertFalse(recorder.recording());
        assertTrue(recorder.readRecording());
        assertFalse(recorder.skipRecording());
        assertSame(recorder, recorder.recording(true));
        assertTrue(recorder.recording());

        assertSame(recorder, recorder.readRecording(false));
        assertFalse(recorder.readRecording());
        assertSame(recorder, recorder.readRecording(true));
        assertTrue(recorder.readRecording());

        assertSame(recorder, recorder.skipRecording(true));
        assertTrue(recorder.skipRecording());
        assertSame(recorder, recorder.skipRecording(false));
        assertFalse(recorder.skipRecording());
    }

    @ParameterizedTest
    @MethodSource("readSources")
    public void testRecordRead(Function<char[], CharReader> source) {
        char[] data = {'a', 'b', 'c', 'd', 'e'};
        CharReader reader = source.apply(data);
        CharRecorder recorder = reader.record();

        assertFalse(reader.read(0).end());
        assertArrayEquals(new char[0], recorder.toCharArray());

        CharChunk first = reader.read(2);
        assertArrayEquals(new char[]{'a', 'b'}, BufferKit.copyContent(first.data()));
        assertEquals(2, recorder.length());
        assertArrayEquals(new char[]{'a', 'b'}, recorder.toCharArray());
        assertEquals("ab", recorder.toString());
        CharBuffer buffer = recorder.toCharBuffer();
        assertEquals(0, buffer.position());
        assertEquals(2, buffer.limit());
        assertArrayEquals(new char[]{'a', 'b'}, BufferKit.copyContent(buffer));

        reader.read(3);
        assertEquals(5, recorder.length());
        assertArrayEquals(data, recorder.toCharArray());
        assertEquals("abcde", recorder.toString());

        assertTrue(reader.read(1).end());
        assertArrayEquals(data, recorder.toCharArray());
    }

    @ParameterizedTest
    @MethodSource("readSources")
    public void testRecordReadAll(Function<char[], CharReader> source) {
        char[] data = {'a', 'b', 'c', 'd'};
        CharReader reader = source.apply(data);
        CharRecorder recorder = reader.record();

        CharBuffer all = reader.readAll();
        assertNotNull(all);
        assertArrayEquals(data, BufferKit.copyContent(all));
        assertArrayEquals(data, recorder.toCharArray());

        assertNull(reader.readAll());
        assertArrayEquals(data, recorder.toCharArray());
    }

    @ParameterizedTest
    @MethodSource("readSources")
    public void testRecordThroughReader(Function<char[], CharReader> source) throws Exception {
        char[] data = {'a', 'b', 'c'};
        CharReader reader = source.apply(data);
        CharRecorder recorder = reader.record();
        Reader asReader = reader.asReader();

        assertEquals('a', asReader.read());
        assertArrayEquals(new char[]{'a'}, recorder.toCharArray());
        asReader.close();
        assertTrue(reader.recorders().isEmpty());
    }

    @ParameterizedTest
    @MethodSource("readSources")
    public void testRecordReadAvailable(Function<char[], CharReader> source) {
        char[] data = {'a', 'b', 'c', 'd'};
        CharReader reader = source.apply(data);
        CharRecorder recorder = reader.record();

        CharChunk first = reader.readAvailable(2);
        assertEquals(2, first.data().remaining());
        assertArrayEquals(new char[]{'a', 'b'}, recorder.toCharArray());

        CharChunk rest = reader.readAvailable();
        assertEquals(2, rest.data().remaining());
        assertArrayEquals(data, recorder.toCharArray());

        reader.readAvailable();
        assertArrayEquals(data, recorder.toCharArray());
    }

    @Test
    public void testRecordedDataIsIndependentCopy() {
        char[] data = {'a', 'b', 'c'};
        CharReader reader = CharReader.from(data);
        CharRecorder recorder = reader.record();

        CharChunk chunk = reader.read(2);
        data[0] = 'z';
        chunk.data().put(0, 'y');
        assertArrayEquals(new char[]{'a', 'b'}, recorder.toCharArray());

        char[] copy = recorder.toCharArray();
        copy[0] = 'x';
        assertArrayEquals(new char[]{'a', 'b'}, recorder.toCharArray());
        assertEquals("ab", recorder.toString());

        CharBuffer buffer = recorder.toCharBuffer();
        buffer.put(0, 'w');
        assertArrayEquals(new char[]{'a', 'b'}, recorder.toCharArray());
    }

    @Test
    public void testRecordReadTo() {
        char[] data = {'a', 'b', 'c', 'd', 'e'};
        CharReader reader = CharReader.from(data);
        CharRecorder recorder = reader.record();
        StringBuilder out = new StringBuilder();

        assertEquals(3, reader.readTo(out, 3));
        assertArrayEquals(new char[]{'a', 'b', 'c'}, recorder.toCharArray());
        assertEquals(2, reader.readTo(out));
        assertArrayEquals(data, recorder.toCharArray());
        assertEquals(-1, reader.readTo(out));
        assertArrayEquals(data, recorder.toCharArray());
    }

    @Test
    public void testRecordAvailableTo() {
        char[] data = {'a', 'b', 'c', 'd', 'e'};
        CharReader reader = CharReader.from(data);
        CharRecorder recorder = reader.record();
        char[] dst = new char[5];

        assertEquals(3, reader.availableTo(dst, 0, 3));
        assertArrayEquals(new char[]{'a', 'b', 'c'}, recorder.toCharArray());
        assertEquals(2, reader.availableTo(dst, 3, 2));
        assertArrayEquals(data, recorder.toCharArray());
    }

    @Test
    public void testReadSwitches() {
        char[] data = {'a', 'b', 'c', 'd', 'e', 'f'};
        CharReader reader = CharReader.from(data);
        CharRecorder recorder = reader.record();

        reader.read(1);
        recorder.readRecording(false);
        reader.read(1);
        recorder.readRecording(true);
        reader.read(1);
        recorder.recording(false);
        reader.read(1);
        recorder.recording(true);
        reader.read(1);

        assertArrayEquals(new char[]{'a', 'c', 'e'}, recorder.toCharArray());
    }

    @Test
    public void testSkipSwitches() {
        char[] data = {'a', 'b', 'c', 'd'};
        CharReader reader = CharReader.from(data);
        CharRecorder recorder = reader.record().skipRecording(true);

        assertEquals(1, reader.skip(1));
        recorder.recording(false);
        assertEquals(1, reader.skip(1));
        recorder.recording(true);
        assertEquals(1, reader.skip(1));

        assertArrayEquals(new char[]{'a', 'c'}, recorder.toCharArray());
    }

    @ParameterizedTest
    @MethodSource("readSources")
    public void testRecordSkip(Function<char[], CharReader> source) {
        char[] data = {'a', 'b', 'c', 'd', 'e'};
        CharReader reader = source.apply(data);
        CharRecorder recorder = reader.record().skipRecording(true);

        assertEquals(2, reader.skip(2));
        assertArrayEquals(new char[]{'a', 'b'}, recorder.toCharArray());
        reader.read(3);
        assertArrayEquals(data, recorder.toCharArray());
    }

    @Test
    public void testSkipDoesNotRecordByDefault() {
        char[] data = {'a', 'b', 'c', 'd'};
        CharReader reader = CharReader.from(data);
        CharRecorder recorder = reader.record();

        assertEquals(2, reader.skip(2));
        assertArrayEquals(new char[0], recorder.toCharArray());
        reader.read(1);
        assertArrayEquals(new char[]{'c'}, recorder.toCharArray());
    }

    @Test
    public void testSkipDoesNotNotifyReadOnlyRecorder() {
        char[] data = {'a', 'b', 'c', 'd'};
        CharReader reader = CharReader.from(data);
        CharRecorder skipRecorder = reader.record().skipRecording(true);
        CharRecorder readRecorder = reader.record();

        assertEquals(2, reader.skip(2));
        assertArrayEquals(new char[]{'a', 'b'}, skipRecorder.toCharArray());
        assertArrayEquals(new char[0], readRecorder.toCharArray());

        reader.read(1);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, skipRecorder.toCharArray());
        assertArrayEquals(new char[]{'c'}, readRecorder.toCharArray());
    }

    @Test
    public void testInactiveRecordersDoNotRecord() {
        char[] data = {'a', 'b', 'c', 'd', 'e'};
        CharReader reader = CharReader.from(data);
        CharRecorder activeSkipRecorder = reader.record().skipRecording(true);
        CharRecorder pausedRecorder = reader.record().skipRecording(true).recording(false);
        CharRecorder readDisabledRecorder = reader.record().readRecording(false);

        reader.read(1);
        reader.skip(2);

        assertArrayEquals(new char[]{'a', 'b', 'c'}, activeSkipRecorder.toCharArray());
        assertArrayEquals(new char[0], pausedRecorder.toCharArray());
        assertArrayEquals(new char[0], readDisabledRecorder.toCharArray());
    }

    @Test
    public void testRecordSkipLongAndAtEnd() {
        char[] data = new char[IOKit.bufferSize() + 10];
        for (int i = 0; i < data.length; i++) {
            data[i] = (char) i;
        }
        CharReader reader = CharReader.from(data);
        CharRecorder recorder = reader.record().skipRecording(true);

        assertEquals(data.length, reader.skip(data.length));
        assertArrayEquals(data, recorder.toCharArray());
        assertEquals(0, reader.skip(1));
        assertArrayEquals(data, recorder.toCharArray());

        char[] small = {'a', 'b'};
        CharReader smallReader = CharReader.from(small);
        CharRecorder smallRecorder = smallReader.record().skipRecording(true);
        assertEquals(2, smallReader.skip(10));
        assertArrayEquals(small, smallRecorder.toCharArray());
    }

    @Test
    public void testRecordersList() {
        CharReader reader = CharReader.from(new char[]{'a', 'b', 'c'});
        assertTrue(reader.recorders().isEmpty());
        CharRecorder first = reader.record();
        CharRecorder second = reader.record();
        List<CharRecorder> recorders = reader.recorders();
        assertEquals(Arrays.asList(first, second), recorders);
        assertThrows(UnsupportedOperationException.class, () -> recorders.add(first));

        first.close();
        assertEquals(Collections.singletonList(second), reader.recorders());
        assertEquals(Arrays.asList(first, second), recorders);
    }

    @Test
    public void testRecorderCloseDetaches() {
        CharReader reader = CharReader.from(new char[]{'a', 'b', 'c'});
        CharRecorder first = reader.record();
        CharRecorder second = reader.record();
        first.close();
        reader.read(1);

        assertArrayEquals(new char[0], first.toCharArray());
        assertArrayEquals(new char[]{'a'}, second.toCharArray());
        assertEquals(Collections.singletonList(second), reader.recorders());
        first.close();
    }

    @Test
    public void testReaderCloseClosesRecorders() {
        CharReader reader = CharReader.from(new char[]{'a', 'b', 'c'});
        CharRecorder first = reader.record();
        CharRecorder second = reader.record();
        reader.read(1);

        reader.close();
        assertTrue(reader.recorders().isEmpty());
        assertArrayEquals(new char[]{'a'}, first.toCharArray());
        assertArrayEquals(new char[]{'a'}, second.toCharArray());
        first.close();
        second.close();
    }

    @Test
    public void testReaderCloseClosesRecordersEvenOnError() {
        CharReader reader = CharReader.from(new Reader() {

            @Override
            public int read(char[] cbuf, int off, int len) {
                return -1;
            }

            @Override
            public void close() throws IOException {
                throw new IOException();
            }
        });
        CharRecorder recorder = reader.record();
        assertThrows(IORuntimeException.class, reader::close);
        assertTrue(reader.recorders().isEmpty());
        recorder.close();
        assertArrayEquals(new char[0], recorder.toCharArray());
    }

    @Test
    public void testLimitedReaderRecordsThroughUnderlyingReader() {
        char[] data = {'a', 'b', 'c', 'd'};
        CharReader source = CharReader.from(data);
        CharRecorder sourceRecorder = source.record();
        CharReader limited = source.limited(2);
        CharRecorder limitedRecorder = limited.record();

        limited.read(2);
        assertArrayEquals(new char[]{'a', 'b'}, sourceRecorder.toCharArray());
        assertArrayEquals(new char[]{'a', 'b'}, limitedRecorder.toCharArray());
        assertTrue(limited.read(1).end());
        assertArrayEquals(new char[]{'a', 'b'}, limitedRecorder.toCharArray());
    }

    private static Stream<Function<char[], CharReader>> readSources() {
        return Stream.of(
            data -> CharReader.from(data),
            data -> CharReader.from(new String(data)),
            data -> CharReader.from(CharBuffer.wrap(data)),
            data -> CharReader.from(new CharArrayReader(data)),
            data -> CharReader.from(data).limited(data.length)
        );
    }
}
