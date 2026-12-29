/**
 * Provides meta information for JavaBeans and maps.
 * <p>
 * {@link ModelType} is the common type description shared by {@link BeanType}, {@link PropertyType} and
 * {@link MapType}. {@link BeanIntrospector} introspects a {@link Type} into a {@link BeanType}, whose readable and
 * writable properties are described by {@link PropertyType}. {@link MapType} describes the key and value types of a
 * map. {@link BeanKit} implements equality, hashing and string formatting for these metadata types, and
 * {@link BeanException} reports introspection failures.
 * <p>
 * {@link AnnotationEntry} from the reflection package pairs an annotation instance with its declaring
 * {@link AnnotatedElement}, and beans and properties expose their merged annotation entries in
 * priority order.
 * <p>
 * {@link BeanIntrospector} implementations are in the introspectors subpackage. {@link BeanType#newBuilder()} creates
 * a {@link BeanBuilder} session to build target objects; {@link BeanTypeBuilder} helps custom introspectors build
 * {@link BeanType} instances.
 * <p>
 * {@link BeanCopier} copies properties between beans and maps using an {@link ObjectConverter}, with copy options
 * defined by {@link BeanOption}, and {@link BeanCopyException} reports copy failures. {@link BeanBuilderException}
 * reports object creation and building failures.
 *
 * @author sunqian
 */
package space.sunqian.fj.object.bean;

import space.sunqian.fj.object.convert.ObjectConverter;
import space.sunqian.fj.reflect.AnnotationEntry;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Type;
