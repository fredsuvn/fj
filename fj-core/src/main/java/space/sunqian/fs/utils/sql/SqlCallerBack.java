// package space.sunqian.fs.utils.sql;
//
// import space.sunqian.annotation.Nonnull;
// import space.sunqian.annotation.Nullable;
// import space.sunqian.fs.Fs;
// import space.sunqian.fs.object.convert.ObjectConverter;
// import space.sunqian.fs.object.meta.ObjectMetaIntrospector;
// import space.sunqian.fs.object.meta.PropertyMeta;
// import space.sunqian.fs.reflect.TypeRef;
//
// import java.sql.Connection;
// import java.sql.PreparedStatement;
// import java.sql.ResultSet;
// import java.sql.Statement;
// import java.util.List;
//
// final class SqlCallerBack {
//
//     static @Nullable ColumnMeta toColumnMeta(@Nonnull PropertyMeta propertyMeta) {
//         String columnName = SqlKit.getAnnotatedColumnName(propertyMeta);
//         if (columnName == null) {
//             return null;
//         }
//         return new ColumnMeta(columnName, propertyMeta);
//     }
//
//     static @Nullable Condition toCondition(
//         @Nonnull PropertyMeta propertyMeta,
//         @Nonnull Object object,
//         boolean ignoreNulls
//     ) {
//         String columnName = SqlKit.getAnnotatedColumnName(propertyMeta);
//         if (columnName == null) {
//             return null;
//         }
//         Object value = propertyMeta.getValue(object);
//         if (ignoreNulls && value == null) {
//             return null;
//         }
//         return new Condition(columnName, propertyMeta, value);
//     }
//
//     @SuppressWarnings("ClassCanBeRecord")
//     static class ColumnMeta {
//
//         private final @Nonnull String columnName;
//         private final @Nonnull PropertyMeta propertyMeta;
//
//         ColumnMeta(@Nonnull String columnName, @Nonnull PropertyMeta propertyMeta) {
//             this.columnName = columnName;
//             this.propertyMeta = propertyMeta;
//         }
//
//         public @Nonnull String columnName() {
//             return columnName;
//         }
//
//         public @Nonnull PropertyMeta propertyMeta() {
//             return propertyMeta;
//         }
//     }
//
//     @SuppressWarnings("ClassCanBeRecord")
//     static class Condition {
//
//         private final @Nonnull String columnName;
//         private final @Nonnull PropertyMeta propertyMeta;
//         private final @Nullable Object value;
//
//         Condition(@Nonnull String columnName, @Nonnull PropertyMeta propertyMeta, @Nullable Object value) {
//             this.columnName = columnName;
//             this.propertyMeta = propertyMeta;
//             this.value = value;
//         }
//
//         public @Nonnull String columnName() {
//             return columnName;
//         }
//
//         public @Nullable Object value() {
//             return value;
//         }
//
//         public @Nonnull PropertyMeta propertyMeta() {
//             return propertyMeta;
//         }
//     }
//
//     private static final class SqlCallImpl implements SqlCaller {
//
//         private final @Nonnull SqlConnectionPool connectionPool;
//         private final @Nonnull ObjectMetaIntrospector objectMetaIntrospector;
//         private final @Nonnull ObjectConverter objectConverter;
//
//         private SqlCallImpl(
//             @Nonnull SqlConnectionPool connectionPool,
//             @Nonnull ObjectMetaIntrospector objectMetaIntrospector,
//             @Nonnull ObjectConverter objectConverter
//         ) {
//             this.connectionPool = connectionPool;
//             this.objectMetaIntrospector = objectMetaIntrospector;
//             this.objectConverter = objectConverter;
//         }
//
//         @Override
//         public @Nonnull SqlConnectionPool connectionPool() {
//             return connectionPool;
//         }
//
//         @Override
//         public @Nonnull ObjectMetaIntrospector objectMetaIntrospector() {
//             return objectMetaIntrospector;
//         }
//
//         @Override
//         public @Nonnull ObjectConverter objectConverter() {
//             return objectConverter;
//         }
//
//         @Override
//         public @Nonnull SqlTransaction newTransaction() throws SqlRuntimeException {
//             Connection connection = connectionPool.get();
//             if (connection == null) {
//                 throw new SqlRuntimeException("No more connection available from the pool.");
//             }
//             return new SqlTransactionImpl(connection);
//         }
//
//         private final class SqlTransactionImpl implements SqlTransaction {
//
//             private final @Nonnull Connection connection;
//             private volatile boolean closed = false;
//
//             private SqlTransactionImpl(@Nonnull Connection connection) {
//                 this.connection = connection;
//             }
//
//             @Override
//             public @Nonnull Connection connection() {
//                 return connection;
//             }
//
//             @Override
//             public @Nonnull SqlCaller sqlCaller() {
//                 return SqlCallImpl.this;
//             }
//
//             @Override
//             public @Nonnull SqlStatement newStatement(@Nonnull String sql) throws SqlRuntimeException {
//                 return null;
//             }
//
//             @Override
//             public void commit() throws SqlRuntimeException {
//                 Fs.uncheck(connection::commit, SqlRuntimeException::new);
//             }
//
//             @Override
//             public void rollback() throws SqlRuntimeException {
//                 Fs.uncheck(() -> connection.rollback(), SqlRuntimeException::new);
//             }
//
//             @Override
//             public void close() throws SqlRuntimeException {
//                 if (closed) {
//                     return;
//                 }
//                 SqlCallImpl.this.connectionPool.release(connection);
//                 closed = true;
//             }
//
//             @Override
//             public boolean isClosed() {
//                 return closed;
//             }
//         }
//
//         private final class SqlStatementImpl implements SqlStatement {
//
//             private final @Nonnull String sql;
//             private final @Nonnull Statement statement;
//
//             private SqlStatementImpl(
//                 @Nonnull String sql,
//                 @Nonnull Statement statement
//             ) {
//                 this.sql = sql;
//                 this.statement = statement;
//             }
//
//             @Override
//             public @Nonnull String sql() {
//                 return sql;
//             }
//
//             @Override
//             public @Nonnull SqlQueryResult executeQuery() throws SqlRuntimeException {
//                 try {
//                     // statement
//                     ResultSet resultSet = statement.execute("");
//                     return new SqlQueryResultImpl(resultSet);
//                 } catch (Exception e) {
//                     throw new SqlRuntimeException(e);
//                 }
//             }
//
//             @Override
//             public @Nonnull SqlInsertResult executeInsert() throws SqlRuntimeException {
//                 return null;
//             }
//
//             @Override
//             public @Nonnull SqlUpdateResult executeUpdate() throws SqlRuntimeException {
//                 return null;
//             }
//
//             @Override
//             public @Nonnull Statement statement() throws SqlRuntimeException {
//                 return statement;
//             }
//
//             private final class SqlQueryResultImpl implements SqlQueryResult {
//
//                 private final @Nonnull ResultSet resultSet;
//
//                 private SqlQueryResultImpl(@Nonnull ResultSet resultSet) {
//                     this.resultSet = resultSet;
//                 }
//
//                 @Override
//                 public @Nonnull ResultSet resultSet() throws SqlRuntimeException {
//                     return resultSet;
//                 }
//
//                 @Override
//                 public <T> T toObject(@Nonnull Class<T> type) throws SqlRuntimeException {
//                     return SqlKit.mapRow(
//                         resultSet,
//                         type,
//                         SqlCallImpl.this.objectMetaIntrospector,
//                         SqlCallImpl.this.objectConverter
//                     );
//                 }
//
//                 @Override
//                 public <T> T toObject(@Nonnull TypeRef<T> typeRef) throws SqlRuntimeException {
//                     return SqlKit.mapRow(
//                         resultSet,
//                         typeRef,
//                         SqlCallImpl.this.objectMetaIntrospector,
//                         SqlCallImpl.this.objectConverter
//                     );
//                 }
//
//                 @Override
//                 public @Nonnull <T> List<T> toList(@Nonnull Class<T> type) throws SqlRuntimeException {
//                     return SqlKit.mapRows(
//                         resultSet,
//                         type,
//                         SqlCallImpl.this.objectMetaIntrospector,
//                         SqlCallImpl.this.objectConverter
//                     );
//                 }
//
//                 @Override
//                 public @Nonnull <T> List<T> toList(@Nonnull TypeRef<T> typeRef) throws SqlRuntimeException {
//                     return SqlKit.mapRows(
//                         resultSet,
//                         typeRef,
//                         SqlCallImpl.this.objectMetaIntrospector,
//                         SqlCallImpl.this.objectConverter
//                     );
//                 }
//             }
//
//             private final class SqlInsertImpl implements SqlInsertResult {
//             }
//         }
//     }
//
//     private SqlCallerBack() {
//     }
// }
