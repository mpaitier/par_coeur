package com.mpaitier.parcoeur.features.backup.data.repositories

import android.content.Context
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.mpaitier.parcoeur.features.backup.data.files.ArchiveEntry
import com.mpaitier.parcoeur.features.backup.data.files.BACKUP_JSON_NAME
import com.mpaitier.parcoeur.features.backup.data.files.backupJson
import com.mpaitier.parcoeur.features.backup.data.files.buildArchive
import com.mpaitier.parcoeur.features.backup.data.mappers.toBackup
import com.mpaitier.parcoeur.features.backup.data.mappers.toModel
import com.mpaitier.parcoeur.features.backup.data.models.BACKUP_APP
import com.mpaitier.parcoeur.features.backup.data.models.BACKUP_VERSION
import com.mpaitier.parcoeur.features.backup.data.models.BackupModel
import com.mpaitier.parcoeur.features.backup.domain.entities.AccountBackup
import com.mpaitier.parcoeur.features.backup.domain.entities.BackupError
import com.mpaitier.parcoeur.features.backup.domain.entities.BackupException
import com.mpaitier.parcoeur.features.backup.domain.entities.BackupFolderNames
import com.mpaitier.parcoeur.features.backup.domain.repositories.BackupRepository
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException

private const val EXPORT_FOLDER = "backups"
private const val IMPORT_FOLDER = "backup-import"
private const val MAX_JSON_BYTES = 50L * 1024 * 1024
private const val MAX_IMAGE_BYTES = 15L * 1024 * 1024
private const val TIMEOUT_MILLIS = 20_000

// Writes the backups in the cache of the app (cleared by the system when it
// needs room) and shares them through a FileProvider. Only the last export
// is kept.
class BackupRepositoryImpl(private val context: Context) : BackupRepository {
    private val authority = "${context.packageName}.backup"

    override suspend fun writeJson(backup: AccountBackup): Result<String> = io {
        val file = newExportFile("json")
        file.writeText(backupJson.encodeToString(BackupModel.serializer(), backup.toModel()))
        share(file)
    }

    override suspend fun writeZip(backup: AccountBackup, folders: BackupFolderNames): Result<String> = io {
        val file = newExportFile("zip")
        ZipOutputStream(file.outputStream().buffered()).use { zip ->
            buildArchive(backup, folders).forEach { entry ->
                ensureActive()
                val bytes = when (entry) {
                    is ArchiveEntry.Text -> entry.content.toByteArray()

                    // An image whose file no longer exists is left out
                    is ArchiveEntry.Image -> download(entry.url) ?: return@forEach
                }
                zip.putNextEntry(ZipEntry(entry.path))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        share(file)
    }

    override suspend fun read(uri: String): Result<AccountBackup> = io {
        val folder = File(context.cacheDir, IMPORT_FOLDER).apply {
            deleteRecursively()
            mkdirs()
        }
        val resolver = context.contentResolver
        val parsed = uri.toUri()
        val isZip = resolver.openInputStream(parsed)?.use { stream ->
            stream.read() == 'P'.code && stream.read() == 'K'.code
        } ?: throw BackupException(BackupError.FILE)

        val stream = resolver.openInputStream(parsed) ?: throw BackupException(BackupError.FILE)
        if (!isZip) return@io parse(stream.use { it.readLimited(MAX_JSON_BYTES) }).toBackup()

        var json: ByteArray? = null
        val files = HashMap<String, String>()
        ZipInputStream(stream.buffered()).use { zip ->
            generateSequence { zip.nextEntry }.filterNot { it.isDirectory }.forEach { entry ->
                // The names of the ZIP are only used as keys: every file is
                // written under a name chosen here, never outside the folder
                if (entry.name.substringAfterLast('/') == BACKUP_JSON_NAME && json == null) {
                    json = zip.readLimited(MAX_JSON_BYTES)
                } else if (entry.name.contains("images/")) {
                    val target = File(folder, "${files.size + 1}.img")
                    target.writeBytes(zip.readLimited(MAX_IMAGE_BYTES))
                    files["images/" + entry.name.substringAfterLast("images/")] = target.toUri().toString()
                }
            }
        }
        parse(json ?: throw BackupException(BackupError.NOT_A_BACKUP)).toBackup(files)
    }

    private fun parse(bytes: ByteArray): BackupModel {
        val model = try {
            backupJson.decodeFromString(BackupModel.serializer(), bytes.decodeToString())
        } catch (e: SerializationException) {
            throw BackupException(BackupError.NOT_A_BACKUP, e)
        } catch (e: IllegalArgumentException) {
            throw BackupException(BackupError.NOT_A_BACKUP, e)
        }
        if (model.app != BACKUP_APP) throw BackupException(BackupError.NOT_A_BACKUP)
        if (model.version > BACKUP_VERSION) throw BackupException(BackupError.NEWER_VERSION)
        return model
    }

    private fun newExportFile(extension: String): File {
        val folder = File(context.cacheDir, EXPORT_FOLDER).apply {
            deleteRecursively()
            mkdirs()
        }
        return File(folder, "par-coeur-${LocalDate.now()}.$extension")
    }

    private fun share(file: File): String = FileProvider.getUriForFile(context, authority, file).toString()

    // null when the server no longer has the file
    private fun download(url: String): ByteArray? {
        val connection = try {
            (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = TIMEOUT_MILLIS
                readTimeout = TIMEOUT_MILLIS
            }
        } catch (e: IOException) {
            throw BackupException(BackupError.NETWORK, e)
        }
        return try {
            when (connection.responseCode) {
                HttpURLConnection.HTTP_OK -> connection.inputStream.use { it.readLimited(MAX_IMAGE_BYTES) }
                HttpURLConnection.HTTP_NOT_FOUND, HttpURLConnection.HTTP_FORBIDDEN -> null
                else -> throw BackupException(BackupError.NETWORK)
            }
        } catch (e: IOException) {
            throw BackupException(BackupError.NETWORK, e)
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun <T> io(block: suspend CoroutineScope.() -> T): Result<T> = withContext(Dispatchers.IO) {
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: BackupException) {
            Result.failure(e)
        } catch (e: IOException) {
            Result.failure(BackupException(BackupError.FILE, e))
        } catch (e: SecurityException) {
            Result.failure(BackupException(BackupError.FILE, e))
        }
    }
}

// Refuses a file too big for the memory of the phone
private fun InputStream.readLimited(limit: Long): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    while (true) {
        val read = read(buffer)
        if (read < 0) break
        output.write(buffer, 0, read)
        if (output.size() > limit) throw BackupException(BackupError.NOT_A_BACKUP)
    }
    return output.toByteArray()
}
