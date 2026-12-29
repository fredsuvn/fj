package tests.core.object.bean;

import internal.annotation.RequireJdk;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.object.bean.BeanException;
import space.sunqian.fj.object.bean.BeanType;
import space.sunqian.fj.object.bean.MapType;
import space.sunqian.fj.object.bean.BeanBuilder;
import space.sunqian.fj.object.bean.BuilderException;
import space.sunqian.fj.object.bean.PropertyType;
import space.sunqian.fj.object.bean.introspectors.CommonRecordIntrospector;
import space.sunqian.fj.object.convert.ObjectConverter;
import space.sunqian.fj.collect.MapKit;
import space.sunqian.fj.reflect.AnnotationEntry;
import space.sunqian.fj.reflect.TypeRef;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@RequireJdk(17)
public class BeanTypeTestJ17 {

    private static final InfoRecord<Integer> INFO_RECORD =
        new InfoRecord<>("hello", 18, List.of("friend1", "friend2"), 6);
    private static final BeanType RECORD_BEAN_TYPE = BeanType.of(new TypeRef<InfoRecord<Integer>>() {}.type());

    @Test
    public void testCommonRecordIntrospectorInstance() {
        CommonRecordIntrospector introspector = CommonRecordIntrospector.getInstance();
        assertSame(introspector, CommonRecordIntrospector.getInstance());
        assertNull(introspector.introspect(InfoRecord.class.getTypeParameters()[0]));
        assertNull(introspector.introspect(InfoObject.class));
    }

    @Test
    public void testRecordBuilder() {
        BeanBuilder builder = RECORD_BEAN_TYPE.newBuilder();
        assertNotNull(builder);
        assertTrue(builder.isWritable("name"));
        assertTrue(builder.isWritable("age"));
        assertTrue(builder.isWritable("friends"));
        assertTrue(builder.isWritable("t"));
        assertFalse(builder.isWritable("missing"));
        builder.set("name", "hello");
        builder.set("age", 18);
        builder.set("friends", List.of("friend1", "friend2"));
        builder.set("t", 6);
        assertEquals(INFO_RECORD, builder.build());
        assertThrows(BuilderException.class, () -> builder.set("missing", "value"));

        BeanBuilder defaultBuilder = RECORD_BEAN_TYPE.newBuilder();
        assertNotNull(defaultBuilder);
        assertEquals(new InfoRecord<>(null, 0, null, null), defaultBuilder.build());

        BeanType primitiveType = BeanType.of(PrimitiveRecord.class);
        BeanBuilder primitiveBuilder = primitiveType.newBuilder();
        assertNotNull(primitiveBuilder);
        assertEquals(
            new PrimitiveRecord(false, (byte) 0, (short) 0, '\0', 0, 0L, 0F, 0D),
            primitiveBuilder.build()
        );

        BeanBuilder failingBuilder = BeanType.of(FailingRecord.class).newBuilder();
        assertNotNull(failingBuilder);
        failingBuilder.set("value", -1);
        assertThrows(BuilderException.class, failingBuilder::build);
    }

    @Test
    public void testConvertToRecord() {
        java.util.Map<String, Object> map = MapKit.toMap(
            "name", "hello",
            "age", 18,
            "friends", List.of("friend1", "friend2"),
            "t", 6
        );
        InfoRecord<Integer> record = ObjectConverter.defaultConverter().convert(
            map, new TypeRef<InfoRecord<Integer>>() {}
        );
        assertEquals(INFO_RECORD, record);
    }

    @Test
    public void testRecordBasicProperties() {
        assertFalse(RECORD_BEAN_TYPE instanceof MapType);
        assertEquals(4, RECORD_BEAN_TYPE.properties().size());
    }

    @Test
    public void testRecordPropertyName() throws Exception {
        PropertyType recordName = RECORD_BEAN_TYPE.properties().get("name");
        verifyRecordProperty(
            recordName, "name", String.class, "hello", InfoRecord.class.getMethod("name")
        );
    }

    @Test
    public void testRecordPropertyAge() throws Exception {
        PropertyType recordAge = RECORD_BEAN_TYPE.properties().get("age");
        verifyRecordProperty(recordAge, "age", int.class, 18, InfoRecord.class.getMethod("age"));
    }

    @Test
    public void testRecordPropertyFriends() throws Exception {
        PropertyType recordFriends = RECORD_BEAN_TYPE.properties().get("friends");
        List<String> expectedFriends = List.of("friend1", "friend2");
        verifyRecordProperty(
            recordFriends, "friends", new TypeRef<List<String>>() {}.type(), expectedFriends,
            InfoRecord.class.getMethod("friends")
        );
    }

    @Test
    public void testRecordPropertyT() throws Exception {
        PropertyType recordT = RECORD_BEAN_TYPE.properties().get("t");
        verifyRecordProperty(recordT, "t", Integer.class, 6, InfoRecord.class.getMethod("t"));
    }

