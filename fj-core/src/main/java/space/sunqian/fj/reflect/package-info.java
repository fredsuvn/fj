/**
 * Provides utilities and classes for reflection-related operations on {@link Class} and {@link Type}.
 * <p>
 * The package contains:
 * <ul>
 *     <li>class utilities: {@link ClassKit};</li>
 *     <li>type utilities: {@link TypeKit};</li>
 *     <li>type references: {@link TypeRef};</li>
 *     <li>annotation entries: {@link AnnotationEntry};</li>
 *     <li>runtime support: {@link ReflectionException}.</li>
 * </ul>
 *
 * <h2>Type references</h2>
 * <p>
 * {@link TypeRef} captures a runtime generic type through an anonymous subclass:
 * <pre>{@code
 * Type listType = new TypeRef<List<String>>() {}.type();
 * List<Type> arguments = TypeKit.resolveActualTypeArguments(listType, List.class);
 * }</pre>
 *
 * <h2>Annotation entries</h2>
 * <p>
 * {@link AnnotationEntry} pairs an annotation instance with the {@link AnnotatedElement} on which it is declared:
 * <pre>{@code
 * List<AnnotationEntry<?>> entries = AnnotationEntry.from(field);
 * AnnotationEntry<Deprecated> entry = AnnotationEntry.find(entries, Deprecated.class);
 * }</pre>
 *
 * <h2>Type and class utilities</h2>
 * <p>
 * {@link TypeKit} inspects and resolves generic types: it checks assignability, resolves actual type arguments and
 * type-parameter mappings, replaces types, and creates {@link ParameterizedType}, {@link WildcardType},
 * {@link GenericArrayType} and array type instances. {@link ClassKit} finds fields, methods and constructors, checks
 * modifiers, loads classes, creates instances and creates array classes.
 *
 * @author sunqian
 */
package space.sunqian.fj.reflect;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.List;
