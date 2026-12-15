package tests.core.third.asm;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.asm.Opcodes;
import space.sunqian.fj.third.asm.AsmKit;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AsmKitInvokeTest {

    @Test
    public void testInvokeVirtual() {
        RecordingMethodVisitor classVisitor = new RecordingMethodVisitor();
        AsmKit.invokeVirtual(classVisitor, "foo/Bar", "m", "(I)V", false);
        assertEquals(
            Collections.singletonList(
                "METHOD " + Opcodes.INVOKEVIRTUAL + " foo/Bar.m(I)V false"
            ),
            classVisitor.instructions()
        );

        RecordingMethodVisitor interfaceVisitor = new RecordingMethodVisitor();
        AsmKit.invokeVirtual(interfaceVisitor, "foo/Bar", "m", "(I)V", true);
        assertEquals(
            Collections.singletonList(
                "METHOD " + Opcodes.INVOKEINTERFACE + " foo/Bar.m(I)V true"
            ),
            interfaceVisitor.instructions()
        );
    }
}
