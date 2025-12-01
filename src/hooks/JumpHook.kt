package hooks

import org.objectweb.asm.Label
import org.objectweb.asm.MethodVisitor

class JumpHook {
    public fun eval(methodVisitor: MethodVisitor, opcode: Int, label: Label){
        if (Main.trash_on_jump == 1){
            features.FlowObfuscation.eval(methodVisitor, Main.trash_len);
        }
        methodVisitor.visitJumpInsn(opcode, label);
    }
}