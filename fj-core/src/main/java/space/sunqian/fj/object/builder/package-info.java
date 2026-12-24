/**
 * Provides object creation and building abstractions.
 * <p>
 * {@link BuilderManager} manages a list of {@link BuilderManager.Handler} instances and returns a
 * {@link BuilderOperator} for a target type. A {@link BuilderOperator} creates a builder and builds the final target
 * object from it. {@link BuilderOperator#of(Type)} uses {@link BuilderManager#defaultManager()}.
 * <p>
 * The package contains:
 * <ul>
 *     <li>building abstraction: {@link BuilderOperator};</li>
 *     <li>manager abstraction: {@link BuilderManager};</li>
 *     <li>runtime support: {@link ObjectBuilderException}.</li>
 * </ul>
 * Handler implementations are defined in the handlers subpackage, including the default
 * {@link CommonBuilderHandler}.
 *
 * <h2>Creating and building objects</h2>
 * <pre>{@code
 * BuilderOperator operator = BuilderOperator.of(Foo.class);
 * Object builder = operator.createBuilder();
 * // configure the builder with setters or builder methods
 * Foo target = (Foo) operator.buildTarget(builder);
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.object.builder;

import space.sunqian.fj.object.builder.handlers.CommonBuilderHandler;

import java.lang.reflect.Type;
