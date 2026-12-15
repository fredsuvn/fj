package space.sunqian.fj.di;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.dynamic.proxy.ProxyHandler;
import space.sunqian.fj.dynamic.proxy.ProxyInvoker;

import java.lang.reflect.Method;

/**
 * Adapts a {@link DIAspectHandler} to a {@link ProxyHandler}. It runs the three-part aspect contract: before invoking,
 * then the proxied method, then after returning, and handles any thrown exception with after throwing.
 *
 * @author sunqian
 */
final class DIAspectProxyHandler implements ProxyHandler {

    private final @Nonnull DIAspectHandler aspectHandler;

    DIAspectProxyHandler(@Nonnull DIAspectHandler aspectHandler) {
        this.aspectHandler = aspectHandler;
    }

    @Override
    public boolean needsProxy(@Nonnull Method method) {
        return aspectHandler.needsAspect(method);
    }

    @Override
    public @Nullable Object invoke(
        @Nonnull Object target,
        @Nonnull Method method,
        @Nonnull ProxyInvoker invoker,
        Object @Nonnull ... args
    ) throws Throwable {
        try {
            aspectHandler.beforeInvoking(method, args, target);
            Object result = invoker.invokeSuper(target, args);
            return aspectHandler.afterReturning(result, method, args, target);
        } catch (Throwable ex) {
            return aspectHandler.afterThrowing(ex, method, args, target);
        }
    }
}
