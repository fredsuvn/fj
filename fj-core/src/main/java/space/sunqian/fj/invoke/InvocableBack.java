package space.sunqian.fj.invoke;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.lang.Tuple2;
import space.sunqian.fj.cache.SimpleCache;

import java.util.function.Function;

final class InvocableBack {

    @CachedResult
    static @Nonnull Invocable getInvocable(
        @Nonnull Tuple2<Object, Object> key,
        @Nonnull Function<@Nonnull Tuple2<Object, Object>, @Nonnull Invocable> function
    ) {
        return Cache.get(key, function);
    }

    static @Nullable Object @Nonnull [] toInstanceArgs(
        @Nullable Object inst, @Nullable Object @Nonnull ... args
    ) {
        Object[] instanceArgs = new Object[args.length + 1];
        instanceArgs[0] = inst;
        System.arraycopy(args, 0, instanceArgs, 1, args.length);
        return instanceArgs;
    }

    enum ReturnNull implements Invocable {

        INST;

        @Override
        public Object invokeDirectly(@Nullable Object inst, @Nullable Object @Nonnull ... args) {
            return null;
        }
    }

    private static final class Cache {

        private static final @Nonnull SimpleCache<@Nonnull Tuple2<Object, Object>, @Nonnull Invocable> CACHE =
            SimpleCache.ofSoft();

        static {
            Fj.registerGlobalCache(CACHE);
        }

        @CachedResult
        private static @Nonnull Invocable get(
            @Nonnull Tuple2<Object, Object> key,
            @Nonnull Function<@Nonnull Tuple2<Object, Object>, @Nonnull Invocable> function
        ) {
            return CACHE.get(key, function);
        }

        private Cache() {
        }
    }

    private InvocableBack() {
    }
}
