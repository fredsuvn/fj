package space.sunqian.fj.reflect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.FjLoader;

import java.lang.reflect.Type;

interface ReflectProvider {

    @Nonnull
    ReflectProvider INST = FjLoader.loadImpl(ReflectProvider.class, 12);

    @Nullable
    Class<?> arrayClass(@Nonnull Type componentType);
}
