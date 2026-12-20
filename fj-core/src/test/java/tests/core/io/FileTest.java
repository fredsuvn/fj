package tests.core.io;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.io.FileKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileAttribute;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FileTest {

    @Test
    public void testGetTempDir() {
        assertEquals(Paths.get(System.getProperty("java.io.tmpdir")), FileKit.getTempDir());
    }

    @Test
    public void testCreateTempFile() throws IOException {
        Path tempFile = FileKit.createTempFile(null, null);
        assertTrue(Files.exists(tempFile));
        Files.delete(tempFile);
        assertFalse(Files.exists(tempFile));
    }

    @Test
    public void testCreateTempDir() throws IOException {
        Path tempDir = FileKit.createTempDir(null);
        assertTrue(Files.exists(tempDir));
        Files.delete(tempDir);
        assertFalse(Files.exists(tempDir));
    }

    @Test
    public void testCreateTempFileError() {
        assertThrows(IORuntimeException.class,
            () -> FileKit.createTempFile(null, null, (FileAttribute<?>) null));
    }

    @Test
    public void testCreateTempDirError() {
        assertThrows(IORuntimeException.class,
            () -> FileKit.createTempDir(null, (FileAttribute<?>) null));
    }
}
