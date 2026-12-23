package tests.core.asm;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.asm.Opcodes;
import space.sunqian.fj.asm.AsmKit;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AsmKitInvokeTest {

    @Test
    public void testInvokeMethod() {
        RecordingMethodVisitor classVisitor = new RecordingMethodVisitor();
        AsmKit.invokeMethod(classVisitor, "foo/Bar", "m", "(I)V", false);
        assertEquals(
            Collections.singletonList(
                "METHOD " + Opcodes.INVOKEVIRTUAL + " foo/Bar.m(I)V false"
            ),
            classVisitor.instructions()
        );

        RecordingMethodVisitor interfaceVisitor = new RecordingMethodVisitor();
        AsmKit.invokeMethod(interfaceVisitor, "foo/Bar", "m", "(I)V", true);
        assertEquals(
            Collections.singletonList(
                "METHOD " + Opcodes.INVOKEINTERFACE + " foo/Bar.m(I)V true"
            ),
            interfaceVisitor.instructions()
        );
    }
}
