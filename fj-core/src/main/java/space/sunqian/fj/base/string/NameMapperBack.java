package space.sunqian.fj.base.string;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;

final class NameMapperBack {

    static final @Nonnull NameMapper KEEP = name -> name;

    static @Nonnull NameMapper between(
        @Nonnull @RetainedParam NameFormatter src, @Nonnull @RetainedParam NameFormatter dst
    ) {
        return name -> src.format(name, dst);
    }

    private NameMapperBack() {
    }
}
