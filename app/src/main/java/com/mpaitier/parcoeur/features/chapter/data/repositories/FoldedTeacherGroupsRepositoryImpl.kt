package com.mpaitier.parcoeur.features.chapter.data.repositories

import android.content.SharedPreferences
import androidx.core.content.edit
import com.mpaitier.parcoeur.features.chapter.domain.repositories.FoldedTeacherGroupsRepository

// In the SharedPreferences of the phone, one set per course; a course with
// every group open has no entry
class FoldedTeacherGroupsRepositoryImpl(private val preferences: SharedPreferences) : FoldedTeacherGroupsRepository {
    // getStringSet must not be changed in place: a copy is returned
    override fun get(courseId: String): Set<String> = preferences.getStringSet(key(courseId), null)?.toSet().orEmpty()

    override fun set(courseId: String, teacherIds: Set<String>) = preferences.edit {
        if (teacherIds.isEmpty()) remove(key(courseId)) else putStringSet(key(courseId), teacherIds)
    }

    private fun key(courseId: String) = "$KEY_PREFIX$courseId"

    private companion object {
        const val KEY_PREFIX = "folded_teacher_groups_"
    }
}
