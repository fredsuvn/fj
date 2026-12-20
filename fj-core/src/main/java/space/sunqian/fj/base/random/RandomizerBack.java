package space.sunqian.fj.base.random;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.OutParam;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.base.CheckKit;
import space.sunqian.fj.base.bytes.BytesKit;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

final class RandomizerBack {

    static @Nonnull Randomizer of() {
        return of(new Random());
    }

    static @Nonnull Randomizer of(long seed) {
        return of(new Random(seed));
    }

    static @Nonnull Randomizer of(@Nonnull @RetainedParam Random random) {
        return new RandomizerImpl(random);
    }

    @CachedResult
    static @Nonnull Randomizer threadLocal() {
        return ThreadLocalRandomizer.INST;
    }

    static @Nonnull Randomizer secure() {
        return of(new SecureRandom());
    }

    static @Nonnull Randomizer secure(@Nonnull String algorithm) throws UnsupportedOperationException {
        try {
            return of(SecureRandom.getInstance(algorithm));
        } catch (NoSuchAlgorithmException e) {
            throw new UnsupportedOperationException(e);
        }
    }

    static <T> @Nonnull Randomizer.PickerBuilder<T> newPickerBuilder(
        @Nonnull @RetainedParam Randomizer randomizer
    ) {
        return new PickerBuilderImpl<>(randomizer);
    }

    static void reset(@Nonnull @OutParam Random random, long seed) {
        random.setSeed(seed);
    }

    static void reset(@Nonnull @OutParam Random random, byte @Nonnull [] seed) {
        if (random instanceof SecureRandom) {
            ((SecureRandom) random).setSeed(seed);
        } else {
            random.setSeed(BytesKit.bytesToLong(seed));
        }
    }

    private static void checkIntRange(int startInclusive, int endExclusive) {
        CheckKit.checkArgument(startInclusive <= endExclusive, "startInclusive > endExclusive");
    }

    private static void checkLongRange(long startInclusive, long endExclusive) {
        CheckKit.checkArgument(startInclusive <= endExclusive, "startInclusive > endExclusive");
    }

    private static void checkFloatRange(float startInclusive, float endExclusive) {
        CheckKit.checkArgument(
            startInclusive <= endExclusive && Float.isFinite(startInclusive) && Float.isFinite(endExclusive),
            "bounds must be finite and startInclusive <= endExclusive"
        );
    }

    private static void checkDoubleRange(double startInclusive, double endExclusive) {
        CheckKit.checkArgument(
            startInclusive <= endExclusive && Double.isFinite(startInclusive) && Double.isFinite(endExclusive),
            "bounds must be finite and startInclusive <= endExclusive"
        );
    }

    private static abstract class AbstractRandomizer implements Randomizer {

        /**
         * Returns the underlying random source.
         *
         * @return the underlying random source
         */
        protected abstract @Nonnull Random random();

        @Override
        public int nextInt() {
            return random().nextInt();
        }

        @Override
        public int nextInt(int startInclusive, int endExclusive) throws IllegalArgumentException {
            checkIntRange(startInclusive, endExclusive);
            if (startInclusive == endExclusive) {
                return startInclusive;
            }
            return RandomProvider.INST.nextInt(random(), startInclusive, endExclusive);
        }

        @Override
        public long nextLong() {
            return random().nextLong();
        }

        @Override
        public long nextLong(long startInclusive, long endExclusive) throws IllegalArgumentException {
            checkLongRange(startInclusive, endExclusive);
            if (startInclusive == endExclusive) {
                return startInclusive;
            }
            return RandomProvider.INST.nextLong(random(), startInclusive, endExclusive);
        }

        @Override
        public float nextFloat() {
            return random().nextFloat();
        }

        @Override
        public float nextFloat(float startInclusive, float endExclusive) throws IllegalArgumentException {
            checkFloatRange(startInclusive, endExclusive);
            if (startInclusive == endExclusive) {
                return startInclusive;
            }
            double ratio = nextFloat();
            float value = (float) ((1.0 - ratio) * startInclusive + ratio * endExclusive);
            if (value >= endExclusive) {
                return Math.nextDown(endExclusive);
            }
            if (value < startInclusive) {
                return startInclusive;
            }
            return value;
        }

        @Override
        public double nextDouble() {
            return random().nextDouble();
        }

        @Override
        public double nextDouble(double startInclusive, double endExclusive) throws IllegalArgumentException {
            checkDoubleRange(startInclusive, endExclusive);
            if (startInclusive == endExclusive) {
                return startInclusive;
            }
            double ratio = nextDouble();
            double value = (1.0 - ratio) * startInclusive + ratio * endExclusive;
            if (value >= endExclusive) {
                return Math.nextDown(endExclusive);
            }
            if (value < startInclusive) {
                return startInclusive;
            }
            return value;
        }

        @Override
        public @Nonnull IntSupplier intSupplier(
            int startInclusive, int endExclusive
        ) throws IllegalArgumentException {
            checkIntRange(startInclusive, endExclusive);
            if (startInclusive == endExclusive) {
                return () -> startInclusive;
            }
            return () -> nextInt(startInclusive, endExclusive);
        }

        @Override
        public @Nonnull LongSupplier longSupplier(
            long startInclusive, long endExclusive
        ) throws IllegalArgumentException {
            checkLongRange(startInclusive, endExclusive);
            if (startInclusive == endExclusive) {
                return () -> startInclusive;
            }
            return () -> nextLong(startInclusive, endExclusive);
        }

