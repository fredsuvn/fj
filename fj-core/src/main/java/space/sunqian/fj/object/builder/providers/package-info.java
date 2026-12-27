/**
 * Provides provider implementations for {@link BuilderProvider}.
 * <p>
 * {@link CommonBuilderProvider} creates a {@link BuilderFactory} for any type with a public no-arg constructor;
 * the created instance is both the builder and the built target.
 *
 * @author sunqian
 */
package space.sunqian.fj.object.builder.providers;

import space.sunqian.fj.object.builder.BuilderFactory;
import space.sunqian.fj.object.builder.BuilderProvider;
