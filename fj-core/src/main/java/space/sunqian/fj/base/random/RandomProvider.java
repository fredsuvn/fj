package space.sunqian.fj.base.random;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.OutParam;
import space.sunqian.fj.base.FjLoader;

import java.util.Random;

/**
 * Provides bounded integer and long generation whose implementation differs between JDK versions. The caller checks the
 * range and the equal-bounds case before calling these methods.
 */
interface RandomProvider {

    @Nonnull
    RandomProvider INST = FjLoader.loadImpl(RandomProvider.class, 17);

    int nextInt(@Nonnull @OutParam Random random, int startInclusive, int endExclusive);

    long nextLong(@Nonnull @OutParam Random random, long startInclusive, long endExclusive);
}
