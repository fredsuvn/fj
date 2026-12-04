package space.sunqian.fj.dynamic.proxy.jdk;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.base.FjLoader;
import space.sunqian.fj.invoke.Invocable;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.List;

interface JdkService {

    @Nonnull
    JdkService INST = FjLoader.loadImplByJvm(JdkService.class, 9);

    @Nonnull
    Invocable getDefaultMethodInvocable(@Nonnull Method method) throws Exception;

    Class<?> getProxyClass(
        @Nonnull @RetainedParam List<@Nonnull Class<?>> interfaces,
        @Nonnull InvocationHandler invocationHandler
    ) throws IllegalArgumentException;
}
