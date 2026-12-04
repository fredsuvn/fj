package space.sunqian.fs.utils.sql;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fs.io.RuntimeCloseable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * This interface represents the execution result of a SQL statement. It is the base interface for
 * {@link SqlQueryResult}, {@link SqlUpdateResult} and {@link SqlInsertResult0}.
 *
 * @author sunqian
 */
public interface SqlExecutionResult extends RuntimeCloseable {

    /**
     * Returns the underlying {@link Statement} bound to this SQL execution result. Any modification on this execution
     * result will be reflected in the underlying {@link Statement}, and vice versa.
     *
     * @return the underlying {@link Statement} bound to this SQL execution result
     * @throws SqlRuntimeException if any error occurs
     */
    @Nonnull
    Statement statement() throws SqlRuntimeException;

    /**
     * Returns the underlying {@link PreparedStatement} bound to this SQL execution result. Any modification on this
     * execution result will be reflected in the underlying {@link PreparedStatement}, and vice versa.
     *
     * @return the underlying {@link PreparedStatement} bound to this SQL execution result
     * @throws SqlRuntimeException if the bound underlying statement is not a {@link PreparedStatement}, or any error
     *                             occurs
     */
    default @Nonnull PreparedStatement preparedStatement() throws SqlRuntimeException {
        Statement statement = statement();
        if (statement instanceof PreparedStatement) {
            return (PreparedStatement) statement;
        }
        throw new SqlRuntimeException("The bound underlying statement is not a prepared statement.");
    }

    /**
     * Closes and releases resources bound to this SQL execution result, such as the underlying {@link ResultSet}. The
     * underlying {@link Statement}/{@link PreparedStatement} and {@link Connection} will not be closed.
     *
     * @throws SqlRuntimeException if any error occurs
     */
    void close() throws SqlRuntimeException;
}
