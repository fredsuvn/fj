package tests.core.base.process;

import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;
import space.sunqian.fj.base.process.ProcessKit;
import space.sunqian.fj.base.system.OSKit;
import space.sunqian.fj.io.IORuntimeException;
import space.sunqian.fj.io.IOKit;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProcessTest {



    @Test
    public void testStart() throws Exception {
        {
            // a varargs command preserves arguments containing spaces
            Process process = ProcessKit.start(
                javaExecutable(),
                "-cp",
                testClassPath(),
                EchoMain.class.getName(),
                "first argument",
                "second argument with spaces"
            );
            try {
                assertEquals(0, process.waitFor());
                assertEquals(
                    "[first argument][second argument with spaces]",
                    IOKit.string(process.getInputStream(), StandardCharsets.UTF_8)
                );
            } finally {
                process.destroyForcibly();
            }
        }
        {
            // a command string is split on whitespace
            String command = OSKit.isWindows() ? "cmd.exe /c exit 0" : "/bin/sh -c true";
            Process process = ProcessKit.start(command);
            try {
                assertEquals(0, process.waitFor());
            } finally {
                process.destroyForcibly();
            }
        }
        {
            // a missing executable is wrapped in IORuntimeException
            File missing = new File(
                System.getProperty("java.io.tmpdir"),
                "fj-missing-process-" + UUID.randomUUID()
            );
            IORuntimeException exception = assertThrows(
                IORuntimeException.class,
                () -> ProcessKit.start(missing.getAbsolutePath(), "argument")
            );
            assertTrue(exception.getCause() instanceof IOException);
            IORuntimeException stringException = assertThrows(
                IORuntimeException.class,
                () -> ProcessKit.start(missing.getAbsolutePath())
            );
            assertTrue(stringException.getCause() instanceof IOException);
        }
    }

    private static String javaExecutable() {
        String executable = OSKit.isWindows() ? "java.exe" : "java";
        return Paths.get(System.getProperty("java.home"), "bin", executable).toString();
    }

    private static String testClassPath() {
        try {
            File location = new File(
                ProcessTest.class.getProtectionDomain().getCodeSource().getLocation().toURI()
            );
            return location.getAbsolutePath();
        } catch (URISyntaxException e) {
            throw new AssertionFailedError("Failed to locate the compiled test class", e);
        }
    }

    public static class EchoMain {

        public static void main(String[] args) {
            for (String arg : args) {
                System.out.print("[" + arg + "]");
            }
            System.out.flush();
        }
    }
}
