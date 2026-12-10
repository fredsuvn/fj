package tests.annotations;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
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
import space.sunqian.annotation.Unmodifiable;

import javax.annotation.meta.TypeQualifier;
import java.lang.annotation.Annotation;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.Parameter;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AnnotationTest {

    public static class Samples {

        private final @Nullable String nullable = null;

        private final @Nonnull String nonNull = "value";

        private final @Nonnull
        @Immutable List<@Nonnull String> immutableList = Collections.emptyList();

        private final @Nonnull
        @Unmodifiable List<@Nonnull String> unmodifiableList = Collections.emptyList();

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

    @ParameterizedTest
    @MethodSource("annotations")
    public void testMetadata(Class<? extends Annotation> type, ElementType[] targets) {
        assertTrue(type.isAnnotationPresent(Documented.class));
        assertEquals(RetentionPolicy.RUNTIME, type.getAnnotation(Retention.class).value());
        assertArrayEquals(targets, type.getAnnotation(Target.class).value());
    }

    private static Stream<Arguments> annotations() {
        return Stream.of(
            Arguments.of(CachedResult.class, new ElementType[]{ElementType.METHOD}),
            Arguments.of(
                Immutable.class,
                new ElementType[]{
                    ElementType.TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER,
                    ElementType.LOCAL_VARIABLE, ElementType.TYPE_PARAMETER, ElementType.TYPE_USE
                }
            ),
            Arguments.of(
                Internal.class,
                new ElementType[]{ElementType.TYPE, ElementType.METHOD, ElementType.PACKAGE}
            ),
            Arguments.of(
                Nonnull.class,
                new ElementType[]{
                    ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER,
                    ElementType.LOCAL_VARIABLE, ElementType.TYPE_PARAMETER, ElementType.TYPE_USE
                }
            ),
            Arguments.of(
                NonnullByDefault.class,
                new ElementType[]{
                    ElementType.TYPE, ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.PACKAGE
                }
            ),
            Arguments.of(
                Nullable.class,
                new ElementType[]{
                    ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER,
                    ElementType.LOCAL_VARIABLE, ElementType.TYPE_PARAMETER, ElementType.TYPE_USE
                }
            ),
            Arguments.of(
                NullableByDefault.class,
                new ElementType[]{
                    ElementType.TYPE, ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.PACKAGE
                }
            ),
            Arguments.of(
                OutParam.class,
                new ElementType[]{ElementType.PARAMETER, ElementType.TYPE_USE}
            ),
            Arguments.of(
                RetainedParam.class,
                new ElementType[]{ElementType.PARAMETER, ElementType.TYPE_USE}
            ),
            Arguments.of(
                ThreadSafe.class,
                new ElementType[]{
                    ElementType.TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER,
                    ElementType.LOCAL_VARIABLE, ElementType.TYPE_PARAMETER, ElementType.TYPE_USE
                }
            ),
            Arguments.of(
                Unmodifiable.class,
                new ElementType[]{
                    ElementType.TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER,
                    ElementType.LOCAL_VARIABLE, ElementType.TYPE_PARAMETER, ElementType.TYPE_USE
                }
            )
        );
    }

    @ParameterizedTest
    @MethodSource("nicknames")
    public void testNicknameTargetsQualifier(Class<? extends Annotation> nickname) {
        // TypeQualifierNickname is not retained at runtime, so the nickname link itself cannot be read reflectively.
        // What can be checked is that every nickname is built on a real qualifier.
        assertTrue(
            Stream.of(nickname.getAnnotations())
                .map(Annotation::annotationType)
                .anyMatch(type -> type.isAnnotationPresent(TypeQualifier.class))
        );
    }

    private static Stream<Class<? extends Annotation>> nicknames() {
        return Stream.of(Nonnull.class, Nullable.class, NonnullByDefault.class, NullableByDefault.class);
    }

    @Test
    public void testFieldPlacement() throws Exception {
        assertTrue(field("nullable").isAnnotationPresent(Nullable.class));
        assertTrue(field("nonNull").isAnnotationPresent(Nonnull.class));
        assertTrue(field("immutableList").isAnnotationPresent(Immutable.class));
        assertTrue(field("unmodifiableList").isAnnotationPresent(Unmodifiable.class));
    }

    @Test
    public void testMethodPlacement() throws Exception {
        assertTrue(
            Samples.class.getDeclaredMethod("cachedString").isAnnotationPresent(CachedResult.class)
        );
    }

    @Test
    public void testParameterPlacement() throws Exception {
        Parameter outParam = Samples.class.getDeclaredMethod("withOutParam", List.class).getParameters()[0];
        assertTrue(outParam.isAnnotationPresent(OutParam.class));
        Parameter retainedParam = Samples.class.getDeclaredMethod("withRetainedParam", String.class).getParameters()[0];
        assertTrue(retainedParam.isAnnotationPresent(RetainedParam.class));
    }

    @Test
    public void testTypePlacement() {
        assertTrue(Samples.NullableByDefaultClass.class.isAnnotationPresent(NullableByDefault.class));
        assertTrue(Samples.NonnullByDefaultClass.class.isAnnotationPresent(NonnullByDefault.class));
        assertTrue(Samples.ThreadSafeClass.class.isAnnotationPresent(ThreadSafe.class));
        assertTrue(Samples.InternalClass.class.isAnnotationPresent(Internal.class));
    }

    private static Field field(String name) throws Exception {
        return Samples.class.getDeclaredField(name);
    }
}
