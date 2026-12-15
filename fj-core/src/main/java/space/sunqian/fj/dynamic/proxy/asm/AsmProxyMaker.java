package space.sunqian.fj.dynamic.proxy.asm;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.asm.ClassWriter;
import space.sunqian.fj.asm.FieldVisitor;
import space.sunqian.fj.asm.Label;
import space.sunqian.fj.asm.MethodVisitor;
import space.sunqian.fj.asm.Opcodes;
import space.sunqian.fj.base.system.JvmKit;
import space.sunqian.fj.dynamic.DynamicClassLoader;
import space.sunqian.fj.dynamic.proxy.ProxyException;
import space.sunqian.fj.dynamic.proxy.ProxyHandler;
import space.sunqian.fj.dynamic.proxy.ProxyInvoker;
import space.sunqian.fj.dynamic.proxy.ProxyKit;
import space.sunqian.fj.dynamic.proxy.ProxyMaker;
import space.sunqian.fj.dynamic.proxy.ProxySpec;
import space.sunqian.fj.third.asm.AsmKit;

import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The <a href="https://asm.ow2.io/">ASM</a> implementation for {@link ProxyMaker}. This implementation uses the
 * built-in asm package: {@code space.sunqian.fj.third.asm}.
 * <p>
 * This implementation generates a proxy class which extends the proxied class (or {@link Object} if the proxied class
 * is {@code null}) and implements the proxied interfaces, just like the keywords: {@code extends} and
 * {@code implements}. That means the proxied class cannot be {@code final} and must be inheritable, and must have an
 * empty constructor to ensure that the {@link ProxySpec#newInstance(Object)} can execute correctly. A proxy instance
 * wraps the target object passed to {@link ProxySpec#newInstance(Object)} and delegates proxiable method invocations to
 * it.
 * <p>
 * When the {@link #make(Class, List, ProxyHandler)} is called, and if there are methods with the same name and JVM
 * descriptor, this implementation only passes the first one encountered to the
 * {@link ProxyHandler#needsProxy(Method)}.
 * <p>
 * Note the generated proxy class is {@code final}.
 *
 * @author sunqian
 */
@ThreadSafe
public class AsmProxyMaker implements ProxyMaker {

    private static final @Nonnull String INVOKER_NAME = JvmKit.toInternalName(ProxyInvoker.class);
    private static final @Nonnull String INVOKERS_DESCRIPTOR = JvmKit.toDescriptor(ProxyInvoker[].class);
    private static final @Nonnull String HANDLER_NAME = JvmKit.toInternalName(ProxyHandler.class);
    private static final @Nonnull String HANDLER_DESCRIPTOR = JvmKit.toDescriptor(ProxyHandler.class);
    private static final @Nonnull String METHODS_DESCRIPTOR = JvmKit.toDescriptor(Method[].class);
    private static final @Nonnull String INVOKER_SIMPLE_NAME = "AsmInvoker";
    private static final @Nonnull String TARGET_FIELD_NAME = "target";
    private static final @Nonnull Method HANDLER_INVOKE = Fj.uncheck(
        () -> ProxyHandler.class.getMethod("invoke", Object.class, Method.class, ProxyInvoker.class, Object[].class),
        AsmProxyException::new
    );
    private static final @Nonnull String HANDLER_INVOKE_DESCRIPTOR = JvmKit.toDescriptor(HANDLER_INVOKE);
    private static final @Nonnull Method INVOKER_INVOKE = Fj.uncheck(
        () -> ProxyInvoker.class.getMethod("invoke", Object.class, Object[].class),
        AsmProxyException::new
    );
    private static final @Nonnull String INVOKER_INVOKE_DESCRIPTOR = JvmKit.toDescriptor(INVOKER_INVOKE);
    private static final @Nonnull String @Nullable [] INVOKER_INVOKE_EXCEPTIONS = JvmKit.toExceptions(INVOKER_INVOKE);
    private static final @Nonnull Method INVOKER_INVOKE_SUPER = Fj.uncheck(
        () -> ProxyInvoker.class.getMethod("invokeSuper", Object.class, Object[].class),
        AsmProxyException::new
    );
    private static final @Nonnull String INVOKER_INVOKE_SUPER_DESCRIPTOR = JvmKit.toDescriptor(INVOKER_INVOKE_SUPER);
    private static final @Nonnull String @Nullable [] INVOKER_INVOKE_SUPER_EXCEPTIONS =
        JvmKit.toExceptions(INVOKER_INVOKE_SUPER);

    @Override
    public @Nonnull ProxySpec make(
        @Nullable Class<?> proxiedClass,
        @Nonnull @RetainedParam List<@Nonnull Class<?>> interfaces,
        @Nonnull ProxyHandler proxyHandler
    ) throws AsmProxyException {
        try {
            Package pkg = AsmProxyMaker.class.getPackage();
            // proxy class internal name
            String proxyName = AsmKit.newClassInternalName(pkg);
            // proxy class descriptor
            String proxyDescriptor = "L" + proxyName + ";";
            // proxy class's superclass, which is the proxied class
            Class<?> proxySuperClass = proxiedClass == null ? Object.class : proxiedClass;
            String proxySuperName = JvmKit.toInternalName(proxySuperClass);
            // target type descriptor
            String targetDescriptor = JvmKit.toDescriptor(proxySuperClass);
            // proxy class's interfaces, which is the proxied interfaces
            String[] proxyInterfaces = {};
            if (!interfaces.isEmpty()) {
                proxyInterfaces = interfaces.stream().map(JvmKit::toInternalName).toArray(String[]::new);
            }
            // ProxyInvoker's class internal name (inner class's simple name)
            String invokerSimpleName = INVOKER_SIMPLE_NAME;
            String invokerName = proxyName + "$" + invokerSimpleName;
            // all proxiable methods, and whether each method needs proxy
            Map<Method, Boolean> needsProxyMap = new LinkedHashMap<>();
            ProxyHandler recordingHandler = new ProxyHandler() {

                @Override
                public boolean needsProxy(@Nonnull Method method) {
                    needsProxyMap.put(method, proxyHandler.needsProxy(method));
                    return true;
                }

                @Override
                public @Nullable Object invoke(
                    @Nonnull Object proxy,
                    @Nonnull Method method,
                    @Nonnull ProxyInvoker invoker,
                    @Nullable Object @Nonnull ... args
                ) throws Throwable {
                    return proxyHandler.invoke(proxy, method, invoker, args);
                }
            };
            List<ProxyMethodInfo> proxyMethods = new ArrayList<>();
            List<ProxyMethodInfo> delegatedMethods = new ArrayList<>();
            Map<Class<?>, List<Method>> proxiableMethods = ProxyKit.getProxiableMethods(
                proxiedClass,
                interfaces,
                recordingHandler
            );
            for (Map.Entry<Class<?>, List<Method>> entry : proxiableMethods.entrySet()) {
                Class<?> type = entry.getKey();
                String ownerName = JvmKit.toInternalName(type);
                for (Method method : entry.getValue()) {
                    ProxyMethodInfo pmInfo = buildProxyMethodInfo(
                        method,
                        ownerName,
                        type.isInterface()
                    );
                    if (Boolean.TRUE.equals(needsProxyMap.get(method))) {
                        proxyMethods.add(pmInfo);
                    } else {
                        delegatedMethods.add(pmInfo);
                    }
                }
            }
            ProxyClassInfo pcInfo = new ProxyClassInfo(
                proxyName,
                proxyDescriptor,
                targetDescriptor,
                proxySuperName,
                proxyInterfaces,
                invokerSimpleName,
                invokerName,
                proxyMethods,
                delegatedMethods
            );

            byte[] proxyClassBytes = generateProxyClass(pcInfo);
            byte[] invokerClassBytes = generateInvokerClass(pcInfo);
            // using new class loader to help collect unused classes
            DynamicClassLoader loader = new DynamicClassLoader();
            Class<?> proxyClass = loader.loadClass(null, proxyClassBytes);
            loader.loadClass(null, invokerClassBytes);
            return new AsmProxySpec(
                proxyClass,
                proxySuperClass,
                interfaces,
                proxyHandler,
                recordingHandler,
                proxyMethods.stream().map(pmInfo -> pmInfo.method).toArray(Method[]::new)
            );
        } catch (Exception e) {
            throw new AsmProxyException(e);
        }
    }

    private @Nonnull ProxyMethodInfo buildProxyMethodInfo(
        @Nonnull Method method,
        @Nonnull String ownerName,
        boolean isInterface
    ) {
        String descriptor = JvmKit.toDescriptor(method);
        String signature = JvmKit.toSignature(method);
        String[] exceptions = JvmKit.toExceptions(method);
        return new ProxyMethodInfo(
            method,
            ownerName,
            descriptor,
            signature,
            exceptions,
            isInterface
        );
    }

    private byte @Nonnull [] generateProxyClass(@Nonnull ProxyClassInfo pcInfo) throws Exception {
        ClassWriter classWriter = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        classWriter.visit(
            Opcodes.V1_8,
            Opcodes.ACC_PUBLIC | Opcodes.ACC_FINAL | Opcodes.ACC_SUPER,
            pcInfo.proxyName,
            null,
            pcInfo.proxySuperName,
            pcInfo.proxyInterfaces
        );
        classWriter.visitInnerClass(
            pcInfo.innerName,
            pcInfo.proxyName,
            pcInfo.innerSimpleName,
            Opcodes.ACC_PRIVATE
        );
        {
            FieldVisitor visitor = classWriter.visitField(
                Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL,
                TARGET_FIELD_NAME,
                pcInfo.targetDescriptor,
                null,
                null
            );
            visitor.visitEnd();
        }
        {
            FieldVisitor visitor = classWriter.visitField(
                Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL,
                "handler",
                HANDLER_DESCRIPTOR,
                null,
                null
            );
            visitor.visitEnd();
        }
        {
            FieldVisitor visitor = classWriter.visitField(
                Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL,
                "methods",
                METHODS_DESCRIPTOR,
                null,
                null
            );
            visitor.visitEnd();
        }
        {
            FieldVisitor visitor = classWriter.visitField(
                Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL,
                "invokers",
                INVOKERS_DESCRIPTOR,
                null,
                null
            );
            visitor.visitEnd();
        }
        {
            MethodVisitor visitor = classWriter.visitMethod(
                Opcodes.ACC_PUBLIC,
                AsmKit.CONSTRUCTOR_NAME,
                "(" + pcInfo.targetDescriptor + HANDLER_DESCRIPTOR + METHODS_DESCRIPTOR + ")V",
                null,
                null
            );
            visitor.visitVarInsn(Opcodes.ALOAD, 0);
            visitor.visitMethodInsn(
                Opcodes.INVOKESPECIAL,
                pcInfo.proxySuperName,
                AsmKit.CONSTRUCTOR_NAME,
                AsmKit.EMPTY_METHOD_DESCRIPTOR,
                false
            );
            visitor.visitVarInsn(Opcodes.ALOAD, 0);
            visitor.visitVarInsn(Opcodes.ALOAD, 1);
            visitor.visitFieldInsn(
                Opcodes.PUTFIELD, pcInfo.proxyName, TARGET_FIELD_NAME, pcInfo.targetDescriptor
            );
            visitor.visitVarInsn(Opcodes.ALOAD, 0);
            visitor.visitVarInsn(Opcodes.ALOAD, 2);
            visitor.visitFieldInsn(Opcodes.PUTFIELD, pcInfo.proxyName, "handler", HANDLER_DESCRIPTOR);
            visitor.visitVarInsn(Opcodes.ALOAD, 0);
            visitor.visitVarInsn(Opcodes.ALOAD, 3);
            visitor.visitFieldInsn(Opcodes.PUTFIELD, pcInfo.proxyName, "methods", METHODS_DESCRIPTOR);
            visitor.visitVarInsn(Opcodes.ALOAD, 0);
            visitor.visitVarInsn(Opcodes.ALOAD, 3);
            visitor.visitInsn(Opcodes.ARRAYLENGTH);
            visitor.visitTypeInsn(Opcodes.ANEWARRAY, INVOKER_NAME);
            visitor.visitFieldInsn(Opcodes.PUTFIELD, pcInfo.proxyName, "invokers", INVOKERS_DESCRIPTOR);
            visitor.visitInsn(Opcodes.RETURN);
            visitor.visitMaxs(0, 0);
            visitor.visitEnd();
        }
        int i = 0;
        for (ProxyMethodInfo pmInfo : pcInfo.proxiedMethods) {
            generateProxyMethod(classWriter, pcInfo, pmInfo, i);
            i++;
        }
        for (ProxyMethodInfo pmInfo : pcInfo.delegatedMethods) {
            generateDelegatedMethod(classWriter, pcInfo, pmInfo);
        }
        classWriter.visitEnd();
        return classWriter.toByteArray();
    }

    private void generateProxyMethod(
        @Nonnull ClassWriter classWriter,
        @Nonnull ProxyClassInfo pcInfo,
        @Nonnull ProxyMethodInfo pmInfo,
        int i
    ) throws Exception {
        MethodVisitor visitor = classWriter.visitMethod(
            Opcodes.ACC_PUBLIC,
            pmInfo.method.getName(),
            pmInfo.descriptor,
            pmInfo.signature,
            pmInfo.exceptions
        );
        // ProxyInvoker invoker = invokers[i];
        visitor.visitVarInsn(Opcodes.ALOAD, 0);
        visitor.visitFieldInsn(Opcodes.GETFIELD, pcInfo.proxyName, "invokers", INVOKERS_DESCRIPTOR);
        AsmKit.visitConst(visitor, i);
        visitor.visitInsn(Opcodes.AALOAD);
        int invokerPos = AsmKit.paramSize(pmInfo.method.getParameters()) + 1;
        visitor.visitVarInsn(Opcodes.ASTORE, invokerPos);
        visitor.visitVarInsn(Opcodes.ALOAD, invokerPos);
        // if (invoker == null)
        Label ifNonnull = new Label();
        visitor.visitJumpInsn(Opcodes.IFNONNULL, ifNonnull);
        // new Invoker1(i);
        visitor.visitTypeInsn(Opcodes.NEW, pcInfo.innerName);
        // new Invoker1(i).init();
        visitor.visitInsn(Opcodes.DUP);
        visitor.visitVarInsn(Opcodes.ALOAD, 0);
        AsmKit.visitConst(visitor, i);
        visitor.visitMethodInsn(
            Opcodes.INVOKESPECIAL,
            pcInfo.innerName,
            AsmKit.CONSTRUCTOR_NAME,
            "(" + pcInfo.proxyDescriptor + "I)V",
            false
        );
        visitor.visitVarInsn(Opcodes.ASTORE, invokerPos);
        // get invokers
        visitor.visitVarInsn(Opcodes.ALOAD, 0);
        visitor.visitFieldInsn(Opcodes.GETFIELD, pcInfo.proxyName, "invokers", INVOKERS_DESCRIPTOR);
        // invokers[i] = invoker;
        AsmKit.visitConst(visitor, i);
        visitor.visitVarInsn(Opcodes.ALOAD, invokerPos);
        visitor.visitInsn(Opcodes.AASTORE);
        // endif
        visitor.visitLabel(ifNonnull);
        visitor.visitFrame(Opcodes.F_APPEND, 1, new String[]{INVOKER_NAME}, 0, null);
        // get handler
        visitor.visitVarInsn(Opcodes.ALOAD, 0);
        visitor.visitFieldInsn(Opcodes.GETFIELD, pcInfo.proxyName, "handler", HANDLER_DESCRIPTOR);
        // get target
        visitor.visitVarInsn(Opcodes.ALOAD, 0);
        visitor.visitFieldInsn(
            Opcodes.GETFIELD, pcInfo.proxyName, TARGET_FIELD_NAME, pcInfo.targetDescriptor
        );
        // get methods[i]
        visitor.visitVarInsn(Opcodes.ALOAD, 0);
        visitor.visitFieldInsn(Opcodes.GETFIELD, pcInfo.proxyName, "methods", METHODS_DESCRIPTOR);
        AsmKit.visitConst(visitor, i);
        visitor.visitInsn(Opcodes.AALOAD);
        // get invoker
        visitor.visitVarInsn(Opcodes.ALOAD, invokerPos);
        // new Object[params.size]
        AsmKit.visitConst(visitor, pmInfo.method.getParameterCount());
        visitor.visitTypeInsn(Opcodes.ANEWARRAY, AsmKit.OBJECT_NAME);
        // set array
        int aIndex = 0;
        int pIndex = 1;
        for (Parameter parameter : pmInfo.method.getParameters()) {
            // array[i] = param[i]
            visitor.visitInsn(Opcodes.DUP);
            AsmKit.visitConst(visitor, aIndex++);
            AsmKit.visitLoad(visitor, parameter.getType(), pIndex);
            AsmKit.wrapToObject(visitor, parameter.getType());
            visitor.visitInsn(Opcodes.AASTORE);
            pIndex += AsmKit.varSize(parameter.getType());
        }
        // return handler.invoke(this, methods[0], invoker, args);
        visitor.visitMethodInsn(
            Opcodes.INVOKEINTERFACE,
            HANDLER_NAME,
            HANDLER_INVOKE.getName(),
            HANDLER_INVOKE_DESCRIPTOR,
            true
        );
        // object -> primitive/object
        AsmKit.convertObjectTo(visitor, pmInfo.method.getReturnType());
        AsmKit.visitReturn(visitor, pmInfo.method.getReturnType(), true, false);
        visitor.visitMaxs(0, 0);
        visitor.visitEnd();
    }

    private void generateDelegatedMethod(
        @Nonnull ClassWriter classWriter,
        @Nonnull ProxyClassInfo pcInfo,
        @Nonnull ProxyMethodInfo pmInfo
    ) {
        MethodVisitor visitor = classWriter.visitMethod(
            Opcodes.ACC_PUBLIC,
            pmInfo.method.getName(),
            pmInfo.descriptor,
            pmInfo.signature,
            pmInfo.exceptions
        );
        // target.method(params);
        visitor.visitVarInsn(Opcodes.ALOAD, 0);
        visitor.visitFieldInsn(
            Opcodes.GETFIELD, pcInfo.proxyName, TARGET_FIELD_NAME, pcInfo.targetDescriptor
        );
        int pIndex = 1;
        for (Parameter parameter : pmInfo.method.getParameters()) {
            AsmKit.visitLoad(visitor, parameter.getType(), pIndex);
            pIndex += AsmKit.varSize(parameter.getType());
        }
        AsmKit.invokeVirtual(
            visitor,
            pmInfo.ownerName,
            pmInfo.method.getName(),
            pmInfo.descriptor,
            pmInfo.isInterface
        );
        AsmKit.visitReturn(visitor, pmInfo.method.getReturnType(), false, false);
        visitor.visitMaxs(0, 0);
        visitor.visitEnd();
    }

    private byte @Nonnull [] generateInvokerClass(@Nonnull ProxyClassInfo pcInfo) {
        ClassWriter classWriter = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        classWriter.visit(
            Opcodes.V1_8,
            Opcodes.ACC_FINAL | Opcodes.ACC_SUPER,
            pcInfo.innerName,
            null,
            AsmKit.OBJECT_NAME,
            new String[]{INVOKER_NAME}
        );
        classWriter.visitInnerClass(
            pcInfo.innerName,
            pcInfo.proxyName,
            pcInfo.innerSimpleName,
            Opcodes.ACC_PRIVATE
        );
        {
            // int index;
            FieldVisitor visitor = classWriter.visitField(
                Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL,
                "index",
                "I",
                null,
                null
            );
            visitor.visitEnd();
        }
        {
            // outer class, which is the proxy class;
            FieldVisitor visitor = classWriter.visitField(
                Opcodes.ACC_FINAL | Opcodes.ACC_SYNTHETIC,
                "this$0",
                pcInfo.proxyDescriptor,
                null,
                null);
            visitor.visitEnd();
        }
        {
            // constructor
            MethodVisitor visitor = classWriter.visitMethod(
                0,
                AsmKit.CONSTRUCTOR_NAME,
                "(" + pcInfo.proxyDescriptor + "I)V",
                null,
                null
            );
            visitor.visitVarInsn(Opcodes.ALOAD, 0);
            visitor.visitVarInsn(Opcodes.ALOAD, 1);
            visitor.visitFieldInsn(Opcodes.PUTFIELD, pcInfo.innerName, "this$0", pcInfo.proxyDescriptor);
            visitor.visitVarInsn(Opcodes.ALOAD, 0);
            visitor.visitMethodInsn(
                Opcodes.INVOKESPECIAL,
                AsmKit.OBJECT_NAME,
                AsmKit.CONSTRUCTOR_NAME,
                AsmKit.EMPTY_METHOD_DESCRIPTOR,
                false
            );
            visitor.visitVarInsn(Opcodes.ALOAD, 0);
            visitor.visitVarInsn(Opcodes.ILOAD, 2);
            visitor.visitFieldInsn(Opcodes.PUTFIELD, pcInfo.innerName, "index", "I");
            visitor.visitInsn(Opcodes.RETURN);
            visitor.visitMaxs(0, 0);
            visitor.visitEnd();
        }
        generateInvokerMethod(
            classWriter,
            pcInfo,
            INVOKER_INVOKE.getName(),
            INVOKER_INVOKE_DESCRIPTOR,
            INVOKER_INVOKE_EXCEPTIONS
        );
        generateInvokerMethod(
            classWriter,
            pcInfo,
            INVOKER_INVOKE_SUPER.getName(),
            INVOKER_INVOKE_SUPER_DESCRIPTOR,
            INVOKER_INVOKE_SUPER_EXCEPTIONS
        );
        classWriter.visitEnd();
        return classWriter.toByteArray();
    }

    private void generateInvokerMethod(
        @Nonnull ClassWriter classWriter,
        @Nonnull ProxyClassInfo pcInfo,
        @Nonnull String name,
        @Nonnull String descriptor,
        @Nonnull String @Nullable [] exceptions
    ) {
        MethodVisitor visitor = classWriter.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_VARARGS,
            name,
            descriptor,
            null,
            exceptions
        );
        if (pcInfo.proxiedMethods.isEmpty()) {
            visitor.visitInsn(Opcodes.ACONST_NULL);
            visitor.visitInsn(Opcodes.ARETURN);
            visitor.visitMaxs(0, 0);
            visitor.visitEnd();
            return;
        }
        // get index;
        visitor.visitVarInsn(Opcodes.ALOAD, 0);
        visitor.visitFieldInsn(Opcodes.GETFIELD, pcInfo.innerName, "index", "I");
        // switch (index) {}
        Label[] labels = new Label[pcInfo.proxiedMethods.size()];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = new Label();
        }
        Label labelLast = new Label();
        visitor.visitTableSwitchInsn(0, pcInfo.proxiedMethods.size() - 1, labelLast, labels);
        int i = 0;
        for (ProxyMethodInfo pmInfo : pcInfo.proxiedMethods) {
            visitor.visitLabel(labels[i++]);
            visitor.visitFrame(Opcodes.F_SAME, 0, null, 0, null);
            // get instance
            visitor.visitVarInsn(Opcodes.ALOAD, 1);
            visitor.visitTypeInsn(Opcodes.CHECKCAST, pmInfo.ownerName);
            // loads args
            loadParameters(visitor, pmInfo.method);
            // return inst.invoke(args0, args1...);
            AsmKit.invokeVirtual(
                visitor,
                pmInfo.ownerName,
                pmInfo.method.getName(),
                pmInfo.descriptor,
                pmInfo.isInterface
            );
            Class<?> returnType = AsmKit.wrapToObject(visitor, pmInfo.method.getReturnType());
            AsmKit.visitReturn(visitor, returnType, false, true);
        }
        visitor.visitLabel(labelLast);
        visitor.visitFrame(Opcodes.F_SAME, 0, null, 0, null);
        visitor.visitInsn(Opcodes.ACONST_NULL);
        visitor.visitInsn(Opcodes.ARETURN);
        visitor.visitMaxs(0, 0);
        visitor.visitEnd();
    }

    private void loadParameters(@Nonnull MethodVisitor visitor, @Nonnull Executable executable) {
        int pIndex = 0;
        for (Parameter parameter : executable.getParameters()) {
            // get args
            visitor.visitVarInsn(Opcodes.ALOAD, 2);
            AsmKit.visitConst(visitor, pIndex++);
            // get args[pIndex]
            visitor.visitInsn(Opcodes.AALOAD);
            AsmKit.convertObjectTo(visitor, parameter.getType());
        }
    }

    @SuppressWarnings("ClassCanBeRecord")
    private static final class ProxyClassInfo {

        private final @Nonnull String proxyName;
        private final @Nonnull String proxyDescriptor;
        private final @Nonnull String targetDescriptor;
        private final @Nonnull String proxySuperName;
        private final @Nonnull String @Nullable [] proxyInterfaces;
        private final @Nonnull String innerSimpleName;
        private final @Nonnull String innerName;
        private final @Nonnull List<@Nonnull ProxyMethodInfo> proxiedMethods;
        private final @Nonnull List<@Nonnull ProxyMethodInfo> delegatedMethods;

        private ProxyClassInfo(
            @Nonnull String proxyName,
            @Nonnull String proxyDescriptor,
            @Nonnull String targetDescriptor,
            @Nonnull String proxySuperName,
            @Nonnull String @Nullable [] proxyInterfaces,
            @Nonnull String innerSimpleName,
            @Nonnull String innerName,
            @Nonnull List<@Nonnull ProxyMethodInfo> proxiedMethods,
            @Nonnull List<@Nonnull ProxyMethodInfo> delegatedMethods
        ) {
            this.proxyName = proxyName;
            this.proxyDescriptor = proxyDescriptor;
            this.targetDescriptor = targetDescriptor;
            this.proxySuperName = proxySuperName;
            this.proxyInterfaces = proxyInterfaces;
            this.innerSimpleName = innerSimpleName;
            this.innerName = innerName;
            this.proxiedMethods = proxiedMethods;
            this.delegatedMethods = delegatedMethods;
        }
    }

    @SuppressWarnings("ClassCanBeRecord")
    private static final class ProxyMethodInfo {

        private final @Nonnull Method method;
        private final @Nonnull String ownerName;
        private final @Nonnull String descriptor;
        private final @Nullable String signature;
        private final @Nonnull String @Nullable [] exceptions;
        private final boolean isInterface;

        private ProxyMethodInfo(
            @Nonnull Method method,
            @Nonnull String ownerName,
            @Nonnull String descriptor,
            @Nullable String signature,
            @Nonnull String @Nullable [] exceptions,
            boolean isInterface
        ) {
            this.method = method;
            this.ownerName = ownerName;
            this.descriptor = descriptor;
            this.signature = signature;
            this.exceptions = exceptions;
            this.isInterface = isInterface;
        }
    }

    @SuppressWarnings("ClassCanBeRecord")
    private static final class AsmProxySpec implements ProxySpec {

        private final @Nonnull Class<?> proxyClass;
        private final @Nonnull Class<?> proxiedClass;
        private final @Nonnull List<@Nonnull Class<?>> proxiedInterfaces;
        private final @Nonnull ProxyHandler proxyHandler;
        private final @Nonnull ProxyHandler handler;
        private final @Nonnull Method @Nonnull [] methods;

        private AsmProxySpec(
            @Nonnull Class<?> proxyClass,
            @Nonnull Class<?> proxiedClass,
            @Nonnull List<@Nonnull Class<?>> proxiedInterfaces,
            @Nonnull ProxyHandler proxyHandler,
            @Nonnull ProxyHandler handler,
            @Nonnull Method @Nonnull [] methods
        ) {
            this.proxyClass = proxyClass;
            this.proxiedClass = proxiedClass;
            this.proxiedInterfaces = proxiedInterfaces;
            this.proxyHandler = proxyHandler;
            this.handler = handler;
            this.methods = methods;
        }

        @Override
        public <T> @Nonnull T newInstance(@Nonnull Object target) throws AsmProxyException {
            return Fj.uncheck(() -> {
                Constructor<?> constructor = proxyClass.getConstructor(
                    proxiedClass, ProxyHandler.class, Method[].class
                );
                return Fj.as(constructor.newInstance(target, handler, methods));
            }, AsmProxyException::new);
        }

        @Override
        public @Nonnull Class<?> proxyClass() {
            return proxyClass;
        }

        @Override
        public @Nonnull Class<?> proxiedClass() {
            return proxiedClass;
        }

        @Override
        public @Nonnull List<@Nonnull Class<?>> proxiedInterfaces() {
            return proxiedInterfaces;
        }

        @Override
        public @Nonnull ProxyHandler proxyHandler() {
            return proxyHandler;
        }
    }

    /**
     * This exception is the sub-exception of {@link ProxyException} for <a href="https://asm.ow2.io/">ASM</a> proxy
     * implementation.
     *
     * @author sunqian
     */
    public static class AsmProxyException extends ProxyException {
        /**
         * Constructs with the cause.
         *
         * @param cause the cause
         */
        public AsmProxyException(@Nullable Throwable cause) {
            super(cause);
        }
    }
}
