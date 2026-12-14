package com.mpaitier.parcoeur.features.transfer.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.features.transfer.domain.entities.ExportFormat
import com.mpaitier.parcoeur.features.transfer.domain.entities.SharedFile
import com.mpaitier.parcoeur.features.transfer.domain.entities.TransferKind
import com.mpaitier.parcoeur.features.transfer.domain.repositories.TransferRepository
import com.mpaitier.parcoeur.features.transfer.domain.usecases.BuildTermExportUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// What is exported: one chapter, or every chapter of a course
sealed interface ExportTarget {
    val key: String

    data class Chapter(val chapterId: String) : ExportTarget {
        override val key: String get() = "export-chapter-$chapterId"
    }

    data class Course(val courseId: String) : ExportTarget {
        override val key: String get() = "export-course-$courseId"
    }
}

// What the share sheet of Android receives: a file, or the text itself (which
// the sheet also offers to copy)
sealed interface SharedExport {
    data class File(val file: SharedFile) : SharedExport

    data class Text(val text: String) : SharedExport
}

enum class ExportError {
    // Nothing of the chosen kind to export
    EMPTY,

    // The file could not be written
    FILE
}

data class TermExportUiState(
    val isWorking: Boolean = false,
    // Set once the export is ready; cleared when the share sheet opens
    val shared: SharedExport? = null,
    val error: ExportError? = null
)

class TermExportViewModel(
    private val target: ExportTarget,
    private val buildExport: BuildTermExportUseCase,
    private val repository: TransferRepository
) : ViewModel() {
    private val _state = MutableStateFlow(TermExportUiState())
    val state: StateFlow<TermExportUiState> = _state.asStateFlow()

    // asText: the list goes to the share sheet as text instead of a file (one chapter only)
    fun export(kind: TransferKind, format: ExportFormat, asText: Boolean = false) {
        if (_state.value.isWorking) return
        _state.value = TermExportUiState(isWorking = true)
        viewModelScope.launch {
            _state.value = when (target) {
                is ExportTarget.Chapter -> {
                    val file = buildExport.chapter(target.chapterId, kind, format)
                    when {
                        file == null -> TermExportUiState(error = ExportError.EMPTY)

                        asText && file.content.length <= MAX_SHARED_TEXT_LENGTH -> {
                            TermExportUiState(shared = SharedExport.Text(file.content))
                        }

                        else -> fileState(repository.writeFile(file))
                    }
                }

                is ExportTarget.Course -> {
                    val export = buildExport.course(target.courseId, kind, format)
                    if (export == null) {
                        TermExportUiState(error = ExportError.EMPTY)
                    } else {
                        fileState(repository.writeArchive(export.name, export.files))
                    }
                }
            }
        }
    }

    fun onShared() = _state.update { it.copy(shared = null) }

    fun clearError() = _state.update { it.copy(error = null) }

    private fun fileState(result: Result<SharedFile>): TermExportUiState = result.fold(
        onSuccess = { TermExportUiState(shared = SharedExport.File(it)) },
        onFailure = { TermExportUiState(error = ExportError.FILE) }
    )

    companion object {
        // Beyond, the text is too big to go through an intent: it is shared as a file
        private const val MAX_SHARED_TEXT_LENGTH = 100_000

        fun factory(target: ExportTarget): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TermExportViewModel(
                    target = target,
                    buildExport = BuildTermExportUseCase(
                        courses = AppContainer.courseRepository,
                        chapters = AppContainer.chapterRepository,
                        definitions = AppContainer.definitionRepository,
                        flashcards = AppContainer.flashcardRepository
                    ),
                    repository = AppContainer.transferRepository
                )
            }
        }
    }
}
