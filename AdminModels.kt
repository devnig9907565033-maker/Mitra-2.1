package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dynamic_features")
data class DynamicFeatureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val titleEn: String,
    val titleHi: String,
    val description: String,
    val category: String, // "module" or "membership"
    val priceInr: Int = 0, // Used when category == "membership"
    val isEnabled: Boolean = true,
    val isBuiltIn: Boolean = false
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userPhone: String,
    val category: String, // "Fraud Report", "Payment Issue", "Listing Help", "Suggestion", "General"
    val message: String,
    val relatedRoomTitle: String? = null,
    val adminReply: String? = null,
    val status: String = "Open", // "Open" or "Resolved"
    val state: String = "All India",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "payment_transactions")
data class PaymentTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val payerPhone: String,
    val amountInr: Int,
    val purpose: String, // "TENANT_UNLOCK", "OWNER_POST", "MEMBERSHIP"
    val state: String = "All India",
    val utrRef: String = "",
    val planTitle: String? = null,
    val proofImagePath: String? = null,
    val approvalStatus: String = "APPROVED", // "PENDING_APPROVAL", "PENDING", "APPROVED", "REJECTED"
    val payerName: String = "",
    val payerRole: String = "Tenant", // "Owner" or "Tenant"
    val aiDetectedUtr: String = "",
    val aiVerificationNote: String = "",
    val utrMatched: Boolean = false,
    val rejectionReason: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "security_alerts")
data class SecurityAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val alertType: String, // "BRUTE_FORCE", "UNAUTHORIZED_ACCESS", "FAKE_LISTING", "BOT_SPAM", "LOCKDOWN", "ACCOUNT_BLOCKED", "SHIELD_STATUS"
    val severity: String, // "CRITICAL", "HIGH", "INFO"
    val messageHi: String,
    val messageEn: String,
    val actorMasked: String = "System",
    val actionTaken: String = "Blocked",
    val integrityHash: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_users")
data class AppUserEntity(
    @PrimaryKey val phoneKey: String, // Normalized 10-digit local key (masked in UI)
    val role: String = "USER", // "OWNER", "TENANT", "BOTH", or "USER"
    val displayName: String = "",
    val firstSeenAt: Long = System.currentTimeMillis(),
    val lastActiveAt: Long = System.currentTimeMillis(),
    val loginCount: Int = 1,
    val isCurrentlyActive: Boolean = false
)
