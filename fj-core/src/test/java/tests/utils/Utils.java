package tests.utils;

import space.sunqian.fj.Fj;

public class Utils {

    public static void awaitUntilExecuteTo(Thread thread, String className, String methodName) {
        Fj.until(() -> {
            StackTraceElement[] traceElements = thread.getStackTrace();
            for (StackTraceElement traceElement : traceElements) {
                if (Fj.equals(className, traceElement.getClassName())
                    && Fj.equals(methodName, traceElement.getMethodName())) {
                    return true;
                }
            }
            return false;
        });
    }
}
