package tests.core.asm;

import space.sunqian.fj.asm.MethodVisitor;
import space.sunqian.fj.asm.Opcodes;

import java.util.ArrayList;
import java.util.List;

final class RecordingMethodVisitor extends MethodVisitor {

    private final List<String> instructions = new ArrayList<>();

    RecordingMethodVisitor() {
        super(Opcodes.ASM7);
    }

    @Override
    public void visitInsn(int opcode) {
        instructions.add("INSN " + opcode);
    }

    @Override
    public void visitIntInsn(int opcode, int operand) {
        instructions.add("INT " + opcode + " " + operand);
    }

    @Override
    public void visitVarInsn(int opcode, int var) {
        instructions.add("VAR " + opcode + " " + var);
    }

    @Override
    public void visitLdcInsn(Object value) {
        instructions.add("LDC " + value);
    }

    @Override
    public void visitTypeInsn(int opcode, String type) {
        instructions.add("TYPE " + opcode + " " + type);
    }

    @Override
    public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {
        instructions.add("METHOD " + opcode + " " + owner + "." + name + descriptor + " " + isInterface);
    }

    List<String> instructions() {
        return instructions;
    }
}
