/**
 * Provides definitions and utilities for data object meta info: {@link BeanType} describes non-map objects and
 * {@link MapType} describes maps. For example:
 * <pre>{@code
 * // Introspect a non-map object:
 * BeanType beanType = BeanType.of(Person.class);
 * // Get a property:
 * PropertyType property = beanType.getProperty("name");
 * // Introspect a map:
 * MapType mapType = MapType.of(Map.class);
 * // Get the key type of the map:
 * Type keyType = mapType.keyType();
 * }</pre>
 * Types:
 * <ul>
 *     <li>{@link BeanType}</li>
 *     <li>{@link PropertyType}</li>
 *     <li>{@link PropertyTypeBase}</li>
 *     <li>{@link MapType}</li>
 *     <li>{@link BeanIntrospector}</li>
 *     <li>{@link BeanException}</li>
 *     <li>{@link BeanKit}</li>
 * </ul>
 * Handlers such as {@link space.sunqian.fj.object.bean.handlers.AbstractBeanHandler} and
 * {@link space.sunqian.fj.object.bean.handlers.CommonBeanHandler} are defined in the handlers subpackage.
 */
package space.sunqian.fj.object.bean;
