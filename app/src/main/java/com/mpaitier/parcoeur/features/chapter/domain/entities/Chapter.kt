package com.mpaitier.parcoeur.features.chapter.domain.entities

// position gives the order of the chapters inside a course, starting at 1
data class Chapter(val id: String, val courseId: String, val title: String, val position: Int)
