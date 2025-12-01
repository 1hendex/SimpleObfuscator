package hooks

import org.objectweb.asm.MethodVisitor

class LoadConstHook {
    public fun eval(methodVisitor: MethodVisitor, value: Any){
        if (value is String) {
            features.StringObfuscation.eval(methodVisitor, value);
        } else {
            if (Main.trash_on_load_const == 1){
                features.FlowObfuscation.eval(methodVisitor, Main.trash_len);
            }
            methodVisitor.visitLdcInsn(value)
        }
    }
}