package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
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

private const val TAG = "MitraAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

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

data class PhotoVerificationResult(
    val isAuthentic: Boolean,
    val confidence: Int,
    val detectedIssue: String,
    val summary: String
)

data class FraudCheckResult(
    val isSuspicious: Boolean,
    val riskScore: Int,
    val verdict: String,
    val reasons: List<String>
)

data class PaymentReceiptVerificationResult(
    val isValidReceipt: Boolean,
    val detectedUtr: String,
    val detectedAmountInr: Int,
    val paymentApp: String,
    val statusText: String,
    val confidence: Int,
    val summary: String
)

sealed interface AiOutcome<out T> {
    data class Success<T>(val data: T) : AiOutcome<T>
    data class Error(val message: String) : AiOutcome<Nothing>
}

class MitraAiService {

    private val photoVerifySchema = Schema.obj(
        properties = mapOf(
            "isAuthentic" to Schema.boolean(description = "True only if all photos appear to be genuine real-world room/apartment interior photos with no stock watermarks, screenshots, or unrelated subjects."),
            "confidence" to Schema.integer(description = "Confidence score from 0 to 100."),
            "detectedIssue" to Schema.string(description = "Short issue label such as 'none', 'stock_watermark', 'not_a_room', 'screenshot_or_meme', or 'blurry_or_blank'."),
            "summary" to Schema.string(description = "Concise one-sentence explanation for the owner.")
        )
    )

    private val fraudSchema = Schema.obj(
        properties = mapOf(
            "isSuspicious" to Schema.boolean(description = "True if the listing shows signs of scam, unrealistic bait rent, spam, or suspicious payment demands."),
            "riskScore" to Schema.integer(description = "Fraud risk score from 0 (very safe) to 100 (high scam risk)."),
            "verdict" to Schema.string(description = "Short label: 'Safe', 'Review Needed', or 'High Risk'."),
            "reasons" to Schema.array(
                items = Schema.string(),
                description = "Up to 3 short bullet reasons explaining the score."
            )
        )
    )

    private val paymentReceiptSchema = Schema.obj(
        properties = mapOf(
            "isValidReceipt" to Schema.boolean(description = "True only if this image appears to be a genuine UPI payment receipt/screenshot showing a completed or successful payment."),
            "detectedUtr" to Schema.string(description = "Exact 12-digit UTR / UPI Transaction ID / Ref No visible in the screenshot, digits only. Empty string if not clearly visible."),
            "detectedAmountInr" to Schema.integer(description = "Payment amount in INR visible on the receipt, or 0 if not visible."),
            "paymentApp" to Schema.string(description = "App name such as 'PhonePe', 'Google Pay', 'Paytm', 'BHIM', 'Amazon Pay', 'Bank UPI', or 'Unknown'."),
            "statusText" to Schema.string(description = "Payment status shown on receipt such as 'Success', 'Completed', 'Pending', 'Failed', or 'Unknown'."),
            "confidence" to Schema.integer(description = "Confidence score from 0 to 100."),
            "summary" to Schema.string(description = "Concise one-sentence explanation of what was detected.")
        )
    )

    private fun photoConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = photoVerifySchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private fun fraudConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = fraudSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private fun paymentReceiptConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = paymentReceiptSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private fun supportConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val supportInstruction = content {
        text(
            "You are Mitra (मित्र) 24x7 Customer Help & Support assistant for a trusted Pan-India room rental app connecting Room Owners and Kirayedar (Tenants). " +
                "Respond warmly, clearly, and concisely (2-4 sentences). If the user writes in Hindi or requests Hindi, respond in clear Hindi. Otherwise respond in simple English. " +
                "Help with: the one-time ₹10 UPI QR unlock session pass, 5 km GPS search, Sadasyata membership plans, AI Fraud Shield safety tips, reporting scams, and listing rooms. " +
                "Never ask users for bank PINs or card CVVs."
        )
    }

