/**
 * Provides handler implementations for {@link BuilderManager}.
 * <p>
 * {@link CommonBuilderHandler} creates an operator for any type with a public no-arg constructor; the created
 * instance is both the builder and the built target.
 *
 * @author sunqian
 */
package space.sunqian.fj.object.builder.handlers;

import space.sunqian.fj.object.builder.BuilderManager;
