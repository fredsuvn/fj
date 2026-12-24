package space.sunqian.fj.reflect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;

import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.Arrays;
import java.util.Objects;

final class WildcardTypeImpl implements WildcardType {

    static final @Nonnull Type @Nonnull [] EMPTY_BOUNDS = {};
    static final @Nonnull Type @Nonnull [] OBJECT_BOUND = {Object.class};
    static final @Nonnull WildcardType QUESTION_MARK = new WildcardTypeImpl(
        Fj.array(Object.class), EMPTY_BOUNDS
    );

    private final @Nonnull Type @Nonnull [] upperBounds;
    private final @Nonnull Type @Nonnull [] lowerBounds;

    WildcardTypeImpl(
        @Nonnull Type @Nonnull @RetainedParam [] upperBounds,
        @Nonnull Type @Nonnull @RetainedParam [] lowerBounds
    ) {
        this.upperBounds = upperBounds;
        this.lowerBounds = lowerBounds;
    }

    @Override
    public @Nonnull Type @Nonnull [] getUpperBounds() {
        return upperBounds.clone();
    }

    @Override
    public @Nonnull Type @Nonnull [] getLowerBounds() {
        return lowerBounds.length == 0 ? lowerBounds : lowerBounds.clone();
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) {
            return true;
        }
        if (o == null) {
            return false;
        }
        if (o instanceof WildcardTypeImpl) {
            @SuppressWarnings("PatternVariableCanBeUsed")
            WildcardTypeImpl that = (WildcardTypeImpl) o;
            return Arrays.equals(lowerBounds, that.lowerBounds) &&
                Arrays.equals(upperBounds, that.upperBounds);
        }
        if (o instanceof WildcardType) {
            @SuppressWarnings("PatternVariableCanBeUsed")
            WildcardType that = (WildcardType) o;
            return Arrays.equals(lowerBounds, that.getLowerBounds()) &&
                Arrays.equals(upperBounds, that.getUpperBounds());
        }
        return false;
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(lowerBounds) ^ Arrays.hashCode(upperBounds);
    }

    @Override
    public String toString() {
        if (lowerBounds.length > 0) {
            // ? super
            return "? super " + lowerBounds[0].getTypeName();
        }
        if (upperBounds.length > 0) {
            if (Objects.equals(upperBounds[0], Object.class)) {
                return "?";
            }
            // ? extends
            return "? extends " + upperBounds[0].getTypeName();
        }
        // unknown
        return "??";
    }
}
