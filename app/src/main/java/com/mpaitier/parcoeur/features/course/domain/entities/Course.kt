package com.mpaitier.parcoeur.features.course.domain.entities

// color is an ARGB value (0xAARRGGBB), shown as a stripe on the course card.
// numberedChapters shows a number before each chapter title, in the order chosen by the user.
data class Course(
    val id: String,
    val name: String,
    val color: Int = DEFAULT_COLOR,
    val numberedChapters: Boolean = false,
    val chapterSortOrder: ChapterSortOrder = ChapterSortOrder.CREATION,
    // In the order they were added
    val teachers: List<Teacher> = emptyList(),
    // Shared in the library, with the chapters and definitions that are not private
    val isPublic: Boolean = false,
    // Id of the library item it was copied from; empty when the user created it
    val sourceId: String = "",
    // Year and period (from 1) where the course is listed; empty yearId and
    // period 0 for the courses created before years existed
    val yearId: String = "",
    val period: Int = 0
) {
    companion object {
        const val DEFAULT_COLOR: Int = 0xFF2196F3.toInt()
    }
}
