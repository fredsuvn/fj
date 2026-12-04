package space.sunqian.fs.utils.sql;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fs.Fs;
import space.sunqian.fs.object.convert.ObjectConverter;
import space.sunqian.fs.object.meta.ObjectMetaIntrospector;
import space.sunqian.fs.reflect.TypeRef;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

/**
 * The result set of a SQL query, each instance holds an underlying SQL result set ({@link ResultSet}).
 *
 * @author sunqian
 */
public interface SqlQueryResult extends SqlExecutionResult {

    /**
     * Returns the underlying SQL result set of this {@link SqlQueryResult}. This method always returns the same
     * {@link ResultSet} instance for each interface instance.
     *
     * @return the underlying SQL result set
     * @throws SqlRuntimeException if any error occurs
     */
    @Nonnull
    ResultSet resultSet() throws SqlRuntimeException;

    /**
     * Returns the first row of the result set as an object of the specified type.
     * <p>
     * This method will use the preset default {@link ObjectMetaIntrospector} and {@link ObjectConverter} for
     * introspection and conversion.
     *
     * @param type the type of the object to be returned
     * @param <T>  the type of the object to be returned
     * @return the object of the specified type mapped from the first row of the result set
     * @throws SqlRuntimeException if the result set is empty or any error occurs
     */
    <T> T toObject(@Nonnull Class<T> type) throws SqlRuntimeException;

    /**
     * Returns the first row of the result set as an object of the specified type.
     * <p>
     * This method will use the preset default {@link ObjectMetaIntrospector} and {@link ObjectConverter} for
     * introspection and conversion.
     *
     * @param typeRef the type reference of the object to be returned
     * @param <T>     the type of the object to be returned
     * @return the object of the specified type mapped from the first row of the result set
     * @throws SqlRuntimeException if the result set is empty or any error occurs
     */
    <T> T toObject(@Nonnull TypeRef<T> typeRef) throws SqlRuntimeException;

    /**
     * Returns the result set as a list of objects of the specified type.
     *
     * @param type the type of the objects to be returned
     * @param <T>  the type of the objects to be returned
     * @return the list of objects of the specified type
     * @throws SqlRuntimeException if any error occurs
     */
    <T> @Nonnull List<T> toList(@Nonnull Class<T> type) throws SqlRuntimeException;

    /**
     * Returns the result set as a list of objects of the specified type.
     *
     * @param typeRef the type reference of the objects to be returned
     * @param <T>     the type of the objects to be returned
     * @return the list of objects of the specified type
     * @throws SqlRuntimeException if any error occurs
     */
    <T> @Nonnull List<T> toList(@Nonnull TypeRef<T> typeRef) throws SqlRuntimeException;

    @SuppressWarnings("resource")
    @Override
    default @Nonnull Statement statement() throws SqlRuntimeException {
        return Fs.uncheck(() -> resultSet().getStatement(), SqlRuntimeException::new);
    }

    @Override
    default void close() throws SqlRuntimeException {
        Fs.uncheck(() -> resultSet().close(), SqlRuntimeException::new);
    }
}
