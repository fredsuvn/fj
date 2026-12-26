package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.cache.CacheFunction;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.object.bean.processors.AbstractBeanProcessor;
import space.sunqian.fj.object.bean.processors.CommonBeanProcessor;
import space.sunqian.fj.reflect.AnnotationEntry;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

/**
 * This interface is used to introspect a {@link Type} into a {@link BeanType}.
 * <p>
 * It uses a list of {@link Processor}s to execute the introspection operations in order, where each {@link Processor}
 * possesses its own specific introspection logic. A processor can return {@code false} to stop subsequent processors.
 * The default {@link BeanIntrospector} uses the processors listed in {@link #defaultIntrospector()}, ending with
 * {@link CommonBeanProcessor#getInstance()}.
 * <p>
 * There is a skeletal {@link Processor} implementation: {@link AbstractBeanProcessor}.
 * <p>
 * The processors and cache function supplied to an introspector must be safe for concurrent use.
 *
 * @author sunqian
 */
@ThreadSafe
public interface BeanIntrospector {

    /**
     * Returns the default {@link BeanIntrospector}. Here are the processors in the default {@link BeanIntrospector}:
     * <ul>
     *     <li>
     *         a {@code ProtobufMetaProcessor}, if a protobuf message class is available;
     *     </li>
     *     <li>
     *         a {@code CommonRecordProcessor}, if the current JVM version supports {@code record} classes
     *         ({@code >= 16});
     *     </li>
     *     <li>{@link CommonBeanProcessor#getInstance()};</li>
     * </ul>
     * <p>
     * Note the default {@link BeanIntrospector} is a singleton, and will cache the returned {@link BeanType}
     * instances by a {@link SimpleCache} registered in {@link Fj#registerGlobalCache(SimpleCache)}.
     *
     * @return the default {@link BeanIntrospector}
     * @see CommonBeanProcessor
     */
    static @Nonnull BeanIntrospector defaultIntrospector() {
        return BeanTypeBack.defaultIntrospector();
    }

    /**
     * Creates and returns a new {@link BeanIntrospector} with given cache function and processors.
     *
     * @param cacheFunction the cache function to cache the generated {@link BeanType} instances
     * @param processors    the given processors
     * @return a new {@link BeanIntrospector} with the given cache function and processors
     */
    static @Nonnull BeanIntrospector newIntrospector(
        @Nonnull CacheFunction<@Nonnull Type, @Nonnull BeanType> cacheFunction,
        @Nonnull Processor @Nonnull ... processors
    ) {
        return newIntrospector(cacheFunction, ArrayKit.list(processors));
    }

    /**
     * Creates and returns a new {@link BeanIntrospector} with given cache function and processors.
     *
     * @param cacheFunction the cache function to cache the generated {@link BeanType} instances
     * @param processors    the given processors
     * @return a new {@link BeanIntrospector} with the given cache function and processors
     */
    static @Nonnull BeanIntrospector newIntrospector(
        @Nonnull CacheFunction<@Nonnull Type, @Nonnull BeanType> cacheFunction,
        @Nonnull List<@Nonnull Processor> processors
    ) {
        return BeanTypeBack.newIntrospector(cacheFunction, processors);
    }

    /**
     * Introspects the given type and returns the introspected {@link BeanType}.
     *
     * @param type the given type
     * @return the introspected {@link BeanType}
     * @throws BeanException if any problem occurs
     * @implNote The default implementation of this method invokes
     * {@link Processor#process(BeanIntrospector.Context)} in the order of {@link #processors()} until one of the
     * processors returns {@code false}. The code is similar to:
     * <pre>{@code
     * for (Processor processor : processors()) {
     *     if (!processor.process(context)) {
     *         break;
     *     }
     * }
     * }</pre>
     */
    default @Nonnull BeanType introspect(@Nonnull Type type) throws BeanException {
        try {
            BeanTypeBack.MetaBuilder builder = new BeanTypeBack.MetaBuilder(type);
            for (Processor processor : processors()) {
                if (!processor.process(builder)) {
                    break;
                }
            }
            return builder.build(this);
        } catch (Exception e) {
            throw new BeanException(type, e);
        }
    }

    /**
     * Returns an immutable list of all processors of this {@link BeanIntrospector}.
     *
     * @return an immutable list of all processors of this {@link BeanIntrospector}
     */
    @Nonnull
    @Immutable
    List<@Nonnull Processor> processors();

    /**
     * Returns this {@link BeanIntrospector} as a {@link Processor}.
     *
     * @return this {@link BeanIntrospector} as a {@link Processor}
     */
    @Nonnull
    Processor asProcessor();

    /**
     * A processor of {@link BeanIntrospector} that provides one part of the introspecting logic.
     *
     * @author sunqian
     */
    @ThreadSafe
    interface Processor {

        /**
         * Processes the given type using its specific introspection logic and writes the resulting metadata into the
         * given context.
         * <p>
         * The given {@link Context} instance provides the type via {@link Context#objectType()}. The properties and
         * annotation entries should be stored in {@link Context#propertyTypeInfoMap()} and
         * {@link Context#annotations()}. Subsequent processors can read the property info and annotation entries placed
         * by the previous processor and then replace or reprocess them.
         * <p>
         * Returns {@code false} to prevent subsequent processors from processing further, or {@code true} to continue
         * processing.
         *
         * @param context the context for processing
         * @return whether to continue processing further
         * @throws Exception for any error during processing
         */
        boolean process(@Nonnull Context context) throws Exception;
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
         * Throughout the whole introspection process, the map stores and shares property information for all
         * processors. Each processor can add, remove, or reprocess that info.
         *
         * @return a mutable map for storing and reading property information
         */
        @Nonnull
        Map<@Nonnull String, @Nonnull PropertyTypeInfo> propertyTypeInfoMap();

        /**
         * Returns a mutable list for storing and reading type annotation entries.
         * <p>
         * Throughout the whole introspection process, the list stores and shares type annotation entries for all
         * processors. Each processor can add, remove, or reprocess those entries.
         *
         * @return a mutable list for storing and reading type annotation entries
         */
        @Nonnull
        List<@Nonnull AnnotationEntry<?>> annotations();
    }
}
