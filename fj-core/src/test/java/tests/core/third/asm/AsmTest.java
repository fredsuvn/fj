package tests.core.third.asm;

import internal.test.FjTester;
import static internal.test.FjTester.*;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.Fj;
import space.sunqian.fj.third.asm.AsmKit;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AsmTest {

    @Test
    public void testToGeneratedClassName() {
        String version = "0.0.1-SNAPSHOT+Build123.456+-/|\\";
        assertEquals(
            "0_0_1_SNAPSHOT_Build123_456_____",
            AsmKit.toGeneratedClassName(version)
        );
    }

    @Test
    public void testNewClassInternalName() {
        Package pkg = AsmTest.class.getPackage();
        String className = AsmKit.newClassInternalName(pkg);
        printFor("Generated class name: " + className);
        assertEquals(
            pkg.getName().replace('.', '/')
                + "/C" + AsmKit.lastClassCount() + AsmKit.GEN_SUFFIX,
            className
        );
    }

    @Test
    public void testNewClassInternalNameWithPrefix() {
        Package pkg = AsmTest.class.getPackage();
        assertEquals(
            pkg.getName().replace('.', '/') + "/Foo" + AsmKit.GEN_SUFFIX,
            AsmKit.newClassInternalName(pkg, "Foo")
        );
    }

    @Test
    public void testToGeneratedClassNameWithPlainValue() {
        assertEquals("", AsmKit.toGeneratedClassName(""));
        assertEquals("ABCabc123", AsmKit.toGeneratedClassName("ABCabc123"));
    }

    @Test
    public void testConstants() {
        assertEquals("java/lang/Object", AsmKit.OBJECT_NAME);
        assertEquals("<init>", AsmKit.CONSTRUCTOR_NAME);
        assertEquals("()V", AsmKit.EMPTY_METHOD_DESCRIPTOR);
        assertEquals(
            "$GenBy$" + Fj.LIB_NAME + "$" + AsmKit.toGeneratedClassName(Fj.LIB_VERSION),
            AsmKit.GEN_SUFFIX
        );
    }
}
