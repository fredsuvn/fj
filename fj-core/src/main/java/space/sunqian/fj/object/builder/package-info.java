/**
 * Provides builder-based creation and building abstractions.
 * <p>
 * {@link BuilderFactory} creates a builder and builds the final target object from it. {@link BuilderFactoryResolver}
 * resolves a target type to a {@link BuilderFactory}, or returns {@code null} if the target type is unsupported.
 * {@link BuilderFactory#of(Type)} uses the default resolver, and {@link ObjectBuilderException} reports resolution,
 * creation and building failures.
 * <p>
 * The default resolver is a cached composite of {@link CommonBuilderFactoryResolver} and, when protobuf is available,
 * the protobuf builder factory resolver. Other resolver implementations are in the resolvers subpackage.
 *
 * <h2>Creating and building an object</h2>
 * <pre>{@code
 * BuilderFactory factory = BuilderFactory.of(StringBuilder.class);
 * StringBuilder builder = (StringBuilder) factory.createBuilder();
 * builder.append("value");
 * StringBuilder target = (StringBuilder) factory.buildTarget(builder);
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.object.builder;

import space.sunqian.fj.object.builder.resolvers.CommonBuilderFactoryResolver;

import java.lang.reflect.Type;
