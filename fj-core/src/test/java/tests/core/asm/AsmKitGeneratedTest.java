package tests.core.asm;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.asm.AsmKit;
import space.sunqian.fj.asm.ClassWriter;
import space.sunqian.fj.asm.MethodVisitor;
import space.sunqian.fj.asm.Opcodes;
import space.sunqian.fj.asm.Type;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class AsmKitGeneratedTest {

    @Test
    public void testGeneratedConstantInstructions() throws Exception {
        int[] values = {
            -1, 0, 1, 5, 6, 127, 128, 32767, -128, -129, -32768, 32768, Integer.MIN_VALUE, Integer.MAX_VALUE
        };
        String className = "tests/core/asm/GeneratedConstants";
        ClassWriter writer = newClassWriter(className);
        List<Method> methods = new ArrayList<>();
        for (int i = 0; i < values.length; i++) {
            MethodVisitor visitor = writer.visitMethod(
                Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
                "value" + i,
                "()I",
                null,
                null
            );
            AsmKit.visitConst(visitor, values[i]);
            AsmKit.visitReturn(visitor, int.class, false, false);
            visitor.visitMaxs(0, 0);
            visitor.visitEnd();
        }
        Class<?> cls = defineClass(className, writer);
        for (int i = 0; i < values.length; i++) {
            methods.add(cls.getMethod("value" + i));
        }
        for (int i = 0; i < values.length; i++) {
            assertEquals(values[i], methods.get(i).invoke(null));
        }
    }

    @Test
    public void testGeneratedLoadsAndSlots() throws Exception {
        String className = "tests/core/asm/GeneratedLoads";
        ClassWriter writer = newClassWriter(className);
        List<Class<?>> types = new ArrayList<>();
        for (Class<?> type : AsmTestTypes.ALL_TYPES) {
            String methodName = "identity" + types.size();
            types.add(type);
            String descriptor = "(" + Type.getDescriptor(type) + ")" + Type.getDescriptor(type);
            MethodVisitor visitor = writer.visitMethod(
                Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
                methodName,
                descriptor,
                null,
                null
            );
            AsmKit.visitLoad(visitor, type, 0);
            AsmKit.visitReturn(visitor, type, false, false);
            visitor.visitMaxs(0, 0);
            visitor.visitEnd();
        }
        addLongDoubleAfterMethods(writer);
        Class<?> cls = defineClass(className, writer);
        for (int i = 0; i < types.size(); i++) {
            Class<?> type = types.get(i);
            Object value = sampleValue(type);
            Method method = cls.getMethod("identity" + i, type);
            Object result = method.invoke(null, value);
            if (type.isPrimitive()) {
                assertEquals(value, result, type.getName());
            } else {
                assertSame(value, result, type.getName());
            }
        }

        Object object = new Object();
        assertEquals(
            0x123456789ABCDEFL,
            cls.getMethod("longAfterDouble", double.class, long.class)
                .invoke(null, 1.25d, 0x123456789ABCDEFL)
        );
        assertEquals(
            2.5d,
            cls.getMethod("doubleAfterLong", long.class, double.class)
                .invoke(null, 7L, 2.5d)
        );
        assertEquals(
            42,
            cls.getMethod("intAfterLongDouble", long.class, double.class, int.class)
                .invoke(null, 7L, 2.5d, 42)
        );
        assertSame(
            object,
            cls.getMethod("objectAfterLongDouble", long.class, double.class, Object.class)
                .invoke(null, 7L, 2.5d, object)
        );
        Object instance = cls.getDeclaredConstructor().newInstance();
        assertEquals(
            99,
            cls.getMethod("instanceIntAfterLongDouble", long.class, double.class, int.class)
                .invoke(instance, 7L, 2.5d, 99)
        );
    }

    @Test
    public void testGeneratedStoresAndSlots() throws Exception {
        String className = "tests/core/asm/GeneratedStores";
        ClassWriter writer = newClassWriter(className);
        List<Class<?>> types = new ArrayList<>();
        for (Class<?> type : AsmTestTypes.ALL_TYPES) {
            int index = types.size();
            types.add(type);
            String descriptor = "(" + Type.getDescriptor(type) + ")" + Type.getDescriptor(type);
            MethodVisitor visitor = writer.visitMethod(
                Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
                "store" + index,
                descriptor,
                null,
                null
            );
            AsmKit.visitLoad(visitor, type, 0);
            AsmKit.visitStore(visitor, type, 0);
            AsmKit.visitLoad(visitor, type, 0);
            AsmKit.visitReturn(visitor, type, false, false);
            visitor.visitMaxs(0, 0);
            visitor.visitEnd();
        }
        MethodVisitor storedLong = writer.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "storedLongAfterDouble",
            "(DJ)J",
            null,
            null
        );
        AsmKit.visitLoad(storedLong, long.class, 2);
        AsmKit.visitStore(storedLong, long.class, 4);
        AsmKit.visitLoad(storedLong, long.class, 4);
        AsmKit.visitReturn(storedLong, long.class, false, false);
        storedLong.visitMaxs(0, 0);
        storedLong.visitEnd();

        MethodVisitor storedInt = writer.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "storedIntAfterLongDouble",
            "(JDI)I",
            null,
            null
        );
        AsmKit.visitLoad(storedInt, int.class, 4);
        AsmKit.visitStore(storedInt, int.class, 5);
        AsmKit.visitLoad(storedInt, int.class, 5);
        AsmKit.visitReturn(storedInt, int.class, false, false);
        storedInt.visitMaxs(0, 0);
        storedInt.visitEnd();

        Class<?> cls = defineClass(className, writer);
        for (int i = 0; i < types.size(); i++) {
            Class<?> type = types.get(i);
            Object value = sampleValue(type);
            Object result = cls.getMethod("store" + i, type).invoke(null, value);
            if (type.isPrimitive()) {
                assertEquals(value, result, type.getName());
            } else {
                assertSame(value, result, type.getName());
            }
        }
        assertEquals(
            0x123456789ABCDEFL,
            cls.getMethod("storedLongAfterDouble", double.class, long.class)
                .invoke(null, 1.5d, 0x123456789ABCDEFL)
        );
        assertEquals(
            73,
            cls.getMethod("storedIntAfterLongDouble", long.class, double.class, int.class)
                .invoke(null, 1L, 2.5d, 73)
        );
    }

    @Test
    public void testGeneratedConversionsAndReturns() throws Exception {
        String className = "tests/core/asm/GeneratedConversions";
        Class<?>[] primitiveTypes = {
            boolean.class,
            byte.class,
            char.class,
            short.class,
            int.class,
            long.class,
            float.class,
            double.class
        };
        ClassWriter writer = newClassWriter(className);
        for (int i = 0; i < primitiveTypes.length; i++) {
            Class<?> type = primitiveTypes[i];
            String descriptor = Type.getDescriptor(type);
            MethodVisitor unbox = writer.visitMethod(
                Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
                "unbox" + i,
                "(Ljava/lang/Object;)" + descriptor,
                null,
                null
            );
            unbox.visitVarInsn(Opcodes.ALOAD, 0);
            AsmKit.convertObjectTo(unbox, type);
            AsmKit.visitReturn(unbox, type, false, false);
            unbox.visitMaxs(0, 0);
            unbox.visitEnd();

            MethodVisitor box = writer.visitMethod(
                Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
                "box" + i,
                "(" + descriptor + ")Ljava/lang/Object;",
                null,
                null
            );
            AsmKit.visitLoad(box, type, 0);
            AsmKit.wrapToObject(box, type);
            AsmKit.visitReturn(box, Object.class, false, false);
            box.visitMaxs(0, 0);
            box.visitEnd();
        }
        MethodVisitor returnNull = writer.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "returnNull",
            "()Ljava/lang/Object;",
            null,
            null
        );
        AsmKit.visitReturn(returnNull, void.class, false, true);
        returnNull.visitMaxs(0, 0);
        returnNull.visitEnd();

        MethodVisitor returnNullWithCast = writer.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "returnNullWithCast",
            "()Ljava/lang/Object;",
            null,
            null
        );
        AsmKit.visitReturn(returnNullWithCast, void.class, true, true);
        returnNullWithCast.visitMaxs(0, 0);
        returnNullWithCast.visitEnd();

        MethodVisitor returnVoid = writer.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "returnVoid",
            "()V",
            null,
            null
        );
        AsmKit.visitReturn(returnVoid, void.class, false, false);
        returnVoid.visitMaxs(0, 0);
        returnVoid.visitEnd();

        MethodVisitor cast = writer.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "cast",
            "(Ljava/lang/Object;)Ljava/lang/String;",
            null,
            null
        );
        cast.visitVarInsn(Opcodes.ALOAD, 0);
        AsmKit.visitReturn(cast, String.class, true, false);
        cast.visitMaxs(0, 0);
        cast.visitEnd();

        Class<?> cls = defineClass(className, writer);
        Object[] values = {
            Boolean.TRUE,
            (byte) 12,
            'c',
            (short) 345,
            789,
            1234567890123L,
            1.25f,
            2.5d
        };
        for (int i = 0; i < primitiveTypes.length; i++) {
            assertEquals(values[i], cls.getMethod("unbox" + i, Object.class).invoke(null, values[i]));
            assertEquals(values[i], cls.getMethod("box" + i, primitiveTypes[i]).invoke(null, values[i]));
        }
        assertNull(cls.getMethod("returnNull").invoke(null));
        assertNull(cls.getMethod("returnNullWithCast").invoke(null));
        assertNull(cls.getMethod("returnVoid").invoke(null));
        assertEquals("text", cls.getMethod("cast", Object.class).invoke(null, "text"));
    }

    @Test
    public void testGeneratedInvokeMethod() throws Exception {
        String className = "tests/core/asm/GeneratedInvoke";
        ClassWriter writer = newClassWriter(className);
        addInvokeMethod(writer, "callTarget", Target.class, false);
        addInvokeMethod(writer, "callGreeting", Greeting.class, true);
        Class<?> cls = defineClass(className, writer);

        Target target = new Target();
        assertEquals(
            "hello world",
            cls.getMethod("callTarget", Target.class, String.class).invoke(null, target, "world")
        );
        Greeting greeting = new GreetingImpl();
        assertEquals(
            "hi world",
            cls.getMethod("callGreeting", Greeting.class, String.class).invoke(null, greeting, "world")
        );
    }

    private static void addLongDoubleAfterMethods(ClassWriter writer) {
        MethodVisitor longAfterDouble = writer.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "longAfterDouble",
            "(DJ)J",
            null,
            null
        );
        AsmKit.visitLoad(longAfterDouble, long.class, 2);
        AsmKit.visitReturn(longAfterDouble, long.class, false, false);
        longAfterDouble.visitMaxs(0, 0);
        longAfterDouble.visitEnd();

        MethodVisitor doubleAfterLong = writer.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "doubleAfterLong",
            "(JD)D",
            null,
            null
        );
        AsmKit.visitLoad(doubleAfterLong, double.class, 2);
        AsmKit.visitReturn(doubleAfterLong, double.class, false, false);
        doubleAfterLong.visitMaxs(0, 0);
        doubleAfterLong.visitEnd();

        MethodVisitor intAfterLongDouble = writer.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "intAfterLongDouble",
            "(JDI)I",
            null,
            null
        );
        AsmKit.visitLoad(intAfterLongDouble, int.class, 4);
        AsmKit.visitReturn(intAfterLongDouble, int.class, false, false);
        intAfterLongDouble.visitMaxs(0, 0);
        intAfterLongDouble.visitEnd();

        MethodVisitor objectAfterLongDouble = writer.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            "objectAfterLongDouble",
            "(JDLjava/lang/Object;)Ljava/lang/Object;",
            null,
            null
        );
        AsmKit.visitLoad(objectAfterLongDouble, Object.class, 4);
        AsmKit.visitReturn(objectAfterLongDouble, Object.class, false, false);
        objectAfterLongDouble.visitMaxs(0, 0);
        objectAfterLongDouble.visitEnd();

        MethodVisitor instanceInt = writer.visitMethod(
            Opcodes.ACC_PUBLIC,
            "instanceIntAfterLongDouble",
            "(JDI)I",
            null,
            null
        );
        AsmKit.visitLoad(instanceInt, int.class, 5);
        AsmKit.visitReturn(instanceInt, int.class, false, false);
        instanceInt.visitMaxs(0, 0);
        instanceInt.visitEnd();
    }

    private static void addInvokeMethod(
        ClassWriter writer, String methodName, Class<?> owner, boolean isInterface
    ) {
        String ownerName = owner.getName().replace('.', '/');
        MethodVisitor visitor = writer.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
            methodName,
            "(L" + ownerName + ";Ljava/lang/String;)Ljava/lang/String;",
            null,
            null
        );
        AsmKit.visitLoad(visitor, owner, 0);
        AsmKit.visitLoad(visitor, String.class, 1);
        AsmKit.invokeMethod(
            visitor,
            ownerName,
            "greet",
            "(Ljava/lang/String;)Ljava/lang/String;",
            isInterface
        );
        AsmKit.visitReturn(visitor, String.class, false, false);
        visitor.visitMaxs(0, 0);
        visitor.visitEnd();
    }

    private static ClassWriter newClassWriter(String className) {
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        writer.visit(
            Opcodes.V1_8,
            Opcodes.ACC_PUBLIC,
            className,
            null,
            AsmKit.OBJECT_NAME,
            null
        );
        MethodVisitor constructor = writer.visitMethod(
            Opcodes.ACC_PUBLIC,
            AsmKit.CONSTRUCTOR_NAME,
            AsmKit.EMPTY_METHOD_DESCRIPTOR,
            null,
            null
        );
        constructor.visitVarInsn(Opcodes.ALOAD, 0);
        constructor.visitMethodInsn(
            Opcodes.INVOKESPECIAL,
            AsmKit.OBJECT_NAME,
            AsmKit.CONSTRUCTOR_NAME,
            AsmKit.EMPTY_METHOD_DESCRIPTOR,
            false
        );
        constructor.visitInsn(Opcodes.RETURN);
        constructor.visitMaxs(0, 0);
        constructor.visitEnd();
        return writer;
    }

    private static Class<?> defineClass(String internalName, ClassWriter writer) throws Exception {
        byte[] bytes = writer.toByteArray();
        TestClassLoader loader = new TestClassLoader();
        return loader.define(internalName.replace('/', '.'), bytes);
    }

    private static Object sampleValue(Class<?> type) {
        if (type.equals(boolean.class)) {
            return true;
        }
        if (type.equals(byte.class)) {
            return (byte) 12;
        }
        if (type.equals(char.class)) {
            return 'c';
        }
        if (type.equals(short.class)) {
            return (short) 345;
        }
        if (type.equals(int.class)) {
            return 789;
        }
        if (type.equals(long.class)) {
            return 1234567890123L;
        }
        if (type.equals(float.class)) {
            return 1.25f;
        }
        if (type.equals(double.class)) {
            return 2.5d;
        }
        if (type.equals(String.class)) {
            return "text";
        }
        if (type.equals(boolean[].class)) {
            return new boolean[]{true};
        }
        if (type.equals(byte[].class)) {
            return new byte[]{1};
        }
        if (type.equals(char[].class)) {
            return new char[]{'a'};
        }
        if (type.equals(short[].class)) {
            return new short[]{2};
        }
        if (type.equals(int[].class)) {
            return new int[]{3};
        }
        if (type.equals(long[].class)) {
            return new long[]{4L};
        }
        if (type.equals(float[].class)) {
            return new float[]{5.0f};
        }
        if (type.equals(double[].class)) {
            return new double[]{6.0};
        }
        if (type.equals(String[].class)) {
            return new String[]{"array"};
        }
        if (type.equals(Object[].class)) {
            return new Object[]{new Object()};
        }
        return new Object();
    }

    public static class Target {

        public String greet(String name) {
            return "hello " + name;
        }
    }

    public interface Greeting {

        String greet(String name);
    }

    public static class GreetingImpl implements Greeting {

        @Override
        public String greet(String name) {
            return "hi " + name;
        }
    }

    private static final class TestClassLoader extends ClassLoader {

        private Class<?> define(String name, byte[] bytes) {
            return defineClass(name, bytes, 0, bytes.length);
        }
    }
}
