package internal.test.io.scripted;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * The armed {@link ScriptedOp} behaviors of one test double. A behavior is armed for a number of matching operations
 * and removed when that number is reached; the most recently armed behavior wins when several target the same
 * operation.
 *
 * @author sunqian
 */
final class ScriptedOps {

    private static final class Script {

        /**
         * The normal script. It matches no target, so {@code match} never decrements or removes it, and one shared
         * instance is safe for every double.
         */
        private static final @Nonnull Script NORMAL = new Script(ScriptedOp.NORMAL, 0);

        private final @Nonnull ScriptedOp op;
        private int remaining;

        private Script(@Nonnull ScriptedOp op, int remaining) {
            this.op = op;
            this.remaining = remaining;
        }
    }

    private final @Nonnull List<Script> scripts = new ArrayList<>();

    void set(@Nonnull ScriptedOp op, int times) throws IllegalArgumentException {
        if (times <= 0) {
            throw new IllegalArgumentException("times must be positive");
        }
        if (op.isNormal()) {
            scripts.clear();
            // The normal behavior stays in the list as a script that matches no target, so that the matching path
            // handles every kind uniformly; it clears the behaviors armed before it.
            scripts.add(Script.NORMAL);
            return;
        }
        scripts.add(0, new Script(op, times));
    }

    @Nullable
    ScriptedOp match(@Nonnull ScriptedOp.Target target) {
        Iterator<Script> iterator = scripts.iterator();
        while (iterator.hasNext()) {
            Script script = iterator.next();
            if (!script.op.matches(target)) {
                continue;
            }
            script.remaining--;
            if (script.remaining <= 0) {
                iterator.remove();
            }
            return script.op;
        }
        return null;
    }
}
