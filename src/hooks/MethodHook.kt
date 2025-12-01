package hooks

import features.FunctionGenerator
import org.objectweb.asm.ClassVisitor

class MethodHook {

    public fun eval(
        reader: ClassVisitor,
        access: Int,
        name: String,
        descriptor: String?,
        signature: String?,
        exceptions: Array<String>?
    ) {

        /*
        if (name == "<init>") {
            return;
        }

         */
        //FunctionGenerator.eval(reader, access, name, descriptor, signature, exceptions, 10);
    }

}