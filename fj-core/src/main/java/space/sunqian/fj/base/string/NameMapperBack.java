package space.sunqian.fj.base.string;

import space.sunqian.annotation.Nonnull;

final class NameMapperBack {

    static final @Nonnull NameMapper KEEP = name -> name;

    static @Nonnull NameMapper between(@Nonnull NameFormatter src, @Nonnull NameFormatter dst) {
        return name -> src.format(name, dst);
    }

    private NameMapperBack() {
    }
}
