package com.example.taskmate.model

import com.google.firebase.Timestamp

/**
 * Represents a TaskMate user document stored in the Firestore `users` collection.
 *
 * SECURITY: passwords are NEVER stored here - authentication credentials are managed
 * exclusively by Firebase Authentication.
 *
 * All fields have defaults so Firestore can deserialize documents via reflection.
 */
data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val createdAt: Timestamp? = null
)
