package space.sunqian.fj.base.random;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.OutParam;

import java.util.Random;

enum RandomProviderImplByJ17 implements RandomProvider {
    INST;

    @Override
    public int nextInt(@Nonnull @OutParam Random random, int startInclusive, int endExclusive) {
        return random.nextInt(startInclusive, endExclusive);
    }

    @Override
    public long nextLong(@Nonnull @OutParam Random random, long startInclusive, long endExclusive) {
        return random.nextLong(startInclusive, endExclusive);
    }
}
