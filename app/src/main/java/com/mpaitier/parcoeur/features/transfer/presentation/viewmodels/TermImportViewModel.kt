package com.mpaitier.parcoeur.features.transfer.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.chapter.domain.usecases.GetChapterUseCase
import com.mpaitier.parcoeur.features.definition.domain.usecases.AddDefinitionUseCase
import com.mpaitier.parcoeur.features.definition.domain.usecases.GetDefinitionsUseCase
import com.mpaitier.parcoeur.features.definition.domain.usecases.UpdateDefinitionUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.AddFlashcardUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.GetFlashcardsUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.UpdateFlashcardUseCase
import com.mpaitier.parcoeur.features.transfer.domain.entities.CustomSeparators
import com.mpaitier.parcoeur.features.transfer.domain.entities.DuplicatePolicy
import com.mpaitier.parcoeur.features.transfer.domain.entities.ExistingTerm
import com.mpaitier.parcoeur.features.transfer.domain.entities.ParsedTerm
import com.mpaitier.parcoeur.features.transfer.domain.entities.ParsedTermList
import com.mpaitier.parcoeur.features.transfer.domain.entities.SkippedLine
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermImportPlan
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermImportResult
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermSeparator
import com.mpaitier.parcoeur.features.transfer.domain.entities.TransferKind
import com.mpaitier.parcoeur.features.transfer.domain.repositories.TransferRepository
import com.mpaitier.parcoeur.features.transfer.domain.usecases.ImportTermsUseCase
import com.mpaitier.parcoeur.features.transfer.domain.usecases.ParseTermListUseCase
import com.mpaitier.parcoeur.features.transfer.domain.usecases.PlanTermImportUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ImportStep {
    // The text is typed, pasted or read from a file
    INPUT,

    // The entries read from it, to check before importing
    PREVIEW,
    DONE
}

enum class ImportError {
    // The picked file could not be read
    FILE,

    // The text gives no entry
    NOTHING_FOUND
}

// What the user chose; the rest of the state is computed from it
private data class ImportForm(
    val text: String = "",
    // null: found in the text
    val separator: TermSeparator? = null,
    // Separators typed by the user, used instead of separator when custom is true
    val custom: Boolean = false,
    val customTerm: String = "",
    val customRow: String = "",
    val joinLooseLines: Boolean = false,
    val kind: TransferKind = TransferKind.DEFINITIONS,
    val policy: DuplicatePolicy = DuplicatePolicy.SKIP,
    val step: ImportStep = ImportStep.INPUT,
    val parsed: ParsedTermList? = null,
    // Indexes in parsed.terms of the entries unchecked by the user
    val excluded: Set<Int> = emptySet(),
    val reading: Boolean = false,
    val importing: Boolean = false,
    val result: TermImportResult? = null,
    val error: ImportError? = null
)

// One entry of the preview. duplicate: its term is already in the chapter or
// higher in the list.
data class ImportRow(val index: Int, val term: ParsedTerm, val checked: Boolean, val duplicate: Boolean)

data class TermImportUiState(
    val chapterTitle: String = "",
    val text: String = "",
    val separator: TermSeparator? = null,
    // The separator really used: the chosen one or the one found
    val usedSeparator: TermSeparator? = null,
    val custom: Boolean = false,
    val customTerm: String = "",
    val customRow: String = "",
    val joinLooseLines: Boolean = false,
    val kind: TransferKind = TransferKind.DEFINITIONS,
    val policy: DuplicatePolicy = DuplicatePolicy.SKIP,
    val step: ImportStep = ImportStep.INPUT,
    val rows: List<ImportRow> = emptyList(),
    val skipped: List<SkippedLine> = emptyList(),
    val duplicateCount: Int = 0,
    val plan: TermImportPlan = TermImportPlan(emptyList(), emptyList(), 0),
    val reading: Boolean = false,
    val importing: Boolean = false,
    val result: TermImportResult? = null,
    val error: ImportError? = null
)

