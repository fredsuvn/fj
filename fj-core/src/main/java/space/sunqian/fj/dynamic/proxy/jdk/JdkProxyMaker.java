package space.sunqian.fj.dynamic.proxy.jdk;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.lang.MRef;
import space.sunqian.fj.dynamic.proxy.ProxyException;
import space.sunqian.fj.dynamic.proxy.ProxyHandler;
import space.sunqian.fj.dynamic.proxy.ProxyInvoker;
import space.sunqian.fj.dynamic.proxy.ProxyKit;
import space.sunqian.fj.dynamic.proxy.ProxyMaker;
import space.sunqian.fj.dynamic.proxy.ProxySpec;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.reflect.ClassKit;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JDK dynamic proxy implementation for {@link ProxyMaker}.
 * <p>
 * This implementation uses {@link java.lang.reflect.Proxy} to implement proxy, and that means it only supports proxy
 * interfaces.
 *
 * @author sunqian
 */
@ThreadSafe
public class JdkProxyMaker implements ProxyMaker {

    private static final @Nonnull Object @Nonnull [] EMPTY_ARGS = {};
    private static final @Nonnull Object PROTOTYPE_TARGET = new Object();

    @Override
    public @Nonnull ProxySpec make(
        @Nullable Class<?> proxiedClass,
        @Nonnull @RetainedParam List<@Nonnull Class<?>> interfaces,
        @Nonnull ProxyHandler proxyHandler
    ) throws ProxyException {
        Map<Method, MRef<ProxyInvoker>> proxiedMethods = new HashMap<>();
        Map<Method, MRef<Invocable>> unproxiedMethods = new HashMap<>();
        for (Method method : Object.class.getMethods()) {
            if (!ProxyKit.isProxiable(method)) {
                continue;
            }
            if (proxyHandler.needsProxy(method)) {
                proxiedMethods.put(method, MRef.of(null));
            } else {
                unproxiedMethods.put(method, MRef.of(null));
            }
        }
        for (Class<?> anInterface : interfaces) {
            Method[] methods = anInterface.getMethods();
            for (Method method : methods) {
                if (ClassKit.isStatic(method)) {
                    continue;
                }
                if (!proxiedMethods.containsKey(method) && proxyHandler.needsProxy(method)) {
                    proxiedMethods.put(method, MRef.of(null));
                } else {
                    unproxiedMethods.put(method, MRef.of(null));
                }
            }
        }
        Map<Method, MRef<ProxyInvoker>> proxiedMap = new HashMap<>(proxiedMethods);
        Map<Method, MRef<Invocable>> unproxiedMap = new HashMap<>(unproxiedMethods);
        Class<?> proxyClass = JdkService.INST.getProxyClass(
            interfaces,
            new JdkInvocationHandler(proxyHandler, proxiedMap, unproxiedMap, PROTOTYPE_TARGET)
        );
        return new JdkProxySpec(proxyClass, interfaces, proxyHandler, proxiedMap, unproxiedMap);
    }

    private static final class JdkInvocationHandler implements InvocationHandler {

        private final @Nonnull ProxyHandler methodHandler;
        private final @Nonnull Map<@Nonnull Method, @Nonnull MRef<ProxyInvoker>> proxiedMap;
        private final @Nonnull Map<@Nonnull Method, @Nonnull MRef<Invocable>> unproxiedMap;
        private final @Nonnull Object target;

        private JdkInvocationHandler(
            @Nonnull ProxyHandler methodHandler,
            @Nonnull Map<@Nonnull Method, @Nonnull MRef<ProxyInvoker>> proxiedMap,
            @Nonnull Map<@Nonnull Method, @Nonnull MRef<Invocable>> unproxiedMap,
            @Nonnull Object target
        ) {
            this.methodHandler = methodHandler;
            this.proxiedMap = proxiedMap;
            this.unproxiedMap = unproxiedMap;
            this.target = target;
        }

