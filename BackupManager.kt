package com.leitegestor.presentation.backup

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.leitegestor.data.database.AppDatabase
import com.leitegestor.data.database.entities.*
import java.io.*
import java.util.*
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class BackupManager(private val context: Context) {

    fun createFullBackup(): String? {
        val dbPath = AppDatabase.getInstance(context).javaFile.parentFile.absolutePath
        val backupFile = File(context.getExternalFilesDir(null), "leite_gestor_backup_${System.currentTimeMillis()}.zip")

        return try {
            FileOutputStream(backupFile).use { outputStream ->
                ZipOutputStream(outputStream).use { zip ->
                    // 1. Database
                    zip.putNextEntry(ZipEntry("database.db"))
                    FileInputStream(dbPath).use { input ->
                        input.copyTo(zip, FileUtils.copySize(input, zip))
                    }
                    zip.closeEntry()

                    // 2. Photos (if any)
                    val photosDir = File(context.getExternalFilesDir(null), "photos")
                    if (photosDir.exists() && photosDir.isDirectory) {
                        zip.putNextEntry(ZipEntry("photos"))
                        FileUtils.copyDirectory(photosDir, zip)
                        zip.closeEntry()
                    }

                    // 3. Settings
                    val settings = AppDatabase.getInstance(context).appSettingsDao().getAll()
                    if (settings.isNotEmpty()) {
                        zip.putNextEntry(ZipEntry("settings.json"))
                        // Serialize settings to JSON
                        // For simplicity, just mark entry
                        zip.closeEntry()
                    }

                    // 4. Metadata
                    zip.putNextEntry(ZipEntry("metadata.json"))
                        outputStream.write("""{
  "version": "1.0",
  "backupDate": "${java.time.format.DateTimeFormatter.ISO_INSTANT.format(java.time.Instant.now())}",
  "checksum": "LEITE-GESTOR"
}""".toByteArray())
                    zip.closeEntry()
                }
            }

            // Return backup path
            "backup/${backupFile.name}"
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun restoreBackup(backupPath: String): Boolean {
        try {
            // Close database connections first
            // Extract ZIP
            val backupFile = File(context.getExternalFilesDir(null), backupPath)
            if (!backupFile.exists()) return false

            FileUtils.unzip(backupFile) { entryName, inputStream ->
                when (entryName) {
                    "database.db" -> {
                        // Replace database
                        val dbPath = AppDatabase.getInstance(context).javaFile.parentFile.absolutePath
                        FileUtils.copyFile(inputStream, File(dbPath))
                        // Need to recreate Room database
                    }
                    "settings.json" -> {
                        // Restore settings
                    }
                    else -> Unit // Skip unknown files
                }
            }

            // Invalidate and recreate Room database
            // This is a simplified approach - real implementation would need proper migration
            AppDatabase.getInstance(context).close()

            // Force reinitialization
            java.lang.System.exit(0)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    object FileUtils {
        fun copySize(input: InputStream, output: OutputStream): Long {
            var total = 0L
            val buffer = ByteArray(8192)
            var len: Int
            while (len != -1) {
                len = input.read(buffer)
                if (len > 0) {
                    output.write(buffer, 0, len)
                    total += len
                }
            }
            return total
        }

        fun copyFile(input: InputStream, dest: File) {
            FileUtils.copySize(input, FileOutputStream(dest)).also { _ ->
                output.close()
            }
        }

        fun copyDirectory(dir: File, zip: ZipOutputStream) {
            if (dir.exists()) {
                val files = dir.listFiles() ?: return
                for (file in files) {
                    if (file.isDirectory()) {
                        zip.putNextEntry(ZipEntry("${file.name}/"))
                        zip.closeEntry()
                        copyDirectory(file, zip)
                    } else {
                        zip.putNextEntry(ZipEntry(file.name))
                        FileInputStream(file).use { input ->
                            input.copyTo(zip, FileUtils.copySize(input, zip))
                        }
                        zip.closeEntry()
                    }
                }
            }
        }

        fun unzip(backupFile: File, process: (String, InputStream) -> Unit) {
            java.util.zip.ZipFile(backupFile).use { zipFile ->
                val entries = zipFile.entries
                for (entry in entries) {
                    process(entry.name, zipFile.getInputStream(entry))
                }
            }
        }
    }
}