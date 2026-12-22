package tests.core.base.system;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.opentest4j.AssertionFailedError;
import space.sunqian.fj.asm.ClassReader;
import space.sunqian.fj.asm.ClassVisitor;
import space.sunqian.fj.asm.FieldVisitor;
import space.sunqian.fj.asm.MethodVisitor;
import space.sunqian.fj.asm.Opcodes;
import space.sunqian.fj.asm.Type;
import space.sunqian.fj.base.exception.UnknownPrimitiveTypeException;
import space.sunqian.fj.base.system.JvmException;
import space.sunqian.fj.base.system.JvmKit;
import space.sunqian.fj.base.system.SystemKeys;
import tests.core.reflect.TypeFixtures;

import java.io.Serializable;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.WildcardType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.RandomAccess;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static internal.test.FjTester.invokeThrows;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class JvmTest {

    private static final RuntimeException CAUSE = new RuntimeException("cause");
    private static final SignatureParser DS_PARSER = signatureParserOf(DS.class);
    private static final SignatureParser ODS_PARSER = signatureParserOf(ODS.class);
    private static final Method TO_PRIMITIVE_DESCRIPTOR =
        declaredMethod(JvmKit.class, "toPrimitiveDescriptor", Class.class);

    @Test
    public void testJvmDescription() {
        assertEquals(
            System.getProperty(SystemKeys.JAVA_VM_NAME)
                + ":" + System.getProperty(SystemKeys.JAVA_VM_VERSION)
                + ":" + System.getProperty(SystemKeys.JAVA_VERSION),
            JvmKit.jvmDescription()
        );
    }

    @Test
    public void testCurrentJavaMajorVersion() {
        assertTrue(JvmKit.javaMajorVersion() >= 8);
    }

    @ParameterizedTest
    @MethodSource("javaMajorVersions")
    public void testJavaMajorVersion(String version, int expected) {
        assertEquals(expected, JvmKit.javaMajorVersion(version));
    }

    private static Stream<Arguments> javaMajorVersions() {
        return Stream.of(
            Arguments.of("1.8.0_452", 8),
            Arguments.of("25", 25),
            Arguments.of("25.0.0-ea", 25),
            Arguments.of("17-ea", 17),
            Arguments.of("21-preview", 21),
            Arguments.of("1.8", 8),
            Arguments.of("1.8-ea", 8),
            Arguments.of("1.ea", -1)
        );
    }

    @ParameterizedTest
    @MethodSource("genericMethodSignatures")
    public void testGenericMethodSignature(Method method, String expected) {
        assertEquals(expected != null, JvmKit.needSignature(method));
        assertEquals(expected, JvmKit.toSignature(method));
    }

    private static Stream<Arguments> genericMethodSignatures() {
        return Stream.of(
            Arguments.of(
                declaredMethod(JvmTest.class, "genericMethodWithoutParameters"),
                "<T:Ljava/lang/Object;>()V"
            ),
            Arguments.of(
                declaredMethod(JvmTest.class, "genericMethodThrowsException"),
                "<E:Ljava/lang/Exception;>()V^TE;"
            ),
            Arguments.of(
                declaredMethod(JvmTest.class, "genericMethodWithCheckedException"),
                "<T:Ljava/lang/Object;>()V"
            ),
            Arguments.of(
                declaredMethod(JvmTest.class, "genericMethodThrowsCheckedException"),
                "<E:Ljava/lang/Exception;>()V^TE;^Ljava/io/IOException;"
            ),
            Arguments.of(
                declaredMethod(GenericExceptionHolder.class, "throwsClassTypeVariable"),
                "()V^TE;"
            ),
            Arguments.of(
                declaredMethod(JvmTest.class, "checkedExceptionMethod"),
                (String) null
            )
        );
    }

    private static class GenericExceptionHolder<E extends Exception> {

        private void throwsClassTypeVariable() throws E {
        }
    }

    private static <T> void genericMethodWithoutParameters() {
    }

    private static void checkedExceptionMethod() throws java.io.IOException {
    }

    private static <E extends Exception> void genericMethodThrowsException() throws E {
    }

    private static <T> void genericMethodWithCheckedException() throws java.io.IOException {
    }

    private static <E extends Exception> void genericMethodThrowsCheckedException()
        throws E, java.io.IOException {
    }

    @ParameterizedTest
    @MethodSource("internalNames")
    public void testInternalName(Class<?> cls, String expected) {
        assertEquals(expected, JvmKit.toInternalName(cls));
    }

    private static Stream<Arguments> internalNames() {
        return Stream.<Class<?>>of(
            boolean.class,
            byte.class,
            short.class,
            char.class,
            int.class,
            long.class,
            float.class,
            double.class,
            void.class,
            Object.class,
            Object[].class,
            Object[][].class,
            String.class,
            String[].class,
            String[][].class,
            JvmTest.class,
            JvmTest[].class,
            JvmTest[][].class
        ).map(cls -> Arguments.of(cls, asmInternalName(cls)));
    }

    @ParameterizedTest
    @MethodSource("classDescriptors")
    public void testClassDescriptor(Class<?> cls, String expected) {
        assertEquals(expected, JvmKit.toDescriptor(cls));
    }

    private static Stream<Arguments> classDescriptors() {
        return Stream.<Class<?>>of(
            boolean.class,
            byte.class,
            short.class,
            char.class,
            int.class,
            long.class,
            float.class,
            double.class,
            void.class,
            boolean[].class,
            boolean[][].class,
            Object.class,
            Object[].class,
            Object[][].class,
            String.class,
            String[].class,
            String[][].class,
            Integer.class
        ).map(cls -> Arguments.of(cls, asmDescriptor(cls)));
    }

    @ParameterizedTest
    @MethodSource("fieldDescriptors")
    public void testFieldDescriptor(Field field, String expected) {
        assertEquals(expected, JvmKit.toDescriptor(field.getGenericType()));
    }

    private static Stream<Arguments> fieldDescriptors() {
        return Stream.concat(
            fieldNames(DS.fieldNum).map(name ->
                Arguments.of(field(DS.class, name), DS_PARSER.fieldDescriptor(name))),
            fieldNames(ODS.fieldNum).map(name ->
                Arguments.of(field(ODS.class, name), ODS_PARSER.fieldDescriptor(name)))
        );
    }

    @ParameterizedTest
    @MethodSource("methodDescriptors")
    public void testMethodDescriptor(Method method, String expected) {
        assertEquals(expected, JvmKit.toDescriptor(method));
    }

    private static Stream<Arguments> methodDescriptors() {
        return Stream.concat(
            methodNames(DS.methodNum).map(name ->
                Arguments.of(declaredMethodByName(DS.class, name), DS_PARSER.methodDescriptor(name))),
            methodNames(ODS.methodNum).map(name ->
                Arguments.of(declaredMethodByName(ODS.class, name), ODS_PARSER.methodDescriptor(name)))
        );
    }

    @ParameterizedTest
    @MethodSource("constructorDescriptors")
    public void testConstructorDescriptor(Constructor<?> constructor, String expected) {
        assertEquals(expected, JvmKit.toDescriptor(constructor));
        assertTrue(DS_PARSER.hasConstructorDescriptor(expected));
    }

    private static Stream<Arguments> constructorDescriptors() {
        return Stream.of(
            Arguments.of(constructor(DS.class), "()V"),
            Arguments.of(
                constructor(DS.class, String.class),
                "(Ljava/lang/String;)V"
            ),
            Arguments.of(
                constructor(DS.class, String.class, List.class),
                "(Ljava/lang/String;Ljava/util/List;)V"
            ),
            Arguments.of(
                constructor(DS.class, String.class, List.class, Map.class),
                "(Ljava/lang/String;Ljava/util/List;Ljava/util/Map;)V"
            ),
            Arguments.of(
                constructor(DS.class, String.class, String.class, Integer.class),
                "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;)V"
            )
        );
    }

    @Test
    public void testToDescriptorRejectsUnknownType() {
        assertThrows(JvmException.class, () -> JvmKit.toDescriptor(upperWildcard()));
    }

    private static WildcardType upperWildcard() {
        return new WildcardType() {
            @Override
            public java.lang.reflect.Type[] getUpperBounds() {
                return new java.lang.reflect.Type[]{String.class};
            }

            @Override
            public java.lang.reflect.Type[] getLowerBounds() {
                return new java.lang.reflect.Type[0];
            }
        };
    }

    @Test
    public void testToPrimitiveDescriptorRejectsUnknownPrimitive() {
        invokeThrows(UnknownPrimitiveTypeException.class, TO_PRIMITIVE_DESCRIPTOR, null, Object.class);
    }

    @ParameterizedTest
    @MethodSource("classSignatures")
    public void testClassSignature(Class<?> cls, String expected) {
        assertEquals(expected, JvmKit.toSignature(cls));
    }

    private static Stream<Arguments> classSignatures() {
        return Stream.<Class<?>>of(
            PlainClassA.class,
            PlainClassB.class,
            PlainClassC.class,
            PlainClassD.class,
            PlainClassE.class,
            PlainClassF.class,
            GenericClassA.class,
            GenericClassB.class,
            GenericClassC.class,
            GenericClassD.class,
            GenericClassE.class,
            GenericClassF.class,
            ComplexClassA.class,
            ComplexClassC.class,
            Inter.class
        ).map(cls -> Arguments.of(cls, asmClassSignature(cls)));
    }

    private static abstract class PlainClassA {
    }

    private static abstract class PlainClassB extends Number {
    }

    private static abstract class PlainClassC implements List {
    }

    private static abstract class PlainClassD implements List<String> {
    }

    private static abstract class PlainClassE extends Number implements List<String> {
    }

    private static abstract class PlainClassF extends Number
        implements Map<String, String>, Serializable, RandomAccess {
    }

    private static abstract class GenericClassA<T> {
    }

    private static abstract class GenericClassB<T extends String> {
    }

    private static abstract class GenericClassC<T extends String & Serializable> {
    }

    private static abstract class GenericClassD<T extends CharSequence & Serializable> {
    }

    private static abstract class GenericClassE<T extends CharSequence & Serializable, U extends T> {
    }

    private static abstract class GenericClassF<
        T extends CharSequence & Serializable & RandomAccess,
        U extends T,
        W
        > {
    }

    private static abstract class ComplexClassA<
        T extends CharSequence & Serializable & RandomAccess,
        U extends T,
        W
        > extends Number implements Map<String, String>, Serializable, RandomAccess {
    }

    private static abstract class ComplexClassB<T> {
    }

    private static abstract class ComplexClassC extends ComplexClassB<String> {
    }

    @ParameterizedTest
    @MethodSource("fieldSignatures")
    public void testFieldSignature(Field field, String expected) {
        assertEquals(expected, JvmKit.toSignature(field));
    }

    private static Stream<Arguments> fieldSignatures() {
        return Stream.concat(
            fieldNames(DS.fieldNum).map(name ->
                Arguments.of(field(DS.class, name), DS_PARSER.fieldSignature(name))),
            fieldNames(ODS.fieldNum).map(name ->
                Arguments.of(field(ODS.class, name), ODS_PARSER.fieldSignature(name)))
        );
    }

    @ParameterizedTest
    @MethodSource("methodSignatures")
    public void testMethodSignature(Method method, String expected) {
        assertEquals(expected, JvmKit.toSignature(method));
    }

    private static Stream<Arguments> methodSignatures() {
        return Stream.concat(
            methodNames(DS.methodNum).map(name ->
                Arguments.of(declaredMethodByName(DS.class, name), DS_PARSER.methodSignature(name))),
            methodNames(ODS.methodNum).map(name ->
                Arguments.of(declaredMethodByName(ODS.class, name), ODS_PARSER.methodSignature(name)))
        );
    }

    @ParameterizedTest
    @MethodSource("constructorSignatures")
    public void testConstructorSignature(Constructor<?> constructor, String expected) {
        assertEquals(expected, JvmKit.toSignature(constructor));
    }

    private static Stream<Arguments> constructorSignatures() {
        return constructorDescriptors().map(arguments -> {
            Constructor<?> constructor = (Constructor<?>) arguments.get()[0];
            String descriptor = (String) arguments.get()[1];
            return Arguments.of(constructor, DS_PARSER.constructorSignature(descriptor));
        });
    }

    @Test
    public void testToSignatureRejectsUnknownType() {
        assertThrows(JvmException.class, () -> JvmKit.toSignature(otherType()));
    }

    private static java.lang.reflect.Type otherType() {
        return new java.lang.reflect.Type() {
        };
    }

    @ParameterizedTest
    @MethodSource("rawTypeCases")
    public void testToRawClassRejectsUnsupportedType(Method method, Object type) {
        invokeThrows(JvmException.class, method, null, type);
    }

    private static Stream<Arguments> rawTypeCases() {
        return Stream.of(
            Arguments.of(
                declaredMethod(JvmKit.class, "toRawClass", ParameterizedType.class),
                TypeFixtures.errorParameterizedType()
            ),
            Arguments.of(
                declaredMethod(JvmKit.class, "toRawClass", GenericArrayType.class),
                genericArrayOfOtherType()
            )
        );
    }

    @ParameterizedTest
    @MethodSource("exceptionMethods")
    public void testToExceptions(Method method, String[] expected) {
        assertArrayEquals(expected, JvmKit.toExceptions(method));
    }

    private static Stream<Arguments> exceptionMethods() {
        return Stream.of(
            Arguments.of(declaredMethod(ExceptionMethods.class, "x1"), (String[]) null),
            Arguments.of(
                declaredMethod(ExceptionMethods.class, "x2"),
                new String[]{"java/lang/Exception"}
            )
        );
    }

    private static class ExceptionMethods {

        public void x1() {
        }

        public void x2() throws Exception {
        }
    }

    @Test
    public void testJvmExceptionDefaultConstructor() {
        JvmException exception = new JvmException();
        assertNull(exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    public void testJvmExceptionMessageConstructor() {
        JvmException exception = new JvmException("message");
        assertEquals("message", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    public void testJvmExceptionMessageAndCauseConstructor() {
        JvmException exception = new JvmException("message", CAUSE);
        assertEquals("message", exception.getMessage());
        assertSame(CAUSE, exception.getCause());
    }

    @Test
    public void testJvmExceptionCauseConstructor() {
        JvmException exception = new JvmException(CAUSE);
        assertSame(CAUSE, exception.getCause());
    }

    private static Stream<String> fieldNames(int count) {
        return IntStream.rangeClosed(1, count).mapToObj(i -> "f" + i);
    }

    private static Stream<String> methodNames(int count) {
        return IntStream.rangeClosed(1, count).mapToObj(i -> "m" + i);
    }

    private static Method declaredMethod(Class<?> cls, String name, Class<?>... parameterTypes) {
        try {
            return cls.getDeclaredMethod(name, parameterTypes);
        } catch (NoSuchMethodException e) {
            throw new AssertionFailedError(e.getMessage(), e);
        }
    }

    private static Method declaredMethodByName(Class<?> cls, String name) {
        for (Method method : cls.getDeclaredMethods()) {
            if (method.getName().equals(name)) {
                return method;
            }
        }
        throw new AssertionFailedError("Method not found: " + cls.getName() + "." + name);
    }

    private static Field field(Class<?> cls, String name) {
        try {
            return cls.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            throw new AssertionFailedError(e.getMessage(), e);
        }
    }

    private static Constructor<?> constructor(Class<?> cls, Class<?>... parameterTypes) {
        try {
            return cls.getDeclaredConstructor(parameterTypes);
        } catch (NoSuchMethodException e) {
            throw new AssertionFailedError(e.getMessage(), e);
        }
    }

    private static GenericArrayType genericArrayOfOtherType() {
        return new GenericArrayType() {
            @Override
            public java.lang.reflect.Type getGenericComponentType() {
                return otherType();
            }
        };
    }

    private static String asmInternalName(Class<?> cls) {
        return Type.getInternalName(cls);
    }

    private static String asmDescriptor(Class<?> cls) {
        return Type.getDescriptor(cls);
    }

    private static String asmClassSignature(Class<?> cls) {
        return signatureParserOf(cls).classSignature();
    }

    private static SignatureParser signatureParserOf(Class<?> cls) {
        try {
            return signatureParser(cls);
        } catch (Exception e) {
            throw new AssertionFailedError(e.getMessage(), e);
        }
    }

    private static SignatureParser signatureParser(Class<?> cls) throws Exception {
        SignatureParser signatureParser = new SignatureParser();
        ClassReader cr = new ClassReader(cls.getName());
        cr.accept(signatureParser, 0);
        return signatureParser;
    }

    static class SignatureParser extends ClassVisitor {

        private String classSignature;
        private final Map<String, String> fieldDesc = new HashMap<>();
        private final Map<String, String> methodDesc = new HashMap<>();
        private final Map<String, String> fieldSig = new HashMap<>();
        private final Map<String, String> methodSig = new HashMap<>();
        private final Map<String, String> constructorInfo = new HashMap<>();

        public SignatureParser() {
            super(Opcodes.ASM7);
        }

        @Override
        public void visit(
            int version,
            int access,
            String name,
            String signature,
            String superName,
            String[] interfaces
        ) {
            this.classSignature = signature;
            super.visit(version, access, name, signature, superName, interfaces);
        }

        @Override
        public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
            fieldDesc.put(name, descriptor);
            fieldSig.put(name, signature);
            return super.visitField(access, name, descriptor, signature, value);
        }

        @Override
        public MethodVisitor visitMethod(
            int access,
            String name,
            String descriptor,
            String signature,
            String[] exceptions
        ) {
            if (name.equals("<init>")) {
                constructorInfo.put(descriptor, signature);
            }
            methodDesc.put(name, descriptor);
            methodSig.put(name, signature);
            return super.visitMethod(access, name, descriptor, signature, exceptions);
        }

        public String classSignature() {
            return classSignature == null ?
                null : classSignature.replace("*", "+Ljava/lang/Object;");
        }

        public String fieldDescriptor(String name) {
            return fieldDesc.get(name);
        }

        public String fieldSignature(String name) {
            String sig = fieldSig.get(name);
            return sig == null ? null : sig.replace("*", "+Ljava/lang/Object;");
        }

        public String methodDescriptor(String name) {
            return methodDesc.get(name);
        }

        public String methodSignature(String name) {
            String sig = methodSig.get(name);
            return sig == null ? null : sig.replace("*", "+Ljava/lang/Object;");
        }

        public boolean hasConstructorDescriptor(String descriptor) {
            return constructorInfo.containsKey(descriptor);
        }

        public String constructorSignature(String name) {
            String sig = constructorInfo.get(name);
            return sig == null ? null : sig.replace("*", "+Ljava/lang/Object;");
        }
    }

    abstract static class DS<
        T extends String,
        U extends T,
        V extends Serializable & RandomAccess,
        W extends RandomAccess & Serializable,
        F extends List<? extends String>
        > {

        static final int fieldNum = 23;
        static final int methodNum = 15;

        int f1;
        String f2;
        List<String> f3;
        List<? extends List<String>> f4;
        Map<? extends List<String>, ? super List<String>> f5;
        Map<?, ?> f6;
        T f7;
        U f8;
        V f9;
        W f10;
        F f11;
        int[] f12;
        String[] f13;
        List<String>[] f14;
        List<? extends List<String>>[][] f15;
        Map<? extends List<String>, ? super List<String>>[] f16;
        Map<?, ?>[][] f17;
        T[] f18;
        U[] f19;
        V[] f20;
        W[] f21;
        F[] f22;
        F[][] f23;

        DS() {
        }

        DS(String a) {
        }

        DS(String a, List<String> b) {
        }

        DS(String a, List<String> b, Map<? super String, ? extends Integer> c) {
        }

        <O extends String, P extends O, Q extends Integer> DS(O o, P p, Q q) {
        }

        abstract void m1();

        abstract void m2(String a);

        abstract void m3(String a, List<String> b);

        abstract void m4(String a, List<String> b, Map<? super String, ? extends Integer> c);

        abstract int m5();

        abstract int m6(String a);

        abstract int m7(String a, List<String> b);

        abstract int m8(String a, List<String> b, Map<? super String, ? extends Integer> c);

        abstract String m9();

        abstract String m10(String a);

        abstract String m11(String a, List<String> b);

        abstract String m12(String a, List<String> b, Map<? super String, ? extends Integer> c);

        abstract F[][] m13(
            String a,
            List<String> b,
            Map<? super String, ? extends Integer> c,
            T t,
            U[] u,
            List<? extends V> v,
            Map<? super W, ? extends W> w
        );

        abstract <
            O extends String & List<String>,
            P extends List<? super String> & Serializable,
            Q extends P
            > F[][] m14(
            String a,
            List<String> b,
            Map<? super String, ? extends Integer> c,
            T t,
            U[] u,
            List<? extends V> v,
            Map<? super W, ? extends W> w,
            O o,
            P p,
            Q q,
            O[] oo,
            P[][] pp,
            Q[][][] qq
        );

        abstract <O extends ODS<String, String>, P extends ODS<String, String>.IDS<Integer, Integer>>
        P m15(O o, P p, P[] pp);
    }

    abstract class ODS<T, U> {

        abstract class IDS<O, P> {
        }

        static final int fieldNum = 6;
        static final int methodNum = 7;

        ODS<String, String>.IDS<Integer, Integer> f1;
        ODS<? super String, ? extends String>.IDS<? super Integer, ? extends Integer> f2;
        ODS<? super String, ? extends String>.IDS<? super Integer, ? extends Integer>[] f3;
        List<? extends ODS<? super String, ? extends String>.IDS<? super Integer, ? extends Integer>> f4;
        List<? extends ODS<? super String, ? extends String>.IDS<? super Integer, ? extends Integer>>[] f5;
        List<? extends ODS<? super String, ? extends String>.IDS<? super Integer, ? extends Integer>[]> f6;

        abstract ODS<String, String>.IDS<Integer, Integer> m1(
            ODS<String, String>.IDS<Integer, Integer> a);

        abstract ODS<? super String, ? extends String>.IDS<? super Integer, ? extends Integer> m2(
            ODS<? super String, ? extends String>.IDS<? super Integer, ? extends Integer> a);

        abstract ODS<? super String, ? extends String>.IDS<? super Integer, ? extends Integer>[] m3(
            ODS<? super String, ? extends String>.IDS<? super Integer, ? extends Integer>[] a);

        abstract List<? extends ODS<? super String, ? extends String>.IDS<? super Integer, ? extends Integer>> m4(
            List<? extends ODS<? super String, ? extends String>.IDS<? super Integer, ? extends Integer>> a);

        abstract List<? extends ODS<? super String, ? extends String>.IDS<? super Integer, ? extends Integer>>[] m5(
            List<? extends ODS<? super String, ? extends String>.IDS<? super Integer, ? extends Integer>>[] a);

        abstract List<? extends ODS<? super String, ? extends String>.IDS<? super Integer, ? extends Integer>[]> m6(
            List<? extends ODS<? super String, ? extends String>.IDS<? super Integer, ? extends Integer>[]> a);

        abstract <A extends CharSequence & RandomAccess, B extends A> B m7(
            A a, B b, ODS<String, String>.IDS<Integer, Integer> c);
    }

    interface Inter extends List<String> {
    }
}
