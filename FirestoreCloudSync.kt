package com.example.data.remote

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.R
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.RoomListingEntity
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = Firebase.auth.currentUser
    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class CloudRoomDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val state: String = "",
    val city: String = "",
    val locality: String = "",
    val rentPerMonth: Long = 0L,
    val roomType: String = "",
    val booked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudPaymentDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val payerMasked: String = "",
    val payerName: String = "",
    val payerRole: String = "Tenant",
    val amountInr: Long = 0L,
    val purpose: String = "TENANT_UNLOCK",
    val state: String = "All India",
    val utrRef: String = "",
    val aiDetectedUtr: String = "",
    val utrMatched: Boolean = false,
    val hasProofScreenshot: Boolean = false,
    val approvalStatus: String = "PENDING_APPROVAL",
    val rejectionReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudImportantNoticeDoc(
    @DocumentId val id: String = "",
    val title: String = "महत्वपूर्ण सूचना",
    val message: String = "",
    val active: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

class FirestoreCloudSync(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google before syncing with Firebase Cloud.")
    }

    fun isCloudUserSignedIn(): Boolean = !auth.currentUser?.uid.isNullOrBlank()

    suspend fun syncUserAccount(
        displayName: String,
        phone: String?,
        role: String
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val safeRole = role.takeIf { it in setOf("OWNER", "TENANT", "BOTH", "USER") } ?: "USER"
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "displayName" to displayName.trim().take(120),
                    "role" to safeRole,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                phone?.trim()?.take(20)?.takeIf { it.isNotEmpty() }?.let { updateMap["phone"] = it }
                docRef.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to displayName.trim().take(120),
                    "phone" to phone?.trim()?.take(20)?.takeIf { it.isNotEmpty() },
                    "role" to safeRole,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncRoomListing(listing: RoomListingEntity, roomDocId: String): Result<Unit> {
        var docPath = "users/unauthenticated/rooms/$roomDocId"
        return try {
            val uid = requireUserId()
            val safeId = roomDocId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
            val docRef = db.collection("users").document(uid).collection("rooms").document(safeId)
            docPath = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "title" to listing.title.trim().ifBlank { "Mitra Room" }.take(140),
                "state" to listing.state.trim().ifBlank { "All India" }.take(80),
                "city" to listing.city.trim().ifBlank { "India" }.take(80),
                "locality" to listing.locality.trim().take(120).takeIf { it.isNotEmpty() },
                "rentPerMonth" to listing.rentPerMonth.coerceIn(0, 1_000_000),
                "roomType" to listing.roomType.trim().ifBlank { "1BHK" }.take(50),
                "booked" to listing.isBooked,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncPaymentProof(
        tx: PaymentTransactionEntity,
        paymentDocId: String
    ): Result<Unit> {
        var docPath = "users/unauthenticated/payments/$paymentDocId"
        return try {
            val uid = requireUserId()
            val safeId = paymentDocId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
            val validPurpose = tx.purpose.takeIf { it in setOf("TENANT_UNLOCK", "OWNER_POST", "MEMBERSHIP") }
                ?: "TENANT_UNLOCK"
            val docRef = db.collection("users").document(uid).collection("payments").document(safeId)
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "payerMasked" to tx.payerPhone.trim().ifBlank { "Guest" }.take(40),
                "payerName" to tx.payerName.trim().ifBlank { "Mitra User" }.take(100),
                "payerRole" to if (tx.payerRole.equals("Owner", true)) "Owner" else "Tenant",
                "amountInr" to tx.amountInr.coerceIn(1, 100_000),
                "purpose" to validPurpose,
                "state" to tx.state.trim().ifBlank { "All India" }.take(80),
                "utrRef" to tx.utrRef.filter { it.isDigit() }.take(12),
                "aiDetectedUtr" to tx.aiDetectedUtr.filter { it.isDigit() }.take(12),
                "utrMatched" to tx.utrMatched,
                "hasProofScreenshot" to !tx.proofImagePath.isNullOrBlank(),
                "approvalStatus" to "PENDING_APPROVAL",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchPaymentDoc(paymentDocId: String): Result<CloudPaymentDoc?> {
        var docPath = "users/unauthenticated/payments/$paymentDocId"
        return try {
            val uid = requireUserId()
            val safeId = paymentDocId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
            val docRef = db.collection("users").document(uid).collection("payments").document(safeId)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            Result.success(
                snapshot.toObject(
                    CloudPaymentDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    fun observeUserPayments(): Flow<List<CloudPaymentDoc>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/payments"
        emitAll(
            db.collection("users").document(uid).collection("payments")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudPaymentDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updatePaymentApprovalStatus(
        ownerUid: String,
        paymentDocId: String,
        newStatus: String,
        rejectionReason: String? = null
    ): Result<Unit> {
        val path = "users/$ownerUid/payments/$paymentDocId"
        return try {
            requireUserId()
            require(newStatus in setOf("PENDING_APPROVAL", "PENDING", "APPROVED", "REJECTED")) {
                "Invalid approval status"
            }
            val updates = mutableMapOf<String, Any>(
                "approvalStatus" to newStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!rejectionReason.isNullOrBlank()) {
                updates["rejectionReason"] = rejectionReason.trim().take(240)
            }
            db.collection("users").document(ownerUid).collection("payments").document(paymentDocId)
                .update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun publishImportantNotice(
        title: String,
        message: String,
        active: Boolean
    ): Result<Unit> {
        val path = "app_config/important_notice"
        return try {
            requireUserId()
            val safeTitle = title.trim().ifBlank { "महत्वपूर्ण सूचना" }.take(120)
            val safeMessage = message.trim().take(1500)
            val payload = mapOf(
                "title" to safeTitle,
                "message" to safeMessage,
                "active" to active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document("important_notice")
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchImportantNotice(): Result<CloudImportantNoticeDoc?> {
        val path = "app_config/important_notice"
        return try {
            requireUserId()
            val snapshot = db.collection("app_config").document("important_notice")
                .get().await()
            if (!snapshot.exists()) {
                return Result.success(null)
            }
            Result.success(
                snapshot.toObject(
                    CloudImportantNoticeDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }
}
