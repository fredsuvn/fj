/**
 * Provides handler implementations for {@link ObjectConverter} and {@link ObjectCopier}.
 * <p>
 * {@link AssignableConvertHandler} returns the source object when it is assignable to the target type or resolves
 * wildcard and type-variable bounds. {@link CommonConvertHandler} converts strings, numbers, dates, arrays,
 * collections, maps and data objects. {@link CommonCopierHandler} copies map entries and bean properties, applying
 * property name mapping, ignore options and date or number pattern annotations.
 *
 * @author sunqian
 */
package space.sunqian.fj.object.convert.handlers;

import space.sunqian.fj.object.convert.ObjectConverter;
import space.sunqian.fj.object.convert.ObjectCopier;
