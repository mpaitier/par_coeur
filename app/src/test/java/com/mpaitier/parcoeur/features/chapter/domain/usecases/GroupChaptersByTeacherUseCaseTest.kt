package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.chapter.domain.entities.NO_TEACHER_GROUP_ID
import com.mpaitier.parcoeur.features.chapter.domain.repositories.FoldedTeacherGroupsRepository
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GroupChaptersByTeacherUseCaseTest {
    private val group = GroupChaptersByTeacherUseCase()

    private val teachers = listOf(
        Teacher(id = "curie", name = "Mme Curie"),
        Teacher(id = "ohm", name = "M. Ohm"),
        Teacher(id = "volta", name = "M. Volta")
    )

    private fun chapter(id: String, vararg teacherIds: String) =
        Chapter(id = id, courseId = "c", title = id, position = 0, teacherIds = teacherIds.toList())

    private val chapters = listOf(
        chapter("both", "ohm", "curie"),
        chapter("none"),
        chapter("ohm", "ohm"),
        chapter("gone", "left")
    )

    @Test
    fun `chapters are grouped in the order of the teachers, without a teacher last`() {
        val groups = group(chapters, teachers) { it.teacherIds }

        assertEquals(
            listOf(
                "curie" to listOf("both"),
                "ohm" to listOf("both", "ohm"),
                NO_TEACHER_GROUP_ID to listOf("none", "gone")
            ),
            groups?.map { it.teacherId to it.items.map { chapter -> chapter.id } }
        )
        assertEquals(listOf("Mme Curie", "M. Ohm", ""), groups?.map { it.name })
    }

    @Test
    fun `nothing is grouped when no chapter has a teacher of the course`() {
        assertNull(group(chapters.drop(1).take(1), teachers) { it.teacherIds })
        assertNull(group(chapters, emptyList()) { it.teacherIds })
        assertNull(group(emptyList<Chapter>(), teachers) { it.teacherIds })
    }

    @Test
    fun `a group is folded, then opened again, for its course only`() {
        val repository = object : FoldedTeacherGroupsRepository {
            val folded = mutableMapOf<String, Set<String>>()

            override fun get(courseId: String): Set<String> = folded[courseId].orEmpty()

            override fun set(courseId: String, teacherIds: Set<String>) {
                folded[courseId] = teacherIds
            }
        }
        val toggle = ToggleTeacherGroupUseCase(repository)
        val get = GetFoldedTeacherGroupsUseCase(repository)

        assertEquals(setOf("curie"), toggle("c", "curie"))
        assertEquals(setOf("curie", NO_TEACHER_GROUP_ID), toggle("c", NO_TEACHER_GROUP_ID))
        assertEquals(setOf(NO_TEACHER_GROUP_ID), toggle("c", "curie"))
        assertEquals(setOf(NO_TEACHER_GROUP_ID), get("c"))
        assertEquals(emptySet<String>(), get("other"))
    }
}
