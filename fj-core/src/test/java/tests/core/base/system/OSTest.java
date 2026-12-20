package tests.core.base.system;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.system.OSKit;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class OSTest {

    @ParameterizedTest
    @MethodSource("osNames")
    public void testOsChecks(String osName, OsKind kind) {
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

    private static Stream<Arguments> osNames() {
        return Stream.of(
            Arguments.of("Windows 11", OsKind.WINDOWS),
            Arguments.of("Linux", OsKind.LINUX),
            Arguments.of("Mac OS X", OsKind.MAC),
            Arguments.of("AIX", OsKind.AIX),
            Arguments.of("HP-UX", OsKind.HP_UX),
            Arguments.of("SunOS", OsKind.SOLARIS),
            Arguments.of("FreeBSD", OsKind.FREE_BSD),
            Arguments.of("OpenBSD", OsKind.OPEN_BSD),
            Arguments.of("NetBSD", OsKind.NET_BSD),
            Arguments.of("z/OS", OsKind.Z_OS),
            Arguments.of("Unknown", OsKind.OTHER)
        );
    }

    private enum OsKind {
        WINDOWS, LINUX, MAC, AIX, HP_UX, SOLARIS, FREE_BSD, OPEN_BSD, NET_BSD, Z_OS, OTHER
    }
}
