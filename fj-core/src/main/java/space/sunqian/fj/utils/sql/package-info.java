/**
 * This package provides JDBC and SQL utilities for database operations, for example:
 * <pre>{@code
 * // Quickly create a connection pool to get a connection:
 * SimpleSqlConnectionPool pool = SimpleSqlConnectionPool.newBuilder()
 *     .driverClassName(className)
 *     .url(url)
 *     .username(username)
 *     .password(password)
 *     .build();
 * Connection connection = pool.get();
 * // Using SqlBuilder for fluent SQL construction:
 * List<User> users = SqlBuilder.newBuilder()
 *     .append("SELECT * FROM `users` WHERE 1=1")
 *     .appendIf(searchEnabled, " AND name LIKE ", "%" + searchTerm + "%")
 *     .append(" ORDER BY created_at DESC")
 *     .build()
 *     .query(User.class, connection)
 *     .list();
 * // Release (but not actually close) the connection pool:
 * connection.close();
 * // Close the connection pool, all connections in the pool will be closed:
 * pool.close();
 * }</pre>
 * Core interfaces:
 * <ul>
 *     <li>{@link SimpleSqlConnectionPool}</li>
 *     <li>{@link ConnectionWrapper}</li>
 *     <li>{@link SqlBuilder}</li>
 *     <li>{@link PreparedSql}</li>
 *     <li>{@link PreparedBatchSql}</li>
 *     <li>{@link SqlQuery}</li>
 *     <li>{@link SqlInsertResult0}</li>
 *     <li>{@link SqlUpdateResult}</li>
 *     <li>{@link SqlExecutionResult}</li>
 *     <li>{@link SqlBatch}</li>
 * </ul>
 * Utility classes:
 * <ul>
 *     <li>{@link SqlKit}</li>
 * </ul>
 * Runtime exceptions for SQL operations:
 * <ul>
 *     <li>{@link SqlRuntimeException}</li>
 * </ul>
 */
package space.sunqian.fj.utils.sql;

