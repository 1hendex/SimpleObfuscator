package features

import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import src.utils.EncryptionUtils
import java.util.Arrays

class StringObfuscation {
    companion object{
        public fun eval(methodVisitor: MethodVisitor, value: String){

            val bytes = EncryptionUtils.encrypt(value.toByteArray(Charsets.UTF_8), 1)

            // Create a new ArrayList
            methodVisitor.visitTypeInsn(Opcodes.NEW, "java/util/ArrayList")
            methodVisitor.visitInsn(Opcodes.DUP)
            methodVisitor.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/util/ArrayList", "<init>", "()V", false)

            // Add each byte to the ArrayList
            for (byte in bytes) {
               methodVisitor.visitInsn(Opcodes.DUP) // Duplicate the ArrayList reference
                methodVisitor.visitIntInsn(Opcodes.BIPUSH, byte.toInt()) // Push the byte value onto the stack
                methodVisitor.visitMethodInsn(Opcodes.INVOKESTATIC, "java/lang/Byte", "valueOf", "(B)Ljava/lang/Byte;", false) // Convert byte to Byte
                methodVisitor.visitMethodInsn(Opcodes.INVOKEINTERFACE, "java/util/List", "add", "(Ljava/lang/Object;)Z", true) // Add to ArrayList
                methodVisitor.visitInsn(Opcodes.POP) // Pop the boolean result from the stack
           }


            methodVisitor.visitIntInsn(Opcodes.BIPUSH, 1);

            // Invoke the decrypt method
            val ownerInternal = Main.internalName.ifEmpty { Main.class_name.replace('.', '/') }
            methodVisitor.visitMethodInsn(
               Opcodes.INVOKESTATIC,
                ownerInternal,
                "decrypt",
                "(Ljava/util/ArrayList;B)Ljava/lang/String;",
                false
            );

        }
    }
}


/*

import kotlin.random.Random

fun rotateLeft(value: UByte, n: UByte): UByte {
    val nInt = n.toInt()
    return ((value.toUInt() shl nInt) or (value.toUInt() shr (8 - nInt))).toUByte()
}

fun rotateRight(value: UByte, n: UByte): UByte {
    val nInt = n.toInt()
    return ((value.toUInt() shr nInt) or (value.toUInt() shl (8 - nInt))).toUByte()
}

fun extractU8FromU16(value: UShort): UByte {
    val first4Bits = ((value.toUInt() shr 12) and 0x0F).toUByte()
    val last4Bits = (value.toUInt() and 0x0F).toUByte()
    return ((first4Bits.toUInt() shl 4) or last4Bits.toUInt()).toUByte()
}

fun decryptByte(value: UByte, key: UByte): UByte {
    var value = rotateLeft(value, 3u)
    value = (value.toUInt() xor key.toUInt()).toUByte()
    value = rotateRight(value, 5u)
    return value
}
fun decrypt(data: List<UByte>, key: UByte): List<UByte> {
    val encryptedData = data.chunked(2) { chunk ->
        (chunk[0].toUInt() or (chunk[1].toUInt() shl 8)).toUShort()
    }
    return encryptedData.map { decryptByte(extractU8FromU16(it), key) }
}

fun main() {
    val data = "decrypted_data.push(decrypt_byte(extract_u8_from_u16(byte), key))"
    val edata = encrypt(data.encodeToUByteArray().toList(), 77u)

    println("$data -> ${edata.joinToString("") { "%02x".format(it) }} -> ${decrypt(edata, 77u).toByteArray().decodeToString()}")
}
 */