package com.example.ui.state

import com.example.ai.PhotoVerificationResult
import com.example.data.local.ImportantNoticeData
import com.example.data.local.LanguagePreferences
import com.example.data.local.RoleProfileData
import com.example.data.local.SecuritySettings
import com.example.data.model.AppLanguage
import com.example.data.model.AppUserEntity
import com.example.data.model.DynamicFeatureEntity
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.RoomAppointmentEntity
import com.example.data.model.RoomListingEntity
import com.example.data.model.SecurityAlertEntity
import com.example.data.model.SupportTicketEntity
import com.example.location.GeoPoint
import com.example.location.LocationHelper

enum class BottomTab {
    HOME,
    SEARCH,
    FAVORITES,
    MEMBERSHIP,
    PROFILE
}

enum class ProfileRole {
    OWNER,
    TENANT
}

enum class SubScreen {
    NONE,
    OWNER_STUDIO,
    OWNER_PROFILE,
    TENANT_PROFILE,
    HELP_SUPPORT,
    ADMIN_PANEL
}

enum class PendingPaymentAction {
    UNLOCK_TENANT,
    PUBLISH_ROOM
}

enum class AdminAuthStep {
    MOBILE_OTP,
    CUSTOM_PIN,
    BIOMETRIC_2FA,
    UNLOCKED
}

enum class PhotoVerifyStatus {
    IDLE,
    VERIFYING,
    VERIFIED,
    FLAGGED,
    ERROR
}

data class LoginState(
    val phoneInput: String = "",
    val otpInput: String = "",
    val otpSent: Boolean = false,
    val errorMessage: String? = null
)

data class RoomFilterState(
    val query: String = "",
    val selectedState: String = "All States",
    val selectedRoomType: String = "All",
    val useRadiusFilter: Boolean = true
) {
    val isActive: Boolean
        get() = query.isNotBlank() ||
            selectedState != "All States" ||
            selectedRoomType != "All"
}

const val MAX_OWNER_ROOM_POSTS = 5

data class UploadedPhotoItem(
    val localPath: String,
    val sha256: String
)

data class UploadedVideoItem(
    val localPath: String,
    val durationSec: Int,
    val thumbnailPath: String? = null
)

data class PostRoomFormState(
    val title: String = "",
    val state: String = "Madhya Pradesh",
    val cityArea: String = "",
    val rentText: String = "",
    val roomType: String = "1BHK",
    val ownerName: String = "",
    val ownerPhone: String = "",
    val mitraNote: String = "",
    val imageKey: String = "studio",
    val selectedFacilities: Set<String> = setOf("WiFi", "RO Water", "Attached Washroom", "24x7 Power"),
    val customFacilityInput: String = "",
    val uploadedPhotos: List<UploadedPhotoItem> = emptyList(),
    val uploadedVideo: UploadedVideoItem? = null,
    val photoVerifyStatus: PhotoVerifyStatus = PhotoVerifyStatus.IDLE,
    val photoVerifyResult: PhotoVerificationResult? = null,
    val photoVerifyError: String? = null,
    val isScanningFraud: Boolean = false,
    val lastFraudBlockMessage: String? = null,
    val showValidationError: Boolean = false,
    val lastPublishedTitle: String? = null
)

data class AdminState(
    val showGateDialog: Boolean = false,
    val authStep: AdminAuthStep = AdminAuthStep.MOBILE_OTP,
    val mobileInput: String = "",
    val otpInput: String = "",
    val generatedOtpCode: String? = null,
    val otpSent: Boolean = false,
    val pinInput: String = "",
    val twoFaInput: String = "",
    val authError: String? = null,
    val showPanel: Boolean = false,
    val upiId: String = LanguagePreferences.DEFAULT_UPI_ID,
    val qrImagePath: String? = null,
    val security: SecuritySettings = SecuritySettings(),
    val changeMobileOtpCode: String? = null,
    val changeMobileOtpSent: Boolean = false,
    val changeMobileError: String? = null,
    val failedAttempts: Int = 0,
    val lockedUntilMs: Long = 0L
)

data class PaymentGateState(
    val isVisible: Boolean = false,
    val pendingAction: PendingPaymentAction = PendingPaymentAction.UNLOCK_TENANT,
    val utrInput: String = "",
    val proofImagePath: String? = null,
    val isVerifying: Boolean = false,
    val errorMessage: String? = null,
    val planTitle: String? = null,
    val feeInrOverride: Int? = null
)

