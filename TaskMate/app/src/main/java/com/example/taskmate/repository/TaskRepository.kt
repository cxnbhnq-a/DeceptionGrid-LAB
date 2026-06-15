package com.example.taskmate.repository

import com.example.taskmate.model.Task
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * CRUD operations for the Firestore `tasks` collection.
 *
 * SECURITY: every read query is scoped by `userId`, and every create writes the owner's
 * `userId`. This is enforced server-side by the Firestore security rules (see
 * `firestore.rules`); the client-side scoping here keeps the UI correct and the rules
 * are the real guarantee.
 */
class TaskRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val tasks = firestore.collection(TASKS_COLLECTION)

    suspend fun getTasks(userId: String): Result<List<Task>> {
        return try {
            // Only filter by userId on the server. We deliberately avoid adding an
            // orderBy on a different field here because that would require a composite
            // Firestore index. Newest-first ordering is done client-side below.
            val snapshot = tasks
                .whereEqualTo("userId", userId)
                .get()
                .await()
            val result = snapshot.toObjects(Task::class.java)
                .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTask(taskId: String): Result<Task> {
        return try {
            val document = tasks.document(taskId).get().await()
            val task = document.toObject(Task::class.java)
                ?: return Result.failure(NoSuchElementException("Task not found"))
            Result.success(task)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addTask(task: Task): Result<Unit> {
        return try {
            val data = hashMapOf(
                "userId" to task.userId,
                "title" to task.title,
                "subject" to task.subject,
                "description" to task.description,
                "deadline" to task.deadline,
                "priority" to task.priority,
                "status" to task.status,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            tasks.add(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateTask(task: Task): Result<Unit> {
        return try {
            val data = mapOf(
                "title" to task.title,
                "subject" to task.subject,
                "description" to task.description,
                "deadline" to task.deadline,
                "priority" to task.priority,
                "status" to task.status,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            tasks.document(task.taskId).update(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateStatus(taskId: String, status: String): Result<Unit> {
        return try {
            val data = mapOf(
                "status" to status,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            tasks.document(taskId).update(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        return try {
            tasks.document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        private const val TASKS_COLLECTION = "tasks"
    }
}
