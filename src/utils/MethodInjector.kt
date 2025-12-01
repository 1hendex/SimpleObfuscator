import org.objectweb.asm.*
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths
import javax.tools.JavaCompiler
import javax.tools.ToolProvider

object MethodInjector {

    /**
     * Inserts a method into the target class using the provided Java source code, method name, and descriptor.
     *
     * @param javaCode The Java source code containing the method.
     * @param methodName The name of the method to extract.
     * @param methodDescriptor The descriptor of the method to extract.
     * @param classVisitor The ClassVisitor to insert the method into.
     */
    @JvmStatic
    fun injectMethod(javaCode: String, methodName: String, methodDescriptor: String, classVisitor: ClassVisitor) {
        val targetInternal = Main.internalName.ifEmpty { Main.class_name.replace('.', '/') }
        injectMethods(javaCode, targetInternal, listOf(methodName to methodDescriptor), classVisitor)
    }

    @JvmStatic
    fun injectMethods(
        javaCode: String,
        internalName: String,
        methods: List<Pair<String, String>>,
        classVisitor: ClassVisitor
    ) {
        val tempRoot = Files.createTempDirectory("obf_inject_")
        val srcDir = tempRoot.resolve("src")
        val outDir = tempRoot.resolve("out")
        val relJavaPath = "$internalName.java"
        val tempJavaFile = srcDir.resolve(relJavaPath)
        val compiledClass = outDir.resolve("$internalName.class")

        try {
            Files.createDirectories(tempJavaFile.parent)
            Files.createDirectories(outDir)
            Files.write(tempJavaFile, javaCode.toByteArray(Charsets.UTF_8))

            compileJavaToBytecode(tempJavaFile.toFile(), outDir.toFile())

            val classBytes = Files.readAllBytes(compiledClass)
            val targets = methods.toSet()
            ClassReader(classBytes).accept(object : ClassVisitor(Opcodes.ASM9) {
                override fun visitMethod(
                    access: Int, name: String, descriptor: String, signature: String?, exceptions: Array<out String>?
                ): MethodVisitor? {
                    return if ((name to descriptor) in targets) {
                        classVisitor.visitMethod(access, name, descriptor, signature, exceptions)
                    } else null
                }
            }, 0)
        } finally {
            tempRoot.toFile().deleteRecursively()
        }
    }

    private fun compileJavaToBytecode(javaFile: File, outputDir: File) {
        if (!outputDir.exists()) {
            outputDir.mkdirs()
        }

        val compiler: JavaCompiler = ToolProvider.getSystemJavaCompiler()
            ?: throw IllegalStateException("JDK javac not found; run with a JDK instead of a JRE")

        val fileManager = compiler.getStandardFileManager(null, null, null)
        val success = fileManager.use { fm ->
            compiler.getTask(
                null, fm, null, listOf("--release", "8", "-Xlint:-options", "-d", outputDir.absolutePath), null,
                fm.getJavaFileObjects(javaFile)
            ).call()
        }

        if (!success) {
            throw RuntimeException("Java compilation failed")
        }
    }
}