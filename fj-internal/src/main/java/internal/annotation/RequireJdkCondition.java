package internal.annotation;

import internal.FjInternal;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

/**
 * The condition behind {@link RequireJdk}: it disables a test when the runtime JDK is older than the version the test
 * requires.
 *
 * @author sunqian
 */
public class RequireJdkCondition implements ExecutionCondition {

    @Override
    public @Nonnull ConditionEvaluationResult evaluateExecutionCondition(@Nonnull ExtensionContext context) {
        RequireJdk required = find(context);
        if (required == null) {
            return ConditionEvaluationResult.enabled("No JDK requirement");
        }
        int requiredVersion = FjInternal.clampJdkVersion(required.value());
        int currentVersion = FjInternal.resolveJdkVersion(System.getProperty("java.specification.version"));
        if (currentVersion >= requiredVersion) {
            return ConditionEvaluationResult.enabled("Requires JDK " + requiredVersion + " or later");
        }
        return ConditionEvaluationResult.disabled(
            "Requires JDK " + requiredVersion + " or later, current is JDK " + currentVersion
        );
    }

    private static @Nullable RequireJdk find(@Nonnull ExtensionContext context) {
        return context.getElement()
            .map(element -> element.getAnnotation(RequireJdk.class))
            .orElse(null);
    }
}
