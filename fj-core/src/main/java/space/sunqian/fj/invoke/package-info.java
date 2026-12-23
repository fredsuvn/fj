/**
 * Provides unified invocation abstractions for methods, constructors and method handles.
 * <p>
 * The package contains:
 * <ul>
 *     <li>core interface: {@link Invocable};</li>
 *     <li>invocation modes: {@link InvocationMode};</li>
 *     <li>utility methods: {@link InvokeKit};</li>
 *     <li>runtime support: {@link InvocationException}.</li>
 * </ul>
 *
 * <h2>Invoking methods and constructors</h2>
 * <p>
 * {@link Invocable} wraps a method, constructor or method handle behind a single interface; the factories in
 * {@link Invocable} choose the implementation recommended for the current environment:
 * <pre>{@code
 * Invocable invocable = Invocable.of(method);
 * Object result = invocable.invoke(instance, arg);
 * }</pre>
 *
 * <h2>Invocation modes</h2>
 * <p>
 * {@link InvocationMode} selects reflection, {@link MethodHandle} or ASM generation.
 * {@link Invocable#newInvocable(Method, InvocationMode)} creates a new invocable for an explicit mode, while
 * {@link Invocable#of(Method, InvocationMode)} reuses cached invocables:
 * <pre>{@code
 * Invocable byAsm = Invocable.newInvocable(method, InvocationMode.ASM);
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.invoke;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Method;
