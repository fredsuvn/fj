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
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.object.bean.BeanException;
import space.sunqian.fj.object.bean.BeanType;
import space.sunqian.fj.object.bean.MapType;
import space.sunqian.fj.object.bean.PropertyType;
import space.sunqian.fj.object.bean.handlers.RecordMetaHandler;
import space.sunqian.fj.reflect.TypeRef;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@RequireJdk(17)
public class BeanTypeTestJ17 {

    private static final InfoRecord<Integer> INFO_RECORD =
        new InfoRecord<>("hello", 18, List.of("friend1", "friend2"), 6);
    private static final BeanType RECORD_META = BeanType.of(new TypeRef<InfoRecord<Integer>>() {}.type());

    @Test
    public void testRecordMetaHandlerInstance() {
        RecordMetaHandler handler = RecordMetaHandler.getInstance();
        assertSame(handler, RecordMetaHandler.getInstance());
    }

    @Test
    public void testRecordMetaBasicProperties() {
        assertFalse(RECORD_META instanceof MapType);
        assertEquals(4, RECORD_META.properties().size());
    }

    @Test
    public void testRecordMetaPropertyName() throws Exception {
        PropertyType recordName = RECORD_META.properties().get("name");
        verifyRecordProperty(
            recordName, "name", String.class, "hello", InfoRecord.class.getMethod("name")
        );
    }

    @Test
    public void testRecordMetaPropertyAge() throws Exception {
        PropertyType recordAge = RECORD_META.properties().get("age");
        verifyRecordProperty(recordAge, "age", int.class, 18, InfoRecord.class.getMethod("age"));
    }

    @Test
    public void testRecordMetaPropertyFriends() throws Exception {
        PropertyType recordFriends = RECORD_META.properties().get("friends");
        List<String> expectedFriends = List.of("friend1", "friend2");
        verifyRecordProperty(
            recordFriends, "friends", new TypeRef<List<String>>() {}.type(), expectedFriends,
            InfoRecord.class.getMethod("friends")
        );
    }

    @Test
    public void testRecordMetaPropertyT() throws Exception {
        PropertyType recordT = RECORD_META.properties().get("t");
        verifyRecordProperty(recordT, "t", InfoRecord.class.getTypeParameters()[0], 6, InfoRecord.class.getMethod("t"));
    }

    @Test
    public void testRecordMetaCopyProperties() {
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
    public void testRecordMetaErrorType() {
        assertThrows(BeanException.class, () -> BeanType.of(InfoRecord.class.getTypeParameters()[0]));
    }

    @Test
    public void testAnnotation() {
        BeanType meta = BeanType.of(ForAnnotation.class);
        testAnnotationProp1(meta);
        testAnnotationProp2(meta);
        testAnnotationProp3(meta);
        testAnnotationProp4(meta);
    }

    private void testAnnotationProp1(BeanType meta) {
        PropertyType prop1 = meta.getProperty("prop1");
        assertNotNull(prop1);
        Nonnull a1 = prop1.annotations().annotation(Nonnull.class);
        assertNotNull(a1);
        assertEquals(Nonnull.class, a1.annotationType());
        assertNull(prop1.annotations().annotation(Nullable.class));
        assertEquals(Collections.emptyList(), prop1.fieldAnnotations().annotations());
        assertEquals(ArrayKit.list(a1), prop1.getterAnnotations().annotations());
        assertEquals(Collections.emptyList(), prop1.setterAnnotations().annotations());
    }

    private void testAnnotationProp2(BeanType meta) {
        PropertyType prop2 = meta.getProperty("prop2");
        assertNotNull(prop2);
        Nullable a2 = prop2.annotations().annotation(Nullable.class);
        assertNotNull(a2);
        assertEquals(Nullable.class, a2.annotationType());
        assertNull(prop2.annotations().annotation(Nonnull.class));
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
        assertEquals(ArrayKit.list(a3), prop3.getterAnnotations().annotations());
        assertEquals(Collections.emptyList(), prop3.setterAnnotations().annotations());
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
