/**
 * This package provides definitions and utilities for data object meta info, including map meta and non-map object
 * meta.
 * <p>
 * The top interface for data meta info is {@link DataMeta}, and the two main sub-interfaces are {@link MapMeta} which
 * represents the meta info for map, and {@link ObjectMeta} which represents the meta info for non-map object. Using
 * codes similar to the following to introspect:
 * <pre>{@code
 * // Introspect a non-map object:
 * ObjectMeta objectMeta = ObjectMeta.of(type);
 * // Get a property value:
 * Object value = objectMeta.getProperty("someProperty").getValue(inst);
 *
 * // Introspect a map:
 * MapMeta mapMeta = MapMeta.of(type);
 * // Get the key type of the map:
 * Type keyType = mapMeta.keyType();
 * }</pre>
 * The core interfaces of this package:
 * <ul>
 *     <li>{@link DataMeta}</li>
 *     <li>{@link ObjectMeta}</li>
 *     <li>{@link PropertyMeta}</li>
 *     <li>{@link ObjectMetaIntrospector}</li>
 *     <li>{@link MapMeta}</li>
 *     <li>{@link MapMetaIntrospector}</li>
 *     <li>{@link AbstractObjectMetaHandler}</li>
 *     <li>{@link CommonObjectMetaHandler}</li>
 *     <li>{@link RecordMetaHandler}(only loaded on JDK 16+)</li>
 * </ul>
 * And utilities:
 * <ul>
 *     <li>{@link MetaKit}</li>
 * </ul>
 */
package space.sunqian.fj.object.meta;

import space.sunqian.fj.object.meta.handlers.AbstractObjectMetaHandler;
import space.sunqian.fj.object.meta.handlers.CommonObjectMetaHandler;
import space.sunqian.fj.object.meta.handlers.RecordMetaHandler;