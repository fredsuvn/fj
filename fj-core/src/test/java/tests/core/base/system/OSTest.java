package tests.core.base.system;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.system.OSKit;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class OSTest {

    @Test
    public void testOsChecks() {
        checkOsName("Windows 11", OsKind.WINDOWS);
        checkOsName("Linux", OsKind.LINUX);
        checkOsName("Mac OS X", OsKind.MAC);
        checkOsName("AIX", OsKind.AIX);
        checkOsName("HP-UX", OsKind.HP_UX);
        checkOsName("SunOS", OsKind.SOLARIS);
        checkOsName("FreeBSD", OsKind.FREE_BSD);
        checkOsName("OpenBSD", OsKind.OPEN_BSD);
        checkOsName("NetBSD", OsKind.NET_BSD);
        checkOsName("z/OS", OsKind.Z_OS);
        checkOsName("Unknown", OsKind.OTHER);
    }

    private static void checkOsName(String osName, OsKind kind) {
        String previous = System.getProperty("os.name");
        try {
            System.setProperty("os.name", osName);
            assertEquals(kind == OsKind.WINDOWS, OSKit.isWindows());
            assertEquals(kind == OsKind.LINUX, OSKit.isLinux());
            assertEquals(kind == OsKind.MAC, OSKit.isMac());
            assertEquals(kind == OsKind.AIX, OSKit.isAix());
            assertEquals(kind == OsKind.HP_UX, OSKit.isHpUx());
            assertEquals(kind == OsKind.SOLARIS, OSKit.isSolaris());
            assertEquals(kind == OsKind.FREE_BSD, OSKit.isFreeBSD());
            assertEquals(kind == OsKind.OPEN_BSD, OSKit.isOpenBSD());
            assertEquals(kind == OsKind.NET_BSD, OSKit.isNetBSD());
            assertEquals(kind == OsKind.Z_OS, OSKit.isZOS());
        } finally {
            if (previous == null) {
                System.clearProperty("os.name");
            } else {
                System.setProperty("os.name", previous);
            }
        }
    }

    private enum OsKind {
        WINDOWS, LINUX, MAC, AIX, HP_UX, SOLARIS, FREE_BSD, OPEN_BSD, NET_BSD, Z_OS, OTHER
    }
}