    private val primaryPhotoModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = photoConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackPhotoModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = photoConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryFraudModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = fraudConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackFraudModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = fraudConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primarySupportModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = supportConfig(ThinkingLevel.LOW),
            systemInstruction = supportInstruction
        )
    }

    private val fallbackSupportModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = supportConfig(ThinkingLevel.MINIMAL),
            systemInstruction = supportInstruction
        )
    }

    private val primaryReceiptModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = paymentReceiptConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackReceiptModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = paymentReceiptConfig(ThinkingLevel.MINIMAL)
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
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun verifyRoomPhotos(bitmaps: List<Bitmap>): AiOutcome<PhotoVerificationResult> {
        return try {
            val prompt = content {
                text(
                    "Inspect these room rental listing photos for authenticity. " +
                        "Check whether they show real rooms/flats/bedrooms/interiors, and flag stock watermarks (Shutterstock, Getty, iStock), " +
                        "screenshots, memes, duplicate-looking collages, or unrelated subjects."
                )
                bitmaps.take(4).forEach { bmp -> image(bmp) }
            }
            val jsonString = runWithFallback(primaryPhotoModel, fallbackPhotoModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                return AiOutcome.Error("AI returned an empty verification result.")
            }
            val json = JSONObject(jsonString)
            AiOutcome.Success(
                PhotoVerificationResult(
                    isAuthentic = json.optBoolean("isAuthentic", false),
                    confidence = json.optInt("confidence", 0).coerceIn(0, 100),
                    detectedIssue = json.optString("detectedIssue", "none"),
                    summary = json.optString("summary", "Photo inspection completed.")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Photo verification timed out", e)
            AiOutcome.Error("AI photo check timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Photo verification failed", e)
            AiOutcome.Error(e.localizedMessage ?: "AI photo verification failed.")
        }
    }

    suspend fun verifyPaymentScreenshot(
        bitmap: Bitmap,
        expectedAmountInr: Int,
        typedUtr: String
    ): AiOutcome<PaymentReceiptVerificationResult> {
        return try {
            val prompt = content {
                text(
                    "Carefully inspect this uploaded Indian UPI payment screenshot (PhonePe, Google Pay, Paytm, BHIM, or Bank UPI app). " +
                        "Extract the exact 12-digit UTR / UPI Ref No / Transaction Ref number visible in the image (digits only, no guessing — return empty string if unreadable). " +
                        "Check whether it looks like an authentic, unedited successful payment receipt for INR $expectedAmountInr (not a random photo, meme, blank image, edited screenshot, or failed payment). " +
                        "Do not simply echo the user's typed value ($typedUtr); read ONLY what is physically visible inside the image."
                )
                image(bitmap)
            }
            val jsonString = runWithFallback(primaryReceiptModel, fallbackReceiptModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                return AiOutcome.Error("AI returned an empty payment verification response.")
            }
            val json = JSONObject(jsonString)
            val rawUtr = json.optString("detectedUtr", "").filter { it.isDigit() }
            AiOutcome.Success(
                PaymentReceiptVerificationResult(
                    isValidReceipt = json.optBoolean("isValidReceipt", false),
                    detectedUtr = rawUtr,
                    detectedAmountInr = json.optInt("detectedAmountInr", 0).coerceAtLeast(0),
                    paymentApp = json.optString("paymentApp", "Unknown").ifBlank { "Unknown" },
                    statusText = json.optString("statusText", "Unknown").ifBlank { "Unknown" },
                    confidence = json.optInt("confidence", 0).coerceIn(0, 100),
                    summary = json.optString("summary", "Receipt analyzed.")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Payment screenshot verification timed out", e)
            AiOutcome.Error("AI verification timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Payment screenshot verification failed", e)
            AiOutcome.Error(e.localizedMessage ?: "AI payment screenshot verification failed.")
        }
    }

    suspend fun evaluateListingFraud(
        title: String,
        cityArea: String,
        state: String,
        rent: Int,
        roomType: String,
        ownerName: String,
        note: String
    ): AiOutcome<FraudCheckResult> {
        return try {
            val prompt = buildString {
                append("Evaluate this Indian room rental listing for fraud, spam, or bait pricing:\n")
                append("Title: $title\n")
                append("Location: $cityArea, $state\n")
                append("Room Type: $roomType\n")
                append("Monthly Rent: INR $rent\n")
                append("Owner Name: $ownerName\n")
                append("Owner Note: $note\n")
                append("Flag obvious scams such as asking for advance money before visit, impossibly cheap luxury claims, spam keywords, or fake contact details.")
            }
            val jsonString = runWithFallback(primaryFraudModel, fallbackFraudModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                return AiOutcome.Error("AI Fraud Shield returned an empty response.")
            }
            val json = JSONObject(jsonString)
            val reasonsArray = json.optJSONArray("reasons")
            val reasons = if (reasonsArray != null) {
                (0 until reasonsArray.length()).mapNotNull { idx ->
                    reasonsArray.optString(idx).takeIf { it.isNotBlank() }
                }
            } else {
                emptyList()
            }
            AiOutcome.Success(
                FraudCheckResult(
                    isSuspicious = json.optBoolean("isSuspicious", false),
                    riskScore = json.optInt("riskScore", 0).coerceIn(0, 100),
                    verdict = json.optString("verdict", "Safe"),
                    reasons = reasons
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Fraud check timed out", e)
            AiOutcome.Error("AI Fraud Shield timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Fraud check failed", e)
            AiOutcome.Error(e.localizedMessage ?: "AI Fraud Shield check failed.")
        }
    }

    suspend fun streamSupportReply(
        history: List<Pair<Boolean, String>>, // Pair(isUser, text)
        userMessage: String,
        preferHindi: Boolean,
        onChunk: (String) -> Unit
    ): AiOutcome<String> {
        return try {
            val chatHistory: List<Content> = history.takeLast(8).map { (isUser, msg) ->
                content(role = if (isUser) "user" else "model") { text(msg) }
            }
            val prompt = if (preferHindi) "$userMessage\n(कृपया सरल हिन्दी में उत्तर दें।)" else userMessage
            val fullText = runWithFallback(primarySupportModel, fallbackSupportModel) { model ->
                val chat = model.startChat(history = chatHistory)
                val accumulated = StringBuilder()
                chat.sendMessageStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        onChunk(accumulated.toString())
                    }
                }
                accumulated.toString()
            }
            if (fullText.isBlank()) {
                AiOutcome.Error("Support assistant returned an empty reply.")
            } else {
                AiOutcome.Success(fullText)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Support chat timed out", e)
            AiOutcome.Error("Support reply timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Support chat failed", e)
            AiOutcome.Error(e.localizedMessage ?: "Unable to reach AI Support.")
        }
    }
}
