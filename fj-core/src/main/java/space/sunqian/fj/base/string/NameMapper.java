package space.sunqian.fj.base.string;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;

/**
 * Mapper for mapping name to another string.
 *
 * @author sunqian
 */
public interface NameMapper {

    /**
     * Returns a name mapper that keeps the name as it is, the logic is {@code name -> name}.
     *
     * @return a name mapper that keeps the name as it is
     */
    @CachedResult
    static @Nonnull NameMapper keep() {
        return NameMapperBack.KEEP;
    }

    /**
     * Creates a name mapper from the specified source formatter to the destination formatter. The formatters are
     * retained by the returned mapper and must not be modified afterwards.
     *
     * @param src the source formatter
     * @param dst the destination formatter
     * @return a name mapper from the specified source formatter to the destination formatter
     */
    static @Nonnull NameMapper between(
        @Nonnull @RetainedParam NameFormatter src, @Nonnull @RetainedParam NameFormatter dst
    ) {
        return NameMapperBack.between(src, dst);
    }

    /**
     * Maps the specified name to another string.
     *
     * @param name the specified name to be mapped
     * @return the mapped name
     * @throws NameFormatException if the source or destination formatter fails
     */
    @Nonnull
    String map(@Nonnull String name) throws NameFormatException;
}
