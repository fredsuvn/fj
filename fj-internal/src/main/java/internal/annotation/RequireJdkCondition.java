package internal.annotation;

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
        int currentVersion = currentVersion();
        if (isSupported(currentVersion, required.value())) {
            return ConditionEvaluationResult.enabled("Requires JDK " + required.value() + " or later");
        }
        return ConditionEvaluationResult.disabled(
            "Requires JDK " + required.value() + " or later, current is JDK " + currentVersion
        );
    }

    /**
     * Returns the feature version of the runtime JDK, such as {@code 8} or {@code 17}.
     *
     * @return the feature version of the runtime JDK
     */
    public static int currentVersion() {
        String version = System.getProperty("java.specification.version");
        if (version.startsWith("1.")) {
            version = version.substring(2);
        }
        return Integer.parseInt(version);
    }

    /**
     * Returns whether the current version satisfies the required version.
     *
     * @param currentVersion  the current JDK feature version
     * @param requiredVersion the required JDK feature version, such as {@code "17"}
     * @return whether the current version satisfies the required version
     * @throws NumberFormatException if the required version is not a number
     */
    public static boolean isSupported(
        int currentVersion,
        @Nonnull String requiredVersion
    ) throws NumberFormatException {
        return currentVersion >= Integer.parseInt(requiredVersion);
    }

    private static @Nullable RequireJdk find(@Nonnull ExtensionContext context) {
        RequireJdk required = context.getElement()
            .map(element -> element.getAnnotation(RequireJdk.class))
            .orElse(null);
        if (required != null) {
            return required;
        }
        return context.getRequiredTestClass().getAnnotation(RequireJdk.class);
    }
}
