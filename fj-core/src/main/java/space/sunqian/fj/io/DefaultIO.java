package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.ThreadSafe;

/**
 * The shared default implementation of {@link ByteIO} and {@link CharIO}.
 */
@ThreadSafe
final class DefaultIO implements ByteIO, CharIO {

    static final int DEFAULT_BUFFER_SIZE = 1024 * 8;

    static final @Nonnull DefaultIO DEFAULT = new DefaultIO(DEFAULT_BUFFER_SIZE);

    private final int bufferSize;

    private DefaultIO(int bufferSize) {
        this.bufferSize = bufferSize;
    }

    @Override
    public int bufferSize() {
        return bufferSize;
    }
}
