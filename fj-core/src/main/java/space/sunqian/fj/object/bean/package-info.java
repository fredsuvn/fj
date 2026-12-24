/**
 * Provides definitions and utilities for data object meta information.
 * <p>
 * {@link BeanType} describes non-map objects and {@link MapType} describes maps. Both expose {@link PropertyTypeBase}
 * entries for their properties, and {@link BeanIntrospector} defines how a type is introspected into a
 * {@link BeanType}.
 * <p>
 * The package contains:
 * <ul>
 *     <li>meta information: {@link BeanType}, {@link PropertyType}, {@link PropertyTypeBase} and {@link MapType};</li>
 *     <li>introspection: {@link BeanIntrospector};</li>
 *     <li>utilities: {@link BeanKit};</li>
 *     <li>runtime support: {@link BeanException}.</li>
 * </ul>
 * Handler implementations are defined in the handlers subpackage.
 *
 * <h2>Introspecting beans and maps</h2>
 * <pre>{@code
 * // Introspect a non-map object:
 * BeanType beanType = BeanType.of(Person.class);
 * PropertyType property = beanType.getProperty("name");
 * // Introspect a map:
 * MapType mapType = MapType.of(Map.class);
 * Type keyType = mapType.keyType();
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.object.bean;
