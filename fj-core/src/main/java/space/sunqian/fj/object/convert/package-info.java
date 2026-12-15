/**
 * Provides interfaces and utilities for object conversion and copying. For example:
 * <pre>{@code
 * // Convert an object:
 * ObjectConverter converter = ObjectConverter.defaultConverter();
 * TargetType target = converter.convert(source, TargetType.class);
 * // Copy properties:
 * ObjectCopier copier = ObjectCopier.defaultCopier();
 * copier.copyProperties(source, srcType, target, dstType);
 * }</pre>
 * Types:
 * <ul>
 *     <li>{@link ObjectConverter}</li>
 *     <li>{@link ObjectCopier}</li>
 *     <li>{@link ConvertOption}</li>
 *     <li>{@link ConvertKit}</li>
 *     <li>{@link ObjectConvertException}</li>
 *     <li>{@link UnsupportedObjectConvertException}</li>
 *     <li>{@link ObjectCopyException}</li>
 * </ul>
 * Handlers are defined in the handlers subpackage, such as {@link AssignableConvertHandler} and
 * {@link CommonCopierHandler}.
 */
package space.sunqian.fj.object.convert;

import space.sunqian.fj.object.convert.handlers.AssignableConvertHandler;
import space.sunqian.fj.object.convert.handlers.CommonCopierHandler;
