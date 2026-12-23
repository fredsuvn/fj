// GENERATED: arity dispatch table, do not edit by hand; formatting is exempt
package space.sunqian.fj.invoke;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.lang.invoke.MethodHandle;

final class ByOthers {

    @SuppressWarnings("EnhancedSwitchMigration")
    static @Nullable Object invokeInstance(
        @Nonnull MethodHandle handle, @Nonnull Object inst, @Nullable Object @Nonnull ... args
    ) throws Throwable {
        switch (args.length) {
            case 0:
                return handle.invoke(inst);
            case 1:
                return handle.invoke(inst, args[0]);
            case 2:
                return handle.invoke(inst, args[0], args[1]);
            case 3:
                return handle.invoke(inst, args[0], args[1], args[2]);
            case 4:
                return handle.invoke(inst, args[0], args[1], args[2], args[3]);
            case 5:
                return handle.invoke(inst, args[0], args[1], args[2], args[3], args[4]);
            default:
                return handle.invokeWithArguments(InvocableBack.toInstanceArgs(inst, args));
        }
    }


    @SuppressWarnings("EnhancedSwitchMigration")
    static @Nullable Object invokeStatic(
        @Nonnull MethodHandle handle, @Nullable Object @Nonnull ... args
    ) throws Throwable {
        switch (args.length) {
            case 0:
                return handle.invoke();
            case 1:
                return handle.invoke(args[0]);
            case 2:
                return handle.invoke(args[0], args[1]);
            case 3:
                return handle.invoke(args[0], args[1], args[2]);
            case 4:
                return handle.invoke(args[0], args[1], args[2], args[3]);
            case 5:
                return handle.invoke(args[0], args[1], args[2], args[3], args[4]);
            default:
                return handle.invokeWithArguments(args);
        }
    }

    private ByOthers() {
    }
}
