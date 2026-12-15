package tests.core.third.asm;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.asm.Opcodes;
import space.sunqian.fj.base.system.JvmKit;
import space.sunqian.fj.third.asm.AsmKit;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AsmKitConvertTest {

    @Test
    public void testConvertObjectTo() {
        for (Class<?> type : AsmTestTypes.ALL_TYPES) {
            RecordingMethodVisitor visitor = new RecordingMethodVisitor();
            AsmKit.convertObjectTo(visitor, type);
            if (type.isPrimitive()) {
                String wrapper = wrapperName(type);
                assertEquals(
                    Arrays.asList(
                        "TYPE " + Opcodes.CHECKCAST + " " + wrapper,
                        "METHOD " + Opcodes.INVOKEVIRTUAL + " " + wrapper + "."
                            + unboxName(type) + unboxDescriptor(type) + " false"
                    ),
                    visitor.instructions(),
                    type.getName()
                );
            } else {
                assertEquals(
                    Collections.singletonList(
                        "TYPE " + Opcodes.CHECKCAST + " " + JvmKit.toInternalName(type)
                    ),
                    visitor.instructions(),
                    type.getName()
                );
            }
        }
    }

    @Test
    public void testWrapToObject() {
        for (Class<?> type : AsmTestTypes.ALL_TYPES) {
            RecordingMethodVisitor visitor = new RecordingMethodVisitor();
            Class<?> wrapped = AsmKit.wrapToObject(visitor, type);
            if (type.isPrimitive()) {
                String wrapper = wrapperName(type);
                assertEquals(
                    Collections.singletonList(
                        "METHOD " + Opcodes.INVOKESTATIC + " " + wrapper + ".valueOf"
                            + wrapperDescriptor(type) + " false"
                    ),
                    visitor.instructions(),
                    type.getName()
                );
                assertSame(wrapperClass(type), wrapped);
            } else {
                assertTrue(visitor.instructions().isEmpty(), type.getName());
                assertSame(type, wrapped);
            }
        }
    }

    private static Class<?> wrapperClass(Class<?> type) {
        if (type.equals(boolean.class)) {
            return Boolean.class;
        }
        if (type.equals(byte.class)) {
            return Byte.class;
        }
        if (type.equals(char.class)) {
            return Character.class;
        }
        if (type.equals(short.class)) {
            return Short.class;
        }
        if (type.equals(int.class)) {
            return Integer.class;
        }
        if (type.equals(long.class)) {
            return Long.class;
        }
        if (type.equals(float.class)) {
            return Float.class;
        }
        return Double.class;
    }

    private static String wrapperName(Class<?> type) {
        return "java/lang/" + wrapperClass(type).getSimpleName();
    }

    private static String unboxName(Class<?> type) {
        if (type.equals(char.class)) {
            return "charValue";
        }
        return type.getName() + "Value";
    }

    private static String unboxDescriptor(Class<?> type) {
        if (type.equals(boolean.class)) {
            return "()Z";
        }
        if (type.equals(byte.class)) {
            return "()B";
        }
        if (type.equals(char.class)) {
            return "()C";
        }
        if (type.equals(short.class)) {
            return "()S";
        }
        if (type.equals(int.class)) {
            return "()I";
        }
        if (type.equals(long.class)) {
            return "()J";
        }
        if (type.equals(float.class)) {
            return "()F";
        }
        return "()D";
    }

    private static String wrapperDescriptor(Class<?> type) {
        String valueType = unboxDescriptor(type).substring(2, 3);
        return "(" + valueType + ")Ljava/lang/" + wrapperClass(type).getSimpleName() + ";";
    }
}
