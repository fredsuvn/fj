package space.sunqian.fs.utils.sql;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.util.Collection;

final class SqlManagerIBack {

    static final class StatementBuilderImpl implements SqlStatementBuilder {



        @Override
        public @Nonnull SqlStatementBuilder sql(@Nonnull String sql) {
            return null;
        }

        @Override
        public @Nonnull SqlStatementBuilder parameter(@Nullable Object parameter) {
            return null;
        }

        @Override
        public @Nonnull SqlStatementBuilder parameters(@Nullable Object @Nonnull ... parameters) {
            return null;
        }

        @Override
        public @Nonnull SqlStatementBuilder parameterList(@Nonnull Collection<?> parameters) {
            return null;
        }
    }
}
