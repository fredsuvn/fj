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
import space.sunqian.fj.object.bean.PropertyType;
import space.sunqian.fj.object.bean.steps.CommonRecordStep;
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
    private static final BeanType RECORD_META = BeanType.of(new TypeRef<InfoRecord<Integer>>() {}.type());

    @Test
    public void testCommonRecordStepInstance() {
        CommonRecordStep step = CommonRecordStep.getInstance();
        assertSame(step, CommonRecordStep.getInstance());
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
    public void testRecordTypeAnnotation() {
        BeanType meta = BeanType.of(ForAnnotation.class);
        AnnotationEntry<Deprecated> entry = meta.getAnnotation(Deprecated.class);
        assertNotNull(entry);
        assertSame(ForAnnotation.class, entry.element());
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
        AnnotationEntry<Nonnull> entry = prop1.getAnnotation(Nonnull.class);
        assertNotNull(entry);
        assertEquals(Nonnull.class, entry.annotation().annotationType());
        assertRecordComponent(entry.element(), "prop1");
        assertNull(prop1.getAnnotation(Nullable.class));
        assertTrue(prop1.getAnnotations(Nullable.class).isEmpty());
        assertEquals(1, prop1.getAnnotations(Nonnull.class).size());
    }

    private void testAnnotationProp2(BeanType meta) {
        PropertyType prop2 = meta.getProperty("prop2");
        assertNotNull(prop2);
        AnnotationEntry<Nullable> entry = prop2.getAnnotation(Nullable.class);
        assertNotNull(entry);
        assertEquals(Nullable.class, entry.annotation().annotationType());
        assertRecordComponent(entry.element(), "prop2");
        assertNull(prop2.getAnnotation(Nonnull.class));
        assertTrue(prop2.getAnnotations(Nonnull.class).isEmpty());
    }

    private void testAnnotationProp3(BeanType meta) {
        PropertyType prop3 = meta.getProperty("prop3");
        assertNotNull(prop3);
        AnnotationEntry<Nonnull> entry = prop3.getAnnotation(Nonnull.class);
        assertNotNull(entry);
        assertEquals(Nonnull.class, entry.annotation().annotationType());
        assertRecordComponent(entry.element(), "prop3");
        assertNull(prop3.getAnnotation(Nullable.class));
        assertTrue(prop3.getAnnotations(Nullable.class).isEmpty());
    }

    private void testAnnotationProp4(BeanType meta) {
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
