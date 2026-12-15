/**
 * Provides builder related operations: definitions and utilities for creating and building objects. For example, to
 * create and build objects in steps:
 * <pre>{@code
 * // Create object without builder and configured by setter methods:
 * BuilderOperator operator = BuilderOperator.of(type);
 * Object object = operator.createBuilder();
 * foo.setBar("bar");
 * Object target = operator.buildTarget(object);
 *
 * // Create object with builder:
 * BuilderOperator operator = BuilderManager.newManager(handlers, cacheFunction).getOperator(type);
 * FooBuilder fooBuilder = (FooBuilder) operator.createBuilder();
 * fooBuilder.setBar("bar");
 * Bar bar = (Bar) operator.buildTarget(fooBuilder);
 * }</pre>
 * Types:
 * <ul>
 *     <li>{@link BuilderOperator}</li>
 *     <li>{@link BuilderManager}</li>
 *     <li>{@link ObjectBuilderException}</li>
 * </ul>
 * The default handler is {@link CommonBuilderHandler}.
 */
package space.sunqian.fj.object.builder;

import space.sunqian.fj.object.builder.handlers.CommonBuilderHandler;
