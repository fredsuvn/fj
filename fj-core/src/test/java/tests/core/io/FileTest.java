package tests.core.io;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.io.FileKit;
import space.sunqian.fj.io.IORuntimeException;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;

import static internal.test.FjTester.invokeThrows;
import static internal.test.FjTester.printFor;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FileTest {

    @Test
    public void testTempDirAndFile() throws Exception {
        Path tempDir = FileKit.getTempDir();
        printFor("tempDir", tempDir);
        {
            // create temp files
            Path tempFile = FileKit.createTempFile(null, null);
            printFor("tempFile", tempFile);
            assertTrue(tempFile.toFile().exists());
            tempFile.toFile().delete();
            assertFalse(tempFile.toFile().exists());
            Path tempTempDir = FileKit.createTempDir(null);
            printFor("tempTempDir", tempTempDir);
            assertTrue(tempTempDir.toFile().exists());
            tempTempDir.toFile().delete();
            assertFalse(tempTempDir.toFile().exists());
            // exceptions
            Method createTempFile = FileKit.class.getDeclaredMethod(
                "createTempFile", Path.class, String.class, String.class, FileAttribute[].class);
            invokeThrows(IORuntimeException.class, createTempFile, null, null, null, null, null);
            Method createTempDir = FileKit.class.getDeclaredMethod(
                "createTempDir", Path.class, String.class, FileAttribute[].class);
            invokeThrows(IORuntimeException.class, createTempDir, null, null, null, null);
        }
    }
}
