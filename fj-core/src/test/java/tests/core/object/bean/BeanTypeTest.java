package tests.core.object.bean;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.junit.jupiter.api.BeforeEach;
import org.opentest4j.AssertionFailedError;
import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.collect.SetKit;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.object.annotation.AnnotationGroup;
import space.sunqian.fj.object.bean.BeanException;
import space.sunqian.fj.object.bean.BeanIntrospector;
import space.sunqian.fj.object.bean.BeanKit;
import space.sunqian.fj.object.bean.BeanType;
import space.sunqian.fj.object.bean.MapType;
import space.sunqian.fj.object.bean.PropertyType;
import space.sunqian.fj.object.bean.PropertyTypeBase;
import space.sunqian.fj.object.bean.handlers.CommonBeanHandler;
import space.sunqian.fj.reflect.TypeRef;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.stream.Collectors;

import static internal.test.FjTester.printFor;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BeanTypeTest {

    private static final BeanType TEST_BEAN_TYPE;
    private static final Field STR_FIELD;
    private static final Field I_FIELD;
    private static final Field STR_ARRAY_FIELD;
    private static final Field T_FIELD;
    private static final Field B_FIELD;
    private static final Field BB_FIELD;
    private static final Field BB_CAPITAL_FIELD;
    private static final Method STR_GETTER;
    private static final Method STR_SETTER;
    private static final Method I_GETTER;
    private static final Method STR_ARRAY_SETTER;
    private static final Method T_GETTER;
    private static final Method T_SETTER;
    private static final Method U_GETTER;
    private static final Method U_SETTER;
    private static final Method CLASS_GETTER;
    private static final Method B_GETTER;
    private static final Method BB_GETTER;
    private static final Method BB_CAPITAL_GETTER;

    static {
        try {
            Type type = new TypeRef<TestData<CharSequence, String>>() {}.type();
            TEST_BEAN_TYPE = BeanType.of(type);
            STR_FIELD = TestData.class.getDeclaredField("str");
            I_FIELD = TestData.class.getDeclaredField("i");
            STR_ARRAY_FIELD = TestData.class.getDeclaredField("strArray");
            T_FIELD = TestData.class.getDeclaredField("t");
            B_FIELD = TestData.class.getDeclaredField("b");
            BB_FIELD = TestData.class.getDeclaredField("bb");
            BB_CAPITAL_FIELD = TestData.class.getDeclaredField("BB");
            STR_GETTER = TestData.class.getDeclaredMethod("getStr");
            STR_SETTER = TestData.class.getDeclaredMethod("setStr", String.class);
            I_GETTER = TestData.class.getDeclaredMethod("getI");
            STR_ARRAY_SETTER = TestData.class.getDeclaredMethod("setStrArray", String[].class);
            T_GETTER = TestData.class.getDeclaredMethod("getT");
            T_SETTER = TestData.class.getDeclaredMethod("setT", Object.class);
            U_GETTER = TestData.class.getDeclaredMethod("getUU");
            U_SETTER = TestData.class.getDeclaredMethod("setUU", Object.class);
            CLASS_GETTER = TestData.class.getMethod("getClass");
            B_GETTER = TestData.class.getDeclaredMethod("isB");
            BB_GETTER = TestData.class.getDeclaredMethod("isBb");
            BB_CAPITAL_GETTER = TestData.class.getDeclaredMethod("isBB");
        } catch (Exception e) {
            throw new AssertionFailedError(e.getMessage(), e);
        }
    }

    private TestData<CharSequence, String> testDataInstance;

    @BeforeEach
    public void setUp() {
        testDataInstance = new TestData<>();
    }

    @Test
    public void testBeanTypeBasicProperties() throws Exception {
        assertSame(BeanIntrospector.defaultIntrospector(), TEST_BEAN_TYPE.introspector());
        assertEquals(new TypeRef<TestData<CharSequence, String>>() {}.type(), TEST_BEAN_TYPE.genericType());
        assertEquals(TestData.class, TEST_BEAN_TYPE.rawType());
        assertFalse(TEST_BEAN_TYPE instanceof MapType);
        assertSame(AnnotationGroup.empty(), TEST_BEAN_TYPE.annotations());
        assertThrows(ClassCastException.class, () -> TEST_BEAN_TYPE.asMapType());
        assertEquals(
            SetKit.toSet("str", "i", "strArray", "t", "UU", "class", "b", "bb", "BB"),
            TEST_BEAN_TYPE.properties().keySet()
        );
        printFor("BeanType toString", TEST_BEAN_TYPE);
        assertEquals(
            TEST_BEAN_TYPE.genericType().getTypeName() + "{" +
                TEST_BEAN_TYPE.properties().values().stream()
                    .map(PropertyType::toString)
                    .collect(Collectors.joining(", "))
                + "}",
            TEST_BEAN_TYPE.toString()
        );
    }

    @Test
    public void testBeanTypeInstanceInitialState() {
        assertNull(testDataInstance.str);
        assertEquals(0, testDataInstance.i);
        assertNull(testDataInstance.strArray);
        assertNull(testDataInstance.t);
        assertNull(testDataInstance.u);
    }

    @Test
    public void testBeanTypePropertyStr() throws Exception {
        PropertyType str = TEST_BEAN_TYPE.getProperty("str");
        verifyPropertyBasic(str, TEST_BEAN_TYPE, "str", String.class, String.class);
        assertEquals(STR_FIELD, str.field());
        assertEquals(STR_GETTER, str.getterMethod());
        assertEquals(STR_SETTER, str.setterMethod());
        assertTrue(str.isReadable());
        assertNull(str.getValue(testDataInstance));
        assertTrue(str.isWritable());
        str.setValue(testDataInstance, "hello");
        assertEquals("hello", testDataInstance.str);
    }

    @Test
    public void testBeanTypePropertyI() throws Exception {
        PropertyType i = TEST_BEAN_TYPE.getProperty("i");
        verifyPropertyBasic(i, TEST_BEAN_TYPE, "i", int.class, int.class);
        assertEquals(I_FIELD, i.field());
        assertEquals(I_GETTER, i.getterMethod());
        assertNull(i.setterMethod());
        assertTrue(i.isReadable());
        assertEquals(0, i.getValue(testDataInstance));
        assertFalse(i.isWritable());
        assertThrows(BeanException.class, () -> i.setValue(testDataInstance, 1));
    }

    @Test
    public void testBeanTypePropertyStrArray() throws Exception {
        PropertyType strArray = TEST_BEAN_TYPE.getProperty("strArray");
        verifyPropertyBasic(strArray, TEST_BEAN_TYPE, "strArray", String[].class, String[].class);
        assertEquals(STR_ARRAY_FIELD, strArray.field());
        assertNull(strArray.getterMethod());
        assertEquals(STR_ARRAY_SETTER, strArray.setterMethod());
        assertFalse(strArray.isReadable());
        assertThrows(BeanException.class, () -> strArray.getValue(testDataInstance));
        assertTrue(strArray.isWritable());
        strArray.setValue(testDataInstance, new String[]{"hello"});
        assertArrayEquals(new String[]{"hello"}, testDataInstance.strArray);
    }

    @Test
    public void testBeanTypePropertyT() throws Exception {
        PropertyType t = TEST_BEAN_TYPE.getProperty("t");
        verifyPropertyBasic(t, TEST_BEAN_TYPE, "t", CharSequence.class, CharSequence.class);
        assertEquals(T_FIELD, t.field());
        assertEquals(T_GETTER, t.getterMethod());
        assertEquals(T_SETTER, t.setterMethod());
        assertTrue(t.isReadable());
        assertNull(t.getValue(testDataInstance));
        assertTrue(t.isWritable());
        t.setValue(testDataInstance, "hello");
        assertEquals("hello", testDataInstance.t);
    }

    @Test
    public void testBeanTypePropertyUU() throws Exception {
        PropertyType UU = TEST_BEAN_TYPE.getProperty("UU");
        verifyPropertyBasic(UU, TEST_BEAN_TYPE, "UU", String.class, String.class);
        assertNull(UU.field());
        assertEquals(U_GETTER, UU.getterMethod());
        assertEquals(U_SETTER, UU.setterMethod());
        assertTrue(UU.isReadable());
        assertNull(UU.getValue(testDataInstance));
        assertTrue(UU.isWritable());
        UU.setValue(testDataInstance, "hello");
        assertEquals("hello", testDataInstance.u);
    }

    @Test
    public void testBeanTypePropertyClass() throws Exception {
        PropertyType classProp = TEST_BEAN_TYPE.getProperty("class");
        assertSame(TEST_BEAN_TYPE, classProp.owner());
        assertEquals("class", classProp.name());
        assertEquals(new TypeRef<Class<?>>() {}.type(), classProp.genericType());
        assertEquals(Class.class, classProp.rawType());
        assertNull(classProp.field());
        assertEquals(CLASS_GETTER, classProp.getterMethod());
        assertNull(classProp.setterMethod());
        assertTrue(classProp.isReadable());
        assertEquals(TestData.class, classProp.getValue(testDataInstance));
        assertFalse(classProp.isWritable());
    }

    @Test
    public void testBeanTypePropertyB() throws Exception {
        PropertyType b = TEST_BEAN_TYPE.getProperty("b");
        verifyBooleanProperty(b, TEST_BEAN_TYPE, "b", B_FIELD, B_GETTER, testDataInstance);
    }

    @Test
    public void testBeanTypePropertyBb() throws Exception {
        PropertyType bb = TEST_BEAN_TYPE.getProperty("bb");
        verifyBooleanProperty(bb, TEST_BEAN_TYPE, "bb", BB_FIELD, BB_GETTER, testDataInstance);
    }

    @Test
    public void testBeanTypePropertyBB() throws Exception {
        PropertyType BB = TEST_BEAN_TYPE.getProperty("BB");
        verifyBooleanProperty(BB, TEST_BEAN_TYPE, "BB", BB_CAPITAL_FIELD, BB_CAPITAL_GETTER, testDataInstance);
    }

    @Test
    public void testBeanTypeErrorType() {
        assertThrows(BeanException.class, () -> BeanType.of(TestData.class.getTypeParameters()[0]));
    }

    @Test
    public void testBeanTypeRawType() {
        BeanType raw = BeanType.of(TestData.class);
        assertEquals(TestData.class.getTypeParameters()[0], raw.getProperty("t").genericType());
        assertEquals(TestData.class.getTypeParameters()[1], raw.getProperty("UU").genericType());
    }

    @Test
    public void testBeanTypePublicField() throws Exception {
        BeanType publicFieldMeta = BeanType.of(ForPublicFiled.class);
        assertEquals(
            ForPublicFiled.class.getField("publicField"),
            publicFieldMeta.getProperty("publicField").field()
        );
    }

    @Test
    public void testBeanTypeEqualHashCode() throws Exception {
        BeanType a1 = BeanType.of(A.class);
        BeanType a2 = BeanType.of(A.class);
        BeanType b1 = BeanType.of(B.class);
        BeanIntrospector introspector2 = BeanIntrospector.newIntrospector(
            SimpleCache.ofStrong(), new CommonBeanHandler()
        );
        BeanType a3 = introspector2.introspect(A.class);
        assertEquals(a1, a1);
        assertFalse(a1.equals(""));
        assertEquals(a1, a2);
        assertFalse(a1.equals(b1));
        assertFalse(a1.equals(a3));

        PropertyType ap1 = a1.getProperty("class");
        PropertyType appp = a1.getProperty("pp");
        PropertyType ap2 = a2.getProperty("class");
        PropertyType bp1 = b1.getProperty("class");
        PropertyType ap3 = a3.getProperty("class");
        assertTrue(ap1.equals(ap1));
        assertEquals(ap1, ap2);
        assertFalse(ap1.equals(appp));
        assertFalse(ap1.equals(""));
        assertFalse(ap1.equals(bp1));
        assertFalse(ap1.equals(ap3));

        int result = 1;
        result = 31 * result + a1.genericType().hashCode();
        result = 31 * result + a1.introspector().hashCode();
        assertEquals(result, a1.hashCode());

        result = 1;
        result = 31 * result + ap1.name().hashCode();
        result = 31 * result + ap1.owner().hashCode();
        assertEquals(result, ap1.hashCode());

        {
            // Test different introspector
            BeanIntrospector softIntrospector = BeanIntrospector.newIntrospector(
                SimpleCache.ofSoft(),
                BeanIntrospector.defaultIntrospector().asHandler()
            );
            BeanType om = softIntrospector.introspect(A.class);
            assertNotEquals(a1, om);
            BeanIntrospector phantomIntrospector = BeanIntrospector.newIntrospector(
                SimpleCache.ofPhantom(),
                BeanIntrospector.defaultIntrospector().asHandler()
            );
            BeanType op1 = phantomIntrospector.introspect(A.class);
            BeanType op2 = phantomIntrospector.introspect(A.class);
            assertEquals(op1, op2);
        }

        {
            // Test same owner instance
            PropertyType p1 = new TestPropertyType(a1, "prop");
            PropertyType p2 = new TestPropertyType(a1, "prop");
            assertTrue(BeanKit.equals(p1, p2));
        }
    }

    @Test
    public void testBeanTypeIntrospector() throws Exception {
        assertSame(BeanIntrospector.defaultIntrospector(), BeanIntrospector.defaultIntrospector());
        testBeanTypeIntrospectorWithHandler(BeanIntrospector.defaultIntrospector());
    }

    private void testBeanTypeIntrospectorWithHandler(BeanIntrospector introspector) throws Exception {
        BeanIntrospector preIntrospector = BeanIntrospector.newIntrospector(
            SimpleCache.ofSoft(), new PreHandler(), introspector.asHandler()
        );
        BeanType preMeta = preIntrospector.introspect(Object.class);
        assertEquals(Object.class, preMeta.genericType());
        assertEquals(0, preMeta.properties().size());

        BeanIntrospector lastIntrospector = BeanIntrospector.newIntrospector(
            SimpleCache.ofSoft(), introspector.asHandler(), new LastHandler()
        );
        BeanType lastMeta = lastIntrospector.introspect(Object.class);
        assertEquals(Object.class, lastMeta.genericType());
        assertEquals(SetKit.toSet("class", "test"), lastMeta.properties().keySet());

        BeanIntrospector asPreIntrospector = BeanIntrospector.newIntrospector(
            SimpleCache.ofSoft(), preIntrospector.asHandler()
        );
        BeanType asPreMeta = asPreIntrospector.introspect(Object.class);
        assertEquals(Object.class, asPreMeta.genericType());
        assertEquals(0, asPreMeta.properties().size());

        BeanIntrospector asLastIntrospector = BeanIntrospector.newIntrospector(
            SimpleCache.ofSoft(), lastIntrospector.asHandler()
        );
        BeanType asLastMeta = asLastIntrospector.introspect(Object.class);
        assertEquals(Object.class, asLastMeta.genericType());
        assertEquals(SetKit.toSet("class", "test"), asLastMeta.properties().keySet());
    }

    @Test
    public void testBeanTypeCachedIntrospector() {
        BeanIntrospector objectIntrospector = BeanIntrospector.newIntrospector(
            SimpleCache.ofStrong(), BeanIntrospector.defaultIntrospector().asHandler()
        );
        assertSame(objectIntrospector.introspect(A.class), objectIntrospector.introspect(A.class));
    }

    @Test
    public void testBeanTypeAnnotation() {
        BeanType meta = BeanType.of(ForAnnotation.class);
        testAnnotationProp1(meta);
        testAnnotationProp2(meta);
        testAnnotationProp3(meta);
        testAnnotationProp4(meta);
        testAnnotationProp5(meta);
        testAnnotationProp6(meta);

        assertEquals(
            ArrayKit.list(
                Ann00.class, Ann02.class, Ann03.class, Ann01.class
            ),
            meta.annotations().annotations().stream().map(Annotation::annotationType).collect(Collectors.toList())
        );
    }

    private void testAnnotationProp1(BeanType meta) {
        PropertyType prop1 = meta.getProperty("prop1");
        assertNotNull(prop1);
        Nonnull a1 = prop1.annotations().annotation(Nonnull.class);
        assertNotNull(a1);
        assertEquals(Nonnull.class, a1.annotationType());
        assertNull(prop1.annotations().annotation(Nullable.class));
        assertEquals(ArrayKit.list(a1), prop1.fieldAnnotations().annotations());
        assertEquals(Collections.emptyList(), prop1.getterAnnotations().annotations());
        assertEquals(Collections.emptyList(), prop1.setterAnnotations().annotations());
    }

    private void testAnnotationProp2(BeanType meta) {
        PropertyType prop2 = meta.getProperty("prop2");
        assertNotNull(prop2);
        Nonnull a2 = prop2.annotations().annotation(Nonnull.class);
        assertNotNull(a2);
        assertEquals(Nonnull.class, a2.annotationType());
        assertNull(prop2.annotations().annotation(Nullable.class));
        assertEquals(Collections.emptyList(), prop2.fieldAnnotations().annotations());
        assertEquals(ArrayKit.list(a2), prop2.getterAnnotations().annotations());
        assertEquals(Collections.emptyList(), prop2.setterAnnotations().annotations());
    }

    private void testAnnotationProp3(BeanType meta) {
        PropertyType prop3 = meta.getProperty("prop3");
        assertNotNull(prop3);
        Nonnull a3 = prop3.annotations().annotation(Nonnull.class);
        assertNotNull(a3);
        assertEquals(Nonnull.class, a3.annotationType());
        assertNull(prop3.annotations().annotation(Nullable.class));
        assertEquals(Collections.emptyList(), prop3.fieldAnnotations().annotations());
        assertEquals(Collections.emptyList(), prop3.getterAnnotations().annotations());
        assertEquals(ArrayKit.list(a3), prop3.setterAnnotations().annotations());
    }

    private void testAnnotationProp4(BeanType meta) {
        PropertyType prop4 = meta.getProperty("prop4");
        assertNotNull(prop4);
        assertNull(prop4.annotations().annotation(Nonnull.class));
        assertNull(prop4.annotations().annotation(Nullable.class));
        assertEquals(Collections.emptyList(), prop4.fieldAnnotations().annotations());
        assertEquals(Collections.emptyList(), prop4.getterAnnotations().annotations());
        assertEquals(Collections.emptyList(), prop4.setterAnnotations().annotations());
    }

    private void testAnnotationProp5(BeanType meta) {
        PropertyType prop5 = meta.getProperty("prop5");
        assertNotNull(prop5);
        assertNull(prop5.annotations().annotation(Nonnull.class));
        assertNull(prop5.annotations().annotation(Nullable.class));
        assertEquals(Collections.emptyList(), prop5.fieldAnnotations().annotations());
        assertEquals(Collections.emptyList(), prop5.getterAnnotations().annotations());
        assertEquals(Collections.emptyList(), prop5.setterAnnotations().annotations());
    }

    private void testAnnotationProp6(BeanType meta) {
        PropertyType prop6 = meta.getProperty("prop6");
        assertNotNull(prop6);
        assertNull(prop6.annotations().annotation(Nonnull.class));
        assertNull(prop6.annotations().annotation(Nullable.class));
        assertEquals(Collections.emptyList(), prop6.fieldAnnotations().annotations());
        assertEquals(Collections.emptyList(), prop6.getterAnnotations().annotations());
        assertEquals(Collections.emptyList(), prop6.setterAnnotations().annotations());
    }

    private void verifyPropertyBasic(
        PropertyType property, BeanType owner, String name, Type expectedType, Class<?> expectedRawType
    ) {
        assertSame(property.owner(), owner);
        assertEquals(name, property.name());
        assertEquals(expectedType, property.genericType());
        assertEquals(expectedRawType, property.rawType());
    }

    private void verifyBooleanProperty(
        PropertyType property, BeanType owner, String name, Field field, Method getter,
        TestData<CharSequence, String> instance
    ) throws Exception {
        verifyPropertyBasic(property, owner, name, boolean.class, boolean.class);
        assertEquals(field, property.field());
        assertEquals(getter, property.getterMethod());
        assertNull(property.setterMethod());
        assertTrue(property.isReadable());
        assertEquals(getter.invoke(instance), property.getValue(instance));
        assertFalse(property.isWritable());
    }

    private static class PreHandler implements BeanIntrospector.Handler {
        @Override
        public boolean introspect(@Nonnull BeanIntrospector.Context context) throws Exception {
            if (context.objectType().equals(Object.class)) {
                return false;
            }
            return true;
        }
    }

    private static class LastHandler implements BeanIntrospector.Handler {
        @Override
        public boolean introspect(@Nonnull BeanIntrospector.Context context) throws Exception {
            if (context.objectType().equals(Object.class)) {
                context.propertyBaseMap().put("test", new PropertyTypeBase() {
                    @Override
                    public @Nonnull String name() {
                        return "test";
                    }

                    @Override
                    public @Nonnull Type genericType() {
                        return Object.class;
                    }

                    @Override
                    public @Nullable Method getterMethod() {
                        return null;
                    }

                    @Override
                    public @Nullable Method setterMethod() {
                        return null;
                    }

                    @Override
                    public @Nullable Field field() {
                        return null;
                    }

                    @Override
                    public @Nullable Invocable getter() {
                        return null;
                    }

                    @Override
                    public @Nullable Invocable setter() {
                        return null;
                    }
                });
            }
            return true;
        }
    }

    public static class TestData<T, U extends T> implements TestInter<String> {

        @Getter
        @Setter
        private @Nullable String str;

        private int i;

        private String @Nonnull [] strArray;

        @Getter
        @Setter
        private T t;

        private U u;

        @Getter
        private boolean b;
        private boolean bb;
        private boolean BB;

        @Immutable
        public int getI() {
            return i;
        }

        @Immutable
        public void setStrArray(String @Nonnull [] strArray) {
            this.strArray = strArray;
        }

        public U getUU() {
            return u;
        }

        public void setUU(U uu) {
            this.u = uu;
        }

        @Override
        public String getter() {
            return "";
        }

        @Override
        public void setter(String str) {
        }


        public boolean isBb() {
            return bb;
        }

        public boolean isBB() {
            return BB;
        }

        @Override
        public String xxxxx() {
            return TestInter.super.xxxxx();
        }
    }

    public interface TestInter<X> {

        public String getter();

        void setter(String str);

        default X xxxxx() {
            return null;
        }

        default boolean issor() {
            return true;
        }

        default boolean b() {
            return true;
        }

        default boolean b(boolean b) {
            return b;
        }
    }

    public static class A {
        public String getPp() {
            return "pp";
        }
    }

    public static class B {
    }

    @Data
    public static class ForPublicFiled {
        public String publicField;
    }

    @Ann01
    public static class ForAnnotationBase {
    }

    @Ann02
    public interface ForAnnotationInter extends ForAnnotationInterBase {
    }

    @Ann03
    public interface ForAnnotationInterBase {
    }

    @Ann00
    @Data
    @EqualsAndHashCode(callSuper = false)
    @NoArgsConstructor
    public static class ForAnnotation extends ForAnnotationBase implements ForAnnotationInter {

        @Nonnull
        private String prop1;
        private String prop2;
        private String prop3;
        private String prop4;

        @Nonnull
        public String getProp2() {
            return prop2;
        }

        @Nonnull
        public void setProp3(String prop3) {
            this.prop3 = prop3;
        }

        public String getProp5() {
            return null;
        }

        public void setProp6(String prop6) {
        }
    }

    @Target({TYPE, FIELD, METHOD})
    @Retention(RUNTIME)
    public @interface Ann00 {
    }

    @Target({TYPE, FIELD, METHOD})
    @Retention(RUNTIME)
    public @interface Ann01 {
    }

    @Target({TYPE, FIELD, METHOD})
    @Retention(RUNTIME)
    public @interface Ann02 {
    }

    @Target({TYPE, FIELD, METHOD})
    @Retention(RUNTIME)
    public @interface Ann03 {
    }

    private static final class TestPropertyType implements PropertyType {

        private final BeanType owner;
        private final String name;

        public TestPropertyType(BeanType owner, String name) {
            this.owner = owner;
            this.name = name;
        }

        @Override
        public @Nonnull BeanType owner() {
            return owner;
        }

        @Override
        public @Nonnull AnnotationGroup getterAnnotations() {
            return AnnotationGroup.empty();
        }

        @Override
        public @Nonnull AnnotationGroup setterAnnotations() {
            return AnnotationGroup.empty();
        }

        @Override
        public @Nonnull AnnotationGroup fieldAnnotations() {
            return AnnotationGroup.empty();
        }

        @Override
        public @Nonnull AnnotationGroup annotations() {
            return AnnotationGroup.empty();
        }

        @Override
        public @Nonnull String name() {
            return name;
        }

        @Override
        public @Nonnull Type genericType() {
            return Object.class;
        }

        @Override
        public @Nullable Method getterMethod() {
            return null;
        }

        @Override
        public @Nullable Method setterMethod() {
            return null;
        }

        @Override
        public @Nullable Field field() {
            return null;
        }

        @Override
        public @Nullable Invocable getter() {
            return null;
        }

        @Override
        public @Nullable Invocable setter() {
            return null;
        }
    }
}
