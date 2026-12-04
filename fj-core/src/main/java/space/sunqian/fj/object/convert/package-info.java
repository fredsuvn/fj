/**
 * This package provides core interfaces and utilities for object conversion and copying. Using codes similar to the
 * following to convert object and copy object properties:
 * <pre>{@code
 * // convert object
 * ObjectConverter converter = ObjectConverter.defaultConverter();
 * converter.convert(src, target, options);
 * // copy object properties
 * ObjectCopier copier = ObjectCopier.defaultCopier();
 * copier.copyProperties(src, dst, options);
 * }</pre>
 * The core interfaces in this package:
 * <ul>
 *     <li>{@link ObjectConverter}</li>
 *     <li>{@link ObjectConverter.Handler}</li>
 *     <li>{@link AssignableConvertHandler}</li>
 *     <li>{@link CommonConvertHandler}</li>
 *     <li>{@link ObjectCopier}</li>
 *     <li>{@link ObjectCopier.Handler}</li>
 *     <li>{@link CommonCopierHandler}</li>
 * </ul>
 */
package space.sunqian.fj.object.convert;

import space.sunqian.fj.object.convert.handlers.AssignableConvertHandler;
import space.sunqian.fj.object.convert.handlers.CommonConvertHandler;
import space.sunqian.fj.object.convert.handlers.CommonCopierHandler;