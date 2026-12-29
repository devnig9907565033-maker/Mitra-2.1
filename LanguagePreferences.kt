package com.example.data.local

import android.content.Context
import com.example.data.model.AppLanguage

data class RoleProfileData(
    val fullName: String = "",
    val phone: String = "",
    val cityAddress: String = "",
    val occupationOrProperty: String = "",
    val idType: String = "",
    val idNumber: String = "",
    val preferredBudgetOrRules: String = "",
    val aboutBio: String = "",
    val photoPath: String? = null
) {
    val isComplete: Boolean
        get() = fullName.isNotBlank() &&
            phone.isNotBlank() &&
            cityAddress.isNotBlank() &&
            !photoPath.isNullOrBlank()

    val maskedDocDisplay: String
        get() = maskDocumentNumber(idType, idNumber)
}

/**
 * Strictly masks personal ID numbers (Aadhaar, PAN, Voter ID, Driving License, etc.)
 * so other users NEVER see raw document digits — only name and masked placeholder.
 */
fun maskDocumentNumber(idType: String, rawNumber: String): String {
    val lower = idType.lowercase()
    return when {
        lower.contains("aadhaar") || lower.contains("aadhar") || lower.contains("आधार") ->
            "XXXX-XXXX-XXXX (Masked Aadhaar)"
        lower.contains("pan") || lower.contains("पैन") ->
            "XXXXX-XXXX-X (Masked PAN)"
        idType.isNotBlank() ->
            "XXXX-XXXX (Masked $idType)"
        rawNumber.isNotBlank() ->
            "XXXX-XXXX-XXXX (Masked ID)"
        else ->
            "Masked ID (Verified)"
    }
}

data class SecuritySettings(
    val aiFraudEnabled: Boolean = true,
    val aiPhotoVerifyEnabled: Boolean = true,
    val autoBlockFakeListings: Boolean = true,
    val otpPinLockEnabled: Boolean = true,
    val adminPin: String = "1234",
    val admin2faCode: String = "8899",
    val adminMobile: String = LanguagePreferences.DEFAULT_ADMIN_MOBILE,
    val supportPhone: String = "+911800123456",
    val unlockFeeInr: Int = 10,
    val radiusKm: Int = 5,
    val securityShieldActive: Boolean = true,
    val emergencyLockdown: Boolean = false,
    val antiScreenshotEnabled: Boolean = false,
    val dataEncryptionEnabled: Boolean = true,
    val blockedPhones: Set<String> = emptySet()
)

data class ImportantNoticeData(
    val title: String = "महत्वपूर्ण सूचना",
    val message: String = "",
    val active: Boolean = false,
    val updatedAtMs: Long = 0L
) {
    val hasDisplayableMessage: Boolean
        get() = active && message.isNotBlank()
}

class LanguagePreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadLanguage(): AppLanguage =
        AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code))

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun loadLoggedInPhone(): String? = prefs.getString(KEY_PHONE, null)

    fun saveLoggedInPhone(phone: String) {
        prefs.edit().putString(KEY_PHONE, phone).apply()
    }

    fun clearLoggedInPhone() {
        prefs.edit().remove(KEY_PHONE).apply()
    }

    fun loadIsSessionPaid(): Boolean = prefs.getBoolean(KEY_SESSION_PAID, false)

    fun saveIsSessionPaid(paid: Boolean) {
        prefs.edit().putBoolean(KEY_SESSION_PAID, paid).apply()
    }

    fun loadLastUtr(): String? = prefs.getString(KEY_LAST_UTR, null)

    fun saveLastUtr(utr: String?) {
        if (utr.isNullOrBlank()) prefs.edit().remove(KEY_LAST_UTR).apply()
        else prefs.edit().putString(KEY_LAST_UTR, utr).apply()
    }

    fun loadPaymentVerificationStatus(): String =
        prefs.getString(KEY_PAYMENT_VERIFY_STATUS, "NONE").orEmpty().ifBlank { "NONE" }

    fun savePaymentVerificationStatus(status: String) {
        prefs.edit().putString(KEY_PAYMENT_VERIFY_STATUS, status).apply()
    }

    fun loadPendingPaymentTxId(): Long = prefs.getLong(KEY_PENDING_PAYMENT_TX_ID, -1L)

    fun savePendingPaymentTxId(txId: Long) {
        prefs.edit().putLong(KEY_PENDING_PAYMENT_TX_ID, txId).apply()
    }

    fun loadPendingPaymentDocId(): String? = prefs.getString(KEY_PENDING_PAYMENT_DOC_ID, null)

    fun savePendingPaymentDocId(docId: String?) {
        if (docId.isNullOrBlank()) prefs.edit().remove(KEY_PENDING_PAYMENT_DOC_ID).apply()
        else prefs.edit().putString(KEY_PENDING_PAYMENT_DOC_ID, docId).apply()
    }

    fun loadPaymentRejectionReason(): String? = prefs.getString(KEY_PAYMENT_REJECTION_REASON, null)

    fun savePaymentRejectionReason(reason: String?) {
        if (reason.isNullOrBlank()) prefs.edit().remove(KEY_PAYMENT_REJECTION_REASON).apply()
        else prefs.edit().putString(KEY_PAYMENT_REJECTION_REASON, reason).apply()
    }

    fun loadAdminUpiId(): String =
        prefs.getString(KEY_ADMIN_UPI_ID, DEFAULT_UPI_ID).orEmpty().ifBlank { DEFAULT_UPI_ID }

    fun saveAdminUpiId(upiId: String) {
        prefs.edit().putString(KEY_ADMIN_UPI_ID, upiId.trim()).apply()
    }

    fun loadAdminQrPath(): String? = prefs.getString(KEY_ADMIN_QR_PATH, null)

    fun saveAdminQrPath(path: String?) {
        if (path.isNullOrBlank()) prefs.edit().remove(KEY_ADMIN_QR_PATH).apply()
        else prefs.edit().putString(KEY_ADMIN_QR_PATH, path).apply()
    }

    fun loadBookedRoomIds(): Set<Long> =
        prefs.getStringSet(KEY_BOOKED_ROOMS, emptySet())
            .orEmpty()
            .mapNotNull { it.toLongOrNull() }
            .toSet()

    fun saveBookedRoomIds(ids: Set<Long>) {
        prefs.edit().putStringSet(KEY_BOOKED_ROOMS, ids.map { it.toString() }.toSet()).apply()
    }

    fun isCustomerOnboardingCompleted(phoneRaw: String?): Boolean {
        val key = phoneRaw.orEmpty().filter { it.isDigit() }.takeLast(10)
        if (key.length != 10) return false
        return prefs.getBoolean("${KEY_ONBOARDING_DONE_PREFIX}$key", false)
    }

    fun markCustomerOnboardingCompleted(phoneRaw: String?) {
        val key = phoneRaw.orEmpty().filter { it.isDigit() }.takeLast(10)
        if (key.length != 10) return
        prefs.edit().putBoolean("${KEY_ONBOARDING_DONE_PREFIX}$key", true).apply()
    }

    fun loadLockedRole(phoneRaw: String?): String? {
        val key = phoneRaw.orEmpty().filter { it.isDigit() }.takeLast(10)
        if (key.length != 10) return null
        return prefs.getString("${KEY_LOCKED_ROLE_PREFIX}$key", null)
            ?.takeIf { it == "OWNER" || it == "TENANT" }
    }

    fun saveLockedRole(phoneRaw: String?, role: String) {
        val key = phoneRaw.orEmpty().filter { it.isDigit() }.takeLast(10)
        if (key.length != 10) return
        if (role == "OWNER" || role == "TENANT") {
            prefs.edit().putString("${KEY_LOCKED_ROLE_PREFIX}$key", role).apply()
        }
    }

    fun clearLockedRole(phoneRaw: String?) {
        val key = phoneRaw.orEmpty().filter { it.isDigit() }.takeLast(10)
        if (key.length != 10) return
        prefs.edit().remove("${KEY_LOCKED_ROLE_PREFIX}$key").apply()
    }

    fun hasAppliedDefaultChatBlock(): Boolean =
        prefs.getBoolean(KEY_DEFAULT_CHAT_BLOCK_APPLIED, false)

    fun markDefaultChatBlockApplied() {
        prefs.edit().putBoolean(KEY_DEFAULT_CHAT_BLOCK_APPLIED, true).apply()
    }

    fun loadImportantNotice(): ImportantNoticeData = ImportantNoticeData(
        title = prefs.getString(KEY_NOTICE_TITLE, "महत्वपूर्ण सूचना").orEmpty().ifBlank { "महत्वपूर्ण सूचना" },
        message = prefs.getString(KEY_NOTICE_MESSAGE, "").orEmpty(),
        active = prefs.getBoolean(KEY_NOTICE_ACTIVE, false),
        updatedAtMs = prefs.getLong(KEY_NOTICE_UPDATED_AT, 0L)
    )

    fun saveImportantNotice(notice: ImportantNoticeData) {
        prefs.edit()
            .putString(KEY_NOTICE_TITLE, notice.title.trim().ifBlank { "महत्वपूर्ण सूचना" })
            .putString(KEY_NOTICE_MESSAGE, notice.message.trim())
            .putBoolean(KEY_NOTICE_ACTIVE, notice.active)
            .putLong(KEY_NOTICE_UPDATED_AT, notice.updatedAtMs)
            .apply()
    }

    fun clearImportantNotice() {
        prefs.edit()
            .putString(KEY_NOTICE_TITLE, "महत्वपूर्ण सूचना")
            .putString(KEY_NOTICE_MESSAGE, "")
            .putBoolean(KEY_NOTICE_ACTIVE, false)
            .putLong(KEY_NOTICE_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun loadOwnerProfile(fallbackPhone: String = ""): RoleProfileData =
        loadProfile("owner_profile", fallbackPhone)

    fun saveOwnerProfile(profile: RoleProfileData) {
        saveProfile("owner_profile", profile)
    }

    fun loadTenantProfile(fallbackPhone: String = ""): RoleProfileData =
        loadProfile("tenant_profile", fallbackPhone)

    fun saveTenantProfile(profile: RoleProfileData) {
        saveProfile("tenant_profile", profile)
    }

    private fun loadProfile(prefix: String, fallbackPhone: String): RoleProfileData {
        val rawPhoto = prefs.getString("${prefix}_photo", null)
        return RoleProfileData(
            fullName = prefs.getString("${prefix}_name", "").orEmpty(),
            phone = prefs.getString("${prefix}_phone", fallbackPhone).orEmpty().ifBlank { fallbackPhone },
            cityAddress = prefs.getString("${prefix}_address", "").orEmpty(),
            occupationOrProperty = prefs.getString("${prefix}_occ_prop", "").orEmpty(),
            idType = prefs.getString("${prefix}_id_type", "").orEmpty(),
            idNumber = prefs.getString("${prefix}_id_num", "").orEmpty(),
            preferredBudgetOrRules = prefs.getString("${prefix}_pref", "").orEmpty(),
            aboutBio = prefs.getString("${prefix}_bio", "").orEmpty(),
            photoPath = rawPhoto?.takeIf { it.isNotBlank() && java.io.File(it).exists() }
        )
    }

    private fun saveProfile(prefix: String, profile: RoleProfileData) {
        val editor = prefs.edit()
            .putString("${prefix}_name", profile.fullName.trim())
            .putString("${prefix}_phone", profile.phone.trim())
            .putString("${prefix}_address", profile.cityAddress.trim())
            .putString("${prefix}_occ_prop", profile.occupationOrProperty.trim())
            .putString("${prefix}_id_type", profile.idType.trim())
            .putString("${prefix}_id_num", profile.idNumber.trim())
            .putString("${prefix}_pref", profile.preferredBudgetOrRules.trim())
            .putString("${prefix}_bio", profile.aboutBio.trim())
        if (profile.photoPath.isNullOrBlank()) {
            editor.remove("${prefix}_photo")
        } else {
            editor.putString("${prefix}_photo", profile.photoPath)
        }
        editor.apply()
    }

    fun loadSecuritySettings(): SecuritySettings {
        val rawAdminMobile = prefs.getString(KEY_ADMIN_MOBILE, DEFAULT_ADMIN_MOBILE)
            .orEmpty()
            .filter { it.isDigit() }
            .takeLast(10)
        val migratedAdminMobile = if (rawAdminMobile.length != 10 || rawAdminMobile == LEGACY_ADMIN_MOBILE) {
            prefs.edit().putString(KEY_ADMIN_MOBILE, DEFAULT_ADMIN_MOBILE).apply()
            DEFAULT_ADMIN_MOBILE
        } else {
            rawAdminMobile
        }
        return SecuritySettings(
            aiFraudEnabled = prefs.getBoolean(KEY_AI_FRAUD, true),
            aiPhotoVerifyEnabled = prefs.getBoolean(KEY_AI_PHOTO, true),
            autoBlockFakeListings = prefs.getBoolean(KEY_AUTO_BLOCK, true),
            otpPinLockEnabled = prefs.getBoolean(KEY_OTP_PIN_LOCK, true),
            adminPin = prefs.getString(KEY_ADMIN_PIN, "1234").orEmpty().ifBlank { "1234" },
            admin2faCode = prefs.getString(KEY_ADMIN_2FA, "8899").orEmpty().ifBlank { "8899" },
            adminMobile = migratedAdminMobile,
            supportPhone = prefs.getString(KEY_SUPPORT_PHONE, "+911800123456").orEmpty().ifBlank { "+911800123456" },
            unlockFeeInr = prefs.getInt(KEY_UNLOCK_FEE, 10).coerceAtLeast(1),
            radiusKm = prefs.getInt(KEY_RADIUS_KM, 5).coerceIn(1, 50),
            securityShieldActive = prefs.getBoolean(KEY_SHIELD_ACTIVE, true),
            emergencyLockdown = prefs.getBoolean(KEY_EMERGENCY_LOCKDOWN, false),
            antiScreenshotEnabled = prefs.getBoolean(KEY_ANTI_SCREENSHOT_OPT_IN, false),
            dataEncryptionEnabled = prefs.getBoolean(KEY_DATA_ENCRYPTION, true),
            blockedPhones = prefs.getStringSet(KEY_BLOCKED_PHONES, emptySet()).orEmpty().toSet()
        )
    }

    fun saveSecuritySettings(s: SecuritySettings) {
        prefs.edit()
            .putBoolean(KEY_AI_FRAUD, s.aiFraudEnabled)
            .putBoolean(KEY_AI_PHOTO, s.aiPhotoVerifyEnabled)
            .putBoolean(KEY_AUTO_BLOCK, s.autoBlockFakeListings)
            .putBoolean(KEY_OTP_PIN_LOCK, s.otpPinLockEnabled)
            .putString(KEY_ADMIN_PIN, s.adminPin)
            .putString(KEY_ADMIN_2FA, s.admin2faCode)
            .putString(KEY_ADMIN_MOBILE, s.adminMobile)
            .putString(KEY_SUPPORT_PHONE, s.supportPhone)
            .putInt(KEY_UNLOCK_FEE, s.unlockFeeInr.coerceAtLeast(1))
            .putInt(KEY_RADIUS_KM, s.radiusKm.coerceIn(1, 50))
            .putBoolean(KEY_SHIELD_ACTIVE, s.securityShieldActive)
            .putBoolean(KEY_EMERGENCY_LOCKDOWN, s.emergencyLockdown)
            .putBoolean(KEY_ANTI_SCREENSHOT_OPT_IN, s.antiScreenshotEnabled)
            .putBoolean(KEY_DATA_ENCRYPTION, s.dataEncryptionEnabled)
            .putStringSet(KEY_BLOCKED_PHONES, s.blockedPhones.toSet())
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "room_mitra_prefs"
        private const val KEY_LANGUAGE = "selected_language"
        private const val KEY_PHONE = "logged_in_phone"
        private const val KEY_SESSION_PAID = "is_session_paid"
        private const val KEY_LAST_UTR = "last_paid_utr"
        private const val KEY_PAYMENT_VERIFY_STATUS = "payment_verify_status"
        private const val KEY_PENDING_PAYMENT_TX_ID = "pending_payment_tx_id"
        private const val KEY_PENDING_PAYMENT_DOC_ID = "pending_payment_doc_id"
        private const val KEY_PAYMENT_REJECTION_REASON = "payment_rejection_reason"
        private const val KEY_ADMIN_UPI_ID = "admin_upi_id"
        private const val KEY_ADMIN_QR_PATH = "admin_qr_path"
        private const val KEY_BOOKED_ROOMS = "booked_room_ids"
        private const val KEY_AI_FRAUD = "ai_fraud_enabled"
        private const val KEY_AI_PHOTO = "ai_photo_verify_enabled"
        private const val KEY_AUTO_BLOCK = "auto_block_fake_listings"
        private const val KEY_OTP_PIN_LOCK = "otp_pin_lock_enabled"
        private const val KEY_ADMIN_PIN = "admin_custom_pin"
        private const val KEY_ADMIN_2FA = "admin_2fa_code"
        private const val KEY_ADMIN_MOBILE = "admin_mobile"
        private const val KEY_SUPPORT_PHONE = "support_phone"
        private const val KEY_UNLOCK_FEE = "unlock_fee_inr"
        private const val KEY_RADIUS_KM = "search_radius_km"
        private const val KEY_SHIELD_ACTIVE = "security_shield_active"
        private const val KEY_EMERGENCY_LOCKDOWN = "emergency_lockdown_active"
        private const val KEY_ANTI_SCREENSHOT_OPT_IN = "anti_screenshot_opt_in_v2"
        private const val KEY_DATA_ENCRYPTION = "data_encryption_enabled"
        private const val KEY_BLOCKED_PHONES = "blocked_suspicious_phones"
        private const val KEY_ONBOARDING_DONE_PREFIX = "customer_onboarding_done_"
        private const val KEY_LOCKED_ROLE_PREFIX = "locked_role_"
        private const val KEY_DEFAULT_CHAT_BLOCK_APPLIED = "default_chat_block_v1_applied"
        private const val KEY_NOTICE_TITLE = "important_notice_title"
        private const val KEY_NOTICE_MESSAGE = "important_notice_message"
        private const val KEY_NOTICE_ACTIVE = "important_notice_active"
        private const val KEY_NOTICE_UPDATED_AT = "important_notice_updated_at"
        const val DEFAULT_UPI_ID = "YOUR_UPI_ID@upi"
        const val DEFAULT_ADMIN_MOBILE = "7000021541"
        private const val LEGACY_ADMIN_MOBILE = "9826000000"
    }
}
