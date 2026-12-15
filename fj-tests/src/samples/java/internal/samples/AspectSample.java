package internal.samples;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.di.DIAspectHandler;
import space.sunqian.fj.di.DIContainer;

import java.lang.reflect.Method;
import java.lang.reflect.Type;

/**
 * Sample: Aspect-Oriented Programming Usage
 * <p>
 * Purpose: Demonstrate how to use the aspect-oriented programming provided by fj-core module through the DI container.
 * <p>
 * Use Cases:
 * <ul>
 *   <li>
 *     Create aspect-enhanced components
 *   </li>
 *   <li>
 *     Intercept method calls with before/after logic
 *   </li>
 *   <li>
 *     Handle exceptions in methods
 *   </li>
 * </ul>
 * <p>
 * Key Classes:
 * <ul>
 *   <li>
 *     {@link DIContainer}: Creates and wraps aspect-enhanced components
 *   </li>
 *   <li>
 *     {@link DIAspectHandler}: Handles aspect interceptions
 *   </li>
 * </ul>
 */
public class AspectSample {

    public static void main(String[] args) {
        demonstrateAspectOrientedProgramming();
    }

    /**
     * Demonstrates creating and using aspect-oriented programming.
     */
    public static void demonstrateAspectOrientedProgramming() {
        System.out.println("=== Aspect-Oriented Programming Demonstration ===");

        // Create a container with the aspect handler; the Hello component is wrapped by a proxy
        DIContainer container = DIContainer.newBuilder()
            .componentTypes(Hello.class, HelloAspectHandler.class)
            .build()
            .initialize();

        // Get aspect-enhanced Hello component from the container
        Hello aspect = container.getObject(Hello.class);

        // Call method on aspect-enhanced object
        String aspectResult = aspect.hello();
        System.out.println("Aspect result: " + aspectResult);

        container.shutdown();
    }

    /**
     * Sample class for aspect demonstration.
     */
    public static class Hello {

        public String hello() {
            System.out.println("Hello.hello() called");
            return "hello";
        }
    }

    /**
     * Sample aspect handler for Hello class.
     */
    public static class HelloAspectHandler implements DIAspectHandler {

        @Override
        public boolean needsAspect(@Nonnull Type type) {
            return type.equals(Hello.class);
        }

        @Override
        public boolean needsAspect(@Nonnull Method method) {
            return method.getName().equals("hello");
        }

        @Override
        public void beforeInvoking(
            @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
        ) throws Throwable {
            System.out.println("Aspect: Before invoking hello()");
        }

        @Override
        public @Nullable Object afterReturning(
            @Nullable Object result, @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
        ) throws Throwable {
            System.out.println("Aspect: After returning from hello()");
            return result + "[aspect]";
        }

        @Override
        public @Nullable Object afterThrowing(
            @Nonnull Throwable ex, @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
        ) {
            System.out.println("Aspect: After throwing exception");
            return null;
        }
    }
}
