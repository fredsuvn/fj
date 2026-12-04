package space.sunqian.fj.reflect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.FjLoader;

import java.lang.reflect.Type;

interface ArrayService {

    @Nonnull
    ArrayService INST = FjLoader.loadImplByJvm(ArrayService.class, 12);

    @Nullable
    Class<?> arrayClass(@Nonnull Type componentType);
}
