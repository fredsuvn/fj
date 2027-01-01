package tests.core.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.ByteChunk;
import space.sunqian.fj.io.ByteReader;
import space.sunqian.fj.io.ByteRecorder;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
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

public class ByteRecorderTest {

    @Test
    public void testDefaultsAndSwitches() {
        ByteReader reader = ByteReader.from(new byte[]{1, 2});
        ByteRecorder recorder = reader.record();
        assertTrue(recorder.recording());
        assertTrue(recorder.readRecording());
        assertFalse(recorder.skipRecording());
        assertEquals(0, recorder.length());
        assertArrayEquals(new byte[0], recorder.toByteArray());
        ByteBuffer buffer = recorder.toByteBuffer();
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
    public void testRecordRead(Function<byte[], ByteReader> source) {
        byte[] data = {1, 2, 3, 4, 5};
        ByteReader reader = source.apply(data);
        ByteRecorder recorder = reader.record();

        assertFalse(reader.read(0).end());
        assertArrayEquals(new byte[0], recorder.toByteArray());

        ByteChunk first = reader.read(2);
        assertArrayEquals(new byte[]{1, 2}, BufferKit.copyContent(first.data()));
        assertEquals(2, recorder.length());
        assertArrayEquals(new byte[]{1, 2}, recorder.toByteArray());
        ByteBuffer buffer = recorder.toByteBuffer();
        assertEquals(0, buffer.position());
        assertEquals(2, buffer.limit());
        assertArrayEquals(new byte[]{1, 2}, BufferKit.copyContent(buffer));

        reader.read(3);
        assertEquals(5, recorder.length());
        assertArrayEquals(data, recorder.toByteArray());

        assertTrue(reader.read(1).end());
        assertArrayEquals(data, recorder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("readSources")
    public void testRecordReadAll(Function<byte[], ByteReader> source) {
        byte[] data = {1, 2, 3, 4};
        ByteReader reader = source.apply(data);
        ByteRecorder recorder = reader.record();

        ByteBuffer all = reader.readAll();
        assertNotNull(all);
        assertArrayEquals(data, BufferKit.copyContent(all));
        assertArrayEquals(data, recorder.toByteArray());

        assertNull(reader.readAll());
        assertArrayEquals(data, recorder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("readSources")
    public void testRecordThroughInputStream(Function<byte[], ByteReader> source) throws Exception {
        byte[] data = {1, 2, 3};
        ByteReader reader = source.apply(data);
        ByteRecorder recorder = reader.record();
        InputStream in = reader.asInputStream();

        assertEquals(1, in.read());
        assertArrayEquals(new byte[]{1}, recorder.toByteArray());
        in.close();
        assertTrue(reader.recorders().isEmpty());
    }

    @ParameterizedTest
    @MethodSource("readSources")
    public void testRecordReadAvailable(Function<byte[], ByteReader> source) {
        byte[] data = {1, 2, 3, 4};
        ByteReader reader = source.apply(data);
        ByteRecorder recorder = reader.record();

        ByteChunk first = reader.readAvailable(2);
        assertEquals(2, first.data().remaining());
        assertArrayEquals(new byte[]{1, 2}, recorder.toByteArray());

        ByteChunk rest = reader.readAvailable();
        assertEquals(2, rest.data().remaining());
        assertArrayEquals(data, recorder.toByteArray());

        reader.readAvailable();
        assertArrayEquals(data, recorder.toByteArray());
    }

    @Test
    public void testRecordedDataIsIndependentCopy() {
        byte[] data = {1, 2, 3};
        ByteReader reader = ByteReader.from(data);
        ByteRecorder recorder = reader.record();

        ByteChunk chunk = reader.read(2);
        data[0] = 9;
        chunk.data().put(0, (byte) 8);
        assertArrayEquals(new byte[]{1, 2}, recorder.toByteArray());

        byte[] copy = recorder.toByteArray();
        copy[0] = 7;
        assertArrayEquals(new byte[]{1, 2}, recorder.toByteArray());

        ByteBuffer buffer = recorder.toByteBuffer();
        buffer.put(0, (byte) 6);
        assertArrayEquals(new byte[]{1, 2}, recorder.toByteArray());
    }

    @Test
    public void testRecordReadTo() {
        byte[] data = {1, 2, 3, 4, 5};
        ByteReader reader = ByteReader.from(data);
        ByteRecorder recorder = reader.record();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        assertEquals(3, reader.readTo(out, 3));
        assertArrayEquals(new byte[]{1, 2, 3}, recorder.toByteArray());
        assertEquals(2, reader.readTo(out));
        assertArrayEquals(data, recorder.toByteArray());
        assertEquals(-1, reader.readTo(out));
        assertArrayEquals(data, recorder.toByteArray());
    }

    @Test
    public void testRecordAvailableTo() {
        byte[] data = {1, 2, 3, 4, 5};
        ByteReader reader = ByteReader.from(data);
        ByteRecorder recorder = reader.record();
        byte[] dst = new byte[5];

        assertEquals(3, reader.availableTo(dst, 0, 3));
        assertArrayEquals(new byte[]{1, 2, 3}, recorder.toByteArray());
        assertEquals(2, reader.availableTo(dst, 3, 2));
        assertArrayEquals(data, recorder.toByteArray());
    }

    @Test
    public void testReadSwitches() {
        byte[] data = {1, 2, 3, 4, 5, 6};
        ByteReader reader = ByteReader.from(data);
        ByteRecorder recorder = reader.record();

        reader.read(1);
        recorder.readRecording(false);
        reader.read(1);
        recorder.readRecording(true);
        reader.read(1);
        recorder.recording(false);
        reader.read(1);
        recorder.recording(true);
        reader.read(1);

        assertArrayEquals(new byte[]{1, 3, 5}, recorder.toByteArray());
    }

    @Test
    public void testSkipSwitches() {
        byte[] data = {1, 2, 3, 4};
        ByteReader reader = ByteReader.from(data);
        ByteRecorder recorder = reader.record().skipRecording(true);

        assertEquals(1, reader.skip(1));
        recorder.recording(false);
        assertEquals(1, reader.skip(1));
        recorder.recording(true);
        assertEquals(1, reader.skip(1));

        assertArrayEquals(new byte[]{1, 3}, recorder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("readSources")
    public void testRecordSkip(Function<byte[], ByteReader> source) {
        byte[] data = {1, 2, 3, 4, 5};
        ByteReader reader = source.apply(data);
        ByteRecorder recorder = reader.record().skipRecording(true);

        assertEquals(2, reader.skip(2));
        assertArrayEquals(new byte[]{1, 2}, recorder.toByteArray());
        reader.read(3);
        assertArrayEquals(data, recorder.toByteArray());
    }

    @Test
    public void testSkipDoesNotRecordByDefault() {
        byte[] data = {1, 2, 3, 4};
        ByteReader reader = ByteReader.from(data);
        ByteRecorder recorder = reader.record();

        assertEquals(2, reader.skip(2));
        assertArrayEquals(new byte[0], recorder.toByteArray());
        reader.read(1);
        assertArrayEquals(new byte[]{3}, recorder.toByteArray());
    }

    @Test
    public void testSkipDoesNotNotifyReadOnlyRecorder() {
        byte[] data = {1, 2, 3, 4};
        ByteReader reader = ByteReader.from(data);
        ByteRecorder skipRecorder = reader.record().skipRecording(true);
        ByteRecorder readRecorder = reader.record();

        assertEquals(2, reader.skip(2));
        assertArrayEquals(new byte[]{1, 2}, skipRecorder.toByteArray());
        assertArrayEquals(new byte[0], readRecorder.toByteArray());

        reader.read(1);
        assertArrayEquals(new byte[]{1, 2, 3}, skipRecorder.toByteArray());
        assertArrayEquals(new byte[]{3}, readRecorder.toByteArray());
    }

    @Test
    public void testInactiveRecordersDoNotRecord() {
        byte[] data = {1, 2, 3, 4, 5};
        ByteReader reader = ByteReader.from(data);
        ByteRecorder activeSkipRecorder = reader.record().skipRecording(true);
        ByteRecorder pausedRecorder = reader.record().skipRecording(true).recording(false);
        ByteRecorder readDisabledRecorder = reader.record().readRecording(false);

        reader.read(1);
        reader.skip(2);

        assertArrayEquals(new byte[]{1, 2, 3}, activeSkipRecorder.toByteArray());
        assertArrayEquals(new byte[0], pausedRecorder.toByteArray());
        assertArrayEquals(new byte[0], readDisabledRecorder.toByteArray());
    }

    @Test
    public void testRecordSkipLongAndAtEnd() {
        byte[] data = new byte[IOKit.bufferSize() + 10];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) i;
        }
        ByteReader reader = ByteReader.from(data);
        ByteRecorder recorder = reader.record().skipRecording(true);

        assertEquals(data.length, reader.skip(data.length));
        assertArrayEquals(data, recorder.toByteArray());
        assertEquals(0, reader.skip(1));
        assertArrayEquals(data, recorder.toByteArray());

        byte[] small = {1, 2};
        ByteReader smallReader = ByteReader.from(small);
        ByteRecorder smallRecorder = smallReader.record().skipRecording(true);
        assertEquals(2, smallReader.skip(10));
        assertArrayEquals(small, smallRecorder.toByteArray());
    }

    @Test
    public void testRecordersList() {
        ByteReader reader = ByteReader.from(new byte[]{1, 2, 3});
        assertTrue(reader.recorders().isEmpty());
        ByteRecorder first = reader.record();
        ByteRecorder second = reader.record();
        List<ByteRecorder> recorders = reader.recorders();
        assertEquals(Arrays.asList(first, second), recorders);
        assertThrows(UnsupportedOperationException.class, () -> recorders.add(first));

        first.close();
        assertEquals(Collections.singletonList(second), reader.recorders());
        assertEquals(Arrays.asList(first, second), recorders);
    }

    @Test
    public void testRecorderCloseDetaches() {
        ByteReader reader = ByteReader.from(new byte[]{1, 2, 3});
        ByteRecorder first = reader.record();
        ByteRecorder second = reader.record();
        first.close();
        reader.read(1);

        assertArrayEquals(new byte[0], first.toByteArray());
        assertArrayEquals(new byte[]{1}, second.toByteArray());
        assertEquals(Collections.singletonList(second), reader.recorders());
        first.close();
    }

    @Test
    public void testReaderCloseClosesRecorders() {
        ByteReader reader = ByteReader.from(new byte[]{1, 2, 3});
        ByteRecorder first = reader.record();
        ByteRecorder second = reader.record();
        reader.read(1);

        reader.close();
        assertTrue(reader.recorders().isEmpty());
        assertArrayEquals(new byte[]{1}, first.toByteArray());
        assertArrayEquals(new byte[]{1}, second.toByteArray());
        first.close();
        second.close();
    }

    @Test
    public void testReaderCloseClosesRecordersEvenOnError() {
        ByteReader reader = ByteReader.from(new InputStream() {

            @Override
            public int read() {
                return -1;
            }

            @Override
            public void close() throws IOException {
                throw new IOException();
            }
        });
        ByteRecorder recorder = reader.record();
        assertThrows(IORuntimeException.class, reader::close);
        assertTrue(reader.recorders().isEmpty());
        recorder.close();
        assertArrayEquals(new byte[0], recorder.toByteArray());
    }

    @Test
    public void testLimitedReaderRecordsThroughUnderlyingReader() {
        byte[] data = {1, 2, 3, 4};
        ByteReader source = ByteReader.from(data);
        ByteRecorder sourceRecorder = source.record();
        ByteReader limited = source.limited(2);
        ByteRecorder limitedRecorder = limited.record();

        limited.read(2);
        assertArrayEquals(new byte[]{1, 2}, sourceRecorder.toByteArray());
        assertArrayEquals(new byte[]{1, 2}, limitedRecorder.toByteArray());
        assertTrue(limited.read(1).end());
        assertArrayEquals(new byte[]{1, 2}, limitedRecorder.toByteArray());
    }

    private static Stream<Function<byte[], ByteReader>> readSources() {
        return Stream.of(
            data -> ByteReader.from(data),
            data -> ByteReader.from(ByteBuffer.wrap(data)),
            data -> ByteReader.from(new ByteArrayInputStream(data)),
            data -> ByteReader.from(Channels.newChannel(new ByteArrayInputStream(data))),
            data -> ByteReader.from(data).limited(data.length)
        );
    }
}
