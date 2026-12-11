package internal.test.io.tester;

import space.sunqian.annotation.Nonnull;

/**
 * The data size, chunk sizes, offsets and capability flags a contract tester uses. Defaults are suitable for a full
 * run; a test may shrink them to keep the run fast or grow them to stress an implementation.
 * <p>
 * The capability flags describe the implementation under test: whether its {@code available()} or {@code ready()}
 * reports the exact remaining amount, whether it rejects operations after {@code close()}, and whether its
 * {@code reset()} throws before a mark.
 *
 * @author sunqian
 */
public final class TesterConfig {

    private int dataSize = 256;
    private int @Nonnull [] chunkSizes = {1, 2, 3, 7, 64};
    private int @Nonnull [] offsets = {1, 3, 7};
    private boolean exactAvailable;
    private boolean exactReady;
    private boolean closeable = true;
    private boolean resetWithoutMarkThrows = true;

    private TesterConfig() {
    }

    /**
     * Returns the default configuration.
     *
     * @return the default configuration
     */
    public static @Nonnull TesterConfig defaults() {
        return new TesterConfig();
    }

    /**
     * Sets the size of the random data each test operates on.
     *
     * @param dataSize the data size, must be {@code > 0}
     * @return this configuration itself
     * @throws IllegalArgumentException if {@code dataSize <= 0}
     */
    public @Nonnull TesterConfig dataSize(int dataSize) throws IllegalArgumentException {
        if (dataSize <= 0) {
            throw new IllegalArgumentException("dataSize must be positive");
        }
        this.dataSize = dataSize;
        return this;
    }

    /**
     * Sets the chunk sizes the tests read and write in.
     *
     * @param chunkSizes the chunk sizes, must not be empty and every size must be {@code > 0}
     * @return this configuration itself
     * @throws IllegalArgumentException if the given sizes are empty or contain a non-positive size
     */
    public @Nonnull TesterConfig chunkSizes(int @Nonnull [] chunkSizes) throws IllegalArgumentException {
        checkPositive(chunkSizes, "chunkSizes");
        this.chunkSizes = chunkSizes.clone();
        return this;
    }

    /**
     * Sets the offsets the tests start at.
     *
     * @param offsets the offsets, must not be empty and every offset must be {@code >= 0}
     * @return this configuration itself
     * @throws IllegalArgumentException if the given offsets are empty or contain a negative offset
     */
    public @Nonnull TesterConfig offsets(int @Nonnull [] offsets) throws IllegalArgumentException {
        if (offsets.length == 0) {
            throw new IllegalArgumentException("offsets must not be empty");
        }
        for (int offset : offsets) {
            if (offset < 0) {
                throw new IllegalArgumentException("offsets must not be negative");
            }
        }
        this.offsets = offsets.clone();
        return this;
    }

    /**
     * Sets whether {@link java.io.InputStream#available()} returns exactly the remaining bytes.
     *
     * @param exactAvailable whether available is exact
     * @return this configuration itself
     */
    public @Nonnull TesterConfig exactAvailable(boolean exactAvailable) {
        this.exactAvailable = exactAvailable;
        return this;
    }

    /**
     * Sets whether {@link java.io.Reader#ready()} is {@code true} exactly while data remains.
     *
     * @param exactReady whether ready is exact
     * @return this configuration itself
     */
    public @Nonnull TesterConfig exactReady(boolean exactReady) {
        this.exactReady = exactReady;
        return this;
    }

    /**
     * Sets whether operations after {@link java.io.Closeable#close()} throw {@link java.io.IOException}.
     *
     * @param closeable whether the implementation is closeable
     * @return this configuration itself
     */
    public @Nonnull TesterConfig closeable(boolean closeable) {
        this.closeable = closeable;
        return this;
    }

    /**
     * Sets whether {@link java.io.Reader#reset()} throws before a mark has been set.
     *
     * @param resetWithoutMarkThrows whether reset without mark throws
     * @return this configuration itself
     */
    public @Nonnull TesterConfig resetWithoutMarkThrows(boolean resetWithoutMarkThrows) {
        this.resetWithoutMarkThrows = resetWithoutMarkThrows;
        return this;
    }

    /**
     * Returns the size of the random data each test operates on.
     *
     * @return the data size
     */
    public int dataSize() {
        return dataSize;
    }

    /**
     * Returns the chunk sizes the tests read and write in.
     *
     * @return the chunk sizes
     */
    public int @Nonnull [] chunkSizes() {
        return chunkSizes.clone();
    }

    /**
     * Returns the offsets the tests start at.
     *
     * @return the offsets
     */
    public int @Nonnull [] offsets() {
        return offsets.clone();
    }

    /**
     * Returns whether {@link java.io.InputStream#available()} returns exactly the remaining bytes.
     *
     * @return whether available is exact
     */
    public boolean exactAvailable() {
        return exactAvailable;
    }

    /**
     * Returns whether {@link java.io.Reader#ready()} is {@code true} exactly while data remains.
     *
     * @return whether ready is exact
     */
    public boolean exactReady() {
        return exactReady;
    }

    /**
     * Returns whether operations after {@link java.io.Closeable#close()} throw {@link java.io.IOException}.
     *
     * @return whether the implementation is closeable
     */
    public boolean closeable() {
        return closeable;
    }

    /**
     * Returns whether {@link java.io.Reader#reset()} throws before a mark has been set.
     *
     * @return whether reset without mark throws
     */
    public boolean resetWithoutMarkThrows() {
        return resetWithoutMarkThrows;
    }

    private static void checkPositive(int @Nonnull [] values, @Nonnull String name) {
        if (values.length == 0) {
            throw new IllegalArgumentException(name + " must not be empty");
        }
        for (int value : values) {
            if (value <= 0) {
                throw new IllegalArgumentException(name + " must be positive");
            }
        }
    }
}
