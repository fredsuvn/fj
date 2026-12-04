/**
 * Package for AOP (Aspect-Oriented Programming), provides makers to rapidly create aspect class with minimal effort,
 * using codes similar to the following:
 * <pre>{@code
 * AspectSpec spec = AspectMaker.byAsm().make(cls, handler);
 * AdvisedClass ac = spec.newInstance();
 * }</pre>
 * <p>
 * Core interfaces:
 * <ul>
 *     <li>{@link AspectMaker}</li>
 *     <li>{@link AspectSpec}</li>
 *     <li>{@link AspectHandler}</li>
 * </ul>
 */
package space.sunqian.fj.dynamic.aspect;

