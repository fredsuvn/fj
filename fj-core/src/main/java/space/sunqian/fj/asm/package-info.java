/**
 * Provides the built-in ASM framework and utilities for bytecode generation.
 * <p>
 * The package contains the ASM framework classes from the built-in ASM package, such as {@link ClassWriter},
 * {@link ClassVisitor}, {@link MethodVisitor} and {@link Opcodes}, together with project utilities:
 * <ul>
 *     <li>{@link AsmKit}: helpers for loading constants and variables, returning values and converting or wrapping
 *         primitive values.</li>
 * </ul>
 *
 * <h2>Bytecode generation</h2>
 * <p>
 * {@link AsmKit} supplies the type-specific instruction helpers used while generating a class with
 * {@link ClassWriter}:
 * <pre>{@code
 * ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
 * MethodVisitor visitor = writer.visitMethod(OpCodes.ACC_PUBLIC, "value", "()I", null, null);
 * AsmKit.visitConst(visitor, 42);
 * AsmKit.visitReturn(visitor, int.class, false, false);
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.asm;
