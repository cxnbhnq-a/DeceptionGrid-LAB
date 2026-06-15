package com.example.taskmate.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

/**
 * Represents a task document stored in the Firestore `tasks` collection.
 *
 * The [taskId] is populated automatically from the Firestore document id via [DocumentId].
 * All fields have defaults so Firestore can deserialize documents via reflection.
 */
data class Task(
    @DocumentId val taskId: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val description: String = "",
    val deadline: String = "",
    val priority: String = Priority.SEDANG,
    val status: String = TaskStatus.BELUM_DIKERJAKAN,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

/** Allowed priority values. The UI and the security/validation layer both rely on these. */
object Priority {
    const val RENDAH = "Rendah"
    const val SEDANG = "Sedang"
    const val TINGGI = "Tinggi"

    val ALL = listOf(RENDAH, SEDANG, TINGGI)

    fun isValid(value: String): Boolean = value in ALL
}

/** Allowed status values. */
object TaskStatus {
    const val BELUM_DIKERJAKAN = "Belum Dikerjakan"
    const val SEDANG_DIKERJAKAN = "Sedang Dikerjakan"
    const val SELESAI = "Selesai"

    val ALL = listOf(BELUM_DIKERJAKAN, SEDANG_DIKERJAKAN, SELESAI)

    /** Used by the Home filter row; "Semua" means "no filter". */
    const val FILTER_ALL = "Semua"
    val FILTER_OPTIONS = listOf(FILTER_ALL) + ALL

    fun isValid(value: String): Boolean = value in ALL
}
