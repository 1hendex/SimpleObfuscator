package utils

import java.io.FileOutputStream
import java.io.IOException

class FileWriter {
    companion object {
        public fun writeBinaryFile(filePath: String, data: ByteArray) {
            try {
                FileOutputStream(filePath).use { fos ->
                    fos.write(data)
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }
}