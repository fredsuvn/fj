package space.sunqian.fj.base.random;

import space.sunqian.annotation.Nonnull;

import java.util.Random;

enum RandomProviderImpl implements RandomProvider {
    INST;

    @Override
    public int nextInt(@Nonnull Random random, int startInclusive, int endExclusive) {
        return random.ints(startInclusive, endExclusive).iterator().nextInt();
    }

    @Override
    public long nextLong(@Nonnull Random random, long startInclusive, long endExclusive) {
        return random.longs(startInclusive, endExclusive).iterator().nextLong();
    }
}
