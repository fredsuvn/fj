package tests.core.reflect;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.reflect.AnnotationEntry;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AnnotationEntryTest {

    @Target({ElementType.FIELD, ElementType.TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Mark {
        String value();
    }

    @Mark("baseType")
    private static class Base {
    }

    private static class Child extends Base {
    }

    private static class Empty {
    }

    private static class Sample {
        @Mark("field")
        private String field;

        @Mark("other")
        private String other;
    }

    @Test
    public void testOf() throws Exception {
        Field field = Sample.class.getDeclaredField("field");
        Mark annotation = field.getAnnotation(Mark.class);
        AnnotationEntry<Mark> entry = AnnotationEntry.of(annotation, field);
        assertSame(annotation, entry.annotation());
        assertSame(field, entry.element());
    }

    @Test
    public void testFrom() throws Exception {
        Field field = Sample.class.getDeclaredField("field");
        List<AnnotationEntry<?>> entries = AnnotationEntry.from(field);
        assertEquals(1, entries.size());
        assertEquals(Mark.class, entries.get(0).annotation().annotationType());
        assertSame(field, entries.get(0).element());

        assertTrue(AnnotationEntry.from(Empty.class).isEmpty());
        assertTrue(AnnotationEntry.from(Child.class).isEmpty());
        assertEquals(1, AnnotationEntry.from(Base.class).size());
    }

    @Test
    public void testFindAndFindAll() throws Exception {
        AnnotationEntry<?> first = AnnotationEntry.from(Sample.class.getDeclaredField("field")).get(0);
        AnnotationEntry<?> second = AnnotationEntry.from(Sample.class.getDeclaredField("other")).get(0);
        List<AnnotationEntry<?>> entries = Arrays.asList(first, second);

        AnnotationEntry<Mark> found = AnnotationEntry.find(entries, Mark.class);
        assertNotNull(found);
        assertSame(first, found);
        assertEquals(Arrays.asList(first, second), AnnotationEntry.findAll(entries, Mark.class));
        assertNull(AnnotationEntry.find(entries, Deprecated.class));
        assertTrue(AnnotationEntry.findAll(entries, Deprecated.class).isEmpty());
    }
}
