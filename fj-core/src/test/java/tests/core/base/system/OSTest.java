package tests.core.base.system;

import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.system.OSKit;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class OSTest {

    private static final @Nonnull String OS_NAME = System.getProperty("os.name");

    @Test
    public void testOsChecks() {
        {
            // Windows
            assertEquals(OS_NAME.startsWith("Windows"), OSKit.isWindows());
        }
        {
            // Linux
            assertEquals(OS_NAME.toLowerCase().contains("linux"), OSKit.isLinux());
        }
        {
            // macOS
            assertEquals(OS_NAME.toLowerCase().startsWith("mac"), OSKit.isMac());
        }
        {
            // AIX
            assertEquals(OS_NAME.contains("AIX"), OSKit.isAix());
        }
        {
            // HP-UX
            assertEquals(OS_NAME.contains("HP-UX"), OSKit.isHpUx());
        }
        {
            // Solaris
            assertEquals(OS_NAME.contains("SunOS"), OSKit.isSolaris());
        }
        {
            // FreeBSD
            assertEquals(OS_NAME.contains("FreeBSD"), OSKit.isFreeBSD());
        }
        {
            // OpenBSD
            assertEquals(OS_NAME.contains("OpenBSD"), OSKit.isOpenBSD());
        }
        {
            // NetBSD
            assertEquals(OS_NAME.contains("NetBSD"), OSKit.isNetBSD());
        }
        {
            // z/OS
            assertEquals(OS_NAME.contains("z/OS"), OSKit.isZOS());
        }
    }
}
