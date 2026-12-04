package space.sunqian.fs.utils.sql;

import space.sunqian.annotation.Nonnull;

import java.util.function.Function;

public class SqlCondition<T> {

    public @Nonnull SqlCondition<T> eq() {
        return this;
    }
}
