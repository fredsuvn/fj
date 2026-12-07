package internal.test.io;

import java.io.IOException;

/**
 * Specifies the behavior of the next read operation.
 *
 * @author sunqian
 */
public enum ReadOp {

    /**
     * Represents the normal read behavior, typically means directly using the methods of the wrapped read source.
     */
    READ_NORMAL,

    /**
     * Represents the behavior: reads 0-byte.
     */
    READ_ZERO,

    /**
     * Represents the behavior: reaches the end of the read source.
     */
    REACH_END,

    /**
     * Represents the behavior: throws an {@link IOException} for all I/O operations.
     */
    THROW,
    ;
}
