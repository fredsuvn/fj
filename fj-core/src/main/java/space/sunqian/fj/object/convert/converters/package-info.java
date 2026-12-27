/**
 * Provides converter implementations for {@link ObjectConverter}.
 * <p>
 * {@link AssignableConverter} returns the source object when it is assignable to the target type or resolves
 * wildcard and type-variable bounds. {@link CommonConverter} converts strings, numbers, dates, arrays, collections,
 * maps and data objects.
 *
 * @author sunqian
 */
package space.sunqian.fj.object.convert.converters;

import space.sunqian.fj.object.convert.ObjectConverter;
