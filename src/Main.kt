import hooks.JumpHook
import hooks.LoadConstHook
import hooks.MethodCallHook
import hooks.MethodHook
import org.objectweb.asm.*
import units.XorGen
import kotlin.system.exitProcess


object Main {

    public var file_name = "";
    public var class_name = "";
    public var output_name = "";
    public var trash_len = 0;
    public var rlen = 0;
    public var trash_on_method_call = 0;
    public var trash_on_load_const = 0;
    public var trash_on_jump = 0;
    public var is_public = 0;

    public var version: Int = 0
    public var access: Int = 0
    public var name: String?  = null
    public var internalName: String = ""
    public var superName: String? = null
    public var interfaces: Array<String>? = null

    @JvmStatic
    fun main(args: Array<String>) {


        if (args.isNotEmpty()) {
            file_name = args[0];
            class_name = args[1];
            output_name = args[2];
            trash_len = args[3].toInt();
            rlen = args[4].toInt();
            trash_on_method_call = args[5].toInt();
            trash_on_load_const = args[6].toInt();
            trash_on_jump = args[7].toInt();
            is_public = args[8].toInt();

        } else {
            exitProcess(0);
        }

        val src = utils.FileReader.readBinaryFile(file_name)
        requireNotNull(src)
        val classReader = ClassReader(src)
        val classWriter = object : ClassWriter(COMPUTE_FRAMES) {
            override fun getCommonSuperClass(type1: String, type2: String): String {
                return try {
                    super.getCommonSuperClass(type1, type2)
                } catch (_: Throwable) {
                    "java/lang/Object"
                }
            }
        }

        val jumpHook = JumpHook()
        val loadConstHook = LoadConstHook()
        val methodCallHook = MethodCallHook()
        val methodHook = MethodHook()

        // Single-pass ClassVisitor avoids feeding injected instructions back into hooks
        val obfuscatingVisitor = object : ClassVisitor(Opcodes.ASM9, classWriter) {
            override fun visit(
                version: Int,
                access: Int,
                name: String,
                signature: String?,
                superName: String?,
                interfaces: Array<String>?
            ) {
                this@Main.version = version
                this@Main.access = access
                this@Main.name = name
                this@Main.internalName = name
                this@Main.superName = superName
                this@Main.interfaces = interfaces
                super.visit(version, access, name, null, superName, interfaces)
            }

            override fun visitEnd() {
                // Inject xor decrypt functions through obfuscatingVisitor so they also get flow-obfuscated once
                XorGen.eval(this)
                super.visitEnd()
            }

            override fun visitMethod(
                access: Int,
                name: String,
                descriptor: String?,
                signature: String?,
                exceptions: Array<String>?
            ): MethodVisitor {
                methodHook.eval(super.cv, access, name, descriptor, signature, exceptions)
                return object : MethodVisitor(Opcodes.ASM9, super.visitMethod(access, name, descriptor, signature, exceptions)) {
                    override fun visitLdcInsn(value: Any) {
                        loadConstHook.eval(super.mv, value)
                    }

                    override fun visitJumpInsn(opcode: Int, label: Label) {
                        jumpHook.eval(super.mv, opcode, label)
                    }

                    override fun visitMethodInsn(
                        opcode: Int,
                        owner: String,
                        name: String,
                        descriptor: String,
                        isInterface: Boolean
                    ) {
                        methodCallHook.eval(super.mv, opcode, owner, name, descriptor, isInterface)
                    }
                }
            }
        }

        classReader.accept(obfuscatingVisitor, ClassReader.SKIP_DEBUG)

        // Write the modified class to a file
        utils.FileWriter.writeBinaryFile(output_name, classWriter.toByteArray())
    }

}