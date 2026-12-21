package tests.core.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.io.FileKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FileTest {

    @Test
    public void testGetTempDir() {
        assertEquals(Paths.get(System.getProperty("java.io.tmpdir")), FileKit.getTempDir());
    }

    @ParameterizedTest
    @MethodSource("tempFileArgs")
    public void testCreateTempFile(String prefix, String suffix) throws IOException {
        Path tempFile = FileKit.createTempFile(prefix, suffix);
        String name = tempFile.getFileName().toString();
        assertTrue(Files.exists(tempFile));
        if (prefix != null) {
            assertTrue(name.startsWith(prefix));
        }
        if (suffix != null) {
            assertTrue(name.endsWith(suffix));
        }
        Files.delete(tempFile);
        assertFalse(Files.exists(tempFile));
    }

    @ParameterizedTest
    @MethodSource("tempDirPrefixes")
    public void testCreateTempDir(String prefix) throws IOException {
        Path tempDir = FileKit.createTempDir(prefix);
        assertTrue(Files.exists(tempDir));
        if (prefix != null) {
            assertTrue(tempDir.getFileName().toString().startsWith(prefix));
        }
        Files.delete(tempDir);
        assertFalse(Files.exists(tempDir));
    }

    @ParameterizedTest
    @MethodSource("tempErrorCalls")
    public void testCreateTempError(Executable call) {
        String original = Objects.requireNonNull(System.getProperty("java.io.tmpdir"));
        Path missing = Paths.get(original).resolve("fj-missing-" + System.nanoTime());
        System.setProperty("java.io.tmpdir", missing.toString());
        try {
            assertThrows(IORuntimeException.class, call);
        } finally {
            System.setProperty("java.io.tmpdir", original);
        }
    }

    private static Stream<Arguments> tempFileArgs() {
        return Stream.of(
            Arguments.of((String) null, (String) null),
            Arguments.of("fj-", ".tmp"),
            Arguments.of("fj-", (String) null),
            Arguments.of((String) null, ".tmp")
        );
    }

    private static Stream<Arguments> tempDirPrefixes() {
        return Stream.of(
            Arguments.of((String) null),
            Arguments.of("fj-")
        );
    }

    private static Stream<Executable> tempErrorCalls() {
        return Stream.of(
            () -> FileKit.createTempFile(null, null),
            () -> FileKit.createTempDir(null)
        );
    }
}
