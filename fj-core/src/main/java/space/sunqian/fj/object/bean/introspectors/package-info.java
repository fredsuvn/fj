/**
 * Provides {@link BeanIntrospector} implementations for bean introspection.
 * <p>
 * {@link AbstractBeanIntrospector} is the skeleton that discovers accessible methods and collects type and property
 * annotations. {@link CommonBeanIntrospector} resolves JavaBeans style {@code getXxx}, {@code isXxx} and
 * {@code setXxx} accessors. {@link CommonRecordIntrospector} exposes record components as read-only properties using
 * record APIs; it is loaded on JDK 16 and later.
 *
 * @author sunqian
 */
package space.sunqian.fj.object.bean.introspectors;

import space.sunqian.fj.object.bean.BeanIntrospector;
