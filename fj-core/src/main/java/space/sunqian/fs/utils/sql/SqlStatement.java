package space.sunqian.fs.utils.sql;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fs.Fs;
import space.sunqian.fs.io.RuntimeCloseable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;

/**
 * This interface is used to wrap the raw SQL statement string. It can be executed multiple times, until it is closed.
 *
 * @author sunqian
 */
public interface SqlStatement extends RuntimeCloseable {

    /**
     * Returns the raw SQL string of this SQL statement to be executed. The SQL parameters will be replaced with
     * question marks.
     *
     * @return the raw SQL string of this SQL statement to be executed
     */
    @Nonnull
    String toString();

    /**
     * Sets the parameters to be bound to this SQL statement for execution, and the old parameters will be cleared. This
     * method can be called multiple times, until this SQL statement is closed.
     *
     * @param parameters the parameters to be bound to this SQL statement for execution
     * @return this SQL statement
     * @throws SqlRuntimeException if this SQL statement is closed, or is not a prepared statement, or any other error
     *                             occurs
     */
    default @Nonnull SqlStatement setParameters(
        Object @Nonnull ... parameters
    ) throws SqlRuntimeException {
        return setParameters(Arrays.asList(parameters));
    }

    /**
     * Sets the parameters to be bound to this SQL statement for execution, and the old parameters will be cleared. This
     * method can be called multiple times, until this SQL statement is closed.
     *
     * @param parameters the parameters to be bound to this SQL statement for execution
     * @return this SQL statement
     * @throws SqlRuntimeException if this SQL statement is closed, or is not a prepared statement, or any other error
     *                             occurs
     */
    default @Nonnull SqlStatement setParameters(
        @Nonnull List<?> parameters
    ) throws SqlRuntimeException {
        try {
            @SuppressWarnings("resource")
            PreparedStatement preparedStatement = preparedStatement();
            preparedStatement.clearParameters();
            int i = 1;
            for (Object parameter : parameters) {
                preparedStatement.setObject(i++, parameter);
            }
            return this;
        } catch (Exception e) {
            throw new SqlRuntimeException(e);
        }
    }

    /**
     * Sets the batch parameters to be bound to this SQL statement for execution, and the old batch parameters will be
     * cleared. This method can be called multiple times, until this SQL statement is closed.
     *
     * @param batchParameters the batch parameters to be bound to this SQL statement for execution
     * @return this SQL statement
     * @throws SqlRuntimeException if this SQL statement is closed, or is not a prepared statement, or any other error
     */
    default @Nonnull SqlStatement setBatchParameters(
        @Nonnull List<@Nonnull List<?>> batchParameters
    ) throws SqlRuntimeException {
        try {
            @SuppressWarnings("resource")
            PreparedStatement preparedStatement = preparedStatement();
            preparedStatement.clearBatch();
            for (List<?> parameters : batchParameters) {
                int i = 1;
                for (Object parameter : parameters) {
                    preparedStatement.setObject(i++, parameter);
                }
                preparedStatement.addBatch();
            }
            return this;
        } catch (Exception e) {
            throw new SqlRuntimeException(e);
        }
    }

    /**
     * Returns the underlying {@link Statement} bound to this SQL statement. Any operation on the statement will be
     * reflected in the underlying {@link Statement}, and vice versa.
     *
     * @return the underlying {@link Statement} bound to this SQL statement
     * @throws SqlRuntimeException if any error occurs
     */
    @Nonnull
    Statement rawStatement() throws SqlRuntimeException;

    /**
     * Returns the underlying {@link PreparedStatement} bound to this SQL statement. Any operation on the statement will
     * be reflected in the underlying {@link PreparedStatement}, and vice versa.
     *
     * @return the underlying {@link PreparedStatement} bound to this SQL statement
     * @throws SqlRuntimeException if the bound underlying statement is not a {@link PreparedStatement}
     */
    default @Nonnull PreparedStatement preparedStatement() throws SqlRuntimeException {
        Statement statement = rawStatement();
        if (statement instanceof PreparedStatement) {
            return (PreparedStatement) statement;
        }
        throw new SqlRuntimeException("The bound underlying statement is not a prepared statement.");
    }

    /**
     * Closes and releases this SQL statement and the underlying {@link Statement}/{@link PreparedStatement}. The
     * underlying {@link Connection} will not be closed.
     *
     * @throws SqlRuntimeException if any error occurs
     */
    @Override
    default void close() throws SqlRuntimeException {
        Fs.uncheck(() -> rawStatement().close(), SqlRuntimeException::new);
    }

    /**
     * Returns whether this SQL statement is closed.
     *
     * @return true if this SQL statement is closed, false otherwise
     * @throws SqlRuntimeException if any error occurs
     */
    @SuppressWarnings("resource")
    default boolean isClosed() throws SqlRuntimeException {
        return Fs.uncheck(() -> rawStatement().isClosed(), SqlRuntimeException::new);
    }
}
