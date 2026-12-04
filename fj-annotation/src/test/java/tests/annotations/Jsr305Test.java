package tests.annotations;

import org.junit.jupiter.api.Test;

import javax.annotation.meta.TypeQualifier;
import javax.annotation.meta.TypeQualifierDefault;
import javax.annotation.meta.TypeQualifierNickname;
import javax.annotation.meta.TypeQualifierValidator;
import javax.annotation.meta.When;
import java.lang.annotation.Annotation;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class Jsr305Test {

    public static class Samples {

        @javax.annotation.Nonnull
        private final String nonNull = "value";

        @javax.annotation.Nonnull(when = When.MAYBE)
        private final String maybe = null;
    }

    @Test
    public void testNonnullWhen() throws Exception {
        assertEquals(When.ALWAYS, nonnull("nonNull").when());
        assertEquals(When.MAYBE, nonnull("maybe").when());
    }

    @Test
    public void testNonnullChecker() throws Exception {
        javax.annotation.Nonnull.Checker checker = new javax.annotation.Nonnull.Checker();
        assertEquals(When.NEVER, checker.forConstantValue(nonnull("nonNull"), null));
        assertEquals(When.ALWAYS, checker.forConstantValue(nonnull("nonNull"), "value"));
    }

    @Test
    public void testNonnullMetadata() throws Exception {
        assertTrue(javax.annotation.Nonnull.class.isAnnotationPresent(Documented.class));
        assertTrue(javax.annotation.Nonnull.class.isAnnotationPresent(TypeQualifier.class));
        assertEquals(RetentionPolicy.RUNTIME, retention(javax.annotation.Nonnull.class));
        assertEquals(When.ALWAYS, javax.annotation.Nonnull.class.getDeclaredMethod("when").getDefaultValue());
    }

    @Test
    public void testWhen() {
        assertArrayEquals(
            new When[]{When.ALWAYS, When.UNKNOWN, When.MAYBE, When.NEVER},
            When.values()
        );
        assertSame(When.ALWAYS, When.valueOf("ALWAYS"));
        assertSame(When.UNKNOWN, When.valueOf("UNKNOWN"));
        assertSame(When.MAYBE, When.valueOf("MAYBE"));
        assertSame(When.NEVER, When.valueOf("NEVER"));
    }

    @SuppressWarnings("ConstantValue")
    @Test
    public void testMetaAnnotations() throws Exception {
        assertEquals(RetentionPolicy.RUNTIME, retention(TypeQualifier.class));
        assertEquals(Object.class, TypeQualifier.class.getDeclaredMethod("applicableTo").getDefaultValue());
        assertArrayEquals(
            new ElementType[]{ElementType.ANNOTATION_TYPE},
            TypeQualifier.class.getAnnotation(Target.class).value()
        );

        assertEquals(RetentionPolicy.RUNTIME, retention(TypeQualifierDefault.class));
        assertEquals(0, ((ElementType[]) TypeQualifierDefault.class.getDeclaredMethod("value").getDefaultValue()).length);

        assertArrayEquals(
            new ElementType[]{ElementType.ANNOTATION_TYPE},
            TypeQualifierNickname.class.getAnnotation(Target.class).value()
        );

        assertTrue(TypeQualifierValidator.class.isInterface());
        assertTrue(TypeQualifierValidator.class.isAssignableFrom(javax.annotation.Nonnull.Checker.class));
        assertEquals(
            When.class,
            TypeQualifierValidator.class.getDeclaredMethod(
                "forConstantValue", Annotation.class, Object.class
            ).getReturnType()
        );
    }

    @Test
    public void testNickname() {
        assertEquals(
            When.ALWAYS,
            space.sunqian.annotation.Nonnull.class.getAnnotation(javax.annotation.Nonnull.class).when()
        );
        assertEquals(
            When.MAYBE,
            space.sunqian.annotation.Nullable.class.getAnnotation(javax.annotation.Nonnull.class).when()
        );
    }

    @Test
    public void testConcurrent() {
        assertConcurrent(javax.annotation.concurrent.Immutable.class);
        assertConcurrent(javax.annotation.concurrent.ThreadSafe.class);
        assertConcurrent(javax.annotation.concurrent.NotThreadSafe.class);
    }

    private static javax.annotation.Nonnull nonnull(String fieldName) throws Exception {
        Field field = Samples.class.getDeclaredField(fieldName);
        return field.getAnnotation(javax.annotation.Nonnull.class);
    }

    private static RetentionPolicy retention(Class<?> annotationClass) {
        return annotationClass.getAnnotation(Retention.class).value();
    }

    private static void assertConcurrent(Class<?> annotationClass) {
        assertTrue(annotationClass.isAnnotationPresent(Documented.class));
        assertArrayEquals(
            new ElementType[]{ElementType.TYPE},
            annotationClass.getAnnotation(Target.class).value()
        );
        assertEquals(RetentionPolicy.CLASS, retention(annotationClass));
    }
}
