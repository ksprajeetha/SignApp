package com.example.data

import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.CameraFeedbackResult
import com.example.model.PracticeLogDoc
import com.example.model.SignLesson
import com.example.model.SignProgressDoc
import com.example.model.UserProfileDoc
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SignProgressRepository(
    private val db: FirebaseFirestore
) {
    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayKey(): String {
        val cal = java.util.Calendar.getInstance().apply {
            add(java.util.Calendar.DAY_OF_YEAR, -1)
        }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun observeProfile(userId: String): Flow<UserProfileDoc?> = flow {
        val uid = userId.ifBlank { requireUserId() }
        val docRef = db.collection("users").document(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfileDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val exceptionToLog = fsError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeSignProgress(userId: String): Flow<Map<String, SignProgressDoc>> = flow {
        val uid = userId.ifBlank { requireUserId() }
        val colRef = db.collection("users").document(uid).collection("sign_progress")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SignProgressDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).associateBy { it.signId.ifBlank { it.id } }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val exceptionToLog = fsError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    fun observePracticeLogs(userId: String): Flow<List<PracticeLogDoc>> = flow {
        val uid = userId.ifBlank { requireUserId() }
        val colRef = db.collection("users").document(uid).collection("practice_logs")
        emitAll(
            colRef.orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PracticeLogDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val exceptionToLog = fsError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileExists(displayName: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = displayName.trim().take(80).ifBlank { "SignClass Learner" }
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "roleLabel" to "Parent",
                    "streakDays" to 0L,
                    "totalSessions" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateRole(role: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            require(role in ALLOWED_ROLES) { "Invalid learner role: $role" }
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = (auth.currentUser?.displayName ?: "SignClass Learner").trim().take(80)
                    .ifBlank { "SignClass Learner" }
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "roleLabel" to role,
                        "streakDays" to 0L,
                        "totalSessions" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "roleLabel" to role,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleMastered(lesson: SignLesson, current: SignProgressDoc?): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sign_progress/${lesson.id}"
        return try {
            val uid = requireUserId()
            require(lesson.packId in ALLOWED_PACKS) { "Invalid packId: ${lesson.packId}" }
            val docRef = db.collection("users").document(uid)
                .collection("sign_progress").document(lesson.id)
            docPath = docRef.path
            val nextMastered = !(current?.mastered ?: false)
            if (current == null) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "signId" to lesson.id.take(64),
                        "packId" to lesson.packId,
                        "mastered" to nextMastered,
                        "bookmarked" to false,
                        "bestScore" to 0L,
                        "practiceCount" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "mastered" to nextMastered,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(lesson: SignLesson, current: SignProgressDoc?): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sign_progress/${lesson.id}"
        return try {
            val uid = requireUserId()
            require(lesson.packId in ALLOWED_PACKS) { "Invalid packId: ${lesson.packId}" }
            val docRef = db.collection("users").document(uid)
                .collection("sign_progress").document(lesson.id)
            docPath = docRef.path
            val nextBookmarked = !(current?.bookmarked ?: false)
            if (current == null) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "signId" to lesson.id.take(64),
                        "packId" to lesson.packId,
                        "mastered" to false,
                        "bookmarked" to nextBookmarked,
                        "bestScore" to 0L,
                        "practiceCount" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "bookmarked" to nextBookmarked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordPracticeResult(
        lesson: SignLesson,
        feedback: CameraFeedbackResult,
        currentProgress: SignProgressDoc?,
        currentProfile: UserProfileDoc?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/practice_logs"
        return try {
            val uid = requireUserId()
            require(lesson.packId in ALLOWED_PACKS) { "Invalid packId: ${lesson.packId}" }
            val safeScore = feedback.accuracyScore.coerceIn(0, 100).toLong()
            val safeSummary = feedback.summary.trim().take(300).ifBlank { "Practice session saved." }
            val safeTip = feedback.tipsToImprove.firstOrNull()?.trim()?.take(300)?.ifBlank { null }

            // 1. Save immutable practice log entry
            val logRef = db.collection("users").document(uid).collection("practice_logs").document()
            docPath = logRef.path
            val logPayload = buildMap<String, Any> {
                put("userId", uid)
                put("signId", lesson.id.take(64))
                put("signTitle", lesson.title.trim().take(80).ifBlank { "Sign" })
                put("packId", lesson.packId)
                put("accuracyScore", safeScore)
                put("status", feedback.status.name)
                put("summary", safeSummary)
                if (safeTip != null) put("tip", safeTip)
                put("createdAt", FieldValue.serverTimestamp())
            }
            logRef.set(logPayload).await()

            // 2. Update or create per-sign progress
            val progRef = db.collection("users").document(uid)
                .collection("sign_progress").document(lesson.id)
            docPath = progRef.path
            val nextMastered = (currentProgress?.mastered == true) || safeScore >= 80L
            val nextBestScore = maxOf(currentProgress?.bestScore ?: 0L, safeScore).coerceIn(0L, 100L)
            val nextCount = ((currentProgress?.practiceCount ?: 0L) + 1L).coerceAtMost(10_000L)

            if (currentProgress == null) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "signId" to lesson.id.take(64),
                    "packId" to lesson.packId,
                    "mastered" to nextMastered,
                    "bookmarked" to false,
                    "bestScore" to nextBestScore,
                    "practiceCount" to nextCount,
                    "lastFeedback" to safeSummary,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                progRef.set(createPayload).await()
            } else {
                progRef.update(
                    mapOf(
                        "mastered" to nextMastered,
                        "bestScore" to nextBestScore,
                        "practiceCount" to nextCount,
                        "lastFeedback" to safeSummary,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // 3. Update profile streak & totalSessions
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            val today = todayKey()
            val yesterday = yesterdayKey()
            val prevDay = currentProfile?.lastPracticeDay
            val prevStreak = currentProfile?.streakDays ?: 0L
            val nextStreak = when (prevDay) {
                today -> prevStreak.coerceAtLeast(1L)
                yesterday -> (prevStreak + 1L).coerceAtMost(10_000L)
                else -> 1L
            }
            val nextSessions = ((currentProfile?.totalSessions ?: 0L) + 1L).coerceAtMost(100_000L)

            if (currentProfile == null) {
                val safeName = (auth.currentUser?.displayName ?: "SignClass Learner").trim().take(80)
                    .ifBlank { "SignClass Learner" }
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "roleLabel" to "Parent",
                        "streakDays" to nextStreak,
                        "totalSessions" to nextSessions,
                        "lastPracticeDay" to today,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                userRef.update(
                    mapOf(
                        "streakDays" to nextStreak,
                        "totalSessions" to nextSessions,
                        "lastPracticeDay" to today,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePracticeLog(logId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/practice_logs/$logId"
        return try {
            val uid = requireUserId()
            require(logId.isNotBlank()) { "Practice log ID cannot be blank." }
            val docRef = db.collection("users").document(uid).collection("practice_logs").document(logId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        val ALLOWED_ROLES = listOf("Parent", "Classmate", "Teacher", "Learner")
        private val ALLOWED_PACKS = setOf("school", "family", "food", "greetings")
    }
}