        @Override
        public @Nonnull DoubleSupplier doubleSupplier(
            double startInclusive, double endExclusive
        ) throws IllegalArgumentException {
            checkDoubleRange(startInclusive, endExclusive);
            if (startInclusive == endExclusive) {
                return () -> startInclusive;
            }
            return () -> nextDouble(startInclusive, endExclusive);
        }

        @Override
        public void nextBytes(byte @Nonnull @OutParam [] bytes, int off, int len) throws IndexOutOfBoundsException {
            CheckKit.checkOffLen(off, len, bytes.length);
            if (off == 0 && len == bytes.length) {
                random().nextBytes(bytes);
                return;
            }
            Randomizer.super.nextBytes(bytes, off, len);
        }
    }

    private static class RandomizerImpl extends AbstractRandomizer {

        private final @Nonnull Random random;

        private RandomizerImpl(@Nonnull @RetainedParam Random random) {
            this.random = random;
        }

        @Override
        protected @Nonnull Random random() {
            return random;
        }

        @Override
        public void reset(long seed) {
            RandomizerBack.reset(random, seed);
        }

        @Override
        public void reset(byte @Nonnull [] seed) {
            RandomizerBack.reset(random, seed);
        }
    }

    private static final class ThreadLocalRandomizer extends AbstractRandomizer {

        private static final @Nonnull ThreadLocalRandomizer INST = new ThreadLocalRandomizer();

        private ThreadLocalRandomizer() {
        }

        @Override
        protected @Nonnull ThreadLocalRandom random() {
            return ThreadLocalRandom.current();
        }

        @Override
        public void reset() {
        }

        @Override
        public void reset(long seed) {
        }

        @Override
        public void reset(byte @Nonnull [] seed) {
        }

        @Override
        public int nextInt(int startInclusive, int endExclusive) throws IllegalArgumentException {
            checkIntRange(startInclusive, endExclusive);
            if (startInclusive == endExclusive) {
                return startInclusive;
            }
            return random().nextInt(startInclusive, endExclusive);
        }

        @Override
        public long nextLong(long startInclusive, long endExclusive) throws IllegalArgumentException {
            checkLongRange(startInclusive, endExclusive);
            if (startInclusive == endExclusive) {
                return startInclusive;
            }
            return random().nextLong(startInclusive, endExclusive);
        }
    }

    private static final class PickerBuilderImpl<T> implements Randomizer.PickerBuilder<T> {

        private final @Nonnull Randomizer randomizer;
        private final @Nonnull List<@Nonnull Weight<T>> weights = new ArrayList<>();

        private PickerBuilderImpl(@Nonnull @RetainedParam Randomizer randomizer) {
            this.randomizer = randomizer;
        }

        @Override
        public @Nonnull Randomizer.PickerBuilder<T> weight(
            long weight, @RetainedParam T obj
        ) throws IllegalArgumentException {
            return weight(weight, () -> obj);
        }

        @Override
        public @Nonnull Randomizer.PickerBuilder<T> weight(
            long weight, @Nonnull @RetainedParam Supplier<? extends T> supplier
        ) throws IllegalArgumentException {
            CheckKit.checkArgument(weight >= 0, "weight must be non-negative");
            weights.add(new Weight<>(weight, supplier));
            return this;
        }

        @Override
        public @Nonnull Supplier<T> build() throws IllegalArgumentException, ArithmeticException {
            return new PickerImpl<>(randomizer, weights);
        }
    }

    private static final class PickerImpl<T> implements Supplier<T> {

        private final @Nonnull Randomizer randomizer;
        private final @Nonnull List<@Nonnull WeightNode<T>> nodes;
        private final long totalWeight;

        private PickerImpl(
            @Nonnull @RetainedParam Randomizer randomizer, @Nonnull List<@Nonnull Weight<T>> weights
        ) {
            this.randomizer = randomizer;
            List<WeightNode<T>> nodes = new ArrayList<>(weights.size());
            long total = 0;
            for (Weight<T> weight : weights) {
                total = Math.addExact(total, weight.weight);
                nodes.add(new WeightNode<>(weight.supplier, total));
            }
            CheckKit.checkArgument(total > 0, "total weight must be positive");
            this.nodes = nodes;
            this.totalWeight = total;
        }

        @Override
        public T get() {
            long score = Math.floorMod(randomizer.nextLong(), totalWeight);
            return nodeOf(score).supplier.get();
        }

        private @Nonnull WeightNode<T> nodeOf(long score) {
            int left = 0;
            int right = nodes.size() - 1;
            while (left < right) {
                int mid = (left + right) >>> 1;
                if (score < nodes.get(mid).to) {
                    right = mid;
                } else {
                    left = mid + 1;
                }
            }
            return nodes.get(left);
        }
    }

    private static final class Weight<T> {

        private final long weight;
        private final @Nonnull Supplier<? extends T> supplier;

        private Weight(long weight, @Nonnull @RetainedParam Supplier<? extends T> supplier) {
            this.weight = weight;
            this.supplier = supplier;
        }
    }

    private static final class WeightNode<T> {

        private final @Nonnull Supplier<? extends T> supplier;
        private final long to;

        private WeightNode(@Nonnull @RetainedParam Supplier<? extends T> supplier, long to) {
            this.supplier = supplier;
            this.to = to;
        }
    }

    private RandomizerBack() {
    }
}
