/**
 * Provides object creation and building abstractions.
 * <p>
 * {@link BuilderManager} selects a {@link BuilderOperator} from its handlers, and {@link BuilderOperator} creates a
 * builder and builds the final target object from it. {@link BuilderOperator#of(Type)} uses the default manager, and
 * {@link ObjectBuilderException} reports creation and building failures.
 * <p>
 * The default handler is {@link CommonBuilderHandler}; other handler implementations are in the handlers subpackage.
 *
 * <h2>Creating and building an object</h2>
 * <pre>{@code
 * BuilderOperator operator = BuilderOperator.of(StringBuilder.class);
 * StringBuilder builder = (StringBuilder) operator.createBuilder();
 * builder.append("value");
 * StringBuilder target = (StringBuilder) operator.buildTarget(builder);
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.object.builder;

import space.sunqian.fj.object.builder.handlers.CommonBuilderHandler;

import java.lang.reflect.Type;
