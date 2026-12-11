package internal.test.io.tester;

import space.sunqian.annotation.Nonnull;

import java.util.Set;

/**
 * The parameters of one contract test run: the defaults, overridden by the {@link IOTester.Option} values the caller
 * passes to an entry point.
 *
 * @author sunqian
 */
final class Settings {

    /**
     * The option keys, each knowing how to apply its value.
     */
    enum Key {
        DATA_SIZE {
            @Override
            void apply(@Nonnull Settings settings, @Nonnull Object value) {
                settings.dataSize = (Integer) value;
            }
        },
        CHUNK_SIZES {
            @Override
            void apply(@Nonnull Settings settings, @Nonnull Object value) {
                settings.chunkSizes = ((int[]) value).clone();
            }
        },
        OFFSETS {
            @Override
            void apply(@Nonnull Settings settings, @Nonnull Object value) {
                settings.offsets = ((int[]) value).clone();
            }
        },
        EXACT_AVAILABLE {
            @Override
            void apply(@Nonnull Settings settings, @Nonnull Object value) {
                settings.exactAvailable = (Boolean) value;
            }
        },
        EXACT_READY {
            @Override
            void apply(@Nonnull Settings settings, @Nonnull Object value) {
                settings.exactReady = (Boolean) value;
            }
        },
        CLOSEABLE {
            @Override
            void apply(@Nonnull Settings settings, @Nonnull Object value) {
                settings.closeable = (Boolean) value;
            }
        },
        RESET_WITHOUT_MARK_THROWS {
            @Override
            void apply(@Nonnull Settings settings, @Nonnull Object value) {
                settings.resetWithoutMarkThrows = (Boolean) value;
            }
        },
        NEGATIVE_SKIP_THROWS {
            @Override
            void apply(@Nonnull Settings settings, @Nonnull Object value) {
                settings.negativeSkipThrows = (Boolean) value;
            }
        },
        NULL_STRING_WRITE_THROWS {
            @Override
            void apply(@Nonnull Settings settings, @Nonnull Object value) {
                settings.nullStringWriteThrows = (Boolean) value;
            }
        };

        abstract void apply(@Nonnull Settings settings, @Nonnull Object value);
    }

    private int dataSize = 256;
    private int @Nonnull [] chunkSizes = {1, 2, 3, 7, 64};
    private int @Nonnull [] offsets = {1, 3, 7};
    private boolean exactAvailable;
    private boolean exactReady;
    private boolean closeable = true;
    private boolean resetWithoutMarkThrows = true;
    private boolean negativeSkipThrows;
    private boolean nullStringWriteThrows;

    private Settings() {
    }

    /**
     * Resolves the options into one resolved parameter set.
     *
     * @param options the options the caller passed
     * @param allowed the keys the entry point accepts
     * @param subject the entry point name for the error message
     * @return the resolved parameters
     * @throws IllegalArgumentException if an option is not applicable to the entry point
     * @throws NullPointerException     if an option is {@code null}
     */
    static @Nonnull Settings resolve(
        @Nonnull IOTester.Option @Nonnull [] options, @Nonnull Set<Key> allowed, @Nonnull String subject
    ) throws IllegalArgumentException, NullPointerException {
        Settings settings = new Settings();
        for (IOTester.Option option : options) {
            if (option == null) {
                throw new NullPointerException("options must not contain null");
            }
            Key key = option.key();
            if (!allowed.contains(key)) {
                throw new IllegalArgumentException(key + " is not applicable to " + subject);
            }
            key.apply(settings, option.value());
        }
        return settings;
    }

    int dataSize() {
        return dataSize;
    }

    int @Nonnull [] chunkSizes() {
        return chunkSizes;
    }

    int @Nonnull [] offsets() {
        return offsets;
    }

    boolean exactAvailable() {
        return exactAvailable;
    }

    boolean exactReady() {
        return exactReady;
    }

    boolean closeable() {
        return closeable;
    }

    boolean resetWithoutMarkThrows() {
        return resetWithoutMarkThrows;
    }

    boolean negativeSkipThrows() {
        return negativeSkipThrows;
    }

    boolean nullStringWriteThrows() {
        return nullStringWriteThrows;
    }
}
