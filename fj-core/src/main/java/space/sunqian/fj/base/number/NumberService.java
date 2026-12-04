package space.sunqian.fj.base.number;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.FjLoader;

public interface NumberService {

    @Nonnull
    NumberService INST = FjLoader.loadImplByJvm(NumberService.class, 9);

    @Nonnull
    Number toNumber(@Nonnull CharSequence cs) throws NumberException;

    @Nonnull
    Number toNumber(@Nonnull CharSequence cs, int start, int end) throws NumberException;
}