class TermImportViewModel(
    savedStateHandle: SavedStateHandle,
    getChapterUseCase: GetChapterUseCase,
    getDefinitionsUseCase: GetDefinitionsUseCase,
    getFlashcardsUseCase: GetFlashcardsUseCase,
    private val repository: TransferRepository,
    private val parseTermList: ParseTermListUseCase,
    private val planTermImport: PlanTermImportUseCase,
    private val importTerms: ImportTermsUseCase
) : ViewModel() {
    private val route = savedStateHandle.toRoute<Route.TermImport>()
    private val chapterId = route.chapterId

    private val form = MutableStateFlow(
        ImportForm(kind = if (route.flashcards) TransferKind.FLASHCARDS else TransferKind.DEFINITIONS)
    )

    val uiState: StateFlow<TermImportUiState> = combine(
        getChapterUseCase(chapterId),
        getDefinitionsUseCase(chapterId),
        getFlashcardsUseCase(chapterId),
        form
    ) { chapter, definitions, flashcards, current ->
        val existing = when (current.kind) {
            TransferKind.DEFINITIONS -> definitions.map { ExistingTerm(it.id, it.term, it.content) }
            TransferKind.FLASHCARDS -> flashcards.map { ExistingTerm(it.id, it.question, it.answer) }
        }
        val terms = current.parsed?.terms.orEmpty()
        val checked = terms.indices.filter { it !in current.excluded }
        val entries = checked.map { terms[it].entry }
        // Duplicates among the checked entries, as indexes of the whole list
        val duplicates = planTermImport.duplicates(entries, existing).mapTo(HashSet()) { checked[it] }
        TermImportUiState(
            chapterTitle = chapter?.title.orEmpty(),
            text = current.text,
            separator = current.separator,
            usedSeparator = current.parsed?.separator,
            custom = current.custom,
            customTerm = current.customTerm,
            customRow = current.customRow,
            joinLooseLines = current.joinLooseLines,
            kind = current.kind,
            policy = current.policy,
            step = current.step,
            rows = terms.mapIndexed { index, term ->
                ImportRow(index, term, checked = index !in current.excluded, duplicate = index in duplicates)
            },
            skipped = current.parsed?.skipped.orEmpty(),
            duplicateCount = duplicates.size,
            plan = planTermImport(entries, existing, current.policy),
            reading = current.reading,
            importing = current.importing,
            result = current.result,
            error = current.error
        )
    }.stateInViewModel(viewModelScope, TermImportUiState())

    fun setText(text: String) = form.update { it.copy(text = text, error = null) }

    fun onFilePicked(uri: String) {
        if (form.value.reading) return
        form.update { it.copy(reading = true, error = null) }
        viewModelScope.launch {
            val result = repository.readText(uri)
            form.update { current ->
                result.fold(
                    onSuccess = { text -> current.copy(text = text, reading = false) },
                    onFailure = { current.copy(reading = false, error = ImportError.FILE) }
                )
            }
            if (result.isSuccess) showPreview()
        }
    }

    // Reads the text and shows what it gives
    fun showPreview() {
        val current = form.value
        viewModelScope.launch {
            val parsed = parse(current)
            if (parsed.terms.isEmpty() && parsed.skipped.isEmpty()) {
                form.update { it.copy(error = ImportError.NOTHING_FOUND) }
            } else {
                form.update { it.copy(step = ImportStep.PREVIEW, parsed = parsed, excluded = emptySet(), error = null) }
            }
        }
    }

    // Back to the text, to correct it
    fun editText() = form.update { it.copy(step = ImportStep.INPUT, parsed = null, excluded = emptySet()) }

    fun setSeparator(separator: TermSeparator?) = reparse { it.copy(separator = separator, custom = false) }

    // The last option of the separators: the user types them
    fun useCustomSeparators() = reparse { it.copy(custom = true) }

    fun setCustomTerm(separator: String) = reparse { it.copy(customTerm = separator) }

    fun setCustomRow(separator: String) = reparse { it.copy(customRow = separator) }

    fun setJoinLooseLines(join: Boolean) = reparse { it.copy(joinLooseLines = join) }

    fun setKind(kind: TransferKind) = form.update { it.copy(kind = kind) }

    fun setPolicy(policy: DuplicatePolicy) = form.update { it.copy(policy = policy) }

    fun toggleRow(index: Int) = form.update {
        it.copy(excluded = if (index in it.excluded) it.excluded - index else it.excluded + index)
    }

    // Checks every entry, or unchecks them all when they already are
    fun toggleAll() = form.update { current ->
        val count = current.parsed?.terms?.size ?: 0
        current.copy(excluded = if (current.excluded.isEmpty()) (0 until count).toSet() else emptySet())
    }

    fun importList() {
        val state = uiState.value
        if (state.importing || state.plan.isEmpty) return
        form.update { it.copy(importing = true) }
        viewModelScope.launch {
            // Finished even if the screen is closed meanwhile
            val result = withContext(NonCancellable) { importTerms(chapterId, state.kind, state.plan) }
            form.update { it.copy(importing = false, result = result, step = ImportStep.DONE) }
        }
    }

    // A new list in the same chapter, with the same choices
    fun restart() = form.update {
        ImportForm(
            separator = it.separator,
            custom = it.custom,
            customTerm = it.customTerm,
            customRow = it.customRow,
            joinLooseLines = it.joinLooseLines,
            kind = it.kind,
            policy = it.policy
        )
    }

    // The options of the preview read the text again; the checked entries are reset
    private fun reparse(change: (ImportForm) -> ImportForm) {
        val current = change(form.value)
        form.value = current
        if (current.step != ImportStep.PREVIEW) return
        viewModelScope.launch {
            val parsed = parse(current)
            form.update { it.copy(parsed = parsed, excluded = emptySet()) }
        }
    }

    private suspend fun parse(input: ImportForm): ParsedTermList = withContext(Dispatchers.Default) {
        val custom = if (input.custom) CustomSeparators(term = input.customTerm, row = input.customRow) else null
        parseTermList(input.text, input.separator, input.joinLooseLines, custom)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TermImportViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    getChapterUseCase = GetChapterUseCase(AppContainer.chapterRepository),
                    getDefinitionsUseCase = GetDefinitionsUseCase(AppContainer.definitionRepository),
                    getFlashcardsUseCase = GetFlashcardsUseCase(AppContainer.flashcardRepository),
                    repository = AppContainer.transferRepository,
                    parseTermList = ParseTermListUseCase(),
                    planTermImport = PlanTermImportUseCase(),
                    importTerms = ImportTermsUseCase(
                        addDefinition = AddDefinitionUseCase(
                            AppContainer.definitionRepository,
                            AppContainer.chapterRepository
                        ),
                        updateDefinition = UpdateDefinitionUseCase(AppContainer.definitionRepository),
                        addFlashcard = AddFlashcardUseCase(
                            AppContainer.flashcardRepository,
                            AppContainer.chapterRepository
                        ),
                        updateFlashcard = UpdateFlashcardUseCase(AppContainer.flashcardRepository)
                    )
                )
            }
        }
    }
}
