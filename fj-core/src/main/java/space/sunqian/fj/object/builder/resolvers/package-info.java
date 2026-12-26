/**
 * Provides resolver implementations for {@link BuilderFactoryResolver}.
 * <p>
 * {@link CommonBuilderFactoryResolver} creates a {@link BuilderFactory} for any type with a public no-arg constructor;
 * the created instance is both the builder and the built target.
 *
 * @author sunqian
 */
package space.sunqian.fj.object.builder.resolvers;

import space.sunqian.fj.object.builder.BuilderFactory;
import space.sunqian.fj.object.builder.BuilderFactoryResolver;
