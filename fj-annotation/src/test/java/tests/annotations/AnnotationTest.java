package tests.annotations;

import org.junit.jupiter.api.Test;
import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Internal;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.NonnullByDefault;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.NullableByDefault;
import space.sunqian.annotation.OutParam;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;

import java.lang.reflect.Field;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AnnotationTest {

    public static class Samples {

        private final @Nullable String nullable = null;

        private final @Nonnull String nonNull = "value";

        private final @Nonnull
        @Immutable List<@Nonnull String> immutableList = Collections.emptyList();

        @CachedResult
        public static @Nonnull String cachedString() {
            return "123";
        }

        public static void withOutParam(@Nonnull @OutParam List<@Nonnull String> dst) {
            dst.add("hello");
        }

        public static @Nonnull String withRetainedParam(@Nonnull @RetainedParam String value) {
            return value;
        }

        @NullableByDefault
        public static class NullableByDefaultClass {
        }

        @NonnullByDefault
        public static class NonnullByDefaultClass {
        }

        @ThreadSafe
        public static class ThreadSafeClass {
        }

        @Internal
        public static class InternalClass {
        }
    }

    @Test
    public void testFieldAnnotations() throws Exception {
        assertTrue(field("nullable").isAnnotationPresent(Nullable.class));
        assertTrue(field("nonNull").isAnnotationPresent(Nonnull.class));
        assertTrue(field("immutableList").isAnnotationPresent(Immutable.class));
    }

    @Test
    public void testCachedResultAnnotation() throws Exception {
        assertTrue(
            Samples.class.getDeclaredMethod("cachedString").isAnnotationPresent(CachedResult.class)
        );
        assertEquals("123", Samples.cachedString());
    }

    @Test
    public void testParameterAnnotations() throws Exception {
        Parameter outParam = Samples.class.getDeclaredMethod("withOutParam", List.class).getParameters()[0];
        assertTrue(outParam.isAnnotationPresent(OutParam.class));
        Parameter retainedParam = Samples.class.getDeclaredMethod("withRetainedParam", String.class).getParameters()[0];
        assertTrue(retainedParam.isAnnotationPresent(RetainedParam.class));
    }

    @Test
    public void testOutParam() {
        List<String> list = new ArrayList<>();
        Samples.withOutParam(list);
        assertEquals(1, list.size());
        assertEquals("hello", list.get(0));
    }

    @Test
    public void testRetainedParam() {
        String value = "value";
        assertSame(value, Samples.withRetainedParam(value));
    }

    @Test
    public void testTypeAnnotations() {
        assertTrue(Samples.NullableByDefaultClass.class.isAnnotationPresent(NullableByDefault.class));
        assertTrue(Samples.NonnullByDefaultClass.class.isAnnotationPresent(NonnullByDefault.class));
        assertTrue(Samples.ThreadSafeClass.class.isAnnotationPresent(ThreadSafe.class));
        assertTrue(Samples.InternalClass.class.isAnnotationPresent(Internal.class));
    }

    private static Field field(String name) throws Exception {
        return Samples.class.getDeclaredField(name);
    }
}
