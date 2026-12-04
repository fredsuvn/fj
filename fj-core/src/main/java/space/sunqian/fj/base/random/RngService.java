package space.sunqian.fj.base.random;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.FjLoader;

import java.util.Random;

interface RngService {

    @Nonnull
    RngService INST = FjLoader.loadImplByJvm(RngService.class, 17);

    @Nonnull
    Rng random(@Nonnull Random random);

    @Nonnull
    Rng threadLocalRandom();
}