    @Test
    public void testRecordCopyProperties() {
        InfoObject<Long> infoObject = new InfoObject<>();
        Fj.copyProperties(
            INFO_RECORD,
            new TypeRef<InfoRecord<Integer>>() {}.type(),
            infoObject,
            new TypeRef<InfoObject<Long>>() {}.type()
        );
        assertEquals(
            new InfoObject<>("hello", 18, List.of("friend1", "friend2"), 6L),
            infoObject
        );
    }

    @Test
    public void testRecordErrorType() {
        assertThrows(BeanException.class, () -> BeanType.of(InfoRecord.class.getTypeParameters()[0]));
    }

    @Test
    public void testRecordTypeAnnotation() {
        BeanType meta = BeanType.of(ForAnnotation.class);
        AnnotationEntry<Deprecated> entry = meta.getAnnotation(Deprecated.class);
        assertNotNull(entry);
        assertSame(ForAnnotation.class, entry.element());
    }

    @Test
    public void testRecordComponentAnnotations() {
        BeanType meta = BeanType.of(ForAnnotation.class);
        verifyAnnotationProp1(meta);
        verifyAnnotationProp2(meta);
        verifyAnnotationProp3(meta);
        verifyAnnotationProp4(meta);
    }

    private void verifyAnnotationProp1(BeanType meta) {
        PropertyType prop1 = meta.getProperty("prop1");
        assertNotNull(prop1);
        AnnotationEntry<Nonnull> entry = prop1.getAnnotation(Nonnull.class);
        assertNotNull(entry);
        assertEquals(Nonnull.class, entry.annotation().annotationType());
        assertRecordComponent(entry.element(), "prop1");
        assertNull(prop1.getAnnotation(Nullable.class));
        assertTrue(prop1.getAnnotations(Nullable.class).isEmpty());
        assertEquals(1, prop1.getAnnotations(Nonnull.class).size());
    }

    private void verifyAnnotationProp2(BeanType meta) {
        PropertyType prop2 = meta.getProperty("prop2");
        assertNotNull(prop2);
        AnnotationEntry<Nullable> entry = prop2.getAnnotation(Nullable.class);
        assertNotNull(entry);
        assertEquals(Nullable.class, entry.annotation().annotationType());
        assertRecordComponent(entry.element(), "prop2");
        assertNull(prop2.getAnnotation(Nonnull.class));
        assertTrue(prop2.getAnnotations(Nonnull.class).isEmpty());
    }

    private void verifyAnnotationProp3(BeanType meta) {
        PropertyType prop3 = meta.getProperty("prop3");
        assertNotNull(prop3);
        AnnotationEntry<Nonnull> entry = prop3.getAnnotation(Nonnull.class);
        assertNotNull(entry);
        assertEquals(Nonnull.class, entry.annotation().annotationType());
        assertRecordComponent(entry.element(), "prop3");
        assertNull(prop3.getAnnotation(Nullable.class));
        assertTrue(prop3.getAnnotations(Nullable.class).isEmpty());
    }

    private void verifyAnnotationProp4(BeanType meta) {
        PropertyType prop4 = meta.getProperty("prop4");
        assertNotNull(prop4);
        assertNull(prop4.getAnnotation(Nonnull.class));
        assertNull(prop4.getAnnotation(Nullable.class));
        assertTrue(prop4.getAnnotations(Nonnull.class).isEmpty());
        assertTrue(prop4.annotations().isEmpty());
    }

    private static void assertRecordComponent(AnnotatedElement element, String name) {
        assertInstanceOf(RecordComponent.class, element);
        RecordComponent component = (RecordComponent) element;
        assertEquals(name, component.getName());
        assertSame(ForAnnotation.class, component.getDeclaringRecord());
    }

    private void verifyRecordProperty(
        PropertyType property, String expectedName, Object expectedType, Object expectedValue, Method expectedGetter
    ) throws Exception {
        assertEquals(expectedName, property.name());
        assertEquals(expectedType, property.genericType());
        assertTrue(property.isReadable());
        assertFalse(property.isWritable());
        assertEquals(expectedGetter, property.getterMethod());
        assertEquals(expectedValue, property.getter().invoke(INFO_RECORD));
        assertNull(property.field());
        assertNull(property.setter());
        assertNull(property.setterMethod());
    }

    public record InfoRecord<T>(String name, int age, List<String> friends, T t) {
    }

    public record PrimitiveRecord(
        boolean bool, byte b, short s, char c, int i, long l, float f, double d
    ) {
    }

    public record FailingRecord(int value) {
        public FailingRecord {
            if (value < 0) {
                throw new IllegalArgumentException("negative");
            }
        }
    }

    @Deprecated
    public record ForAnnotation(
        @Nonnull String prop1,
        @Nullable String prop2,
        String prop3,
        String prop4
    ) {

        @Nonnull
        public String prop3() {
            return prop3;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class InfoObject<T> {
        public String name;
        public int age;
        public List<String> friends;
        public T t;
    }
}
