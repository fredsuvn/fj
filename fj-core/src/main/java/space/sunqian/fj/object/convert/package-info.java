/**
 * Provides object conversion.
 * <p>
 * {@link ObjectConverter} converts an object from one type to another using a chain of converters. Both conversion
 * and property copying accept options defined by {@link ConvertOption}.
 * <p>
 * Failures are reported as {@link ObjectConvertException} or
 * {@link UnsupportedObjectConvertException}. Converter implementations are in the converters subpackage:
 * {@link AssignableConverter} and {@link CommonConverter}.
 *
 * <h2>Converting an object</h2>
 * <pre>{@code
 * String text = ObjectConverter.defaultConverter().convert(123, String.class);
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.object.convert;

import space.sunqian.fj.object.convert.converters.AssignableConverter;
import space.sunqian.fj.object.convert.converters.CommonConverter;
