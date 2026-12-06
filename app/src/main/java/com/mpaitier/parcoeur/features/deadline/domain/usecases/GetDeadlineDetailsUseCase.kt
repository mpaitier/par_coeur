package com.mpaitier.parcoeur.features.deadline.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.deadline.domain.entities.DeadlineDetails
import com.mpaitier.parcoeur.features.deadline.domain.repositories.DeadlineRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// Every deadline with its course and chapters, sorted by date.
// A deadline whose course no longer exists is left out.
class GetDeadlineDetailsUseCase(
    private val deadlineRepository: DeadlineRepository,
    private val courseRepository: CourseRepository,
    private val chapterRepository: ChapterRepository
) {
    operator fun invoke(): Flow<List<DeadlineDetails>> = combine(
        deadlineRepository.getAllDeadlines(),
        courseRepository.getCourses(),
        chapterRepository.getAllChapters()
    ) { deadlines, courses, chapters ->
        val coursesById = courses.associateBy { it.id }
        val chaptersById = chapters.associateBy { it.id }
        deadlines.sortedBy { it.date }.mapNotNull { deadline ->
            coursesById[deadline.courseId]?.let { course ->
                DeadlineDetails(
                    deadline = deadline,
                    course = course,
                    chapters = deadline.chapterIds.mapNotNull { chaptersById[it] }
                )
            }
        }
    }
}
