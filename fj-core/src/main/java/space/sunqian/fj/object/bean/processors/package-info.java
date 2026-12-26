/**
 * Provides {@link BeanIntrospector.Processor} implementations for bean introspection.
 * <p>
 * {@link AbstractBeanProcessor} is the skeleton that discovers accessible methods and collects type and property
 * annotations. {@link CommonBeanProcessor} resolves JavaBeans style {@code getXxx}, {@code isXxx} and {@code setXxx}
 * accessors. {@link CommonRecordProcessor} exposes record components as read-only properties using record APIs; it is
 * loaded on JDK 16 and later.
 *
 * @author sunqian
 */
package space.sunqian.fj.object.bean.processors;

import space.sunqian.fj.object.bean.BeanIntrospector;