        @Override
        public @Nullable Object invoke(Object proxy, @Nonnull Method method, @Nullable Object[] args) throws Throwable {
            Object[] nonnullArgs = Fj.nonnull(args, EMPTY_ARGS);
            MRef<ProxyInvoker> invokerVar = proxiedMap.get(method);
            if (invokerVar == null) {
                MRef<Invocable> invocableVar = Fj.asNonnull(unproxiedMap.get(method));
                Invocable invocable = invocableVar.get();
                if (invocable == null) {
                    invocable = Invocable.of(method);
                    invocableVar.set(invocable);
                }
                return invocable.invokeDirectly(target, nonnullArgs);
            }
            @Nullable ProxyInvoker invoker = invokerVar.get();
            if (invoker == null) {
                invoker = new JdkInvoker(method);
                invokerVar.set(invoker);
            }
            return methodHandler.invoke(target, method, invoker, nonnullArgs);
        }
    }

    private static final class JdkInvoker implements ProxyInvoker {

        private final @Nonnull Invocable virtualInvoker;
        private final @Nonnull Invocable superInvoker;

        private JdkInvoker(Method method) throws Exception {
            this.virtualInvoker = Invocable.of(method);
            this.superInvoker = buildSuperInvoker(method);
        }

        @Override
        public @Nullable Object invoke(@Nonnull Object inst, @Nullable Object @Nonnull ... args) throws Throwable {
            return virtualInvoker.invokeDirectly(inst, args);
        }

        @Override
        public @Nullable Object invokeSuper(@Nonnull Object inst, @Nullable Object @Nonnull ... args) throws Throwable {
            return superInvoker.invokeDirectly(inst, args);
        }
    }

    private static final class JdkProxySpec implements ProxySpec {

        private final @Nonnull Class<?> proxyClass;
        private final @Nonnull List<@Nonnull Class<?>> proxiedInterfaces;
        private final @Nonnull ProxyHandler proxyHandler;
        private final @Nonnull Map<@Nonnull Method, @Nonnull MRef<ProxyInvoker>> proxiedMethods;
        private final @Nonnull Map<@Nonnull Method, @Nonnull MRef<Invocable>> unproxiedMethods;

        private JdkProxySpec(
            @Nonnull Class<?> proxyClass,
            @Nonnull List<@Nonnull Class<?>> proxiedInterfaces,
            @Nonnull ProxyHandler proxyHandler,
            @Nonnull Map<@Nonnull Method, @Nonnull MRef<ProxyInvoker>> proxiedMethods,
            @Nonnull Map<@Nonnull Method, @Nonnull MRef<Invocable>> unproxiedMethods
        ) {
            this.proxyClass = proxyClass;
            this.proxiedInterfaces = proxiedInterfaces;
            this.proxyHandler = proxyHandler;
            this.proxiedMethods = proxiedMethods;
            this.unproxiedMethods = unproxiedMethods;
        }

        @Override
        public <T> @Nonnull T newInstance(@Nonnull Object target) throws JdkProxyException {
            InvocationHandler invocationHandler = new JdkInvocationHandler(
                proxyHandler,
                proxiedMethods,
                unproxiedMethods,
                target
            );
            return Fj.uncheck(() -> {
                Constructor<?> constructor = proxyClass.getConstructor(InvocationHandler.class);
                return Fj.as(constructor.newInstance(invocationHandler));
            }, JdkProxyException::new);
        }

        @Override
        public @Nonnull Class<?> proxyClass() {
            return proxyClass;
        }

        @Override
        public @Nonnull Class<?> proxiedClass() {
            return Object.class;
        }

        @Override
        public @Nonnull List<@Nonnull Class<?>> proxiedInterfaces() {
            return proxiedInterfaces;
        }

        @Override
        public @Nonnull ProxyHandler proxyHandler() {
            return proxyHandler;
        }
    }

    private static @Nonnull Invocable buildSuperInvoker(@Nonnull Method method) throws Exception {
        if (Modifier.isAbstract(method.getModifiers())) {
            return Invocable.of(method);
        }
        if (method.getDeclaringClass().isInterface()) {
            return JdkService.INST.getDefaultMethodInvocable(method);
        }
        return Invocable.of(method);
    }

    /**
     * This exception is the sub-exception of {@link ProxyException} for JDK dynamic proxy implementation.
     *
     * @author sunqian
     */
    public static class JdkProxyException extends ProxyException {
        /**
         * Constructs with the cause.
         *
         * @param cause the cause
         */
        public JdkProxyException(@Nullable Throwable cause) {
            super(cause);
        }
    }
}
