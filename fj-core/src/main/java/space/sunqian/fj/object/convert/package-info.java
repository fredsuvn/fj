/**
 * Provides object conversion and property copying.
 * <p>
 * {@link ObjectConverter} converts an object from one type to another using a chain of
 * {@link ObjectConverter.Handler} instances. {@link ObjectCopier} copies matching properties between beans and maps
 * using a chain of {@link ObjectCopier.Handler} instances. {@link ConvertOption} defines the options shared by
 * conversion and copying, and {@link ConvertKit} provides utility methods for them.
 * <p>
 * The package contains:
 * <ul>
 *     <li>conversion: {@link ObjectConverter};</li>
 *     <li>copying: {@link ObjectCopier};</li>
 *     <li>options and utilities: {@link ConvertOption} and {@link ConvertKit};</li>
 *     <li>runtime support: {@link ObjectConvertException}, {@link UnsupportedObjectConvertException} and
 *     {@link ObjectCopyException}.</li>
 * </ul>
 * Handler implementations are defined in the handlers subpackage, including
 * {@link AssignableConvertHandler}, {@link CommonConvertHandler} and {@link CommonCopierHandler}.
 *
 * <h2>Converting and copying objects</h2>
 * <pre>{@code
 * ObjectConverter converter = ObjectConverter.defaultConverter();
 * TargetType target = converter.convert(source, TargetType.class);
 *
 * ObjectCopier copier = ObjectCopier.defaultCopier();
 * copier.copyProperties(source, srcType, target, dstType);
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.object.convert;

import space.sunqian.fj.object.convert.handlers.AssignableConvertHandler;
import space.sunqian.fj.object.convert.handlers.CommonConvertHandler;
import space.sunqian.fj.object.convert.handlers.CommonCopierHandler;
