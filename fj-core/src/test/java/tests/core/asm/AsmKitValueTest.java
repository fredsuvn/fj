package tests.core.asm;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.asm.Opcodes;
import space.sunqian.fj.base.system.JvmKit;
import space.sunqian.fj.asm.AsmKit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AsmKitValueTest {

    @Test
    public void testVisitConst() {
        int[] constants = {-1, 0, 1, 2, 3, 4, 5};
        int[] iconstOpcodes = {
            Opcodes.ICONST_M1,
            Opcodes.ICONST_0,
            Opcodes.ICONST_1,
            Opcodes.ICONST_2,
            Opcodes.ICONST_3,
            Opcodes.ICONST_4,
            Opcodes.ICONST_5
        };
        for (int i = 0; i < constants.length; i++) {
            RecordingMethodVisitor visitor = new RecordingMethodVisitor();
            AsmKit.visitConst(visitor, constants[i]);
            assertEquals(
                Collections.singletonList("INSN " + iconstOpcodes[i]),
                visitor.instructions()
            );
        }
        int[] bipushValues = {-128, 6, 127};
        for (int value : bipushValues) {
            RecordingMethodVisitor visitor = new RecordingMethodVisitor();
            AsmKit.visitConst(visitor, value);
            assertEquals(
                Collections.singletonList("INT " + Opcodes.BIPUSH + " " + value),
                visitor.instructions()
            );
        }
        int[] sipushValues = {-32768, -129, 128, 32767};
        for (int value : sipushValues) {
            RecordingMethodVisitor visitor = new RecordingMethodVisitor();
            AsmKit.visitConst(visitor, value);
            assertEquals(
                Collections.singletonList("INT " + Opcodes.SIPUSH + " " + value),
                visitor.instructions()
            );
        }
        int[] ldcValues = {32768, -32769, Integer.MIN_VALUE, Integer.MAX_VALUE};
        for (int value : ldcValues) {
            RecordingMethodVisitor visitor = new RecordingMethodVisitor();
            AsmKit.visitConst(visitor, value);
            assertEquals(
                Collections.singletonList("LDC " + value),
                visitor.instructions()
            );
        }
    }

    @Test
    public void testVisitLoad() {
        for (Class<?> type : AsmTestTypes.ALL_TYPES) {
            RecordingMethodVisitor visitor = new RecordingMethodVisitor();
            AsmKit.visitLoad(visitor, type, 3);
            assertEquals(
                Collections.singletonList("VAR " + loadOpcode(type) + " 3"),
                visitor.instructions(),
                type.getName()
            );
        }
    }

    @Test
    public void testVisitStore() {
        for (Class<?> type : AsmTestTypes.ALL_TYPES) {
            RecordingMethodVisitor visitor = new RecordingMethodVisitor();
            AsmKit.visitStore(visitor, type, 3);
            assertEquals(
                Collections.singletonList("VAR " + storeOpcode(type) + " 3"),
                visitor.instructions(),
                type.getName()
            );
        }
    }

    @Test
    public void testVisitReturn() {
        for (Class<?> type : AsmTestTypes.ALL_TYPES) {
            List<String> expected = new ArrayList<>();
            if (isPrimitiveValue(type)) {
                expected.add("INSN " + returnOpcode(type));
            } else {
                expected.add("INSN " + Opcodes.ARETURN);
            }
            RecordingMethodVisitor visitor = new RecordingMethodVisitor();
            AsmKit.visitReturn(visitor, type, false, false);
            assertEquals(expected, visitor.instructions(), type.getName());

            expected = new ArrayList<>();
            if (isPrimitiveValue(type)) {
                expected.add("INSN " + returnOpcode(type));
            } else {
                expected.add("TYPE " + Opcodes.CHECKCAST + " " + JvmKit.toInternalName(type));
                expected.add("INSN " + Opcodes.ARETURN);
            }
            visitor = new RecordingMethodVisitor();
            AsmKit.visitReturn(visitor, type, true, false);
            assertEquals(expected, visitor.instructions(), type.getName());
        }

        RecordingMethodVisitor visitor = new RecordingMethodVisitor();
        AsmKit.visitReturn(visitor, void.class, false, false);
        assertEquals(Collections.singletonList("INSN " + Opcodes.RETURN), visitor.instructions());

        visitor = new RecordingMethodVisitor();
        AsmKit.visitReturn(visitor, void.class, false, true);
        assertEquals(
            Arrays.asList("INSN " + Opcodes.ACONST_NULL, "INSN " + Opcodes.ARETURN),
            visitor.instructions()
        );

        visitor = new RecordingMethodVisitor();
        AsmKit.visitReturn(visitor, void.class, true, true);
        assertEquals(
            Arrays.asList("INSN " + Opcodes.ACONST_NULL, "INSN " + Opcodes.ARETURN),
            visitor.instructions()
        );
    }

    private static boolean isPrimitiveValue(Class<?> type) {
        return type.isPrimitive() && !type.equals(void.class);
    }

    private static int loadOpcode(Class<?> type) {
        if (type.equals(long.class)) {
            return Opcodes.LLOAD;
        }
        if (type.equals(float.class)) {
            return Opcodes.FLOAD;
        }
        if (type.equals(double.class)) {
            return Opcodes.DLOAD;
        }
        if (type.equals(boolean.class)
            || type.equals(byte.class)
            || type.equals(char.class)
            || type.equals(short.class)
            || type.equals(int.class)) {
            return Opcodes.ILOAD;
        }
        return Opcodes.ALOAD;
    }

    private static int storeOpcode(Class<?> type) {
        if (type.equals(long.class)) {
            return Opcodes.LSTORE;
        }
        if (type.equals(float.class)) {
            return Opcodes.FSTORE;
        }
        if (type.equals(double.class)) {
            return Opcodes.DSTORE;
        }
        if (type.equals(boolean.class)
            || type.equals(byte.class)
            || type.equals(char.class)
            || type.equals(short.class)
            || type.equals(int.class)) {
            return Opcodes.ISTORE;
        }
        return Opcodes.ASTORE;
    }

    private static int returnOpcode(Class<?> type) {
        if (type.equals(long.class)) {
            return Opcodes.LRETURN;
        }
        if (type.equals(float.class)) {
            return Opcodes.FRETURN;
        }
        if (type.equals(double.class)) {
            return Opcodes.DRETURN;
        }
        return Opcodes.IRETURN;
    }
}
