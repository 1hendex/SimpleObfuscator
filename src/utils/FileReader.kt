package utils

import java.io.File
import java.io.FileInputStream
import java.io.IOException

class FileReader {
    companion object{
        fun readBinaryFile(filePath: String): ByteArray? {
            val file = File(filePath)
            return try {
                FileInputStream(file).use { fis ->
                    // Create a byte array to hold the file contents
                    val fileBytes = ByteArray(file.length().toInt())

                    // Read the file into the byte array
                    fis.read(fileBytes)

                    fileBytes
                }
            } catch (e: IOException) {
                e.printStackTrace()
                null
            }
        }
    }
}