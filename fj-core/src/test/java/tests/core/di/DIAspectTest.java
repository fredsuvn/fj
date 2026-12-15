package tests.core.di;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.di.DIAspectHandler;
import space.sunqian.fj.di.DIContainer;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DIAspectTest {

    private static final List<String> EVENTS = new ArrayList<>();

    @BeforeEach
    public void setUp() {
        EVENTS.clear();
    }

    @Test
    public void testBeforeAndAfterReturning() {
        DIContainer container = DIContainer.newBuilder()
            .componentTypes(Service.class, TestHandler.class)
            .build()
            .initialize();
        Service target = container.getObject(Service.class);
        assertEquals("a!?", target.echo("a"));
        assertEquals(
            Arrays.asList("before:echo", "target:a!", "afterReturning:echo"),
            EVENTS
        );
    }

    @Test
    public void testWithoutAspect() {
        DIContainer container = DIContainer.newBuilder()
            .componentTypes(Service.class, TestHandler.class)
            .build()
            .initialize();
        Service target = container.getObject(Service.class);
        assertEquals("b", target.withoutAspect("b"));
        assertEquals(Arrays.asList("withoutAspect:b"), EVENTS);
    }

    @Test
    public void testAfterThrowingFromTarget() {
        DIContainer container = DIContainer.newBuilder()
            .componentTypes(Service.class, TestHandler.class)
            .build()
            .initialize();
        Service target = container.getObject(Service.class);
        assertEquals("fallback:fail", target.fail("c"));
        assertEquals(
            Arrays.asList(
                "before:fail",
                "fail:c",
                "afterThrowing:fail:IllegalStateException"
            ),
            EVENTS
        );
    }

    @Test
    public void testAfterThrowingFromBefore() {
        DIContainer container = DIContainer.newBuilder()
            .componentTypes(Service.class, TestHandler.class)
            .build()
            .initialize();
        Service target = container.getObject(Service.class);
        assertEquals("fallback:beforeFail", target.beforeFail("d"));
        assertEquals(
            Arrays.asList(
                "before:beforeFail",
                "afterThrowing:beforeFail:IllegalArgumentException"
            ),
            EVENTS
        );
    }

    @Test
    public void testAfterThrowingFromAfterReturning() {
        DIContainer container = DIContainer.newBuilder()
            .componentTypes(Service.class, TestHandler.class)
            .build()
            .initialize();
        Service target = container.getObject(Service.class);
        assertEquals("fallback:afterFail", target.afterFail("e"));
        assertEquals(
            Arrays.asList(
                "before:afterFail",
                "afterReturning:afterFail",
                "afterThrowing:afterFail:IllegalStateException"
            ),
            EVENTS
        );
    }

    @Test
    public void testMultipleHandlers() {
        DIContainer container = DIContainer.newBuilder()
            .componentTypes(
                Service.class, SilentHandler.class, TestHandler.class, SecondHandler.class
            )
            .build()
            .initialize();
        Service target = container.getObject(Service.class);
        assertEquals("a!?", target.echo("a"));
        assertEquals(
            Arrays.asList("before:echo", "target:a!", "afterReturning:echo"),
            EVENTS
        );
    }

    @Test
    public void testNestedComponents() {
        DIContainer container = DIContainer.newBuilder()
            .componentTypes(Outer.class, NestedHandler.class)
            .componentAnnotation(Res.class)
            .build()
            .initialize();
        Outer outer = container.getObject(Outer.class);
        assertEquals("inner[inner][outer]", outer.outer());
        assertEquals(
            Arrays.asList(
                "before:outer",
                "before:inner",
                "inner",
                "afterReturning:inner",
                "afterReturning:outer"
            ),
            EVENTS
        );
        assertSame(container.getObject(Outer.class), outer);
        assertTrue(container.getObject(Inner.class).getClass() != Inner.class);
    }

    @Retention(RUNTIME)
    @Target(FIELD)
    public @interface Res {
    }

    public static class Service {

        public String echo(String a) {
            EVENTS.add("target:" + a);
            return a;
        }

        public String withoutAspect(String a) {
            EVENTS.add("withoutAspect:" + a);
            return a;
        }

        public String fail(String a) {
            EVENTS.add("fail:" + a);
            throw new IllegalStateException("fail:" + a);
        }

        public String beforeFail(String a) {
            EVENTS.add("beforeFail:" + a);
            return a;
        }

        public String afterFail(String a) {
            return "after";
        }
    }

    public static class TestHandler implements DIAspectHandler {

        @Override
        public boolean needsAspect(@Nonnull Type type) {
            return type.equals(Service.class);
        }

        @Override
        public boolean needsAspect(@Nonnull Method method) {
            return !method.getName().equals("withoutAspect");
        }

        @Override
        public void beforeInvoking(
            @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
        ) throws Throwable {
            EVENTS.add("before:" + method.getName());
            if (method.getName().equals("echo")) {
                args[0] = args[0] + "!";
            }
            if (method.getName().equals("beforeFail")) {
                throw new IllegalArgumentException("before");
            }
        }

        @Override
        public @Nullable Object afterReturning(
            @Nullable Object result, @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
        ) throws Throwable {
            EVENTS.add("afterReturning:" + method.getName());
            if (method.getName().equals("afterFail")) {
                throw new IllegalStateException("after");
            }
            return result + "?";
        }

        @Override
        public @Nullable Object afterThrowing(
            @Nonnull Throwable ex, @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
        ) {
            EVENTS.add("afterThrowing:" + method.getName() + ":" + ex.getClass().getSimpleName());
            return "fallback:" + method.getName();
        }
    }

    public static class SilentHandler implements DIAspectHandler {

        @Override
        public boolean needsAspect(@Nonnull Type type) {
            return false;
        }

        @Override
        public boolean needsAspect(@Nonnull Method method) {
            return false;
        }

        @Override
        public void beforeInvoking(
            @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
        ) {
            EVENTS.add("silent");
        }

        @Override
        public @Nullable Object afterReturning(
            @Nullable Object result, @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
        ) {
            EVENTS.add("silent");
            return result;
        }

        @Override
        public @Nullable Object afterThrowing(
            @Nonnull Throwable ex, @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
        ) {
            EVENTS.add("silent");
            return null;
        }
    }

    public static class SecondHandler extends TestHandler {

        @Override
        public void beforeInvoking(
            @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
        ) {
            EVENTS.add("second");
        }
    }

    public static class Inner {

        public String inner() {
            EVENTS.add("inner");
            return "inner";
        }
    }

    public static class Outer {

        @Res
        private Inner inner;

        public String outer() {
            return inner.inner();
        }
    }

    public static class NestedHandler implements DIAspectHandler {

        @Override
        public boolean needsAspect(@Nonnull Type type) {
            return type.equals(Inner.class) || type.equals(Outer.class);
        }

        @Override
        public boolean needsAspect(@Nonnull Method method) {
            return true;
        }

        @Override
        public void beforeInvoking(
            @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
        ) {
            EVENTS.add("before:" + method.getName());
        }

        @Override
        public @Nullable Object afterReturning(
            @Nullable Object result, @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
        ) {
            EVENTS.add("afterReturning:" + method.getName());
            return result + "[" + method.getName() + "]";
        }

        @Override
        public @Nullable Object afterThrowing(
            @Nonnull Throwable ex, @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
        ) {
            EVENTS.add("afterThrowing:" + method.getName());
            return null;
        }
    }
}
