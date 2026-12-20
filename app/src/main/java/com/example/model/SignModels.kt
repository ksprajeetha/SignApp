package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MotionCue {
    WAVE,
    TAP_CHIN,
    TAP_CHEEK,
    TAP_FOREHEAD,
    TWO_HAND_OPEN,
    HEART_TOUCH,
    CIRCULAR_CHEST,
    BRING_TO_MOUTH,
    PRAYER_PALMS,
    THUMBS_UP,
    POINT_UP,
    WRITE_PALM,
    CROSS_ARMS,
    RAISE_HAND
}

data class SignStep(
    val title: String,
    val instruction: String,
    val durationLabel: String,
    val cue: MotionCue
)

data class VocabPack(
    val id: String,
    val title: String,
    val hindiLabel: String,
    val subtitle: String,
    val audienceTag: String,
    @DrawableRes val imageRes: Int?,
    val accentHex: Long,
    val estimatedMinutes: Int
)

data class SignLesson(
    val id: String,
    val packId: String,
    val title: String,
    val hindiWord: String,
    val phoneticHint: String,
    val durationSec: Int,
    val difficulty: String,
    val handshape: String,
    val placement: String,
    val movement: String,
    val facialCue: String,
    val exampleSentence: String,
    val parentTip: String,
    val steps: List<SignStep>,
    val cameraRubric: String
)

enum class FeedbackStatus {
    GREAT,
    ALMOST,
    TRY_AGAIN;

    companion object {
        fun fromRaw(raw: String?): FeedbackStatus =
            entries.firstOrNull { it.name == raw?.uppercase() } ?: TRY_AGAIN
    }
}

data class CameraFeedbackResult(
    val accuracyScore: Int,
    val status: FeedbackStatus,
    val summary: String,
    val detectedGesture: String,
    val whatWentWell: List<String>,
    val tipsToImprove: List<String>
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface CameraFeedbackUiState {
    data object Idle : CameraFeedbackUiState
    data class Analyzing(val partialText: String = "") : CameraFeedbackUiState
    data class Success(val result: CameraFeedbackResult) : CameraFeedbackUiState
    data class Error(val message: String) : CameraFeedbackUiState
}

enum class SignClassTab(val label: String) {
    LEARN("Learn"),
    PACKS("Packs"),
    PRACTICE("Practice"),
    PROGRESS("Progress")
}

// --- Firestore Models (Strictly aligned with firestore.rules) ---

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val roleLabel: String = "Parent",
    val streakDays: Long = 0L,
    val totalSessions: Long = 0L,
    val lastPracticeDay: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SignProgressDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val signId: String = "",
    val packId: String = "",
    val mastered: Boolean = false,
    val bookmarked: Boolean = false,
    val bestScore: Long = 0L,
    val practiceCount: Long = 0L,
    val lastFeedback: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PracticeLogDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val signId: String = "",
    val signTitle: String = "",
    val packId: String = "",
    val accuracyScore: Long = 0L,
    val status: String = "TRY_AGAIN",
    val summary: String = "",
    val tip: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)
