package com.mpaitier.parcoeur.features.course.presentation.viewmodels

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
import com.mpaitier.parcoeur.features.color.domain.usecases.AddRecentColorUseCase
import com.mpaitier.parcoeur.features.color.domain.usecases.GetRecentColorsUseCase
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.usecases.AddCourseUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.AddTeacherUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.DeleteCourseUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.GetCoursesProgressUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.GetPlaceCoursesUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.MoveCourseUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.RemoveTeacherUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.RenameTeacherUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.SetCourseVisibilityUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.UpdateCourseUseCase
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.domain.usecases.GetNextDeadlinesUseCase
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import com.mpaitier.parcoeur.features.learning.domain.entities.ReviewStats
import com.mpaitier.parcoeur.features.learning.domain.usecases.GetReviewStatsUseCase
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import com.mpaitier.parcoeur.features.year.domain.usecases.AddYearUseCase
import com.mpaitier.parcoeur.features.year.domain.usecases.ClearLastPlaceUseCase
import com.mpaitier.parcoeur.features.year.domain.usecases.GetYearsUseCase
import com.mpaitier.parcoeur.features.year.domain.usecases.SaveLastPlaceUseCase
import com.mpaitier.parcoeur.features.year.presentation.components.YearDraft
import com.mpaitier.parcoeur.navigation.Route
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class CourseListItem(
    val course: Course,
    val progress: LearningProgress,
    val nextDeadline: Deadline?,
    val stats: ReviewStats = ReviewStats.EMPTY
)

data class CourseListUiState(
    // Where these courses live; year is null for the courses without a year,
    // and while the years are loading
    val place: YearPlace = YearPlace.UNPLACED,
    val year: StudyYear? = null,
    // Every year of the user, to move a course to another one
    val years: List<StudyYear> = emptyList(),
    val courses: List<CourseListItem> = emptyList(),
    val recentColors: List<Int> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val isLoading: Boolean = true
)

