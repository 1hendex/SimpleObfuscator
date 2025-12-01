package units

import Main.is_public
import MethodInjector
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.Opcodes

class XorGen {
    companion object{
        public fun eval(classVisitor: ClassVisitor) {
            val targetInternal = Main.internalName.ifEmpty { Main.class_name.replace('.', '/') }
            val pkg = targetInternal.substringBeforeLast('/', "")
            val simpleName = targetInternal.substringAfterLast('/')
            val pkgDecl = if (pkg.isNotEmpty()) "package ${pkg.replace('/', '.')};\n" else ""

            var code = """
$pkgDecl
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

@public class @input {

    public static int rotateLeft(int value, int n) {
        return ((value << n) | (value >>> (8 - n))) & 0xFF;
    }

    public static int rotateRight(int value, int n) {
        return ((value >>> n) | (value << (8 - n))) & 0xFF;
    }

    public static short extendU8ToU16(int value) {
        int first4Bits = (value >> 4);
        int last4Bits = value & 0x0F;
        int randomBits = 0; // rng.nextInt(256); // Random value between 0 and 255
        return (short) ((first4Bits << 12) | (randomBits << 4) | last4Bits);
    }

    public static int extractU8FromU16(short value) {
        int first4Bits = (value >> 12) & 0x0F;
        int last4Bits = value & 0x0F;
        return (first4Bits << 4) | last4Bits;
    }

    public static int encryptByte(int value, int key) {
        value = rotateLeft(value, 5);
        value = value ^ key;
        value = rotateRight(value, 3);
        return value;
    }

    public static int decryptByte(int value, int key) {
        value = rotateLeft(value, 3);
        value = value ^ key;
        value = rotateRight(value, 5);
        return value;
    }

    public static byte[] encrypt(byte[] data, int key) {
        List<Short> encryptedData = new ArrayList<>();
        for (byte b : data) {
            encryptedData.add(extendU8ToU16(encryptByte(b & 0xFF, key)));
        }

        byte[] output = new byte[encryptedData.size() * 2];
        for (int i = 0; i < encryptedData.size(); i++) {
            short val = encryptedData.get(i);
            output[2 * i] = (byte) (val >> 8);
            output[2 * i + 1] = (byte) val;
        }
        return output;
    }

    public static String decrypt(ArrayList<Byte> data, byte xkey) {
        int key = (int)xkey;
        byte[] byteArray = new byte[data.size()];
        for (int i = 0; i < data.size(); i++) {
            byteArray[i] = data.get(i);
        }
    
        List<Short> encryptedData = new ArrayList<>();
        for (int i = 0; i < byteArray.length; i += 2) {
            short val = (short) ((byteArray[i] << 8) | (byteArray[i + 1] & 0xFF));
            encryptedData.add(val);
        }

        byte[] decryptedData = new byte[encryptedData.size()];
        for (int i = 0; i < encryptedData.size(); i++) {
            decryptedData[i] = (byte) (decryptByte(extractU8FromU16(encryptedData.get(i)), key) & 0xFF);
        }
        return new String(decryptedData, StandardCharsets.UTF_8);
    }


}
                
            """.replace("@input", simpleName);

            if (is_public == 1){
                code = code.replace("@public", "public");
            }else{
                code = code.replace("@public", "");
            }

            MethodInjector.injectMethods(
                code,
                targetInternal,
                listOf(
                    "rotateLeft" to "(II)I",
                    "rotateRight" to "(II)I",
                    "extractU8FromU16" to "(S)I",
                    "decryptByte" to "(II)I",
                    "decrypt" to "(Ljava/util/ArrayList;B)Ljava/lang/String;"
                ),
                classVisitor
            )
        }
    }
}