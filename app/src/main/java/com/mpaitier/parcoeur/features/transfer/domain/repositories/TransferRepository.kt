package com.mpaitier.parcoeur.features.transfer.domain.repositories

import com.mpaitier.parcoeur.features.transfer.domain.entities.ExportFile
import com.mpaitier.parcoeur.features.transfer.domain.entities.SharedFile

// Files read for an import and written for an export
interface TransferRepository {
    // Text of a file chosen by the user (uri given by the file picker)
    suspend fun readText(uri: String): Result<String>

    suspend fun writeFile(file: ExportFile): Result<SharedFile>

    // The files in one ZIP named name
    suspend fun writeArchive(name: String, files: List<ExportFile>): Result<SharedFile>
}
