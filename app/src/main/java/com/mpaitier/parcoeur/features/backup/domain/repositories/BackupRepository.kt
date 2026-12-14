package com.mpaitier.parcoeur.features.backup.domain.repositories

import com.mpaitier.parcoeur.features.backup.domain.entities.AccountBackup
import com.mpaitier.parcoeur.features.backup.domain.entities.BackupFolderNames

// Backup files on the phone. The returned addresses are content:// URIs that
// other apps (mail, Drive...) can read when the file is shared.
interface BackupRepository {
    suspend fun writeJson(backup: AccountBackup): Result<String>

    suspend fun writeZip(backup: AccountBackup, folders: BackupFolderNames): Result<String>

    // A JSON file of the app, or a ZIP of the app (its JSON is read)
    suspend fun read(uri: String): Result<AccountBackup>
}
