package com.mpaitier.parcoeur.features.backup.domain.usecases

import com.mpaitier.parcoeur.features.backup.domain.entities.BackupFolderNames
import com.mpaitier.parcoeur.features.backup.domain.entities.BackupFormat
import com.mpaitier.parcoeur.features.backup.domain.repositories.BackupRepository

// Builds the backup and writes it in the chosen format. Returns the address
// of the file, to share.
class ExportBackupUseCase(private val build: BuildBackupUseCase, private val repository: BackupRepository) {
    suspend operator fun invoke(format: BackupFormat, folders: BackupFolderNames): Result<String> {
        val backup = build()
        return when (format) {
            BackupFormat.JSON -> repository.writeJson(backup)
            BackupFormat.ZIP -> repository.writeZip(backup, folders)
        }
    }
}
