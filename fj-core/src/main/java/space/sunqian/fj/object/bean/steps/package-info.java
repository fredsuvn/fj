/**
 * Provides {@link BeanIntrospector.Step} implementations for bean introspection.
 * <p>
 * {@link AbstractBeanStep} is the skeleton that discovers accessible methods and collects type and property
 * annotations. {@link CommonBeanStep} resolves JavaBeans style {@code getXxx}, {@code isXxx} and {@code setXxx}
 * accessors. {@link CommonRecordStep} exposes record components as read-only properties using record APIs; it is
 * loaded on JDK 16 and later.
 *
 * @author sunqian
 */
package space.sunqian.fj.object.bean.steps;

import space.sunqian.fj.object.bean.BeanIntrospector;
