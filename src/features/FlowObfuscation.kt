package features

import org.objectweb.asm.MethodVisitor

class FlowObfuscation {
    companion object{
        public fun eval(methodVisitor: MethodVisitor, n: Int){
            for (i in 0..n){
                units.TrashUnit.eval(methodVisitor);
            }
        }

    }
}