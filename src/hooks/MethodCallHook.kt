package hooks

import org.objectweb.asm.MethodVisitor

class MethodCallHook {
    public fun eval(methodVisitor: MethodVisitor,
                    opcode: Int,
                    owner: String,
                    name: String,
                    descriptor: String,
                    isInterface: Boolean){

        if (Main.trash_on_method_call == 1){
            features.FlowObfuscation.eval(methodVisitor, Main.trash_len);
        }
        methodVisitor.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
    }
}