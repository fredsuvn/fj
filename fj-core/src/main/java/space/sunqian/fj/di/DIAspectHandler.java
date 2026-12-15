package space.sunqian.fj.di;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.lang.reflect.Method;
import java.lang.reflect.Type;

/**
 * The aspect-oriented programming interface for {@link DIContainer}. See
 * {@linkplain space.sunqian.fj.di DI documentation} for more information.
 * <p>
 * The aspect contract has three parts: {@link #beforeInvoking(Method, Object[], Object)} is invoked before the target
 * method, {@link #afterReturning(Object, Method, Object[], Object)} after it returns and
 * {@link #afterThrowing(Throwable, Method, Object[], Object)} when any of them throws. The before invocation, the
 * target method and the after-returning invocation are all covered by
 * {@link #afterThrowing(Throwable, Method, Object[], Object)}.
 *
 * @author sunqian
 */
public interface DIAspectHandler {

    /**
     * Returns whether the aspect-oriented programming should be applied to the given type.
     *
     * @param type the given type
     * @return whether the aspect-oriented programming should be applied to the given type
     */
    boolean needsAspect(@Nonnull Type type);

    /**
     * Returns whether the aspect-oriented programming should be applied to the given method.
     * <p>
     * Typically, the container invokes this method for each proxiable method of the component, only once.
     *
     * @param method the given method
     * @return whether the aspect-oriented programming should be applied to the given method
     */
    boolean needsAspect(@Nonnull Method method);

    /**
     * This method will be invoked before the invocation of the target method.
     *
     * @param method the target method being intercepted (advised)
     * @param args   the arguments passed to the target method, changes to the array elements will propagate to the
     *               target method
     * @param target the target object which the advised method belongs to
     * @throws Throwable any exception thrown by the invocation
     */
    void beforeInvoking(
        @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
    ) throws Throwable;

    /**
     * This method will be invoked after the invocation of the target method. The original return value of the target
     * method will be replaced by the returned value of this method as the final return value.
     *
     * @param result the original result of the invocation of the target method, may be {@code null}
     * @param method the target method being intercepted (advised)
     * @param args   the arguments passed to the target method, changes to the array elements will propagate to the
     *               target method
     * @param target the target object which the advised method belongs to
     * @return the final return value
     * @throws Throwable any exception thrown by the invocation
     */
    @Nullable
    Object afterReturning(
        @Nullable Object result, @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
    ) throws Throwable;

    /**
     * This method is used to handle the exception thrown by all pre-invocations, including the invocation of the target
     * method, {@link #beforeInvoking(Method, Object[], Object)} and
     * {@link #afterReturning(Object, Method, Object[], Object)}. The return value of this method will be the final
     * return value.
     *
     * @param ex     the exception thrown by all pre-invocations
     * @param method the target method being intercepted (advised)
     * @param args   the arguments passed to the target method, may be changed by pre-invocations
     * @param target the target object which the advised method belongs to
     * @return the final return value
     */
    @Nullable
    Object afterThrowing(
        @Nonnull Throwable ex, @Nonnull Method method, Object @Nonnull [] args, @Nonnull Object target
    );
}
