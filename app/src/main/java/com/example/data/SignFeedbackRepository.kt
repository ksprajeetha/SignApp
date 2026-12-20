package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.example.model.CameraFeedbackResult
import com.example.model.FeedbackStatus
import com.example.model.SignLesson
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.roundToInt

private const val AI_TAG = "SignFeedbackRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_IMAGE_EDGE_PX = 1024

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class SignFeedbackRepository {

    private val feedbackSchema = Schema.obj(
        properties = mapOf(
            "accuracyScore" to Schema.integer(
                description = "Integer score from 0 to 100 evaluating how closely the handshape, placement, and facial expression match the target Indian Sign Language sign."
            ),
            "status" to Schema.enumeration(
                values = listOf("GREAT", "ALMOST", "TRY_AGAIN"),
                description = "GREAT for score >= 80, ALMOST for score 50..79, TRY_AGAIN for score < 50."
            ),
            "summary" to Schema.string(
                description = "Warm, concise 1-sentence coaching headline (under 20 words) for a hearing parent or classmate."
            ),
            "detectedGesture" to Schema.string(
                description = "Brief factual description of what hands, placement, and facial expression are visible in the photo."
            ),
            "whatWentWell" to Schema.array(
                items = Schema.string(),
                description = "1 to 3 specific encouraging observations grounded in the photo."
            ),
            "tipsToImprove" to Schema.array(
                items = Schema.string(),
                description = "1 to 3 practical, friendly adjustments to improve handshape, placement, visibility, or facial expression."
            )
        )
    )

    private val systemPrompt = content {
        text(
            "You are SignClass Coach, a warm, encouraging Indian Sign Language (ISL) instructor helping hearing parents, siblings, teachers, and classmates practice everyday signs with deaf children. " +
                "Always judge ONLY what is genuinely visible in the photo. " +
                "If hands or the signer are not clearly visible, blurred, or doing an unrelated gesture, honestly give a lower score (< 45), set status to TRY_AGAIN, and politely suggest how to frame the shot or form the sign. " +
                "Never shame learners; keep feedback practical, inclusive, and respectful of Deaf culture (highlighting eye contact and facial expression as ISL grammar)."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = feedbackSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(AI_TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun evaluateSignPhoto(
        bitmap: Bitmap,
        lesson: SignLesson,
        onStreamProgress: (String) -> Unit = {}
    ): CameraFeedbackResult {
        val scaledBitmap = scaleDownIfNeeded(bitmap, MAX_IMAGE_EDGE_PX)
        val promptContent = content {
            image(scaledBitmap)
            text(
                """
                Target Indian Sign Language (ISL) sign: "${lesson.title}" (${lesson.hindiWord})
                Handshape guide: ${lesson.handshape}
                Placement guide: ${lesson.placement}
                Movement guide: ${lesson.movement}
                Facial cue guide: ${lesson.facialCue}
                Evaluation rubric: ${lesson.cameraRubric}

                Evaluate this single practice frame honestly and warmly as JSON matching the schema.
                """.trimIndent()
            )
        }

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onStreamProgress(buffer.toString())
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("The AI coach returned an empty response. Please try capturing again.")
        }

        return parseFeedbackJson(jsonString)
    }

    private fun parseFeedbackJson(rawJson: String): CameraFeedbackResult {
        val json = JSONObject(rawJson)
        val score = json.optInt("accuracyScore", 0).coerceIn(0, 100)
        val rawStatus = json.optString("status", "")
        val status = if (rawStatus.isNotBlank()) {
            FeedbackStatus.fromRaw(rawStatus)
        } else {
            when {
                score >= 80 -> FeedbackStatus.GREAT
                score >= 50 -> FeedbackStatus.ALMOST
                else -> FeedbackStatus.TRY_AGAIN
            }
        }
        val summary = json.optString("summary", "Keep practicing — you are doing great!").trim()
        val detectedGesture = json.optString("detectedGesture", "Hand gesture captured.").trim()

        val wentWellArr = json.optJSONArray("whatWentWell")
        val wentWell = buildList {
            if (wentWellArr != null) {
                for (i in 0 until wentWellArr.length()) {
                    wentWellArr.optString(i).trim().takeIf { it.isNotEmpty() }?.let(::add)
                }
            }
        }

        val tipsArr = json.optJSONArray("tipsToImprove")
        val tips = buildList {
            if (tipsArr != null) {
                for (i in 0 until tipsArr.length()) {
                    tipsArr.optString(i).trim().takeIf { it.isNotEmpty() }?.let(::add)
                }
            }
        }

        return CameraFeedbackResult(
            accuracyScore = score,
            status = status,
            summary = summary.ifBlank { "Nice try — check your hand framing and go again." },
            detectedGesture = detectedGesture.ifBlank { "Practice frame analyzed." },
            whatWentWell = wentWell,
            tipsToImprove = tips
        )
    }

    private fun scaleDownIfNeeded(source: Bitmap, maxEdge: Int): Bitmap {
        val maxDim = max(source.width, source.height)
        if (maxDim <= maxEdge || maxDim <= 0) return source
        val scale = maxEdge.toFloat() / maxDim.toFloat()
        val targetW = (source.width * scale).roundToInt().coerceAtLeast(1)
        val targetH = (source.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetW, targetH, true)
    }
}
