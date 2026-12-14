package com.mpaitier.parcoeur.features.transfer.data.repositories

import android.content.Context
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.mpaitier.parcoeur.features.backup.data.files.safeFileName
import com.mpaitier.parcoeur.features.transfer.domain.entities.ExportFile
import com.mpaitier.parcoeur.features.transfer.domain.entities.SharedFile
import com.mpaitier.parcoeur.features.transfer.domain.repositories.TransferRepository
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val EXPORT_FOLDER = "exports"
private const val MAX_TEXT_BYTES = 5L * 1024 * 1024
private const val BYTE_ORDER_MARK = "\uFEFF"

// Reads the lists picked by the user and writes the exports in the cache of
// the app, shared through the FileProvider of the backups. Only the last
// export is kept.
class TransferRepositoryImpl(private val context: Context) : TransferRepository {
    private val authority = "${context.packageName}.backup"

    override suspend fun readText(uri: String): Result<String> = io {
        val stream = context.contentResolver.openInputStream(uri.toUri()) ?: throw IOException("No stream for $uri")
        decodeText(stream.use { it.readLimited(MAX_TEXT_BYTES) })
    }

    override suspend fun writeFile(file: ExportFile): Result<SharedFile> = io {
        val target = File(newExportFolder(), safeFileName(file.name) + "." + file.extension)
        target.writeBytes(bytesOf(file))
        SharedFile(uri = share(target), mimeType = mimeType(file.extension))
    }

    override suspend fun writeArchive(name: String, files: List<ExportFile>): Result<SharedFile> = io {
        val target = File(newExportFolder(), safeFileName(name) + ".zip")
        ZipOutputStream(target.outputStream().buffered()).use { zip ->
            files.forEach { file ->
                zip.putNextEntry(ZipEntry(safeFileName(file.name) + "." + file.extension))
                zip.write(bytesOf(file))
                zip.closeEntry()
            }
        }
        SharedFile(uri = share(target), mimeType = "application/zip")
    }

    // Excel only reads the accents of a CSV in UTF-8 when it starts with a byte order mark
    private fun bytesOf(file: ExportFile): ByteArray =
        (if (file.extension == "csv") BYTE_ORDER_MARK + file.content else file.content).toByteArray(Charsets.UTF_8)

    private fun mimeType(extension: String): String = if (extension == "csv") "text/csv" else "text/plain"

    private fun newExportFolder(): File = File(context.cacheDir, EXPORT_FOLDER).apply {
        deleteRecursively()
        mkdirs()
    }

    private fun share(file: File): String = FileProvider.getUriForFile(context, authority, file).toString()

    private suspend fun <T> io(block: () -> T): Result<T> = withContext(Dispatchers.IO) {
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: SecurityException) {
            Result.failure(e)
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        }
    }
}

// UTF-16 when the file says so (the "Unicode text" of Excel), UTF-8 when it
// is valid, and else Windows-1252, the encoding of the older CSV of Excel
internal fun decodeText(bytes: ByteArray): String {
    if (bytes.size >= 2) {
        val first = bytes[0].toInt() and 0xFF
        val second = bytes[1].toInt() and 0xFF
        if (first == 0xFF && second == 0xFE) return String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE)
        if (first == 0xFE && second == 0xFF) return String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
    }
    return try {
        bytes.decodeToString(throwOnInvalidSequence = true)
    } catch (_: CharacterCodingException) {
        String(bytes, Charset.forName("windows-1252"))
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
        if (output.size() > limit) throw IOException("File larger than $limit bytes")
    }
    return output.toByteArray()
}
