package com.mpaitier.parcoeur.features.course.domain.entities

// color is an ARGB value (0xAARRGGBB), shown as a stripe on the course card
data class Course(val id: String, val name: String, val color: Int = DEFAULT_COLOR) {
    companion object {
        const val DEFAULT_COLOR: Int = 0xFF2196F3.toInt()
    }
}