class CourseListViewModel(
    savedStateHandle: SavedStateHandle,
    getPlaceCoursesUseCase: GetPlaceCoursesUseCase,
    getYearsUseCase: GetYearsUseCase,
    saveLastPlaceUseCase: SaveLastPlaceUseCase,
    private val clearLastPlaceUseCase: ClearLastPlaceUseCase,
    private val moveCourseUseCase: MoveCourseUseCase,
    private val addYearUseCase: AddYearUseCase,
    getCoursesProgressUseCase: GetCoursesProgressUseCase,
    getReviewStatsUseCase: GetReviewStatsUseCase,
    getNextDeadlinesUseCase: GetNextDeadlinesUseCase,
    getRecentColorsUseCase: GetRecentColorsUseCase,
    private val addCourseUseCase: AddCourseUseCase,
    private val updateCourseUseCase: UpdateCourseUseCase,
    private val deleteCourseUseCase: DeleteCourseUseCase,
    private val addRecentColorUseCase: AddRecentColorUseCase,
    private val setCourseVisibilityUseCase: SetCourseVisibilityUseCase,
    private val addTeacherUseCase: AddTeacherUseCase,
    private val renameTeacherUseCase: RenameTeacherUseCase,
    private val removeTeacherUseCase: RemoveTeacherUseCase
) : ViewModel() {
    private val today = LocalDate.now()
    private val place = savedStateHandle.toRoute<Route.CourseList>().let { YearPlace(it.yearId, it.period) }

    init {
        // The app opens here next time, until the user goes back to the years
        saveLastPlaceUseCase(place)
    }

    // Course just created: the screen offers to add its teachers, until dismissed
    private val _newCourseId = MutableStateFlow<String?>(null)
    val newCourseId: StateFlow<String?> = _newCourseId.asStateFlow()

    val uiState: StateFlow<CourseListUiState> = combine(
        getPlaceCoursesUseCase(place),
        getYearsUseCase(),
        combine(getCoursesProgressUseCase(), getReviewStatsUseCase.byCourse(), ::Pair),
        getNextDeadlinesUseCase(today),
        getRecentColorsUseCase()
    ) { courses, years, (progress, stats), nextDeadlines, recentColors ->
        CourseListUiState(
            place = place,
            year = years.firstOrNull { it.id == place.yearId },
            years = years,
            courses = courses.map {
                CourseListItem(
                    course = it,
                    progress = progress[it.id] ?: LearningProgress.EMPTY,
                    nextDeadline = nextDeadlines[it.id],
                    stats = stats[it.id] ?: ReviewStats.EMPTY
                )
            },
            recentColors = recentColors,
            today = today,
            isLoading = false
        )
    }.stateInViewModel(viewModelScope, CourseListUiState())

    fun addCourse(name: String, color: Int, numberedChapters: Boolean) {
        viewModelScope.launch {
            _newCourseId.value = addCourseUseCase(name, color, numberedChapters, place).id
            addRecentColorUseCase(color)
        }
    }

    fun dismissNewCourse() {
        _newCourseId.value = null
    }

    fun addTeacher(courseId: String, name: String) {
        viewModelScope.launch { addTeacherUseCase(courseId, name) }
    }

    fun renameTeacher(courseId: String, teacherId: String, name: String) {
        viewModelScope.launch { renameTeacherUseCase(courseId, teacherId, name) }
    }

    fun removeTeacher(courseId: String, teacherId: String) {
        viewModelScope.launch { removeTeacherUseCase(courseId, teacherId) }
    }

    fun updateCourse(id: String, name: String, color: Int, numberedChapters: Boolean) {
        viewModelScope.launch {
            updateCourseUseCase(id, name, color, numberedChapters)
            addRecentColorUseCase(color)
        }
    }

    fun moveCourse(id: String, target: YearPlace) {
        viewModelScope.launch { moveCourseUseCase(id, target) }
    }

    // A year created from the move dialog, selected there once saved
    fun addYear(draft: YearDraft, onCreated: (StudyYear) -> Unit) {
        viewModelScope.launch {
            onCreated(addYearUseCase(draft.level, draft.naming, draft.color, draft.periodType))
            addRecentColorUseCase(draft.color)
        }
    }

    // Going back to the years: the app will open on them next time
    fun leave() = clearLastPlaceUseCase()

    fun deleteCourse(id: String) {
        viewModelScope.launch { deleteCourseUseCase(id) }
    }

    fun setCourseVisibility(id: String, isPublic: Boolean) {
        viewModelScope.launch { setCourseVisibilityUseCase(id, isPublic) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val lastPlaceRepository = AppContainer.lastPlaceRepository
                CourseListViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    getPlaceCoursesUseCase = GetPlaceCoursesUseCase(AppContainer.courseRepository),
                    getYearsUseCase = GetYearsUseCase(AppContainer.yearRepository),
                    saveLastPlaceUseCase = SaveLastPlaceUseCase(lastPlaceRepository),
                    clearLastPlaceUseCase = ClearLastPlaceUseCase(lastPlaceRepository),
                    moveCourseUseCase = MoveCourseUseCase(AppContainer.courseRepository),
                    addYearUseCase = AddYearUseCase(AppContainer.yearRepository),
                    getCoursesProgressUseCase = GetCoursesProgressUseCase(
                        chapterRepository = AppContainer.chapterRepository,
                        definitionRepository = AppContainer.definitionRepository
                    ),
                    getReviewStatsUseCase = GetReviewStatsUseCase(
                        AppContainer.chapterRepository,
                        AppContainer.definitionRepository,
                        AppContainer.flashcardRepository
                    ),
                    getNextDeadlinesUseCase = GetNextDeadlinesUseCase(AppContainer.deadlineRepository),
                    getRecentColorsUseCase = GetRecentColorsUseCase(AppContainer.recentColorRepository),
                    addCourseUseCase = AddCourseUseCase(AppContainer.courseRepository),
                    updateCourseUseCase = UpdateCourseUseCase(AppContainer.courseRepository),
                    deleteCourseUseCase = AppContainer.deleteCourseUseCase(),
                    addRecentColorUseCase = AddRecentColorUseCase(AppContainer.recentColorRepository),
                    setCourseVisibilityUseCase = SetCourseVisibilityUseCase(
                        AppContainer.courseRepository,
                        AppContainer.chapterRepository,
                        AppContainer.definitionRepository,
                        AppContainer.flashcardRepository
                    ),
                    addTeacherUseCase = AddTeacherUseCase(AppContainer.courseRepository),
                    renameTeacherUseCase = RenameTeacherUseCase(AppContainer.courseRepository),
                    removeTeacherUseCase = RemoveTeacherUseCase(
                        AppContainer.courseRepository,
                        AppContainer.chapterRepository
                    )
                )
            }
        }
    }
}
