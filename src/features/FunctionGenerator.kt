package features

import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.Opcodes
import units.TrashUnit
import java.util.*

class FunctionGenerator {
    companion object {

        private fun generate_name(): String {
            return UUID.randomUUID().toString();
        }

        public fun eval(
            reader: ClassVisitor,
            access: Int,
            name: String,
            descriptor: String?,
            signature: String?,
            exceptions: Array<String>?,
            n: Int
        ) {

//            for (i in 0..n){
//                val newMv = reader.visitMethod(access, "I"+ generate_name(), descriptor, "()V", null);
//                newMv.visitCode();
//                newMv.visitInsn(Opcodes.RETURN);
//                newMv.visitEnd();
//            }




        }
    }
}