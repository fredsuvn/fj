package space.sunqian.fj.reflect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.FsLoader;

import java.lang.reflect.Type;

interface ArrayService {

    @Nonnull
    ArrayService INST = FsLoader.loadImplByJvm(ArrayService.class, 12);

    @Nullable
    Class<?> arrayClass(@Nonnull Type componentType);
}
