package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.cache.CacheFunction;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.object.bean.steps.AbstractBeanStep;
import space.sunqian.fj.object.bean.steps.CommonBeanStep;
import space.sunqian.fj.reflect.AnnotationEntry;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

/**
  * This interface is used to introspect {@link Type} to {@link BeanType}.
 * <p>
 * It uses a list of {@link Step}s to execute the introspection operations in order, where each {@link Step} possesses
 * its own specific introspection logic. A step can return {@code false} to stop subsequent steps. The default
 * {@link BeanIntrospector} is based on {@link CommonBeanStep#getInstance()}.
 * <p>
 * There is a skeletal {@link Step} implementation: {@link AbstractBeanStep}.
 * <p>
 * The steps and cache function supplied to an introspector must be safe for concurrent use.
 *
 * @author sunqian
 */
@ThreadSafe
public interface BeanIntrospector {

    /**
     * Returns the default {@link BeanIntrospector}. Here are steps in the default {@link BeanIntrospector}:
     * <ul>
     *     <li>
     *         a {@code CommonRecordStep} step, if the current JVM version
     *         supports {@code record} classes ({@code >= 16});
     *     </li>
     *     <li>{@link CommonBeanStep#getInstance()};</li>
     * </ul>
     * <p>
     * Note the default {@link BeanIntrospector} is singleton, and will cache the returned {@link BeanType}
     * instances by a {@link SimpleCache} registered in {@link Fj#registerGlobalCache(SimpleCache)}.
     *
     * @return the default {@link BeanIntrospector}
     * @see CommonBeanStep
     */
    static @Nonnull BeanIntrospector defaultIntrospector() {
        return BeanTypeBack.defaultIntrospector();
    }

    /**
     * Creates and returns a new {@link BeanIntrospector} with given cache function and steps.
     *
     * @param cacheFunction the cache function to cache the generated {@link BeanType} instances
     * @param steps         the given steps
     * @return a new {@link BeanIntrospector} with the given cache function and steps
     */
    static @Nonnull BeanIntrospector newIntrospector(
        @Nonnull CacheFunction<@Nonnull Type, @Nonnull BeanType> cacheFunction,
        @Nonnull Step @Nonnull @RetainedParam ... steps
    ) {
        return newIntrospector(cacheFunction, ArrayKit.list(steps));
    }

    /**
     * Creates and returns a new {@link BeanIntrospector} with given cache function and steps.
     *
     * @param cacheFunction the cache function to cache the generated {@link BeanType} instances
     * @param steps         the given steps
     * @return a new {@link BeanIntrospector} with the given cache function and steps
     */
    static @Nonnull BeanIntrospector newIntrospector(
        @Nonnull CacheFunction<@Nonnull Type, @Nonnull BeanType> cacheFunction,
        @Nonnull @RetainedParam List<@Nonnull Step> steps
    ) {
        return BeanTypeBack.newIntrospector(cacheFunction, steps);
    }

    /**
     * Introspects the given type and returns the introspected {@link BeanType}.
     *
     * @param type the given type
     * @return the introspected {@link BeanType}
     * @throws BeanException if any problem occurs
     * @implNote The default implementation of this method invokes the
     * {@link Step#introspect(BeanIntrospector.Context)} in the order of {@link #steps()} until one of the steps
     * returns {@code false}. The codes are similar to:
     * <pre>{@code
     * for (Step step : steps()) {
     *     if (!step.introspect(context)) {
     *         break;
     *     }
     * }
     * }</pre>
     */
    default @Nonnull BeanType introspect(@Nonnull Type type) throws BeanException {
        try {
            BeanTypeBack.MetaBuilder builder = new BeanTypeBack.MetaBuilder(type);
            for (Step step : steps()) {
                if (!step.introspect(builder)) {
                    break;
                }
            }
            return builder.build(this);
        } catch (Exception e) {
            throw new BeanException(type, e);
        }
    }

    /**
     * Returns all steps of this {@link BeanIntrospector}.
     *
     * @return all steps of this {@link BeanIntrospector}
     */
    @Nonnull
    List<@Nonnull Step> steps();

    /**
     * Returns this {@link BeanIntrospector} as a {@link Step}.
     *
     * @return this {@link BeanIntrospector} as a {@link Step}
     */
    @Nonnull
    Step asStep();

    /**
     * Step for {@link BeanIntrospector}, provides one step of the introspecting logic.
     *
     * @author sunqian
     */
    @ThreadSafe
    interface Step {

        /**
         * Introspects the given type and returns the introspected {@link BeanType} using its specified introspecting
         * logic.
         * <p>
         * The given {@link Context} instance provides the introspected type via {@link Context#objectType()}. The
         * introspected properties and annotation entries should be stored in {@link Context#propertyTypeInfoMap()} and
         * {@link Context#annotations()}. Subsequent steps can read the property info and annotation entries placed
         * by the previous step and then replace or reprocess it.
         * <p>
         * Returns {@code false} to prevent subsequent steps from introspecting further, or {@code true} to continue
         * introspecting.
         *
         * @param context the context for introspection
         * @return whether to continue introspecting further
         * @throws Exception for any error during introspection
         */
        boolean introspect(@Nonnull Context context) throws Exception;
    }

    /**
     * Context for introspecting the specified type.
     *
     * @author sunqian
     */
    interface Context {

        /**
         * Returns the type of the object to be introspected.
         *
         * @return the type of the object to be introspected
         */
        @Nonnull
        Type objectType();

        /**
         * Returns a mutable map for storing and reading property information.
         * <p>
         * Throughout the whole introspection process, the map stores and shares property information for all steps.
         * Each step can add, remove, or reprocess that info.
         *
         * @return a mutable map for storing and reading property information
         */
        @Nonnull
        Map<@Nonnull String, @Nonnull PropertyTypeInfo> propertyTypeInfoMap();

        /**
         * Returns a mutable list for storing and reading type annotation entries.
         * <p>
         * Throughout the whole introspection process, the list stores and shares type annotation entries for all
         * steps. Each step can add, remove, or reprocess those entries.
         *
         * @return a mutable list for storing and reading type annotation entries
         */
        @Nonnull
        List<@Nonnull AnnotationEntry<?>> annotations();
    }
}
