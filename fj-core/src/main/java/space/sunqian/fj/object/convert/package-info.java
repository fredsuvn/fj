/**
 * Provides object conversion and property copying.
 * <p>
 * {@link ObjectConverter} converts an object from one type to another using a chain of
 * {@link ObjectConverter.Handler}s. {@link ObjectCopier} copies matching properties between beans and maps using a
 * chain of {@link ObjectCopier.Handler}s. Both accept options defined by {@link ConvertOption}; {@link ConvertKit}
 * provides small helpers for conversion options and annotation details.
 * <p>
 * Failures are reported as {@link ObjectConvertException}, {@link UnsupportedObjectConvertException} or
 * {@link ObjectCopyException}. Handler implementations are in the handlers subpackage:
 * {@link AssignableConvertHandler}, {@link CommonConvertHandler} and {@link CommonCopierHandler}.
 *
 * <h2>Converting an object</h2>
 * <pre>{@code
 * String text = ObjectConverter.defaultConverter().convert(123, String.class);
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.object.convert;

import space.sunqian.fj.object.convert.handlers.AssignableConvertHandler;
import space.sunqian.fj.object.convert.handlers.CommonConvertHandler;
import space.sunqian.fj.object.convert.handlers.CommonCopierHandler;