data class PaymentPendingState(
    val isVisible: Boolean = false,
    val isRefreshing: Boolean = false,
    val status: String = "NONE", // "NONE", "PENDING_APPROVAL", "APPROVED", "REJECTED"
    val transaction: PaymentTransactionEntity? = null,
    val rejectionReason: String? = null
)

data class SupportChatItem(
    val id: Long,
    val isFromUser: Boolean,
    val text: String,
    val isError: Boolean = false
)

data class SupportState(
    val activeTab: Int = 0, // 0 = 24x7 Chat, 1 = FAQ, 2 = Report Issue
    val chatMessages: List<SupportChatItem> = emptyList(),
    val chatInput: String = "",
    val isStreaming: Boolean = false,
    val reportCategory: String = "Fraud Report",
    val reportState: String = "Madhya Pradesh",
    val reportRoomTitle: String = "",
    val reportMessage: String = ""
)

data class RoomMitraUiState(
    val isLoading: Boolean = true,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val isLoggedIn: Boolean = false,
    val activeTab: BottomTab = BottomTab.HOME,
    val subScreen: SubScreen = SubScreen.NONE,
    val loggedInPhone: String? = null,
    val loggedInEmail: String? = null,
    val isSessionPaid: Boolean = false,
    val bookedRoomIds: Set<Long> = emptySet(),
    val currentLocation: GeoPoint = LocationHelper.defaultGeoPoint,
    val locationPermissionGranted: Boolean = false,
    val loginState: LoginState = LoginState(),
    val adminState: AdminState = AdminState(),
    val paymentGate: PaymentGateState = PaymentGateState(),
    val paymentPending: PaymentPendingState = PaymentPendingState(),
    val filters: RoomFilterState = RoomFilterState(),
    val allListings: List<RoomListingEntity> = emptyList(),
    val filteredListings: List<RoomListingEntity> = emptyList(),
    val favoriteListings: List<RoomListingEntity> = emptyList(),
    val roomDistancesKm: Map<Long, Double> = emptyMap(),
    val ownerListings: List<RoomListingEntity> = emptyList(),
    val dynamicFeatures: List<DynamicFeatureEntity> = emptyList(),
    val supportTickets: List<SupportTicketEntity> = emptyList(),
    val userMessageCounts: Map<Long, Int> = emptyMap(),
    val allChatMessageCounts: Map<Long, Int> = emptyMap(),
    val showCustomerOnboarding: Boolean = false,
    val lockedRole: ProfileRole? = null,
    val pendingRoleProfilePrompt: ProfileRole? = null,
    val importantNotice: ImportantNoticeData = ImportantNoticeData(),
    val showImportantNoticeDialog: Boolean = false,
    val selectedDetailRoom: RoomListingEntity? = null,
    val activeChatRoom: RoomListingEntity? = null,
    val bookingConfirmedRoom: RoomListingEntity? = null,
    val chatInputText: String = "",
    val postForm: PostRoomFormState = PostRoomFormState(),
    val supportState: SupportState = SupportState(),
    val pendingDeleteRoom: RoomListingEntity? = null,
    val ownerProfile: RoleProfileData = RoleProfileData(),
    val tenantProfile: RoleProfileData = RoleProfileData(),
    val appointments: List<RoomAppointmentEntity> = emptyList(),
    val paymentTransactions: List<PaymentTransactionEntity> = emptyList(),
    val securityAlerts: List<SecurityAlertEntity> = emptyList(),
    val appUsers: List<AppUserEntity> = emptyList()
) {
    fun isModuleEnabled(titleEn: String): Boolean {
        val match = dynamicFeatures.firstOrNull {
            it.category == "module" && it.titleEn.equals(titleEn, ignoreCase = true)
        }
        return match?.isEnabled ?: true
    }

    val sadasyataEnabled: Boolean get() = isModuleEnabled("Sadasyata Plans")
    val radiusFilterModuleEnabled: Boolean get() = isModuleEnabled("5 km Radius Filter")
    val chatCallModuleEnabled: Boolean
        get() = dynamicFeatures.firstOrNull {
            it.category == "module" && it.titleEn.equals("Live Chat & Call", ignoreCase = true)
        }?.isEnabled ?: false
    val effectiveUnlockFee: Int get() = paymentGate.feeInrOverride ?: adminState.security.unlockFeeInr
    val isAdminUser: Boolean
        get() {
            val current = loggedInPhone.orEmpty().filter { it.isDigit() }.takeLast(10)
            val admin = adminState.security.adminMobile.filter { it.isDigit() }.takeLast(10)
            return current.length == 10 && current == admin
        }
}
