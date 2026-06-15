package com.example.taskmate.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Wraps Firebase Authentication and the Firestore `users` collection.
 *
 * SECURITY:
 *  - Passwords are handled exclusively by Firebase Authentication; we never persist them.
 *  - The Firestore user document id is the Firebase UID, so a user can only ever address
 *    their own document (enforced together with the Firestore security rules).
 */
class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    val currentUserId: String?
        get() = auth.currentUser?.uid

    fun isLoggedIn(): Boolean = auth.currentUser != null

    suspend fun login(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: return Result.failure(IllegalStateException("User null"))
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: return Result.failure(IllegalStateException("User null"))

            // Persist the profile document keyed by UID. No password is stored here.
            val data = hashMapOf(
                "uid" to user.uid,
                "name" to name.trim(),
                "email" to email.trim(),
                "createdAt" to FieldValue.serverTimestamp()
            )
            firestore.collection(USERS_COLLECTION)
                .document(user.uid)
                .set(data)
                .await()

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        auth.signOut()
    }

    companion object {
        private const val USERS_COLLECTION = "users"
    }
}
