/**
 * Provides handler implementations for {@link BeanIntrospector}.
 * <p>
 * {@link AbstractBeanHandler} is the skeleton that discovers accessible methods and collects type annotations.
 * {@link CommonBeanHandler} resolves JavaBeans style {@code getXxx}, {@code isXxx} and {@code setXxx} accessors.
 * {@link RecordMetaHandler} exposes record components as read-only properties; it is loaded on JDK 16 and later.
 *
 * @author sunqian
 */
package space.sunqian.fj.object.bean.handlers;

import space.sunqian.fj.object.bean.BeanIntrospector;
