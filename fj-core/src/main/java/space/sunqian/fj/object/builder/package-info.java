/**
 * Provides builder-based creation and building abstractions.
 * <p>
 * {@link BuilderFactory} creates a builder and builds the final target object from it. {@link BuilderProvider}
 * provides a {@link BuilderFactory} for a target type, or returns {@code null} if the target type is unsupported.
 * {@link BuilderFactory#of(Type)} uses the default provider, and {@link BuilderException} reports providing,
 * creation and building failures.
 * <p>
 * The default provider is a cached composite of {@link CommonBuilderProvider} and, when protobuf is available,
 * the protobuf builder factory provider. Other provider implementations are in the providers subpackage.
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

import space.sunqian.fj.object.builder.providers.CommonBuilderProvider;

import java.lang.reflect.Type;
