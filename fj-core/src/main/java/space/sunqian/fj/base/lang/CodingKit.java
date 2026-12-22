package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.OutParam;
import space.sunqian.fj.Fj;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * Utilities for composing a single value with a collection.
 *
 * @author sunqian
 */
public final class CodingKit {

    /**
     * Adds the given value to the given target when possible, and returns the result.
     * <p>
     * If the target is {@code null}, returns the value; if the value is {@code null}, returns the target; if the target
     * is an instance of {@link Collection}, adds the value to it and returns the target; otherwise returns a new list
     * holding both.
     *
     * @param target the target value or collection; when it is a collection, the value is added to it
     * @param value  the value to add
     * @return the composed value
     */
    public static @Nullable Object ifAdd(@Nullable @OutParam Object target, @Nullable Object value) {
        if (target == null) {
            return value;
        }
        if (value == null) {
            return target;
        }
        if (target instanceof Collection) {
            Collection<Object> targetCollection = Fj.as(target);
            targetCollection.add(value);
            return target;
        }
        List<Object> list = new ArrayList<>(2);
        list.add(target);
        list.add(value);
        return list;
    }

    /**
     * Applies the given merger to the given value viewed as a collection.
     * <p>
     * If the value is {@code null}, the merger receives an empty collection; if the value is an instance of
     * {@link Collection}, it receives the collection itself; otherwise it receives a singleton collection holding the
     * value.
     *
     * @param valueOrCollection the value or collection
     * @param merger            the function producing the result
     * @param <T>               the component type of the collection
     * @return the result of the merger
     */
    public static <T> T ifMerge(
        @Nullable Object valueOrCollection, @Nonnull Function<@Nonnull Collection<T>, T> merger
    ) {
        if (valueOrCollection == null) {
            return merger.apply(Collections.emptyList());
        }
        if (valueOrCollection instanceof Collection<?>) {
            Collection<T> collection = Fj.as(valueOrCollection);
            return merger.apply(collection);
        }
        return merger.apply(Collections.singletonList(Fj.as(valueOrCollection)));
    }

    private CodingKit() {
    }
}
