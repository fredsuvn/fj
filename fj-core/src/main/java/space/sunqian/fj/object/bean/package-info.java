/**
 * Provides meta information for JavaBeans and maps.
 * <p>
 * {@link BeanIntrospector} introspects a {@link Type} into a {@link BeanType}, whose readable and writable properties
 * are described by {@link PropertyType} and {@link PropertyTypeBase}. {@link MapType} describes the key and value
 * types of a map. {@link BeanKit} implements equality, hashing and string formatting for these metadata types, and
 * {@link BeanException} reports introspection failures.
 * <p>
 * Handler implementations are in the handlers subpackage.
 *
 * @author sunqian
 */
package space.sunqian.fj.object.bean;

import java.lang.reflect.Type;
