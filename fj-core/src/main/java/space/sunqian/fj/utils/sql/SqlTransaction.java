package space.sunqian.fj.utils.sql;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.io.RuntimeCloseable;

import java.sql.Connection;

/**
 * Represents the SQL transaction for a series of SQL operations.
 * <p>
 * A {@link SqlTransaction} binds a {@link Connection} until {@link #close()} is called, and the connection's
 * auto-commit mode is disabled when this transaction is created. The connection returned by {@link #connection()} is
 * the underlying connection where this transaction is based, so any operation performed on it directly affects this
 * transaction.
 *
 * @author sunqian
 */
public interface SqlTransaction extends RuntimeCloseable {

    /**
     * Returns the underlying {@link Connection} that this {@link SqlTransaction} binds and is based on. Any operation
     * performed on it directly affects this transaction. Closing it closes the connection itself, which is different
     * from the {@link #close()}.
     *
     * @return the {@link Connection} that this {@link SqlTransaction} binds
     */
    @Nonnull
    Connection connection();

    /**
     * Returns the {@link SqlCaller} which creates this {@link SqlTransaction}.
     *
     * @return the {@link SqlCaller} which creates this {@link SqlTransaction}
     */
    @Nonnull
    SqlCaller sqlCaller();

    /**
     * Creates a new {@link SqlStatement} with the given SQL statement.
     * <p>
     * The returned statement is bound to this transaction and becomes invalid after {@link #close()}.
     *
     * @param sql the given SQL statement
     * @return a new {@link SqlStatement} with the given SQL statement
     * @throws SqlRuntimeException if any error occurs
     */
    @Nonnull
    SqlStatement newStatement(@Nonnull String sql) throws SqlRuntimeException;

    /**
     * Commits all operations performed so far in this transaction. This transaction remains open and can be used for
     * further operations.
     *
     * @throws SqlRuntimeException if any error occurs
     */
    void commit() throws SqlRuntimeException;

    /**
     * Rolls back all operations performed so far in this transaction. This transaction remains open and can be used for
     * further operations.
     *
     * @throws SqlRuntimeException if any error occurs
     */
    void rollback() throws SqlRuntimeException;

    /**
     * Closes this transaction, unbinding and releasing the {@link Connection} that it binds. All uncommitted operations
     * are rolled back.
     * <p>
     * If this transaction has been closed, then this method will not have any effect.
     *
     * @throws SqlRuntimeException if any error occurs
     */
    void close() throws SqlRuntimeException;

    /**
     * Returns whether this transaction has been closed by {@link #close()}. This method does not reflect a connection
     * closed directly via {@link #connection()}.
     *
     * @return {@code true} if this transaction has been closed, {@code false} otherwise
     */
    boolean isClosed();
}
