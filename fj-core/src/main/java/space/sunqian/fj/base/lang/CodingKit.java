package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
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
     * is a {@link Collection}, adds the value to it and returns the target; otherwise returns a new list holding both.
     *
     * @param old   the target value or collection
     * @param added the value to add
     * @return the composed value
     */
    public static Object ifAdd(@Nullable Object old, @Nullable Object added) {
        if (old == null) {
            return added;
        }
        if (added == null) {
            return old;
        }
        if (old instanceof Collection) {
            Collection<Object> oldList = Fj.as(old);
            oldList.add(added);
            return old;
        }
        List<Object> list = new ArrayList<>(2);
        list.add(old);
        list.add(added);
        return list;
    }

    /**
     * Applies the given merger to the given value viewed as a collection.
     * <p>
     * If the value is {@code null}, the merger receives an empty collection; if the value is a {@link Collection}, it
     * receives the collection itself; otherwise it receives a singleton collection holding the value.
     *
     * @param objOrColl the value or collection
     * @param merger    the function producing the result
     * @param <T>       the component type of the collection
     * @return the result of the merger
     */
    public static <T> T ifMerge(@Nullable Object objOrColl, @Nonnull Function<Collection<T>, T> merger) {
        if (objOrColl == null) {
            return merger.apply(Collections.emptyList());
        }
        if (objOrColl instanceof Collection<?>) {
            Collection<T> collection = Fj.as(objOrColl);
            return merger.apply(collection);
        }
        return merger.apply(Collections.singletonList(Fj.as(objOrColl)));
    }

    private CodingKit() {
    }
}
