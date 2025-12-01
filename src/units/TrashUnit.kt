package units

import org.objectweb.asm.Label
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import java.util.*
import kotlin.random.Random
import kotlin.reflect.KFunction
import kotlin.collections.mutableListOf;

fun generateRandomName(): String {
    return "i_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8)
}


class TrashUnit {
    companion object{


        private fun emitAlwaysFalseCmp(methodVisitor: MethodVisitor) {
            // (num | 1) is always odd, (num & -2) is always even, so equality is unreachable for all ints.
            val num = Random.nextInt()
            methodVisitor.visitLdcInsn(num)
            methodVisitor.visitInsn(Opcodes.ICONST_1)
            methodVisitor.visitInsn(Opcodes.IOR)
            methodVisitor.visitLdcInsn(num)
            methodVisitor.visitLdcInsn(-2)
            methodVisitor.visitInsn(Opcodes.IAND)
        }

        fun generateIfElse(methodVisitor: MethodVisitor, rlen: Int) {
            // Define labels for if-else
            val elseLabel = Label()
            val exitLabel = Label()

            emitAlwaysFalseCmp(methodVisitor)
            methodVisitor.visitJumpInsn(Opcodes.IF_ICMPNE, exitLabel)

            generateWhileLoop(methodVisitor);

            // If block

            if (Random.nextBoolean()){
                generateWhileLoop(methodVisitor)
            } else if (Random.nextBoolean()) {
                    if (rlen < Main.rlen) {
                        generateIfElse(methodVisitor, rlen+1);
                    };
            } else if (Random.nextBoolean()){
                generateIf(methodVisitor);
            } else{
                generateDoWhileLoop(methodVisitor)
            }

            methodVisitor.visitInsn(Opcodes.ICONST_0) // Push `0` onto the stack
            methodVisitor.visitMethodInsn(Opcodes.INVOKESTATIC, "java/lang/System", "exit", "(I)V", false)

            methodVisitor.visitJumpInsn(Opcodes.GOTO, exitLabel)


            // Else block
            methodVisitor.visitLabel(elseLabel)
            if (Random.nextBoolean()){
                    generateWhileLoop(methodVisitor)
            } else if (Random.nextBoolean()) {
                if (rlen < Main.rlen) {
                    generateIfElse(methodVisitor, rlen+1);
                };
            } else if (Random.nextBoolean()) {
                generateIf(methodVisitor);
            }


            // Exit label
            methodVisitor.visitLabel(exitLabel)
        }

        fun generateIf(methodVisitor: MethodVisitor) {
            // Define labels for if-else
            val exitLabel = Label()

            emitAlwaysFalseCmp(methodVisitor)
            methodVisitor.visitJumpInsn(Opcodes.IF_ICMPNE, exitLabel)

            // If block
            if (Main.rlen > 0){
                if (Random.nextBoolean()){
                    generateWhileLoop(methodVisitor)
                } else{
                    generateDoWhileLoop(methodVisitor)
                }
            }

            methodVisitor.visitLabel(exitLabel)
        }

        fun generateWhileLoop(methodVisitor: MethodVisitor) {
            // Define labels for while loop
            val loopStartLabel = Label()
            val loopEndLabel = Label()
            // Loop start
            methodVisitor.visitLabel(loopStartLabel)

            emitAlwaysFalseCmp(methodVisitor)
            methodVisitor.visitJumpInsn(Opcodes.IF_ICMPNE, loopEndLabel)

            // Loop body
            methodVisitor.visitInsn(Opcodes.ICONST_0) // Push `0` onto the stack
            methodVisitor.visitMethodInsn(Opcodes.INVOKESTATIC, "java/lang/System", "exit", "(I)V", false)

            // Jump back to loop start
            methodVisitor.visitJumpInsn(Opcodes.GOTO, loopStartLabel)

            // Loop end
            methodVisitor.visitLabel(loopEndLabel)
        }

        fun generateDoWhileLoop(methodVisitor: MethodVisitor) {
            // Define labels for do-while loop
            val loopStartLabel = Label()
            val loopEndLabel = Label()

            // Loop start
            methodVisitor.visitLabel(loopStartLabel)

            // Loop body
            methodVisitor.visitInsn(Opcodes.ICONST_0) // Push `0` onto the stack
            methodVisitor.visitMethodInsn(Opcodes.INVOKESTATIC, "java/lang/System", "exit", "(I)V", false)

            emitAlwaysFalseCmp(methodVisitor)
            methodVisitor.visitJumpInsn(Opcodes.IF_ICMPEQ, loopStartLabel)

            // Loop end
            methodVisitor.visitLabel(loopEndLabel)
        }

        public fun eval(methodVisitor: MethodVisitor) {
            // Store the random integer in a local variable (e.g., slot 1)
            //methodVisitor.visitVarInsn(Opcodes.ISTORE, 1)

            // Compare the two static fields
            //for (i in 0..1){

            generateIfElse(methodVisitor, 0);


            //}
        }
    }
}