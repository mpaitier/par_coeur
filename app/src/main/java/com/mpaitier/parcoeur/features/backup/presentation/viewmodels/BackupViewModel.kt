package com.mpaitier.parcoeur.features.backup.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.backup.domain.entities.AccountBackup
import com.mpaitier.parcoeur.features.backup.domain.entities.BackupError
import com.mpaitier.parcoeur.features.backup.domain.entities.BackupException
import com.mpaitier.parcoeur.features.backup.domain.entities.BackupFolderNames
import com.mpaitier.parcoeur.features.backup.domain.entities.BackupFormat
import com.mpaitier.parcoeur.features.backup.domain.entities.ImportSummary
import com.mpaitier.parcoeur.features.backup.domain.repositories.BackupRepository
import com.mpaitier.parcoeur.features.backup.domain.usecases.ExportBackupUseCase
import com.mpaitier.parcoeur.features.backup.domain.usecases.ImportBackupUseCase
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import com.mpaitier.parcoeur.features.year.domain.repositories.YearRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class BackupUiState(
    val exporting: BackupFormat? = null,
    // File to share, set once an export is written; cleared when the share sheet opens
    val exportedUri: String? = null,
    val exportedFormat: BackupFormat? = null,
    val reading: Boolean = false,
    // Backup read from the picked file, waiting for the confirmation
    val pending: AccountBackup? = null,
    val importing: Boolean = false,
    val imported: ImportSummary? = null,
    val error: BackupError? = null
) {
    val isWorking: Boolean get() = exporting != null || reading || importing
}

// A year and one of its periods where at least one course is listed: the
// screen names their folders in the ZIP
data class BackupPlace(val year: StudyYear, val period: Int)

class BackupViewModel(
    years: YearRepository,
    courses: CourseRepository,
    private val repository: BackupRepository,
    private val exportBackup: ExportBackupUseCase,
    private val importBackup: ImportBackupUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(BackupUiState())
    val state: StateFlow<BackupUiState> = _state.asStateFlow()

    val places: StateFlow<List<BackupPlace>> = combine(years.getYears(), courses.getCourses()) { yearList, courseList ->
        val byId = yearList.associateBy { it.id }
        courseList.mapNotNull { course -> byId[course.yearId]?.let { BackupPlace(it, course.period) } }.distinct()
    }.stateInViewModel(viewModelScope, emptyList())

    private var job: Job? = null

    fun export(format: BackupFormat, folders: BackupFolderNames) {
        if (_state.value.isWorking) return
        _state.value = BackupUiState(exporting = format)
        job = viewModelScope.launch {
            val result = exportBackup(format, folders)
            _state.value = result.fold(
                onSuccess = { BackupUiState(exportedUri = it, exportedFormat = format) },
                onFailure = { BackupUiState(error = it.backupError()) }
            )
        }
    }

    fun onShared() = _state.update { it.copy(exportedUri = null) }

    fun onFilePicked(uri: String) {
        if (_state.value.isWorking) return
        _state.value = BackupUiState(reading = true)
        job = viewModelScope.launch {
            val result = repository.read(uri)
            _state.value = result.fold(
                onSuccess = { BackupUiState(pending = it) },
                onFailure = { BackupUiState(error = it.backupError()) }
            )
        }
    }

    fun confirmImport() {
        val backup = _state.value.pending ?: return
        _state.value = BackupUiState(importing = true)
        job = viewModelScope.launch {
            // Finished even if the screen is closed meanwhile: a half import
            // would leave courses without some of their chapters
            val summary = withContext(NonCancellable) { importBackup(backup) }
            _state.value = BackupUiState(imported = summary)
        }
    }

    fun cancel() {
        if (_state.value.importing) return
        job?.cancel()
        _state.value = BackupUiState()
    }

    private fun Throwable.backupError(): BackupError = (this as? BackupException)?.error ?: BackupError.FILE

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                BackupViewModel(
                    years = AppContainer.yearRepository,
                    courses = AppContainer.courseRepository,
                    repository = AppContainer.backupRepository,
                    exportBackup = AppContainer.exportBackupUseCase(),
                    importBackup = AppContainer.importBackupUseCase()
                )
            }
        }
    }
}
