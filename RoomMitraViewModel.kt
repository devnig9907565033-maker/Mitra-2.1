package com.example.ui.state

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.AiOutcome
import com.example.ai.MitraAiService
import com.example.data.local.ImportantNoticeData
import com.example.data.local.LanguagePreferences
import com.example.data.local.RoleProfileData
import com.example.data.local.SecurityCryptoHelper
import com.example.data.local.SecuritySettings
import com.example.data.model.AppLanguage
import com.example.data.model.AppUserEntity
import com.example.data.model.ChatMessageEntity
import com.example.data.model.DynamicFeatureEntity
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.RoomAppointmentEntity
import com.example.data.model.RoomListingEntity
import com.example.data.model.SecurityAlertEntity
import com.example.data.model.SupportTicketEntity
import com.example.data.model.copy
import com.example.data.model.paymentCopy
import com.example.data.model.v2Copy
import com.example.data.remote.FirestoreCloudSync
import com.example.data.repository.RoomMitraRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.example.location.GeoPoint
import com.example.location.LocationHelper
import com.example.ui.components.ImageUtils
import com.example.ui.components.VideoImportResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.security.SecureRandom
import java.util.concurrent.atomic.AtomicLong

@OptIn(ExperimentalCoroutinesApi::class)
class RoomMitraViewModel(
    private val repository: RoomMitraRepository,
    private val preferences: LanguagePreferences,
    private val aiService: MitraAiService,
    private val cloudSync: FirestoreCloudSync? = null
) : ViewModel() {

    private val initialPhone = preferences.loadLoggedInPhone()
    private val initialLang = preferences.loadLanguage()
    private val initialSecurity = preferences.loadSecuritySettings()
    private val supportIdCounter = AtomicLong(10L)

    private val _language = MutableStateFlow(initialLang)
    private val _loggedInPhone = MutableStateFlow(initialPhone)
    private val _loggedInEmail = MutableStateFlow<String?>(null)
    private val _isSessionPaid = MutableStateFlow(
        if (initialPhone != null) preferences.loadIsSessionPaid() else false
    )
    private val _bookedRoomIds = MutableStateFlow(preferences.loadBookedRoomIds())
    private val _activeTab = MutableStateFlow(BottomTab.HOME)
    private val _subScreen = MutableStateFlow(SubScreen.NONE)
    private val _currentLocation = MutableStateFlow(LocationHelper.defaultGeoPoint)
    private val _locationPermissionGranted = MutableStateFlow(false)
    private val _loginState = MutableStateFlow(LoginState())
    private val _adminState = MutableStateFlow(
        AdminState(
            upiId = preferences.loadAdminUpiId(),
            qrImagePath = preferences.loadAdminQrPath()?.takeIf { File(it).exists() },
            security = initialSecurity
        )
    )
    private val _paymentGate = MutableStateFlow(PaymentGateState())
    private val _paymentPending = MutableStateFlow(
        PaymentPendingState(
            isVisible = false,
            status = if (initialPhone != null) preferences.loadPaymentVerificationStatus() else "NONE",
            rejectionReason = if (initialPhone != null) preferences.loadPaymentRejectionReason() else null
        )
    )
    private val _filters = MutableStateFlow(RoomFilterState())
    private val _isLoading = MutableStateFlow(true)
    private val _selectedDetailRoomId = MutableStateFlow<Long?>(null)
    private val _activeChatRoomId = MutableStateFlow<Long?>(null)
    private val _bookingConfirmedRoomId = MutableStateFlow<Long?>(null)
    private val _chatInputText = MutableStateFlow("")
    private val _postForm = MutableStateFlow(
        PostRoomFormState(
            ownerName = preferences.loadOwnerProfile(initialPhone?.let { "+91$it" }.orEmpty()).fullName,
            ownerPhone = initialPhone?.let { "+91$it" }.orEmpty()
        )
    )
    private val _ownerProfile = MutableStateFlow(
        preferences.loadOwnerProfile(initialPhone?.let { "+91$it" }.orEmpty())
    )
    private val _tenantProfile = MutableStateFlow(
        preferences.loadTenantProfile(initialPhone?.let { "+91$it" }.orEmpty())
    )
    private var profileReturnSubScreen: SubScreen = SubScreen.NONE
    private val _pendingDeleteRoomId = MutableStateFlow<Long?>(null)
    private val _supportState = MutableStateFlow(
        SupportState(
            chatMessages = listOf(
                SupportChatItem(
                    id = 1L,
                    isFromUser = false,
                    text = initialLang.v2Copy().supportWelcomeMsg
                )
            )
        )
    )

    private val _showCustomerOnboarding = MutableStateFlow(false)
    private val _lockedRole = MutableStateFlow<ProfileRole?>(loadSavedLockedRole(initialPhone))
    private val _pendingRoleProfilePrompt = MutableStateFlow<ProfileRole?>(null)
    private var autoEnterRoleAfterSave: ProfileRole? = null
    private val _importantNotice = MutableStateFlow(preferences.loadImportantNotice())
    private val _showImportantNoticeDialog = MutableStateFlow(false)
    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private fun loadSavedLockedRole(phoneRaw: String?): ProfileRole? =
        preferences.loadLockedRole(phoneRaw)?.let { raw ->
            runCatching { ProfileRole.valueOf(raw) }.getOrNull()
        }

    private val messageCountsMap: StateFlow<Map<Long, Int>> = repository.userMessageCounts
        .map { list -> list.associate { it.roomId to it.count } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private val allChatCountsMap: StateFlow<Map<Long, Int>> = repository.allChatRoomCounts
        .map { list -> list.associate { it.roomId to it.count } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private val roleLockFlow = combine(_lockedRole, _pendingRoleProfilePrompt) { locked, prompt ->
        locked to prompt
    }

    private val identityFlow = combine(_loggedInPhone, _loggedInEmail) { phone, email ->
        phone to email
    }

    private val navFlow = combine(
        _language,
        identityFlow,
        _activeTab,
        _subScreen,
        combine(_isLoading, _showCustomerOnboarding, roleLockFlow) { loading, onboard, rolePair ->
            Triple(loading, onboard, rolePair)
        }
    ) { lang, idPair, tab, sub, statusTriple ->
        NavBundle(
            language = lang,
            loggedInPhone = idPair.first,
            loggedInEmail = idPair.second,
            activeTab = tab,
            subScreen = sub,
            isLoading = statusTriple.first,
            showCustomerOnboarding = statusTriple.second,
            lockedRole = statusTriple.third.first,
            pendingRoleProfilePrompt = statusTriple.third.second
        )
    }

    private val authLocBaseFlow = combine(
        _loginState,
        _currentLocation,
        _locationPermissionGranted,
        _isSessionPaid,
        _bookedRoomIds
    ) { login, loc, perm, paid, booked ->
        AuthLocBase(login, loc, perm, paid, booked)
    }

    private val authLocFlow = combine(
        authLocBaseFlow,
        _ownerProfile,
        _tenantProfile
    ) { base, ownerP, tenantP ->
        AuthLocBundle(
            base.loginState,
            base.currentLocation,
            base.locationPermissionGranted,
            base.isSessionPaid,
            base.bookedRoomIds,
            ownerP,
            tenantP
        )
    }

    private val paymentUiFlow = combine(_paymentGate, _paymentPending) { gate, pending ->
        gate to pending
    }

    private val adminPayFlow = combine(
        _adminState,
        paymentUiFlow,
        _filters,
        _postForm,
        _supportState
    ) { admin, payPair, filters, form, support ->
        AdminPayBundle(admin, payPair.first, payPair.second, filters, form, support)
    }

    private val noticeUiFlow = combine(_importantNotice, _showImportantNoticeDialog) { notice, show ->
        notice to show
    }

    private val overlayFlow = combine(
        _selectedDetailRoomId,
        _activeChatRoomId,
        _bookingConfirmedRoomId,
        combine(_chatInputText, noticeUiFlow) { chatInput, noticePair -> chatInput to noticePair },
        _pendingDeleteRoomId
    ) { detail, chat, booked, chatNotice, del ->
        OverlayBundle(detail, chat, booked, chatNotice.first, del, chatNotice.second.first, chatNotice.second.second)
    }

    private val dbBaseFlow = combine(
        repository.allListings,
        repository.dynamicFeatures,
        repository.supportTickets,
        combine(messageCountsMap, allChatCountsMap) { userCounts, allCounts -> userCounts to allCounts }
    ) { listings, features, tickets, countPair ->
        DbBaseBundle(listings, features, tickets, countPair.first, countPair.second)
    }

    private val dbFlow = combine(
        dbBaseFlow,
        repository.appointments,
        repository.paymentTransactions,
        repository.securityAlerts,
        repository.appUsers
    ) { base, appointments, payments, alerts, appUsers ->
        DbBundle(
            base.listings,
            base.features,
            base.tickets,
            base.msgCounts,
            base.allChatCounts,
            appointments,
            payments,
            alerts,
            appUsers
        )
    }

    val uiState: StateFlow<RoomMitraUiState> = combine(
        dbFlow,
        navFlow,
        authLocFlow,
        adminPayFlow,
        overlayFlow
    ) { db, nav, authLoc, adminPay, ov ->
        val radiusModuleOn = db.features.firstOrNull {
            it.category == "module" && it.titleEn.equals("5 km Radius Filter", ignoreCase = true)
        }?.isEnabled ?: true

        val visibleListings = db.listings.filter { it.moderationStatus != "blocked" }
        val distances = visibleListings.associate { room ->
            room.id to computeEffectiveDistanceKm(room, authLoc.currentLocation)
        }
        val filtered = applyFilters(
            listings = visibleListings,
            filters = adminPay.filters,
            distances = distances,
            radiusKm = adminPay.adminState.security.radiusKm,
            applyRadius = radiusModuleOn && adminPay.filters.useRadiusFilter
        )

        RoomMitraUiState(
            isLoading = nav.isLoading,
            language = nav.language,
            isLoggedIn = nav.loggedInPhone != null || !nav.loggedInEmail.isNullOrBlank(),
            activeTab = nav.activeTab,
            subScreen = nav.subScreen,
            loggedInPhone = nav.loggedInPhone,
            loggedInEmail = nav.loggedInEmail,
            isSessionPaid = authLoc.isSessionPaid,
            bookedRoomIds = authLoc.bookedRoomIds,
            currentLocation = authLoc.currentLocation,
            locationPermissionGranted = authLoc.locationPermissionGranted,
            loginState = authLoc.loginState,
            adminState = adminPay.adminState,
            paymentGate = adminPay.paymentGate,
            paymentPending = adminPay.paymentPending,
            filters = adminPay.filters,
            allListings = db.listings,
            filteredListings = filtered,
            favoriteListings = visibleListings.filter { it.isSaved },
            roomDistancesKm = distances,
            ownerListings = db.listings.filter { it.isOwnerCreated },
            dynamicFeatures = db.features,
            supportTickets = db.tickets,
            userMessageCounts = db.msgCounts,
            allChatMessageCounts = db.allChatCounts,
            showCustomerOnboarding = nav.showCustomerOnboarding,
            lockedRole = nav.lockedRole,
            pendingRoleProfilePrompt = nav.pendingRoleProfilePrompt,
            importantNotice = ov.importantNotice,
            showImportantNoticeDialog = ov.showImportantNoticeDialog,
            selectedDetailRoom = db.listings.firstOrNull { it.id == ov.detailId },
            activeChatRoom = db.listings.firstOrNull { it.id == ov.chatId },
            bookingConfirmedRoom = db.listings.firstOrNull { it.id == ov.bookingId },
            chatInputText = ov.chatInput,
            postForm = adminPay.postForm,
            supportState = adminPay.supportState,
            pendingDeleteRoom = db.listings.firstOrNull { it.id == ov.deleteId },
            ownerProfile = authLoc.ownerProfile,
            tenantProfile = authLoc.tenantProfile,
            appointments = db.appointments,
            // Strictly expose daily payment wallet, security alerts & user stats ONLY to authorized unlocked Admin
            paymentTransactions = if (
                normalizeTenDigitPhone(nav.loggedInPhone).let { phone ->
                    phone.length == 10 && phone == normalizeTenDigitPhone(adminPay.adminState.security.adminMobile)
                } && adminPay.adminState.authStep == AdminAuthStep.UNLOCKED
            ) db.payments else emptyList(),
            securityAlerts = if (
                normalizeTenDigitPhone(nav.loggedInPhone).let { phone ->
                    phone.length == 10 && phone == normalizeTenDigitPhone(adminPay.adminState.security.adminMobile)
                } && adminPay.adminState.authStep == AdminAuthStep.UNLOCKED
            ) db.alerts else emptyList(),
            appUsers = if (
                normalizeTenDigitPhone(nav.loggedInPhone).let { phone ->
                    phone.length == 10 && phone == normalizeTenDigitPhone(adminPay.adminState.security.adminMobile)
                } && adminPay.adminState.authStep == AdminAuthStep.UNLOCKED
            ) db.appUsers else emptyList()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RoomMitraUiState(
            language = initialLang,
            isLoggedIn = initialPhone != null,
            loggedInPhone = initialPhone,
            isSessionPaid = _isSessionPaid.value,
            adminState = _adminState.value,
            supportState = _supportState.value,
            ownerProfile = _ownerProfile.value,
            tenantProfile = _tenantProfile.value,
            lockedRole = _lockedRole.value
        )
    )

    val activeChatMessages: StateFlow<List<ChatMessageEntity>> = _activeChatRoomId
        .flatMapLatest { roomId ->
            if (roomId == null) flowOf(emptyList()) else repository.observeMessages(roomId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.seedIfEmpty()
            // Keep chat blocked by default once for existing installs too (Admin can re-enable later)
            if (!preferences.hasAppliedDefaultChatBlock()) {
                val features = repository.dynamicFeatures.first()
                val chatFeature = features.firstOrNull {
                    it.category == "module" && it.titleEn.equals("Live Chat & Call", ignoreCase = true)
                }
                if (chatFeature != null && chatFeature.isEnabled) {
                    repository.toggleFeature(chatFeature.id, false)
                }
                preferences.markDefaultChatBlockApplied()
            }
            initialPhone?.let { phone ->
                repository.recordUserActivity(
                    phoneKey = normalizeTenDigitPhone(phone),
                    roleHint = null,
                    displayName = _ownerProfile.value.fullName.ifBlank { _tenantProfile.value.fullName },
                    isLoginEvent = false
                )
                if (shouldPromptCustomerOnboarding(phone)) {
                    _showCustomerOnboarding.value = true
                }
                if (_importantNotice.value.hasDisplayableMessage) {
                    _showImportantNoticeDialog.value = true
                }
                refreshImportantNoticeFromCloud(showIfActive = true)
                val savedTxId = preferences.loadPendingPaymentTxId()
                if (savedTxId > 0L) {
                    val existingTx = repository.getPaymentTransactionById(savedTxId)
                    if (existingTx != null) {
                        val effectiveStatus = existingTx.approvalStatus
                        _paymentPending.value = _paymentPending.value.copy(
                            status = effectiveStatus,
                            transaction = existingTx,
                            rejectionReason = existingTx.rejectionReason
                        )
                        if (effectiveStatus == "APPROVED") {
                            preferences.saveIsSessionPaid(true)
                            _isSessionPaid.value = true
                        }
                    }
                }
            }
            _isLoading.value = false
        }
    }

    private fun shouldPromptCustomerOnboarding(phoneRaw: String?): Boolean {
        val cleanPhone = normalizeTenDigitPhone(phoneRaw)
        if (cleanPhone.length != 10) return false
        val adminMobile = normalizeTenDigitPhone(_adminState.value.security.adminMobile)
        if (cleanPhone == adminMobile) return false
        val hasAddress = _tenantProfile.value.cityAddress.isNotBlank() || _ownerProfile.value.cityAddress.isNotBlank()
        val hasName = _tenantProfile.value.fullName.isNotBlank() || _ownerProfile.value.fullName.isNotBlank()
        return !preferences.isCustomerOnboardingCompleted(cleanPhone) || !hasAddress || !hasName
    }

    fun completeCustomerOnboarding(role: ProfileRole, fullName: String, phone: String, address: String) {
        val cleanName = fullName.trim()
        val cleanPhone10 = normalizeTenDigitPhone(phone)
        val formattedPhone = if (cleanPhone10.length == 10) "+91$cleanPhone10" else phone.trim()
        val cleanAddress = address.trim()

        // Keep logged-in session phone aligned first so admin checks see the updated mobile
        if (cleanPhone10.length == 10) {
            preferences.saveLoggedInPhone(cleanPhone10)
            _loggedInPhone.value = cleanPhone10
            preferences.markCustomerOnboardingCompleted(cleanPhone10)
        }

        // Save Name, Mobile, and Address ONLY into the role explicitly chosen by the user
        if (role == ProfileRole.OWNER) {
            val updatedOwner = _ownerProfile.value.copy(
                fullName = cleanName,
                phone = formattedPhone,
                cityAddress = cleanAddress
            )
            _ownerProfile.value = updatedOwner
            preferences.saveOwnerProfile(updatedOwner)
            _postForm.value = _postForm.value.copy(
                ownerName = cleanName,
                ownerPhone = formattedPhone
            )
        } else {
            val updatedTenant = _tenantProfile.value.copy(
                fullName = cleanName,
                phone = formattedPhone,
                cityAddress = cleanAddress
            )
            _tenantProfile.value = updatedTenant
            preferences.saveTenantProfile(updatedTenant)
        }

        // Lock the explicitly chosen role immediately for this login session (except Admin)
        if (!isAuthorizedAdminSession()) {
            _lockedRole.value = role
            if (cleanPhone10.length == 10) {
                preferences.saveLockedRole(cleanPhone10, role.name)
            }
        } else {
            _lockedRole.value = loadSavedLockedRole(cleanPhone10)
        }

        _showCustomerOnboarding.value = false
        trackUserActivity(
            phoneRaw = cleanPhone10.ifBlank { _loggedInPhone.value },
            roleHint = role.name,
            displayName = cleanName
        )
        val roleLabel = if (role == ProfileRole.OWNER) "रूम मालिक" else "किरायेदार"
        _snackbarEvents.tryEmit(
            "आप '$roleLabel' के रूप में लॉगिन हो गए हैं! अब पूरी प्रोफाइल (फोटो सहित) कंप्लीट करें।"
        )
    }

    private fun refreshImportantNoticeFromCloud(showIfActive: Boolean) {
        val sync = cloudSync ?: return
        if (!sync.isCloudUserSignedIn()) return
        viewModelScope.launch {
            sync.fetchImportantNotice().onSuccess { remoteDoc ->
                if (remoteDoc != null) {
                    val fetched = ImportantNoticeData(
                        title = remoteDoc.title.ifBlank { "महत्वपूर्ण सूचना" },
                        message = remoteDoc.message,
                        active = remoteDoc.active,
                        updatedAtMs = remoteDoc.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                    )
                    _importantNotice.value = fetched
                    preferences.saveImportantNotice(fetched)
                    if (showIfActive && _loggedInPhone.value != null && fetched.hasDisplayableMessage) {
                        _showImportantNoticeDialog.value = true
                    }
                }
            }
        }
    }

    fun dismissImportantNoticeDialog() {
        _showImportantNoticeDialog.value = false
    }

    fun saveImportantNotice(title: String, message: String, active: Boolean) {
        if (!isAdminPanelAuthorized()) return
        val cleanTitle = title.trim().ifBlank { "महत्वपूर्ण सूचना" }.take(120)
        val cleanMessage = message.trim().take(1500)
        if (active && cleanMessage.isBlank()) {
            _snackbarEvents.tryEmit("कृपया पहले महत्वपूर्ण सूचना का संदेश लिखें। • Please enter a notice message.")
            return
        }
        val notice = ImportantNoticeData(
            title = cleanTitle,
            message = cleanMessage,
            active = active && cleanMessage.isNotBlank(),
            updatedAtMs = System.currentTimeMillis()
        )
        _importantNotice.value = notice
        preferences.saveImportantNotice(notice)

        val sync = cloudSync
        if (sync != null && sync.isCloudUserSignedIn()) {
            viewModelScope.launch {
                val cloudResult = sync.publishImportantNotice(
                    title = notice.title,
                    message = notice.message,
                    active = notice.active
                )
                if (cloudResult.isSuccess) {
                    _snackbarEvents.tryEmit(
                        if (notice.active) "महत्वपूर्ण सूचना लाइव हो गई! लॉगिन होते ही सभी यूज़र्स को दिखेगी।"
                        else "महत्वपूर्ण सूचना बंद कर दी गई है।"
                    )
                } else {
                    _snackbarEvents.tryEmit(
                        "इस डिवाइस पर सेव हो गई है (ऑनलाइन सिंक के लिए Admin Google खाते से साइन-इन करें)।"
                    )
                }
            }
        } else {
            _snackbarEvents.tryEmit(
                if (notice.active) "महत्वपूर्ण सूचना सेव हो गई! (सभी डिवाइस पर सिंक के लिए Google से साइन-इन करें)।"
                else "महत्वपूर्ण सूचना बंद कर दी गई है।"
            )
        }
    }

    fun clearImportantNotice() {
        if (!isAdminPanelAuthorized()) return
        val cleared = ImportantNoticeData(
            title = "महत्वपूर्ण सूचना",
            message = "",
            active = false,
            updatedAtMs = System.currentTimeMillis()
        )
        _importantNotice.value = cleared
        _showImportantNoticeDialog.value = false
        preferences.clearImportantNotice()

        val sync = cloudSync
        if (sync != null && sync.isCloudUserSignedIn()) {
            viewModelScope.launch {
                sync.publishImportantNotice(title = "महत्वपूर्ण सूचना", message = "", active = false)
            }
        }
        _snackbarEvents.tryEmit("महत्वपूर्ण सूचना हटा दी गई है। • Important Notice cleared.")
    }

    private fun trackUserActivity(
        phoneRaw: String? = _loggedInPhone.value,
        roleHint: String? = null,
        displayName: String = "",
        isLoginEvent: Boolean = false
    ) {
        val key = normalizeTenDigitPhone(phoneRaw)
        if (key.length != 10) return
        viewModelScope.launch {
            repository.recordUserActivity(
                phoneKey = key,
                roleHint = roleHint,
                displayName = displayName,
                isLoginEvent = isLoginEvent
            )
        }
    }

    // Toggle between English and Hindi (supports other AppLanguage values cleanly)
    fun selectLanguage(language: AppLanguage) {
        _language.value = language
        preferences.saveLanguage(language)
    }

    fun toggleHindiEnglish() {
        val next = if (_language.value == AppLanguage.HINDI) AppLanguage.ENGLISH else AppLanguage.HINDI
        selectLanguage(next)
    }

    // GPS location helper
    fun refreshLocation(context: Context) {
        val granted = LocationHelper.hasLocationPermission(context)
        _locationPermissionGranted.value = granted
        if (granted) {
            val found = LocationHelper.getLastKnownLocation(context)
            if (found != null) {
                _currentLocation.value = found
            } else {
                _currentLocation.value = LocationHelper.defaultGeoPoint.copy(
                    label = "Vijay Nagar, Indore (GPS Ready)"
                )
            }
        }
    }

    private fun computeEffectiveDistanceKm(room: RoomListingEntity, userLoc: GeoPoint): Double {
        return LocationHelper.distanceKm(
            userLoc.latitude,
            userLoc.longitude,
            room.latitude,
            room.longitude
        )
    }

    // Strict Single-Role Entry Gate + Profile-First Prompt
    fun requestEnterRole(role: ProfileRole) {
        val isAdmin = isAuthorizedAdminSession()
        val locked = _lockedRole.value
        if (!isAdmin && locked != null && locked != role) {
            _snackbarEvents.tryEmit(
                if (locked == ProfileRole.OWNER) {
                    "आप रूम ओनर के रूप में लॉगिन हैं — किरायेदार ऑप्शन लॉक है। • Only Room Owner mode is active."
                } else {
                    "आप किरायेदार के रूप में लॉगिन हैं — रूम ओनर ऑप्शन लॉक है। • Only Tenant mode is active."
                }
            )
            return
        }
        if (role == ProfileRole.OWNER && !isAdmin && !uiState.value.isModuleEnabled("Room Posting")) {
            _snackbarEvents.tryEmit("Room posting is temporarily paused by Admin.")
            return
        }
        val profile = if (role == ProfileRole.OWNER) _ownerProfile.value else _tenantProfile.value
        if (!profile.isComplete) {
            _pendingRoleProfilePrompt.value = role
            return
        }
        lockRoleForCurrentPhone(role)
        if (role == ProfileRole.OWNER) {
            openOwnerStudio()
        } else {
            _subScreen.value = SubScreen.NONE
            _activeTab.value = BottomTab.SEARCH
            trackUserActivity(roleHint = "TENANT", displayName = _tenantProfile.value.fullName)
        }
    }

    fun dismissRoleProfilePrompt() {
        _pendingRoleProfilePrompt.value = null
    }

    fun proceedToRoleProfileFromPrompt() {
        val role = _pendingRoleProfilePrompt.value ?: return
        _pendingRoleProfilePrompt.value = null
        autoEnterRoleAfterSave = role
        openRoleProfile(
            role = role,
            returnTo = if (role == ProfileRole.OWNER) SubScreen.OWNER_STUDIO else SubScreen.NONE
        )
    }

    private fun lockRoleForCurrentPhone(role: ProfileRole) {
        if (isAuthorizedAdminSession()) return
        val phone = normalizeTenDigitPhone(_loggedInPhone.value)
        if (phone.length == 10 && _lockedRole.value == null) {
            preferences.saveLockedRole(phone, role.name)
            _lockedRole.value = role
        }
    }

    // Navigation (5-tab bottom bar + Owner Studio & Help Support sub-screens)
    fun selectTab(tab: BottomTab) {
        val isAdmin = isAuthorizedAdminSession()
        val locked = _lockedRole.value
        if (!isAdmin && locked == ProfileRole.OWNER && (tab == BottomTab.SEARCH || tab == BottomTab.FAVORITES)) {
            _snackbarEvents.tryEmit(
                "आप रूम ओनर के रूप में लॉगिन हैं — किरायेदार ऑप्शन लॉक है। • Only Room Owner mode is active."
            )
            return
        }
        if (!isAdmin && locked == null && tab == BottomTab.SEARCH) {
            requestEnterRole(ProfileRole.TENANT)
            return
        }
        _subScreen.value = SubScreen.NONE
        _activeTab.value = tab
        if (tab == BottomTab.SEARCH) {
            trackUserActivity(
                roleHint = "TENANT",
                displayName = _tenantProfile.value.fullName
            )
        }
    }

    fun openOwnerStudio() {
        val isAdmin = isAuthorizedAdminSession()
        val locked = _lockedRole.value
        if (!isAdmin && locked == ProfileRole.TENANT) {
            _snackbarEvents.tryEmit(
                "आप किरायेदार के रूप में लॉगिन हैं — रूम ओनर ऑप्शन लॉक है। • Only Tenant mode is active."
            )
            return
        }
        if (!isAdmin && locked == null && !_ownerProfile.value.isComplete) {
            _pendingRoleProfilePrompt.value = ProfileRole.OWNER
            return
        }
        val phone = _loggedInPhone.value
        val ownerProf = _ownerProfile.value
        _postForm.value = _postForm.value.copy(
            ownerName = _postForm.value.ownerName.ifBlank { ownerProf.fullName },
            ownerPhone = _postForm.value.ownerPhone.ifBlank {
                ownerProf.phone.ifBlank { phone?.let { "+91$it" }.orEmpty() }
            }
        )
        _subScreen.value = SubScreen.OWNER_STUDIO
        trackUserActivity(roleHint = "OWNER", displayName = ownerProf.fullName)
    }

    fun openRoleProfile(role: ProfileRole, returnTo: SubScreen = SubScreen.NONE) {
        val isAdmin = isAuthorizedAdminSession()
        val locked = _lockedRole.value
        if (!isAdmin && locked != null && locked != role) {
            _snackbarEvents.tryEmit(
                if (locked == ProfileRole.OWNER) {
                    "आप रूम ओनर के रूप में लॉगिन हैं — किरायेदार प्रोफाइल लॉक है।"
                } else {
                    "आप किरायेदार के रूप में लॉगिन हैं — रूम ओनर प्रोफाइल लॉक है।"
                }
            )
            return
        }
        profileReturnSubScreen = returnTo
        val fallbackPhone = _loggedInPhone.value?.let { "+91$it" }.orEmpty()
        if (role == ProfileRole.OWNER && _ownerProfile.value.phone.isBlank() && fallbackPhone.isNotBlank()) {
            _ownerProfile.value = _ownerProfile.value.copy(phone = fallbackPhone)
        }
        if (role == ProfileRole.TENANT && _tenantProfile.value.phone.isBlank() && fallbackPhone.isNotBlank()) {
            _tenantProfile.value = _tenantProfile.value.copy(phone = fallbackPhone)
        }
        _subScreen.value = if (role == ProfileRole.OWNER) SubScreen.OWNER_PROFILE else SubScreen.TENANT_PROFILE
    }

    fun saveRoleProfile(role: ProfileRole, profile: RoleProfileData) {
        val isAdmin = isAuthorizedAdminSession()
        val locked = _lockedRole.value
        if (!isAdmin && locked != null && locked != role) {
            _snackbarEvents.tryEmit(
                if (locked == ProfileRole.OWNER) {
                    "आप रूम ओनर के रूप में लॉगिन हैं — किरायेदार प्रोफाइल नहीं बदल सकते।"
                } else {
                    "आप किरायेदार के रूप में लॉगिन हैं — रूम ओनर प्रोफाइल नहीं बदल सकते।"
                }
            )
            return
        }
        val isHindi = _language.value == AppLanguage.HINDI
        val merged = if (role == ProfileRole.OWNER) {
            profile.copy(photoPath = _ownerProfile.value.photoPath ?: profile.photoPath)
        } else {
            profile.copy(photoPath = _tenantProfile.value.photoPath ?: profile.photoPath)
        }

        if (role == ProfileRole.OWNER) {
            _ownerProfile.value = merged
            preferences.saveOwnerProfile(merged)
            if (merged.fullName.isNotBlank()) {
                _postForm.value = _postForm.value.copy(
                    ownerName = merged.fullName.trim(),
                    ownerPhone = merged.phone.trim().ifBlank { _postForm.value.ownerPhone }
                )
            }
        } else {
            _tenantProfile.value = merged
            preferences.saveTenantProfile(merged)
        }

        trackUserActivity(
            phoneRaw = merged.phone.ifBlank { _loggedInPhone.value },
            roleHint = role.name,
            displayName = merged.fullName
        )

        if (!merged.isComplete) {
            val missing = buildList {
                if (merged.fullName.isBlank()) add("पूरा नाम")
                if (merged.phone.isBlank()) add("मोबाइल नंबर")
                if (merged.cityAddress.isBlank()) add("पूरा पता")
                if (merged.photoPath.isNullOrBlank()) add("असली फोटो")
            }.joinToString(", ")
            _snackbarEvents.tryEmit(
                "प्रोफाइल अधूरी है — कृपया पहले $missing जोड़ें, तभी यह ऑप्शन खुलेगा।"
            )
            return
        }

        // Complete profile saved -> lock this single role permanently for this phone (except Admin)
        val shouldRouteToRole = autoEnterRoleAfterSave == role || (_lockedRole.value == null && !isAdmin)
        lockRoleForCurrentPhone(role)
        autoEnterRoleAfterSave = null
        profileReturnSubScreen = SubScreen.NONE

        if (role == ProfileRole.OWNER) {
            _snackbarEvents.tryEmit(
                if (isAdmin) "रूम ओनर प्रोफाइल सफलतापूर्वक सेव हो गई!"
                else "रूम ओनर प्रोफाइल पूरी हुई! अब आपका खाता केवल रूम ओनर मोड में लॉक है।"
            )
            if (shouldRouteToRole) {
                openOwnerStudio()
            }
        } else {
            _snackbarEvents.tryEmit(
                if (isAdmin) "किरायेदार प्रोफाइल सफलतापूर्वक सेव हो गई!"
                else "किरायेदार प्रोफाइल पूरी हुई! अब आपका खाता केवल किरायेदार मोड में लॉक है।"
            )
            if (shouldRouteToRole) {
                _subScreen.value = SubScreen.NONE
                _activeTab.value = BottomTab.SEARCH
            }
        }
    }

    fun setRoleProfilePhotoFromUri(context: Context, role: ProfileRole, uri: Uri) {
        val appContext = context.applicationContext
        val isHindi = _language.value == AppLanguage.HINDI
        viewModelScope.launch {
            val destDir = File(appContext.filesDir, "profile_photos")
            val prefix = if (role == ProfileRole.OWNER) "owner" else "tenant"
            val savedPath = withContext(Dispatchers.IO) {
                ImageUtils.saveProfilePhotoFromUri(appContext, uri, destDir, prefix)
            }
            if (savedPath != null) {
                applyProfilePhotoPath(role, savedPath)
                _snackbarEvents.tryEmit(
                    if (isHindi) "प्रोफाइल फोटो लग गई!" else "Profile photo updated!"
                )
            } else {
                _snackbarEvents.tryEmit(
                    if (isHindi) "फोटो लोड नहीं हो सकी। कृपया दूसरी फोटो चुनें।"
                    else "Unable to load photo. Please choose another image."
                )
            }
        }
    }

    fun setRoleProfilePhotoFromBitmap(context: Context, role: ProfileRole, bitmap: Bitmap) {
        val appContext = context.applicationContext
        val isHindi = _language.value == AppLanguage.HINDI
        viewModelScope.launch {
            val destDir = File(appContext.filesDir, "profile_photos")
            val prefix = if (role == ProfileRole.OWNER) "owner" else "tenant"
            val savedPath = withContext(Dispatchers.IO) {
                ImageUtils.saveProfilePhotoFromBitmap(bitmap, destDir, prefix)
            }
            if (savedPath != null) {
                applyProfilePhotoPath(role, savedPath)
                _snackbarEvents.tryEmit(
                    if (isHindi) "रियल फोटो सफलतापूर्वक लग गई!" else "Real photo captured & saved!"
                )
            }
        }
    }

    fun removeRoleProfilePhoto(role: ProfileRole) {
        if (role == ProfileRole.OWNER) {
            _ownerProfile.value.photoPath?.let { runCatching { File(it).delete() } }
            val updated = _ownerProfile.value.copy(photoPath = null)
            _ownerProfile.value = updated
            preferences.saveOwnerProfile(updated)
        } else {
            _tenantProfile.value.photoPath?.let { runCatching { File(it).delete() } }
            val updated = _tenantProfile.value.copy(photoPath = null)
            _tenantProfile.value = updated
            preferences.saveTenantProfile(updated)
        }
    }

    private fun applyProfilePhotoPath(role: ProfileRole, newPath: String) {
        if (role == ProfileRole.OWNER) {
            _ownerProfile.value.photoPath?.takeIf { it != newPath }?.let { runCatching { File(it).delete() } }
            val updated = _ownerProfile.value.copy(photoPath = newPath)
            _ownerProfile.value = updated
            preferences.saveOwnerProfile(updated)
        } else {
            _tenantProfile.value.photoPath?.takeIf { it != newPath }?.let { runCatching { File(it).delete() } }
            val updated = _tenantProfile.value.copy(photoPath = newPath)
            _tenantProfile.value = updated
            preferences.saveTenantProfile(updated)
        }
    }

    fun openHelpSupport(initialTab: Int = 0, prefillRoomTitle: String? = null) {
        _selectedDetailRoomId.value = null
        _supportState.value = _supportState.value.copy(
            activeTab = initialTab,
            reportRoomTitle = prefillRoomTitle ?: _supportState.value.reportRoomTitle,
            reportCategory = if (prefillRoomTitle != null) "Fraud Report" else _supportState.value.reportCategory
        )
        _subScreen.value = SubScreen.HELP_SUPPORT
    }

    fun closeSubScreen() {
        val current = _subScreen.value
        if (current == SubScreen.OWNER_PROFILE || current == SubScreen.TENANT_PROFILE) {
            val dest = profileReturnSubScreen
            profileReturnSubScreen = SubScreen.NONE
            _subScreen.value = dest
        } else {
            _subScreen.value = SubScreen.NONE
        }
    }

    // Auth: Mobile + OTP (always resets isSessionPaid = false on login & logout)
    fun updatePhoneInput(raw: String) {
        _loginState.value = _loginState.value.copy(
            phoneInput = raw.filter { it.isDigit() }.take(10),
            errorMessage = null
        )
    }

    fun updateOtpInput(raw: String) {
        _loginState.value = _loginState.value.copy(
            otpInput = raw.filter { it.isDigit() }.take(4),
            errorMessage = null
        )
    }

    private var lastOtpRequestMs: Long = 0L
    private var rapidOtpCount: Int = 0

    fun sendOtp() {
        val phone = _loginState.value.phoneInput
        if (phone.length != 10) {
            _loginState.value = _loginState.value.copy(
                errorMessage = _language.value.copy().invalidPhoneError
            )
            return
        }
        val sec = _adminState.value.security
        val adminMobile = normalizeTenDigitPhone(sec.adminMobile)
        if (sec.emergencyLockdown && phone != adminMobile) {
            logSecurityAlert(
                alertType = "LOCKDOWN",
                severity = "HIGH",
                messageHi = "चेतावनी: Emergency Lockdown के दौरान लॉगिन प्रयास रोका गया",
                messageEn = "Login blocked due to active Emergency Lockdown.",
                actorPhone = phone,
                actionTaken = "Blocked"
            )
            _loginState.value = _loginState.value.copy(
                errorMessage = "सुरक्षा कारणों से ऐप अस्थायी रूप से लॉक है। / App is temporarily locked by Admin."
            )
            return
        }
        if (phone in sec.blockedPhones) {
            logSecurityAlert(
                alertType = "ACCOUNT_BLOCKED",
                severity = "HIGH",
                messageHi = "चेतावनी: ब्लॉक किए गए संदिग्ध नंबर से लॉगिन प्रयास रोका गया",
                messageEn = "Blocked suspicious account attempted login.",
                actorPhone = phone,
                actionTaken = "Blocked"
            )
            _loginState.value = _loginState.value.copy(
                errorMessage = "यह मोबाइल नंबर सुरक्षा कारणों से ब्लॉक किया गया है। / This number is frozen for security."
            )
            return
        }
        val now = System.currentTimeMillis()
        if (sec.securityShieldActive) {
            if (now - lastOtpRequestMs < 2500L) {
                rapidOtpCount++
                if (rapidOtpCount >= 4) {
                    logSecurityAlert(
                        alertType = "BOT_SPAM",
                        severity = "HIGH",
                        messageHi = "चेतावनी: संदिग्ध बॉट / तेज़ OTP अनुरोध रोका गया",
                        messageEn = "Automated bot / rapid OTP spam detected and throttled.",
                        actorPhone = phone,
                        actionTaken = "Throttled"
                    )
                    _loginState.value = _loginState.value.copy(
                        errorMessage = "अधिक प्रयास किए गए। कृपया कुछ सेकंड रुकें। / Too many requests. Please wait."
                    )
                    return
                }
            } else {
                rapidOtpCount = 1
            }
            lastOtpRequestMs = now
        }
        _loginState.value = _loginState.value.copy(otpSent = true, otpInput = "", errorMessage = null)
    }

    fun resetOtpStep() {
        _loginState.value = _loginState.value.copy(otpSent = false, otpInput = "", errorMessage = null)
    }

    fun verifyAndLogin() {
        val current = _loginState.value
        val copy = _language.value.copy()
        if (current.phoneInput.length != 10) {
            _loginState.value = current.copy(errorMessage = copy.invalidPhoneError)
            return
        }
        val sec = _adminState.value.security
        val adminMobile = normalizeTenDigitPhone(sec.adminMobile)
        if (sec.emergencyLockdown && current.phoneInput != adminMobile) {
            _loginState.value = current.copy(
                errorMessage = "सुरक्षा कारणों से ऐप अस्थायी रूप से लॉक है। / App is temporarily locked by Admin."
            )
            return
        }
        if (current.phoneInput in sec.blockedPhones) {
            _loginState.value = current.copy(
                errorMessage = "यह मोबाइल नंबर सुरक्षा कारणों से ब्लॉक किया गया है। / This number is frozen for security."
            )
            return
        }
        if (current.otpInput.length != 4) {
            _loginState.value = current.copy(errorMessage = copy.invalidOtpError)
            return
        }
        preferences.saveLoggedInPhone(current.phoneInput)
        preferences.saveIsSessionPaid(false)
        preferences.saveLastUtr(null)
        _isSessionPaid.value = false
        _loggedInPhone.value = current.phoneInput
        _lockedRole.value = loadSavedLockedRole(current.phoneInput)
        _pendingRoleProfilePrompt.value = null
        autoEnterRoleAfterSave = null
        _postForm.value = _postForm.value.copy(
            ownerPhone = "+91${current.phoneInput}",
            lastPublishedTitle = null
        )
        _activeTab.value = BottomTab.HOME
        _subScreen.value = SubScreen.NONE
        _loginState.value = LoginState()
        _showCustomerOnboarding.value = shouldPromptCustomerOnboarding(current.phoneInput)
        _showImportantNoticeDialog.value = _importantNotice.value.hasDisplayableMessage
        refreshImportantNoticeFromCloud(showIfActive = true)
        trackUserActivity(
            phoneRaw = current.phoneInput,
            roleHint = null,
            displayName = _ownerProfile.value.fullName.ifBlank { _tenantProfile.value.fullName },
            isLoginEvent = true
        )
    }

    fun logout() {
        val prevPhone = normalizeTenDigitPhone(_loggedInPhone.value)
        if (prevPhone.length == 10) {
            viewModelScope.launch { repository.markUserLoggedOut(prevPhone) }
            preferences.clearLockedRole(prevPhone)
        }
        preferences.clearLoggedInPhone()
        preferences.saveIsSessionPaid(false)
        preferences.saveLastUtr(null)
        preferences.savePaymentVerificationStatus("NONE")
        preferences.savePendingPaymentTxId(-1L)
        preferences.savePendingPaymentDocId(null)
        preferences.savePaymentRejectionReason(null)
        preferences.saveBookedRoomIds(emptySet())
        _isSessionPaid.value = false
        _bookedRoomIds.value = emptySet()
        _filters.value = RoomFilterState()
        _loggedInPhone.value = null
        _loggedInEmail.value = null
        _loginState.value = LoginState()
        _selectedDetailRoomId.value = null
        _activeChatRoomId.value = null
        _bookingConfirmedRoomId.value = null
        _paymentGate.value = PaymentGateState()
        _paymentPending.value = PaymentPendingState()
        _subScreen.value = SubScreen.NONE
        _activeTab.value = BottomTab.HOME
        _lockedRole.value = null
        _pendingRoleProfilePrompt.value = null
        autoEnterRoleAfterSave = null
        _showCustomerOnboarding.value = false
        _showImportantNoticeDialog.value = false
        _adminState.value = _adminState.value.copy(
            showGateDialog = false,
            showPanel = false,
            authStep = AdminAuthStep.MOBILE_OTP,
            mobileInput = "",
            otpInput = "",
            generatedOtpCode = null,
            otpSent = false,
            pinInput = "",
            twoFaInput = "",
            authError = null,
            changeMobileOtpCode = null,
            changeMobileOtpSent = false,
            changeMobileError = null
        )
    }

    // Tenant Search Filters
    fun updateSearchQuery(query: String) {
        _filters.value = _filters.value.copy(query = query)
    }

    fun selectState(state: String) {
        _filters.value = _filters.value.copy(selectedState = state)
    }

    fun selectRoomType(roomType: String) {
        _filters.value = _filters.value.copy(selectedRoomType = roomType)
    }

    fun toggleRadiusFilter() {
        _filters.value = _filters.value.copy(useRadiusFilter = !_filters.value.useRadiusFilter)
    }

    fun resetFilters() {
        _filters.value = RoomFilterState()
    }

    fun toggleSaved(room: RoomListingEntity) {
        val newSaved = !room.isSaved
        val copy = _language.value.copy()
        viewModelScope.launch {
            repository.toggleSaved(room.id, newSaved)
            _snackbarEvents.tryEmit(if (newSaved) copy.savedSnackbar else copy.removedSavedSnackbar)
        }
    }

    fun isRoomBookedByCurrentUser(room: RoomListingEntity): Boolean {
        if (!room.isBooked) return false
        val phone = _loggedInPhone.value?.filter { it.isDigit() }?.takeLast(10)
        val bookedBy = room.bookedByPhone?.filter { it.isDigit() }?.takeLast(10)
        return !phone.isNullOrBlank() && !bookedBy.isNullOrBlank() && phone == bookedBy
    }

    // Room Detail, Chat & Booking (strictly gated by booked-room privacy + ₹10 payment on vacant rooms)
    fun openRoomDetail(room: RoomListingEntity) {
        val isHindi = _language.value == AppLanguage.HINDI
        // If called from Owner Studio (owner viewing their own room), always allow viewing
        if (_subScreen.value == SubScreen.OWNER_STUDIO && room.isOwnerCreated) {
            _selectedDetailRoomId.value = room.id
            return
        }
        // Strict privacy: booked room details are visible ONLY to the tenant who booked it
        if (room.isBooked && !isRoomBookedByCurrentUser(room)) {
            _snackbarEvents.tryEmit(
                if (isHindi) "यह रूम बुक हो चुका है। इसकी जानकारी केवल उसी किरायेदार को दिखेगी जिसने इसे बुक किया है।"
                else "This room is already booked. Only the booked tenant can view its details."
            )
            return
        }
        // Vacant room clicked by tenant requires ₹10 payment before showing details
        if (!room.isBooked && !_isSessionPaid.value) {
            openTenantPaymentGate()
            return
        }
        _selectedDetailRoomId.value = room.id
    }

    fun closeRoomDetail() {
        _selectedDetailRoomId.value = null
    }

    fun openChat(room: RoomListingEntity) {
        val isHindi = _language.value == AppLanguage.HINDI
        if (!uiState.value.chatCallModuleEnabled) {
            _snackbarEvents.tryEmit(
                "सुरक्षा कारणों से चैट अभी ब्लॉक/बंद है। केवल कॉल या अपॉइंटमेंट का उपयोग करें। • Chat is blocked by Admin."
            )
            return
        }
        if (room.isBooked && !isRoomBookedByCurrentUser(room)) {
            _snackbarEvents.tryEmit(
                if (isHindi) "यह रूम किसी अन्य किरायेदार द्वारा बुक किया जा चुका है।"
                else "This room is already booked by another tenant."
            )
            return
        }
        if (!_isSessionPaid.value) {
            openTenantPaymentGate()
            return
        }
        _selectedDetailRoomId.value = null
        _activeChatRoomId.value = room.id
        _chatInputText.value = ""
        viewModelScope.launch {
            repository.ensureWelcomeMessage(room)
        }
    }

    fun closeChat() {
        _activeChatRoomId.value = null
        _chatInputText.value = ""
    }

    fun bookRoom(room: RoomListingEntity) {
        val isHindi = _language.value == AppLanguage.HINDI
        if (room.isBooked && !isRoomBookedByCurrentUser(room)) {
            _snackbarEvents.tryEmit(
                if (isHindi) "यह रूम पहले ही बुक हो चुका है।"
                else "This room is already booked."
            )
            return
        }
        if (!_isSessionPaid.value) {
            openTenantPaymentGate()
            return
        }
        val tenant = _tenantProfile.value
        val owner = _ownerProfile.value
        val rawLoginPhone = _loggedInPhone.value.orEmpty()
        val fallbackPhone = rawLoginPhone.takeIf { it.isNotBlank() }?.let { "+91$it" }.orEmpty()
        val maskedOwnerDoc = if (room.ownerMaskedDoc.isNotBlank()) {
            room.ownerMaskedDoc
        } else if (room.isOwnerCreated) {
            owner.maskedDocDisplay
        } else {
            "XXXX-XXXX-XXXX (Masked Aadhaar)"
        }
        val resolvedOwnerIdType = if (room.ownerIdType.isNotBlank()) {
            room.ownerIdType
        } else if (room.isOwnerCreated && owner.idType.isNotBlank()) {
            owner.idType
        } else {
            "Aadhaar Card"
        }

        val appointment = RoomAppointmentEntity(
            roomId = room.id,
            roomTitle = room.title,
            roomLocality = "${room.locality}, ${room.city}",
            roomRent = room.rentPerMonth,
            ownerName = room.ownerName,
            ownerPhone = room.ownerPhone,
            ownerProperty = if (room.isOwnerCreated && owner.occupationOrProperty.isNotBlank()) owner.occupationOrProperty else room.landmark,
            ownerAddress = if (room.isOwnerCreated && owner.cityAddress.isNotBlank()) owner.cityAddress else "${room.locality}, ${room.city}, ${room.state}",
            tenantName = tenant.fullName.ifBlank { "Mitra Kirayedar" },
            tenantPhone = tenant.phone.ifBlank { fallbackPhone.ifBlank { "Provided on call" } },
            tenantOccupation = tenant.occupationOrProperty.ifBlank { "Not specified" },
            tenantAddress = tenant.cityAddress.ifBlank { "Not specified" },
            tenantIdType = tenant.idType.ifBlank { "Aadhaar Card" },
            tenantMaskedDoc = tenant.maskedDocDisplay,
            ownerIdType = resolvedOwnerIdType,
            ownerMaskedDoc = maskedOwnerDoc,
            tenantPhotoPath = tenant.photoPath
        )
        viewModelScope.launch {
            repository.bookAppointment(appointment)
            repository.updateBookingState(room.id, true, rawLoginPhone.ifBlank { tenant.phone })
            repository.recordUserActivity(
                phoneKey = normalizeTenDigitPhone(rawLoginPhone.ifBlank { tenant.phone }),
                roleHint = "TENANT",
                displayName = tenant.fullName
            )
        }
        val updated = _bookedRoomIds.value + room.id
        _bookedRoomIds.value = updated
        preferences.saveBookedRoomIds(updated)
        _bookingConfirmedRoomId.value = room.id
        _snackbarEvents.tryEmit(
            if (isHindi) "अपॉइंटमेंट बुक! रूम अब बुक हो गया है और दोनों को केवल मास्क डॉक्यूमेंट व नाम दिखेगा।"
            else "Appointment booked! Room is now marked Booked; only masked documents & names are shared."
        )
    }

    fun toggleRoomBookedStatus(room: RoomListingEntity) {
        val isHindi = _language.value == AppLanguage.HINDI
        val nextBooked = !room.isBooked
        viewModelScope.launch {
            repository.updateBookingState(
                roomId = room.id,
                isBooked = nextBooked,
                bookedByPhone = if (nextBooked) room.bookedByPhone ?: "owner_marked" else null
            )
            _snackbarEvents.tryEmit(
                if (nextBooked) {
                    if (isHindi) "रूम 'बुक है' मार्क कर दिया गया। अन्य किरायेदारों से इसकी डिटेल छिपी रहेगी।"
                    else "Room marked as Booked. Details are now hidden from other tenants."
                } else {
                    if (isHindi) "रूम अब फिर से 'खाली है' (उपलब्ध) दिख रहा है।"
                    else "Room is now marked Vacant (Available) for tenants."
                }
            )
        }
    }

    fun dismissBookingConfirmation() {
        _bookingConfirmedRoomId.value = null
    }

    fun updateChatInput(text: String) {
        _chatInputText.value = text
    }

    fun sendChatMessage(customText: String? = null) {
        val roomId = _activeChatRoomId.value ?: return
        val messageText = (customText ?: _chatInputText.value).trim()
        if (messageText.isEmpty()) return
        if (customText == null) _chatInputText.value = ""
        viewModelScope.launch {
            repository.sendUserMessage(roomId, messageText)
        }
    }

    // Payment Gate (One-Time ₹10 or dynamic fee per session)
    fun openTenantPaymentGate(planTitle: String? = null, feeOverride: Int? = null) {
        val currentStatus = _paymentPending.value.status
        if (currentStatus == "PENDING_APPROVAL" || currentStatus == "PENDING" || currentStatus == "REJECTED") {
            _paymentPending.value = _paymentPending.value.copy(isVisible = true)
            return
        }
        _paymentGate.value = PaymentGateState(
            isVisible = true,
            pendingAction = PendingPaymentAction.UNLOCK_TENANT,
            utrInput = "",
            errorMessage = null,
            planTitle = planTitle,
            feeInrOverride = feeOverride
        )
    }

    fun dismissPaymentGate() {
        if (_paymentGate.value.isVerifying) return
        _paymentGate.value = PaymentGateState(isVisible = false)
    }

    fun dismissPaymentPendingScreen() {
        _paymentPending.value = _paymentPending.value.copy(isVisible = false)
    }

    fun resubmitRejectedPayment() {
        preferences.savePaymentVerificationStatus("NONE")
        preferences.savePaymentRejectionReason(null)
        preferences.savePendingPaymentTxId(-1L)
        preferences.savePendingPaymentDocId(null)
        val prevAction = if (_paymentPending.value.transaction?.purpose == "OWNER_POST") {
            PendingPaymentAction.PUBLISH_ROOM
        } else {
            PendingPaymentAction.UNLOCK_TENANT
        }
        _paymentPending.value = PaymentPendingState(isVisible = false, status = "NONE")
        _paymentGate.value = PaymentGateState(
            isVisible = true,
            pendingAction = prevAction,
            utrInput = "",
            errorMessage = null
        )
    }

    fun refreshPaymentApprovalStatus() {
        val isHindi = _language.value == AppLanguage.HINDI
        _paymentPending.value = _paymentPending.value.copy(isRefreshing = true)
        viewModelScope.launch {
            val txId = _paymentPending.value.transaction?.id ?: preferences.loadPendingPaymentTxId()
            val localTx = if (txId > 0L) repository.getPaymentTransactionById(txId) else null
            var latestStatus = localTx?.approvalStatus ?: preferences.loadPaymentVerificationStatus()
            var latestReason = localTx?.rejectionReason ?: preferences.loadPaymentRejectionReason()

            val docId = preferences.loadPendingPaymentDocId()
            if (!docId.isNullOrBlank() && cloudSync?.isCloudUserSignedIn() == true) {
                val cloudRes = cloudSync.fetchPaymentDoc(docId)
                cloudRes.getOrNull()?.let { doc ->
                    latestStatus = doc.approvalStatus.ifBlank { latestStatus }
                    if (doc.rejectionReason.isNotBlank()) {
                        latestReason = doc.rejectionReason
                    }
                    if (localTx != null && (doc.approvalStatus != localTx.approvalStatus || doc.rejectionReason != localTx.rejectionReason.orEmpty())) {
                        repository.updatePaymentDecision(localTx.id, latestStatus, latestReason)
                    }
                }
            }

            val updatedTx = if (txId > 0L) repository.getPaymentTransactionById(txId) else localTx
            preferences.savePaymentVerificationStatus(latestStatus)
            preferences.savePaymentRejectionReason(latestReason)

            when (latestStatus) {
                "APPROVED" -> {
                    preferences.saveIsSessionPaid(true)
                    _isSessionPaid.value = true
                    _paymentPending.value = PaymentPendingState(
                        isVisible = false,
                        isRefreshing = false,
                        status = "APPROVED",
                        transaction = updatedTx
                    )
                    _snackbarEvents.tryEmit(
                        if (isHindi) "बधाई हो! एडमिन ने आपका पेमेंट अप्रूव कर दिया है। पूरा एक्सेस खुल गया!"
                        else "Payment approved by Admin! Full contact and app access unlocked."
                    )
                }
                "REJECTED" -> {
                    preferences.saveIsSessionPaid(false)
                    _isSessionPaid.value = false
                    _paymentPending.value = PaymentPendingState(
                        isVisible = true,
                        isRefreshing = false,
                        status = "REJECTED",
                        transaction = updatedTx,
                        rejectionReason = latestReason
                    )
                    _snackbarEvents.tryEmit(
                        if (isHindi) "पेमेंट अस्वीकार किया गया। कारण देखकर नया प्रूफ अपलोड करें।"
                        else "Payment was rejected. Please review the reason and submit valid proof."
                    )
                }
                else -> {
                    _paymentPending.value = _paymentPending.value.copy(
                        isRefreshing = false,
                        status = latestStatus,
                        transaction = updatedTx,
                        rejectionReason = latestReason
                    )
                    _snackbarEvents.tryEmit(
                        if (isHindi) "सत्यापन अभी पेंडिंग है — एडमिन अप्रूवल का इंतज़ार करें।"
                        else "Still pending — waiting for Admin approval."
                    )
                }
            }
        }
    }

    fun updatePaymentUtr(raw: String) {
        _paymentGate.value = _paymentGate.value.copy(
            utrInput = raw.filter { it.isDigit() }.take(12),
            errorMessage = null
        )
    }

    fun attachPaymentProofFromUri(context: Context, uri: Uri) {
        val appContext = context.applicationContext
        val isHindi = _language.value == AppLanguage.HINDI
        viewModelScope.launch {
            val destDir = File(appContext.filesDir, "payment_proofs")
            val savedPath = withContext(Dispatchers.IO) {
                ImageUtils.saveProfilePhotoFromUri(appContext, uri, destDir, "pay_proof")
            }
            if (savedPath != null) {
                _paymentGate.value = _paymentGate.value.copy(proofImagePath = savedPath, errorMessage = null)
                _snackbarEvents.tryEmit(
                    if (isHindi) "पेमेंट स्क्रीनशॉट जुड़ गया!" else "Payment screenshot attached!"
                )
            } else {
                _snackbarEvents.tryEmit(
                    if (isHindi) "स्क्रीनशॉट लोड नहीं हो सका। कृपया दूसरी इमेज चुनें।"
                    else "Unable to load screenshot. Please choose another image."
                )
            }
        }
    }

    fun removePaymentProof() {
        _paymentGate.value.proofImagePath?.let { runCatching { File(it).delete() } }
        _paymentGate.value = _paymentGate.value.copy(proofImagePath = null)
    }

    fun approvePaymentTransaction(tx: PaymentTransactionEntity) {
        if (!isAdminPanelAuthorized()) return
        viewModelScope.launch {
            repository.updatePaymentDecision(tx.id, "APPROVED", null)
            val savedPendingId = preferences.loadPendingPaymentTxId()
            if (savedPendingId == tx.id || _paymentPending.value.transaction?.id == tx.id ||
                (tx.utrRef.isNotBlank() && tx.utrRef == preferences.loadLastUtr())
            ) {
                preferences.savePaymentVerificationStatus("APPROVED")
                preferences.savePaymentRejectionReason(null)
                preferences.saveIsSessionPaid(true)
                _isSessionPaid.value = true
                _paymentPending.value = _paymentPending.value.copy(
                    status = "APPROVED",
                    transaction = tx.copy(approvalStatus = "APPROVED", rejectionReason = null),
                    rejectionReason = null
                )
            }
            _snackbarEvents.tryEmit(
                "पेमेंट #${tx.id} (${tx.utrRef}) अप्रूव और अनलॉक (APPROVED) कर दिया गया!"
            )
        }
    }

    fun rejectPaymentTransaction(tx: PaymentTransactionEntity, reason: String = "Fake Receipt / Payment Not Received") {
        if (!isAdminPanelAuthorized()) return
        val cleanReason = reason.trim().ifBlank { "Fake Receipt / Payment Not Received" }
        viewModelScope.launch {
            repository.updatePaymentDecision(tx.id, "REJECTED", cleanReason)
            val savedPendingId = preferences.loadPendingPaymentTxId()
            if (savedPendingId == tx.id || _paymentPending.value.transaction?.id == tx.id ||
                (tx.utrRef.isNotBlank() && tx.utrRef == preferences.loadLastUtr())
            ) {
                preferences.savePaymentVerificationStatus("REJECTED")
                preferences.savePaymentRejectionReason(cleanReason)
                preferences.saveIsSessionPaid(false)
                _isSessionPaid.value = false
                _paymentPending.value = _paymentPending.value.copy(
                    status = "REJECTED",
                    transaction = tx.copy(approvalStatus = "REJECTED", rejectionReason = cleanReason),
                    rejectionReason = cleanReason
                )
            }
            _snackbarEvents.tryEmit(
                "पेमेंट #${tx.id} (${tx.utrRef}) अस्वीकार किया गया — कारण: $cleanReason"
            )
        }
    }

    fun onFirebaseGoogleSignInSuccess() {
        val user = Firebase.auth.currentUser ?: return
        val email = user.email?.trim()?.takeIf { it.isNotBlank() }
        val fallbackName = user.displayName.orEmpty()
            .ifBlank { email.orEmpty().substringBefore("@") }
            .ifBlank { "Mitra User" }
        val activePhone = _loggedInPhone.value ?: user.phoneNumber.orEmpty()
        viewModelScope.launch {
            cloudSync?.syncUserAccount(
                displayName = fallbackName,
                phone = normalizeTenDigitPhone(activePhone).takeIf { it.length == 10 },
                role = "USER"
            )
        }
        val phoneForSession = normalizeTenDigitPhone(activePhone).takeIf { it.length == 10 }
        if (_loggedInPhone.value == null) {
            if (phoneForSession != null) {
                preferences.saveLoggedInPhone(phoneForSession)
                _loggedInPhone.value = phoneForSession
                _lockedRole.value = loadSavedLockedRole(phoneForSession)
                _pendingRoleProfilePrompt.value = null
                autoEnterRoleAfterSave = null
                _showCustomerOnboarding.value = shouldPromptCustomerOnboarding(phoneForSession)
                _showImportantNoticeDialog.value = _importantNotice.value.hasDisplayableMessage
            } else if (email != null) {
                _loggedInEmail.value = email
                if (_ownerProfile.value.fullName.isBlank()) {
                    _ownerProfile.value = _ownerProfile.value.copy(fullName = fallbackName)
                }
                if (_tenantProfile.value.fullName.isBlank()) {
                    _tenantProfile.value = _tenantProfile.value.copy(fullName = fallbackName)
                }
                _activeTab.value = BottomTab.HOME
                _subScreen.value = SubScreen.NONE
                _showCustomerOnboarding.value = true
                _showImportantNoticeDialog.value = _importantNotice.value.hasDisplayableMessage
            }
        }
        refreshImportantNoticeFromCloud(showIfActive = _loggedInPhone.value != null || !_loggedInEmail.value.isNullOrBlank())
        val label = email ?: fallbackName
        _snackbarEvents.tryEmit(
            if (_language.value == AppLanguage.HINDI) "Google से लॉगिन हो गया! ($label)"
            else "Signed in with Google ($label)"
        )
    }

    fun verifyPaymentAndProceed() {
        val gate = _paymentGate.value
        if (gate.isVerifying) return
        val payCopy = _language.value.paymentCopy()
        val isHindi = _language.value == AppLanguage.HINDI
        if (gate.utrInput.length != 12) {
            _paymentGate.value = gate.copy(
                errorMessage = "कृपया सही 12-अंकों का UTR नंबर दर्ज करें • Please enter a valid 12-digit UTR number."
            )
            return
        }
        val proofPath = gate.proofImagePath
        if (proofPath.isNullOrBlank() || !File(proofPath).exists()) {
            _paymentGate.value = gate.copy(
                errorMessage = "कृपया पहले GPay / PhonePe पेमेंट स्क्रीनशॉट अपलोड करें • Please upload your UPI payment screenshot first for AI verification."
            )
            return
        }

        val action = gate.pendingAction
        val amountPaid = gate.feeInrOverride ?: _adminState.value.security.unlockFeeInr
        val purpose = when {
            action == PendingPaymentAction.PUBLISH_ROOM -> "OWNER_POST"
            !gate.planTitle.isNullOrBlank() && gate.feeInrOverride != null -> "MEMBERSHIP"
            else -> "TENANT_UNLOCK"
        }
        val txState = when {
            action == PendingPaymentAction.PUBLISH_ROOM -> _postForm.value.state
            _filters.value.selectedState != "All States" -> _filters.value.selectedState
            else -> _selectedDetailRoomId.value?.let { roomId ->
                uiState.value.allListings.firstOrNull { it.id == roomId }?.state
            } ?: "All India"
        }
        val normalizedPhone = normalizeTenDigitPhone(_loggedInPhone.value)
        val maskedPayer = if (normalizedPhone.length == 10) "••••••${normalizedPhone.takeLast(4)}" else "Guest"
        val payerRole = if (action == PendingPaymentAction.PUBLISH_ROOM) "Owner" else "Tenant"
        val payerName = if (action == PendingPaymentAction.PUBLISH_ROOM) {
            _postForm.value.ownerName.ifBlank { _ownerProfile.value.fullName }.ifBlank { "Room Owner" }
        } else {
            _tenantProfile.value.fullName.ifBlank { _ownerProfile.value.fullName }.ifBlank { "Kirayedar" }
        }
        val utrRef = gate.utrInput
        val planTitle = gate.planTitle

        _paymentGate.value = gate.copy(isVerifying = true, errorMessage = null)

        viewModelScope.launch {
            val duplicate = repository.findActivePaymentByUtr(utrRef)
            if (duplicate != null) {
                _paymentGate.value = _paymentGate.value.copy(
                    isVerifying = false,
                    errorMessage = "यह UTR नंबर ($utrRef) पहले ही उपयोग हो चुका है • This UTR ($utrRef) has already been submitted. Please upload a fresh payment receipt."
                )
                return@launch
            }

            val bitmap = withContext(Dispatchers.IO) {
                ImageUtils.decodeScaledBitmap(proofPath, maxDim = 1280)
            }
            if (bitmap == null) {
                _paymentGate.value = _paymentGate.value.copy(
                    isVerifying = false,
                    errorMessage = "स्क्रीनशॉट पढ़ा नहीं जा सका • Unable to read the screenshot image. Please upload a clearer receipt."
                )
                return@launch
            }

            when (val aiOutcome = aiService.verifyPaymentScreenshot(bitmap, amountPaid, utrRef)) {
                is AiOutcome.Error -> {
                    _paymentGate.value = _paymentGate.value.copy(
                        isVerifying = false,
                        errorMessage = "AI जाँच पूरी नहीं हो सकी • AI verification failed: ${aiOutcome.message}"
                    )
                }
                is AiOutcome.Success -> {
                    val result = aiOutcome.data
                    val detectedUtr = result.detectedUtr.filter { it.isDigit() }
                    val statusLower = result.statusText.lowercase()
                    val isBadStatus = statusLower.contains("fail") ||
                        statusLower.contains("declin") ||
                        statusLower.contains("pending") ||
                        statusLower.contains("process") ||
                        statusLower.contains("cancel")
                    val receiptLooksValid = result.isValidReceipt &&
                        !isBadStatus &&
                        (result.detectedAmountInr == 0 || result.detectedAmountInr >= amountPaid)
                    val utrsMatch = detectedUtr.length == 12 && detectedUtr == utrRef

                    if (!receiptLooksValid) {
                        _paymentGate.value = _paymentGate.value.copy(
                            isVerifying = false,
                            errorMessage = "अमान्य पेमेंट रसीद (${result.paymentApp} • ${result.statusText}) • Invalid ₹$amountPaid UPI receipt. ${result.summary}"
                        )
                        return@launch
                    }

                    if (!utrsMatch) {
                        val detectedLabel = if (detectedUtr.isNotBlank()) detectedUtr else "Not visible / स्पष्ट नहीं"
                        _paymentGate.value = _paymentGate.value.copy(
                            isVerifying = false,
                            errorMessage = "UTR मेल नहीं खाया! • UTR mismatch! दर्ज (Typed): $utrRef | AI-Matched: $detectedLabel. कृपया सही UTR और असली स्क्रीनशॉट अपलोड करें।"
                        )
                        return@launch
                    }

                    // Both UTRs match & screenshot looks valid -> move to PENDING_APPROVAL and keep access LOCKED!
                    val aiNote = "${result.paymentApp} • ${result.statusText}" +
                        if (result.detectedAmountInr > 0) " • ₹${result.detectedAmountInr}" else ""
                    val newTx = PaymentTransactionEntity(
                        payerPhone = maskedPayer,
                        amountInr = amountPaid,
                        purpose = purpose,
                        state = txState,
                        utrRef = utrRef,
                        planTitle = planTitle,
                        proofImagePath = proofPath,
                        approvalStatus = "PENDING_APPROVAL",
                        payerName = payerName,
                        payerRole = payerRole,
                        aiDetectedUtr = detectedUtr,
                        aiVerificationNote = aiNote,
                        utrMatched = true,
                        rejectionReason = null
                    )
                    val insertedId = repository.recordPaymentTransaction(newTx)
                    val savedTx = newTx.copy(id = insertedId)
                    val docId = "pay_${insertedId}_$utrRef"

                    if (cloudSync?.isCloudUserSignedIn() == true) {
                        cloudSync.syncPaymentProof(savedTx, docId)
                    }

                    preferences.saveLastUtr(utrRef)
                    preferences.saveIsSessionPaid(false)
                    preferences.savePaymentVerificationStatus("PENDING_APPROVAL")
                    preferences.savePendingPaymentTxId(insertedId)
                    preferences.savePendingPaymentDocId(docId)
                    preferences.savePaymentRejectionReason(null)
                    _isSessionPaid.value = false

                    _paymentGate.value = PaymentGateState(isVisible = false)
                    _paymentPending.value = PaymentPendingState(
                        isVisible = true,
                        isRefreshing = false,
                        status = "PENDING_APPROVAL",
                        transaction = savedTx,
                        rejectionReason = null
                    )
                    _snackbarEvents.tryEmit(
                        if (isHindi) "UTR मिलान सफल! स्थिति PENDING_APPROVAL है — एडमिन अप्रूवल तक एक्सेस लॉक रहेगा।"
                        else "Verified Match! Status set to PENDING_APPROVAL — access stays locked until Admin approves."
                    )
                }
            }
        }
    }

    // Owner Studio: Photos, Duplicate SHA-256 Check, Real AI Photo Verify, Facilities & AI Fraud Shield
    fun updateForm(transform: (PostRoomFormState) -> PostRoomFormState) {
        _postForm.value = transform(_postForm.value).copy(
            showValidationError = false,
            lastPublishedTitle = null,
            lastFraudBlockMessage = null
        )
    }

    fun toggleFacility(facility: String) {
        val current = _postForm.value.selectedFacilities
        val updated = if (facility in current) current - facility else current + facility
        _postForm.value = _postForm.value.copy(selectedFacilities = updated)
    }

    fun addCustomFacility() {
        val raw = _postForm.value.customFacilityInput.trim()
        if (raw.isEmpty()) return
        _postForm.value = _postForm.value.copy(
            selectedFacilities = _postForm.value.selectedFacilities + raw,
            customFacilityInput = ""
        )
    }

    fun addOwnerPhotosFromUris(context: Context, uris: List<Uri>) {
        if (uris.isEmpty()) return
        val appContext = context.applicationContext
        val v2 = _language.value.v2Copy()
        viewModelScope.launch {
            val existingHashes = _postForm.value.uploadedPhotos.map { it.sha256 }.toMutableSet()
            val added = mutableListOf<UploadedPhotoItem>()
            var duplicatesSkipped = 0
            val destDir = File(appContext.filesDir, "room_photos")
            withContext(Dispatchers.IO) {
                uris.take(6).forEach { uri ->
                    val pair = ImageUtils.copyUriToInternalAndHash(appContext, uri, destDir, "room")
                    if (pair != null) {
                        val (path, hash) = pair
                        if (existingHashes.add(hash)) {
                            added.add(UploadedPhotoItem(localPath = path, sha256 = hash))
                        } else {
                            duplicatesSkipped++
                        }
                    }
                }
            }
            if (duplicatesSkipped > 0) {
                _snackbarEvents.tryEmit(v2.duplicatePhotoError)
            }
            if (added.isNotEmpty()) {
                val combined = (_postForm.value.uploadedPhotos + added).take(6)
                _postForm.value = _postForm.value.copy(
                    uploadedPhotos = combined,
                    photoVerifyStatus = PhotoVerifyStatus.IDLE,
                    photoVerifyResult = null,
                    photoVerifyError = null
                )
            }
        }
    }

    fun removeOwnerPhoto(item: UploadedPhotoItem) {
        val updated = _postForm.value.uploadedPhotos.filterNot { it.sha256 == item.sha256 }
        _postForm.value = _postForm.value.copy(
            uploadedPhotos = updated,
            photoVerifyStatus = PhotoVerifyStatus.IDLE,
            photoVerifyResult = null,
            photoVerifyError = null
        )
    }

    fun setOwnerVideoFromUri(context: Context, uri: Uri) {
        val appContext = context.applicationContext
        val isHindi = _language.value == AppLanguage.HINDI
        viewModelScope.launch {
            val destDir = File(appContext.filesDir, "room_videos")
            val result = withContext(Dispatchers.IO) {
                ImageUtils.copyVideoUriAndInspect(appContext, uri, destDir, maxDurationMs = 21_000L)
            }
            when (result) {
                is VideoImportResult.Success -> {
                    _postForm.value = _postForm.value.copy(
                        uploadedVideo = UploadedVideoItem(
                            localPath = result.localPath,
                            durationSec = result.durationSec,
                            thumbnailPath = result.thumbnailPath
                        )
                    )
                    val msg = if (result.durationSec < 10) {
                        if (isHindi) "वीडियो जुड़ा (${result.durationSec} सेकंड) • 10–20 सेकंड का वीडियो सबसे बेहतर रहता है।"
                        else "Video added (${result.durationSec}s) • 10–20s video works best."
                    } else {
                        if (isHindi) "रूम वीडियो (${result.durationSec} सेकंड) सफलतापूर्वक जुड़ गया!"
                        else "Room video (${result.durationSec}s) added successfully!"
                    }
                    _snackbarEvents.tryEmit(msg)
                }
                is VideoImportResult.TooLong -> {
                    val msg = if (isHindi) {
                        "यह वीडियो ${result.durationSec} सेकंड का है। कृपया 10 से 20 सेकंड का छोटा वीडियो चुनें या बनाएं।"
                    } else {
                        "Video is ${result.durationSec}s long. Please select or record a 10–20 second video."
                    }
                    _snackbarEvents.tryEmit(msg)
                }
                VideoImportResult.Failed -> {
                    _snackbarEvents.tryEmit(
                        if (isHindi) "वीडियो लोड नहीं हो सका। कृपया दूसरा वीडियो चुनें।"
                        else "Unable to load video. Please try another clip."
                    )
                }
            }
        }
    }

    fun removeOwnerVideo() {
        _postForm.value.uploadedVideo?.let { vid ->
            runCatching { File(vid.localPath).delete() }
            vid.thumbnailPath?.let { runCatching { File(it).delete() } }
        }
        _postForm.value = _postForm.value.copy(uploadedVideo = null)
    }

    fun verifySelectedPhotosWithAi() {
        val photos = _postForm.value.uploadedPhotos
        val v2 = _language.value.v2Copy()
        if (photos.size < 2) {
            _snackbarEvents.tryEmit(v2.minPhotosWarning)
            return
        }
        _postForm.value = _postForm.value.copy(
            photoVerifyStatus = PhotoVerifyStatus.VERIFYING,
            photoVerifyError = null
        )
        viewModelScope.launch {
            val bitmaps = withContext(Dispatchers.IO) {
                photos.take(4).mapNotNull { ImageUtils.decodeScaledBitmap(it.localPath, 768) }
            }
            if (bitmaps.isEmpty()) {
                _postForm.value = _postForm.value.copy(
                    photoVerifyStatus = PhotoVerifyStatus.ERROR,
                    photoVerifyError = "Unable to decode selected photos."
                )
                return@launch
            }
            when (val outcome = aiService.verifyRoomPhotos(bitmaps)) {
                is AiOutcome.Success -> {
                    val result = outcome.data
                    _postForm.value = _postForm.value.copy(
                        photoVerifyStatus = if (result.isAuthentic) PhotoVerifyStatus.VERIFIED else PhotoVerifyStatus.FLAGGED,
                        photoVerifyResult = result,
                        photoVerifyError = null
                    )
                }
                is AiOutcome.Error -> {
                    _postForm.value = _postForm.value.copy(
                        photoVerifyStatus = PhotoVerifyStatus.ERROR,
                        photoVerifyError = outcome.message
                    )
                }
            }
        }
    }

    fun publishListing() {
        val form = _postForm.value
        val copy = _language.value.copy()
        val v2 = _language.value.v2Copy()
        val isHindi = _language.value == AppLanguage.HINDI
        if (uiState.value.ownerListings.size >= MAX_OWNER_ROOM_POSTS) {
            _snackbarEvents.tryEmit(
                if (isHindi) {
                    "आप अधिकतम $MAX_OWNER_ROOM_POSTS रूम ही पोस्ट कर सकते हैं (5/5 पूरा हुआ)। नया रूम डालने के लिए पहले कोई पुराना रूम हटाएं।"
                } else {
                    "Limit reached: 5 room posts only (5/5). Delete an existing listing to post a new one."
                }
            )
            return
        }
        val rent = form.rentText.filter { it.isDigit() }.toIntOrNull()
        val phone = form.ownerPhone.trim().ifBlank { _loggedInPhone.value?.let { "+91$it" }.orEmpty() }

        val valid = form.title.isNotBlank() &&
            form.cityArea.isNotBlank() &&
            rent != null && rent > 0 &&
            form.ownerName.isNotBlank() &&
            phone.isNotBlank() &&
            form.mitraNote.isNotBlank()

        if (!valid) {
            _postForm.value = form.copy(showValidationError = true)
            _snackbarEvents.tryEmit(copy.validationRequired)
            return
        }

        if (form.uploadedPhotos.size < 2) {
            _snackbarEvents.tryEmit(v2.minPhotosWarning)
            return
        }

        val photoVerifyOn = _adminState.value.security.aiPhotoVerifyEnabled
        if (photoVerifyOn && form.photoVerifyStatus == PhotoVerifyStatus.FLAGGED) {
            _snackbarEvents.tryEmit(v2.photoFlaggedBadge)
            return
        }

        // Room Owner pricing rule:
        // Max 5 rooms total: 1st room (count == 0) is FREE, Rooms 2–5 require ₹10 QR payment each!
        if (uiState.value.ownerListings.isNotEmpty() && !_isSessionPaid.value) {
            val currentStatus = _paymentPending.value.status
            if (currentStatus == "PENDING_APPROVAL" || currentStatus == "PENDING" || currentStatus == "REJECTED") {
                _paymentPending.value = _paymentPending.value.copy(isVisible = true)
                return
            }
            _paymentGate.value = PaymentGateState(
                isVisible = true,
                pendingAction = PendingPaymentAction.PUBLISH_ROOM,
                utrInput = "",
                errorMessage = null,
                planTitle = if (isHindi) "रूम #${uiState.value.ownerListings.size + 1} पोस्टिंग शुल्क" else "Room #${uiState.value.ownerListings.size + 1} Post Fee",
                feeInrOverride = _adminState.value.security.unlockFeeInr
            )
            return
        }

        executePublishListingWithAiShield()
    }

    private fun executePublishListingWithAiShield() {
        val form = _postForm.value
        val copy = _language.value.copy()
        val v2 = _language.value.v2Copy()
        val rent = form.rentText.filter { it.isDigit() }.toIntOrNull() ?: return
        val phone = form.ownerPhone.trim().ifBlank { _loggedInPhone.value?.let { "+91$it" }.orEmpty() }
        val security = _adminState.value.security
        if (security.emergencyLockdown && !isAuthorizedAdminSession()) {
            _snackbarEvents.tryEmit("आपातकालीन लॉक सक्रिय है — अभी नई रूम पोस्टिंग रोकी गई है।")
            return
        }
        val loc = _currentLocation.value

        val parts = form.cityArea.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val city = parts.firstOrNull() ?: form.cityArea.trim()
        val locality = parts.getOrNull(1) ?: city

        viewModelScope.launch {
            var riskScore = 8
            var modStatus = "approved"
            var aiNote = form.photoVerifyResult?.summary ?: "Posted by owner"

            if (security.aiFraudEnabled) {
                _postForm.value = _postForm.value.copy(isScanningFraud = true)
                when (
                    val fraudOutcome = aiService.evaluateListingFraud(
                        title = form.title.trim(),
                        cityArea = form.cityArea.trim(),
                        state = form.state,
                        rent = rent,
                        roomType = form.roomType,
                        ownerName = form.ownerName.trim(),
                        note = form.mitraNote.trim()
                    )
                ) {
                    is AiOutcome.Success -> {
                        val res = fraudOutcome.data
                        riskScore = res.riskScore
                        aiNote = "${res.verdict} (Risk ${res.riskScore}/100)" +
                            if (res.reasons.isNotEmpty()) " • ${res.reasons.first()}" else ""
                        if (security.autoBlockFakeListings && (res.isSuspicious || res.riskScore >= 70)) {
                            modStatus = "blocked"
                            logSecurityAlert(
                                alertType = "FAKE_LISTING",
                                severity = "HIGH",
                                messageHi = "चेतावनी: संदिग्ध / फर्जी रूम लिस्टिंग ऑटो-ब्लॉक की गई (Risk ${res.riskScore}/100)",
                                messageEn = "Suspicious room listing auto-blocked by AI Shield (Risk ${res.riskScore}/100).",
                                actorPhone = phone,
                                actionTaken = "Auto-Blocked"
                            )
                        }
                    }
                    is AiOutcome.Error -> {
                        // Do not fake an AI verdict; surface real status note and keep for review
                        aiNote = "AI check pending (${fraudOutcome.message})"
                    }
                }
                _postForm.value = _postForm.value.copy(isScanningFraud = false)
            }

            val listing = RoomListingEntity(
                title = form.title.trim(),
                state = form.state,
                city = city,
                locality = locality,
                landmark = "GPS Pin • ${LocationHelper.formatCoord(loc.latitude)}, ${LocationHelper.formatCoord(loc.longitude)}",
                rentPerMonth = rent,
                deposit = rent * 2,
                roomType = form.roomType,
                tenantPref = if (form.roomType == "Family Flat") "Family" else "Any",
                tagsCsv = form.selectedFacilities.ifEmpty { setOf(form.roomType, "Verified") }
                    .joinToString(", "),
                mitraNote = form.mitraNote.trim(),
                ownerName = form.ownerName.trim(),
                ownerPhone = phone,
                imageKey = form.imageKey,
                photoPathsCsv = form.uploadedPhotos.joinToString("|") { it.localPath },
                videoPath = form.uploadedVideo?.localPath,
                latitude = loc.latitude,
                longitude = loc.longitude,
                isSampleAnchored = false,
                isVerified = modStatus == "approved",
                noBrokerage = true,
                availableFrom = "Available Now",
                isSaved = false,
                isOwnerCreated = true,
                moderationStatus = modStatus,
                aiVerificationNote = aiNote,
                aiRiskScore = riskScore,
                isBooked = false,
                bookedByPhone = null,
                ownerIdType = _ownerProfile.value.idType.ifBlank { "Aadhaar Card" },
                ownerMaskedDoc = _ownerProfile.value.maskedDocDisplay,
                createdAt = System.currentTimeMillis()
            )
            val roomId = repository.addListing(listing)
            if (cloudSync?.isCloudUserSignedIn() == true) {
                cloudSync.syncRoomListing(listing, "room_$roomId")
            }
            repository.recordUserActivity(
                phoneKey = normalizeTenDigitPhone(phone),
                roleHint = "OWNER",
                displayName = form.ownerName.trim()
            )
            _postForm.value = PostRoomFormState(
                state = form.state,
                ownerName = form.ownerName.trim(),
                ownerPhone = phone,
                lastPublishedTitle = if (modStatus == "approved") listing.title else null,
                lastFraudBlockMessage = if (modStatus == "blocked") "${v2.aiBlockedTitle}: $aiNote" else null
            )
            _snackbarEvents.tryEmit(
                if (modStatus == "blocked") v2.aiBlockedTitle else copy.publishedSnackbar
            )
        }
    }

    fun requestDeleteListing(room: RoomListingEntity) {
        if (!room.isOwnerCreated && !isAdminPanelAuthorized()) return
        _pendingDeleteRoomId.value = room.id
    }

    fun cancelDeleteListing() {
        _pendingDeleteRoomId.value = null
    }

    fun confirmDeleteListing() {
        val roomId = _pendingDeleteRoomId.value ?: return
        val target = uiState.value.allListings.firstOrNull { it.id == roomId }
        if (target != null && !target.isOwnerCreated && !isAdminPanelAuthorized()) {
            _pendingDeleteRoomId.value = null
            return
        }
        val copy = _language.value.copy()
        _pendingDeleteRoomId.value = null
        viewModelScope.launch {
            repository.deleteListing(roomId)
            _snackbarEvents.tryEmit(copy.deletedSnackbar)
        }
    }

    // Help & Support: 24x7 Real Streaming Gemini Chat + Ticket Reporting
    fun setSupportTab(tabIndex: Int) {
        _supportState.value = _supportState.value.copy(activeTab = tabIndex)
    }

    fun updateSupportChatInput(text: String) {
        _supportState.value = _supportState.value.copy(chatInput = text)
    }

    fun sendSupportChatMessage(preset: String? = null) {
        val current = _supportState.value
        val text = (preset ?: current.chatInput).trim()
        if (text.isEmpty() || current.isStreaming) return

        val historySnapshot = current.chatMessages
            .filterNot { it.isError }
            .map { it.isFromUser to it.text }

        val userMsgId = supportIdCounter.incrementAndGet()
        val aiMsgId = supportIdCounter.incrementAndGet()
        val preferHindi = _language.value == AppLanguage.HINDI

        _supportState.value = current.copy(
            chatInput = if (preset == null) "" else current.chatInput,
            isStreaming = true,
            chatMessages = current.chatMessages +
                SupportChatItem(userMsgId, true, text) +
                SupportChatItem(aiMsgId, false, "...")
        )

        viewModelScope.launch {
            val outcome = aiService.streamSupportReply(
                history = historySnapshot,
                userMessage = text,
                preferHindi = preferHindi,
                onChunk = { accumulated ->
                    _supportState.value = _supportState.value.copy(
                        chatMessages = _supportState.value.chatMessages.map { item ->
                            if (item.id == aiMsgId) item.copy(text = accumulated) else item
                        }
                    )
                }
            )
            when (outcome) {
                is AiOutcome.Success -> {
                    _supportState.value = _supportState.value.copy(isStreaming = false)
                }
                is AiOutcome.Error -> {
                    _supportState.value = _supportState.value.copy(
                        isStreaming = false,
                        chatMessages = _supportState.value.chatMessages.map { item ->
                            if (item.id == aiMsgId) item.copy(text = outcome.message, isError = true) else item
                        }
                    )
                }
            }
        }
    }

    fun updateReportFields(
        category: String = _supportState.value.reportCategory,
        roomTitle: String = _supportState.value.reportRoomTitle,
        message: String = _supportState.value.reportMessage,
        state: String = _supportState.value.reportState
    ) {
        _supportState.value = _supportState.value.copy(
            reportCategory = category,
            reportRoomTitle = roomTitle,
            reportMessage = message,
            reportState = state
        )
    }

    fun submitSupportTicket() {
        val st = _supportState.value
        val v2 = _language.value.v2Copy()
        if (st.reportMessage.trim().length < 5) {
            _snackbarEvents.tryEmit("Please enter at least a short description of the issue.")
            return
        }
        val phone = _loggedInPhone.value ?: "guest"
        viewModelScope.launch {
            repository.submitSupportTicket(
                SupportTicketEntity(
                    userPhone = phone,
                    category = st.reportCategory,
                    message = st.reportMessage.trim(),
                    relatedRoomTitle = st.reportRoomTitle.trim().takeIf { it.isNotEmpty() },
                    state = st.reportState.ifBlank { "All India" }
                )
            )
            _supportState.value = st.copy(reportMessage = "", reportRoomTitle = "")
            _snackbarEvents.tryEmit(v2.reportSubmittedSnackbar)
        }
    }

    private val adminOtpRandom = SecureRandom()

    private fun normalizeTenDigitPhone(raw: String?): String =
        raw.orEmpty().filter { it.isDigit() }.takeLast(10)

    private fun isAuthorizedAdminSession(): Boolean {
        val loggedIn = normalizeTenDigitPhone(_loggedInPhone.value)
        val adminMobile = normalizeTenDigitPhone(_adminState.value.security.adminMobile)
        return loggedIn.length == 10 && loggedIn == adminMobile
    }

    private fun isAdminPanelAuthorized(): Boolean =
        isAuthorizedAdminSession() && _adminState.value.authStep == AdminAuthStep.UNLOCKED

    private fun generate4DigitOtp(): String =
        (1000 + adminOtpRandom.nextInt(9000)).toString()

    private fun logSecurityAlert(
        alertType: String,
        severity: String,
        messageHi: String,
        messageEn: String,
        actorPhone: String? = null,
        actionTaken: String = "Blocked"
    ) {
        val now = System.currentTimeMillis()
        val actorMasked = if (actorPhone.isNullOrBlank()) "System" else SecurityCryptoHelper.maskPhone(actorPhone)
        val hash = SecurityCryptoHelper.computeAlertHash(alertType, severity, messageHi, actorMasked, now)
        viewModelScope.launch {
            repository.logSecurityAlert(
                SecurityAlertEntity(
                    alertType = alertType,
                    severity = severity,
                    messageHi = messageHi,
                    messageEn = messageEn,
                    actorMasked = actorMasked,
                    actionTaken = actionTaken,
                    integrityHash = hash,
                    createdAt = now
                )
            )
        }
    }

    private fun handleFailedAdminAttempt(messageHi: String, messageEn: String, fallbackError: String) {
        val st = _adminState.value
        val nextCount = st.failedAttempts + 1
        val now = System.currentTimeMillis()
        if (nextCount >= 3 && st.security.securityShieldActive) {
            val lockUntil = now + 60_000L
            _adminState.value = st.copy(
                failedAttempts = 0,
                lockedUntilMs = lockUntil,
                authError = "चेतावनी: 3 गलत प्रयास! सुरक्षा के लिए 60 सेकंड लॉक। / Locked for 60s."
            )
            logSecurityAlert(
                alertType = "BRUTE_FORCE",
                severity = "CRITICAL",
                messageHi = "चेतावनी: बार-बार गलत Admin प्रयास रोका गया — 60 सेकंड का ऑटो-लॉक लगा",
                messageEn = "Brute-force admin login guessing blocked with 60s auto-lockout.",
                actorPhone = _loggedInPhone.value,
                actionTaken = "Auto-Locked 60s"
            )
        } else {
            _adminState.value = st.copy(
                failedAttempts = nextCount,
                authError = "$fallbackError (${nextCount}/3)"
            )
            logSecurityAlert(
                alertType = "BRUTE_FORCE",
                severity = "HIGH",
                messageHi = messageHi,
                messageEn = messageEn,
                actorPhone = _loggedInPhone.value,
                actionTaken = "Blocked"
            )
        }
    }

    private fun isAdminGateCooldownActive(): Boolean {
        val now = System.currentTimeMillis()
        val remaining = _adminState.value.lockedUntilMs - now
        if (remaining > 0L) {
            val sec = (remaining / 1000L).coerceAtLeast(1L)
            _adminState.value = _adminState.value.copy(
                authError = "सुरक्षा लॉक सक्रिय है — $sec सेकंड बाद प्रयास करें। / Wait ${sec}s."
            )
            return true
        }
        return false
    }

    // Hidden Multi-Layer Admin Gate (Authorized Admin Number ONLY -> OTP -> PIN -> Biometric/2FA)
    fun openAdminGate() {
        // Strictly hidden & inaccessible for all non-admin users
        if (!isAuthorizedAdminSession()) {
            logSecurityAlert(
                alertType = "UNAUTHORIZED_ACCESS",
                severity = "CRITICAL",
                messageHi = "चेतावनी: अनधिकृत यूज़र द्वारा Admin पैनल खोलने का प्रयास रोका गया",
                messageEn = "Unauthorized user attempted to open Admin Panel.",
                actorPhone = _loggedInPhone.value,
                actionTaken = "Blocked"
            )
            return
        }
        val sec = _adminState.value.security
        _adminState.value = _adminState.value.copy(
            showGateDialog = true,
            authStep = if (sec.otpPinLockEnabled) AdminAuthStep.MOBILE_OTP else AdminAuthStep.CUSTOM_PIN,
            mobileInput = "",
            otpInput = "",
            generatedOtpCode = null,
            otpSent = false,
            pinInput = "",
            twoFaInput = "",
            authError = null
        )
    }

    fun dismissAdminGate() {
        _adminState.value = _adminState.value.copy(
            showGateDialog = false,
            authError = null,
            mobileInput = "",
            otpInput = "",
            generatedOtpCode = null,
            otpSent = false,
            pinInput = "",
            twoFaInput = ""
        )
    }

    fun updateAdminGateInputs(
        mobile: String? = null,
        otp: String? = null,
        pin: String? = null,
        twoFa: String? = null
    ) {
        if (!isAuthorizedAdminSession()) return
        _adminState.value = _adminState.value.copy(
            mobileInput = mobile?.filter { it.isDigit() }?.take(10) ?: _adminState.value.mobileInput,
            otpInput = otp?.filter { it.isDigit() }?.take(4) ?: _adminState.value.otpInput,
            pinInput = pin?.filter { it.isDigit() }?.take(6) ?: _adminState.value.pinInput,
            twoFaInput = twoFa?.filter { it.isDigit() }?.take(6) ?: _adminState.value.twoFaInput,
            authError = null
        )
    }

    fun sendAdminOtp() {
        if (!isAuthorizedAdminSession()) return
        if (isAdminGateCooldownActive()) return
        val st = _adminState.value
        val expectedAdmin = normalizeTenDigitPhone(st.security.adminMobile)
        if (st.mobileInput.length != 10) {
            _adminState.value = st.copy(authError = "Enter a valid 10-digit admin mobile number.")
            return
        }
        if (st.mobileInput != expectedAdmin) {
            handleFailedAdminAttempt(
                messageHi = "चेतावनी: गलत Admin मोबाइल नंबर से लॉगिन प्रयास रोका गया",
                messageEn = "Unauthorized mobile number entered in Admin OTP gate.",
                fallbackError = "Unauthorized mobile number. Enter the primary Admin number."
            )
            return
        }
        val freshOtp = generate4DigitOtp()
        _adminState.value = st.copy(
            otpSent = true,
            otpInput = "",
            generatedOtpCode = freshOtp,
            authError = null
        )
    }

    fun verifyAdminOtpStep() {
        if (!isAuthorizedAdminSession()) return
        if (isAdminGateCooldownActive()) return
        val st = _adminState.value
        val expectedOtp = st.generatedOtpCode
        if (expectedOtp.isNullOrBlank() || st.otpInput != expectedOtp) {
            handleFailedAdminAttempt(
                messageHi = "चेतावनी: संदिग्ध / गलत Admin OTP प्रयास रोका गया",
                messageEn = "Invalid Admin OTP attempt blocked.",
                fallbackError = "Invalid OTP. Please enter the 4-digit OTP sent to your Admin number."
            )
            return
        }
        _adminState.value = st.copy(
            authStep = AdminAuthStep.CUSTOM_PIN,
            generatedOtpCode = null,
            otpInput = "",
            failedAttempts = 0,
            authError = null
        )
    }

    fun verifyAdminPinStep() {
        if (!isAuthorizedAdminSession()) return
        if (isAdminGateCooldownActive()) return
        val st = _adminState.value
        if (st.pinInput == st.security.adminPin) {
            _adminState.value = st.copy(
                authStep = AdminAuthStep.BIOMETRIC_2FA,
                failedAttempts = 0,
                authError = null
            )
        } else {
            handleFailedAdminAttempt(
                messageHi = "चेतावनी: गलत Admin PIN का प्रयास रोका गया",
                messageEn = "Incorrect Admin PIN guessing attempt blocked.",
                fallbackError = _language.value.paymentCopy().adminPinError
            )
        }
    }

    fun verifyAdmin2faStep() {
        if (!isAuthorizedAdminSession()) return
        if (isAdminGateCooldownActive()) return
        val st = _adminState.value
        if (st.twoFaInput == st.security.admin2faCode) {
            unlockAdminPanel()
        } else {
            handleFailedAdminAttempt(
                messageHi = "चेतावनी: गलत 2FA बैकअप कोड प्रयास रोका गया",
                messageEn = "Invalid Admin 2FA code attempt blocked.",
                fallbackError = "Invalid 2FA backup code."
            )
        }
    }

    fun unlockAdminPanel() {
        if (!isAuthorizedAdminSession()) return
        _adminState.value = _adminState.value.copy(
            showGateDialog = false,
            authStep = AdminAuthStep.UNLOCKED,
            showPanel = true,
            mobileInput = "",
            otpInput = "",
            generatedOtpCode = null,
            otpSent = false,
            pinInput = "",
            twoFaInput = "",
            failedAttempts = 0,
            lockedUntilMs = 0L,
            authError = null
        )
        _subScreen.value = SubScreen.ADMIN_PANEL
    }

    fun closeAdminPanel() {
        _adminState.value = _adminState.value.copy(
            showPanel = false,
            authStep = AdminAuthStep.MOBILE_OTP,
            changeMobileOtpCode = null,
            changeMobileOtpSent = false,
            changeMobileError = null
        )
        if (_subScreen.value == SubScreen.ADMIN_PANEL) {
            _subScreen.value = SubScreen.NONE
        }
    }

    fun sendChangeAdminMobileOtp() {
        if (!isAdminPanelAuthorized()) return
        val code = generate4DigitOtp()
        _adminState.value = _adminState.value.copy(
            changeMobileOtpCode = code,
            changeMobileOtpSent = true,
            changeMobileError = null
        )
    }

    fun clearChangeAdminMobileState() {
        _adminState.value = _adminState.value.copy(
            changeMobileOtpCode = null,
            changeMobileOtpSent = false,
            changeMobileError = null
        )
    }

    fun changeAdminMobileNumber(
        newMobileRaw: String,
        useOtp: Boolean,
        otpInput: String,
        pinInput: String
    ): Boolean {
        if (!isAdminPanelAuthorized()) return false
        val isHindi = _language.value == AppLanguage.HINDI
        val newMobile = normalizeTenDigitPhone(newMobileRaw)
        val st = _adminState.value
        val currentAdmin = normalizeTenDigitPhone(st.security.adminMobile)

        if (newMobile.length != 10) {
            _adminState.value = st.copy(
                changeMobileError = if (isHindi) "कृपया नया 10 अंकों का वैध मोबाइल नंबर दर्ज करें।"
                else "Please enter a valid 10-digit new Admin mobile number."
            )
            return false
        }
        if (newMobile == currentAdmin) {
            _adminState.value = st.copy(
                changeMobileError = if (isHindi) "नया मोबाइल नंबर पुराने नंबर से अलग होना चाहिए।"
                else "New Admin number must be different from the current number."
            )
            return false
        }

        if (useOtp) {
            val expectedOtp = st.changeMobileOtpCode
            if (!st.changeMobileOtpSent || expectedOtp.isNullOrBlank() || otpInput.trim() != expectedOtp) {
                _adminState.value = st.copy(
                    changeMobileError = if (isHindi) "गलत या अधूरा OTP। कृपया सही 4 अंकों का OTP दर्ज करें।"
                    else "Invalid OTP. Please send and enter the correct 4-digit OTP."
                )
                return false
            }
        } else {
            if (pinInput.trim() != st.security.adminPin) {
                _adminState.value = st.copy(
                    changeMobileError = if (isHindi) "गलत एडमिन PIN। कृपया सही PIN दर्ज करें।"
                    else "Incorrect Admin PIN. Verification failed."
                )
                return false
            }
        }

        val updatedSecurity = st.security.copy(adminMobile = newMobile)
        preferences.saveSecuritySettings(updatedSecurity)
        // Seamlessly keep the authorized owner signed in under the new Admin number
        // so the previous admin number immediately loses access.
        preferences.saveLoggedInPhone(newMobile)
        _loggedInPhone.value = newMobile
        _adminState.value = st.copy(
            security = updatedSecurity,
            changeMobileOtpCode = null,
            changeMobileOtpSent = false,
            changeMobileError = null
        )
        _snackbarEvents.tryEmit(
            if (isHindi) "एडमिन मोबाइल नंबर +91 $newMobile पर सफलतापूर्वक अपडेट हो गया।"
            else "Primary Admin mobile number securely updated to +91 $newMobile."
        )
        return true
    }

    fun saveAdminQrFromUri(context: Context, uri: Uri) {
        if (!isAdminPanelAuthorized()) return
        val appContext = context.applicationContext
        val paymentCopy = _language.value.paymentCopy()
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val destFile = File(appContext.filesDir, "admin_upi_qr.img")
                    appContext.contentResolver.openInputStream(uri)?.use { input ->
                        destFile.outputStream().use { output -> input.copyTo(output) }
                    } ?: return@runCatching null
                    destFile.absolutePath
                }.getOrNull()
            }
            if (savedPath != null) {
                preferences.saveAdminQrPath(savedPath)
                _adminState.value = _adminState.value.copy(qrImagePath = savedPath)
                _snackbarEvents.tryEmit("Bank UPI QR updated for all users.")
            } else {
                _snackbarEvents.tryEmit(paymentCopy.qrUploadFailedSnackbar)
            }
        }
    }

    fun removeAdminQr() {
        if (!isAdminPanelAuthorized()) return
        _adminState.value.qrImagePath?.let { runCatching { File(it).delete() } }
        preferences.saveAdminQrPath(null)
        _adminState.value = _adminState.value.copy(qrImagePath = null)
    }

    fun saveAdminUpiAndFee(upiId: String, feeText: String, supportPhone: String) {
        if (!isAdminPanelAuthorized()) return
        val cleanedUpi = upiId.trim().ifBlank { LanguagePreferences.DEFAULT_UPI_ID }
        val fee = feeText.filter { it.isDigit() }.toIntOrNull()?.coerceAtLeast(1) ?: 10
        val cleanPhone = supportPhone.trim().ifBlank { "+911800123456" }
        val updatedSec = _adminState.value.security.copy(unlockFeeInr = fee, supportPhone = cleanPhone)
        preferences.saveAdminUpiId(cleanedUpi)
        preferences.saveSecuritySettings(updatedSec)
        _adminState.value = _adminState.value.copy(upiId = cleanedUpi, security = updatedSec)
        _snackbarEvents.tryEmit(_language.value.paymentCopy().adminSavedSnackbar)
    }

    fun updateSecuritySettings(transform: (SecuritySettings) -> SecuritySettings) {
        if (!isAdminPanelAuthorized()) return
        val current = _adminState.value.security
        // Prevent changing adminMobile directly without OTP/PIN verification
        val updated = transform(current).copy(adminMobile = current.adminMobile)
        preferences.saveSecuritySettings(updated)
        _adminState.value = _adminState.value.copy(security = updated)
    }

    fun saveSecuritySettingsWithFeedback(transform: (SecuritySettings) -> SecuritySettings) {
        if (!isAdminPanelAuthorized()) return
        val current = _adminState.value.security
        // Prevent changing adminMobile directly without OTP/PIN verification
        val updated = transform(current).copy(adminMobile = current.adminMobile)
        preferences.saveSecuritySettings(updated)
        _adminState.value = _adminState.value.copy(security = updated)
        val msg = if (_language.value == AppLanguage.HINDI) {
            "एडमिन सुरक्षा सेटिंग्स सहेजी गईं (PIN/2FA/दायरा अपडेट हुआ)।"
        } else {
            "Admin security settings saved (PIN/2FA/radius updated)."
        }
        _snackbarEvents.tryEmit(msg)
    }

    fun addDynamicFeature(titleEn: String, titleHi: String, description: String, category: String, priceInr: Int) {
        if (!isAdminPanelAuthorized()) return
        if (titleEn.isBlank()) return
        viewModelScope.launch {
            repository.addFeature(
                DynamicFeatureEntity(
                    titleEn = titleEn.trim(),
                    titleHi = titleHi.trim().ifBlank { titleEn.trim() },
                    description = description.trim().ifBlank { "Managed dynamically by Admin" },
                    category = category,
                    priceInr = priceInr.coerceAtLeast(0),
                    isEnabled = true,
                    isBuiltIn = false
                )
            )
            _snackbarEvents.tryEmit("Added '$titleEn' successfully.")
        }
    }

    fun toggleDynamicFeature(feature: DynamicFeatureEntity, enabled: Boolean) {
        if (!isAdminPanelAuthorized()) return
        viewModelScope.launch {
            repository.toggleFeature(feature.id, enabled)
        }
    }

    fun deleteDynamicFeature(featureId: Long) {
        if (!isAdminPanelAuthorized()) return
        viewModelScope.launch {
            repository.deleteFeature(featureId)
        }
    }

    fun moderateListing(roomId: Long, status: String) {
        if (!isAdminPanelAuthorized()) return
        viewModelScope.launch {
            repository.updateModerationStatus(roomId, status)
            _snackbarEvents.tryEmit("Listing marked as $status.")
        }
    }

    fun replyToSupportTicket(ticketId: Long, reply: String) {
        if (!isAdminPanelAuthorized()) return
        if (reply.isBlank()) return
        viewModelScope.launch {
            repository.replyToTicket(ticketId, reply, "Resolved")
            _snackbarEvents.tryEmit("Reply sent and ticket resolved.")
        }
    }

    fun deleteChatForRoom(roomId: Long) {
        if (!isAdminPanelAuthorized()) return
        viewModelScope.launch {
            repository.deleteMessagesForRoom(roomId)
            if (_activeChatRoomId.value == roomId) {
                _activeChatRoomId.value = null
                _chatInputText.value = ""
            }
            _snackbarEvents.tryEmit("रूम की चैट हटा दी गई है। • Room chat deleted.")
        }
    }

    fun deleteAllChats() {
        if (!isAdminPanelAuthorized()) return
        viewModelScope.launch {
            repository.deleteAllChatMessages()
            _activeChatRoomId.value = null
            _chatInputText.value = ""
            _snackbarEvents.tryEmit("सभी चैट सुरक्षा के लिए हटा दी गई हैं। • All chats deleted.")
        }
    }

    fun deleteAppointment(appointment: RoomAppointmentEntity) {
        val currentPhone = normalizeTenDigitPhone(_loggedInPhone.value)
        val tenantPhone = normalizeTenDigitPhone(appointment.tenantPhone)
        val ownerPhone = normalizeTenDigitPhone(appointment.ownerPhone)
        val canDelete = isAdminPanelAuthorized() ||
            (currentPhone.length == 10 && (currentPhone == tenantPhone || currentPhone == ownerPhone))
        if (!canDelete) {
            _snackbarEvents.tryEmit("आप केवल अपने या Admin द्वारा अपॉइंटमेंट हटा सकते हैं।")
            return
        }
        viewModelScope.launch {
            repository.deleteAppointment(appointment.id)
            // Free the room if this appointment was holding its booking
            val room = uiState.value.allListings.firstOrNull { it.id == appointment.roomId }
            if (room != null && room.isBooked) {
                val bookedBy = normalizeTenDigitPhone(room.bookedByPhone)
                if (bookedBy.isBlank() || bookedBy == tenantPhone) {
                    repository.updateBookingState(room.id, false, null)
                }
            }
            val updatedBooked = _bookedRoomIds.value - appointment.roomId
            _bookedRoomIds.value = updatedBooked
            preferences.saveBookedRoomIds(updatedBooked)
            _snackbarEvents.tryEmit("अपॉइंटमेंट हटा दिया गया और रूम फिर से खाली हो गया। • Appointment deleted.")
        }
    }

    fun emitSnackbar(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    private fun applyFilters(
        listings: List<RoomListingEntity>,
        filters: RoomFilterState,
        distances: Map<Long, Double>,
        radiusKm: Int,
        applyRadius: Boolean
    ): List<RoomListingEntity> {
        val q = filters.query.trim().lowercase()
        return listings.filter { room ->
            val matchesQuery = q.isEmpty() ||
                room.title.lowercase().contains(q) ||
                room.city.lowercase().contains(q) ||
                room.locality.lowercase().contains(q) ||
                room.state.lowercase().contains(q) ||
                room.ownerName.lowercase().contains(q)
            val matchesState = filters.selectedState == "All States" ||
                room.state.equals(filters.selectedState, ignoreCase = true)
            val matchesType = filters.selectedRoomType == "All" ||
                room.roomType.equals(filters.selectedRoomType, ignoreCase = true)
            val dist = distances[room.id] ?: 0.0
            val matchesRadius = !applyRadius || dist <= radiusKm.toDouble()
            matchesQuery && matchesState && matchesType && matchesRadius
        }
    }

    private data class NavBundle(
        val language: AppLanguage,
        val loggedInPhone: String?,
        val loggedInEmail: String?,
        val activeTab: BottomTab,
        val subScreen: SubScreen,
        val isLoading: Boolean,
        val showCustomerOnboarding: Boolean,
        val lockedRole: ProfileRole?,
        val pendingRoleProfilePrompt: ProfileRole?
    )

    private data class AuthLocBase(
        val loginState: LoginState,
        val currentLocation: GeoPoint,
        val locationPermissionGranted: Boolean,
        val isSessionPaid: Boolean,
        val bookedRoomIds: Set<Long>
    )

    private data class AuthLocBundle(
        val loginState: LoginState,
        val currentLocation: GeoPoint,
        val locationPermissionGranted: Boolean,
        val isSessionPaid: Boolean,
        val bookedRoomIds: Set<Long>,
        val ownerProfile: RoleProfileData,
        val tenantProfile: RoleProfileData
    )

    private data class AdminPayBundle(
        val adminState: AdminState,
        val paymentGate: PaymentGateState,
        val paymentPending: PaymentPendingState,
        val filters: RoomFilterState,
        val postForm: PostRoomFormState,
        val supportState: SupportState
    )

    private data class OverlayBundle(
        val detailId: Long?,
        val chatId: Long?,
        val bookingId: Long?,
        val chatInput: String,
        val deleteId: Long?,
        val importantNotice: ImportantNoticeData,
        val showImportantNoticeDialog: Boolean
    )

    private data class DbBaseBundle(
        val listings: List<RoomListingEntity>,
        val features: List<DynamicFeatureEntity>,
        val tickets: List<SupportTicketEntity>,
        val msgCounts: Map<Long, Int>,
        val allChatCounts: Map<Long, Int>
    )

    // Authorized Admin-Only Anti-Hacking Shield Controls
    fun toggleSecurityShieldActive(enabled: Boolean) {
        if (!isAdminPanelAuthorized()) return
        updateSecuritySettings { it.copy(securityShieldActive = enabled) }
        logSecurityAlert(
            alertType = "SHIELD_STATUS",
            severity = if (enabled) "INFO" else "HIGH",
            messageHi = if (enabled) "सुरक्षा: AI Security Shield सक्रिय किया गया"
            else "चेतावनी: AI Security Shield अस्थायी रूप से रोका गया",
            messageEn = if (enabled) "AI Security Shield activated." else "AI Security Shield paused by Admin.",
            actorPhone = _loggedInPhone.value,
            actionTaken = if (enabled) "Active" else "Paused"
        )
    }

    fun toggleEmergencyLockdown(enabled: Boolean) {
        if (!isAdminPanelAuthorized()) return
        updateSecuritySettings { it.copy(emergencyLockdown = enabled) }
        logSecurityAlert(
            alertType = "LOCKDOWN",
            severity = if (enabled) "CRITICAL" else "INFO",
            messageHi = if (enabled) "आपातकाल: Emergency Lockdown सक्रिय — सभी गैर-एडमिन लॉगिन व पोस्टिंग फ्रीज़"
            else "सुरक्षा: Emergency Lockdown हटाया गया — सामान्य सेवा चालू",
            messageEn = if (enabled) "Emergency Lockdown activated by Admin." else "Emergency Lockdown lifted by Admin.",
            actorPhone = _loggedInPhone.value,
            actionTaken = if (enabled) "Locked Down" else "Restored"
        )
        _snackbarEvents.tryEmit(
            if (enabled) "आपातकालीन लॉक सक्रिय! सभी गैर-एडमिन एक्सेस फ्रीज़ हो गए।"
            else "आपातकालीन लॉक हटाया गया। ऐप सामान्य मोड में चालू है।"
        )
    }

    fun toggleAntiScreenshot(enabled: Boolean) {
        if (!isAdminPanelAuthorized()) return
        updateSecuritySettings { it.copy(antiScreenshotEnabled = enabled) }
        logSecurityAlert(
            alertType = "SHIELD_STATUS",
            severity = "INFO",
            messageHi = if (enabled) "सुरक्षा: Anti-Scraping व स्क्रीनशॉट रोक (FLAG_SECURE) चालू"
            else "सूचना: स्क्रीनशॉट सुरक्षा बंद की गई",
            messageEn = if (enabled) "Anti-screenshot & cloning protection enabled." else "Anti-screenshot disabled.",
            actorPhone = _loggedInPhone.value,
            actionTaken = if (enabled) "Protected" else "Disabled"
        )
    }

    fun blockSuspiciousPhone(rawPhone: String) {
        if (!isAdminPanelAuthorized()) return
        val normalized = normalizeTenDigitPhone(rawPhone)
        val adminMobile = normalizeTenDigitPhone(_adminState.value.security.adminMobile)
        if (normalized.length != 10) {
            _snackbarEvents.tryEmit("कृपया सही 10 अंकों का संदिग्ध मोबाइल नंबर दर्ज करें।")
            return
        }
        if (normalized == adminMobile) {
            _snackbarEvents.tryEmit("चेतावनी: प्राथमिक Admin नंबर को ब्लॉक नहीं किया जा सकता।")
            return
        }
        updateSecuritySettings { it.copy(blockedPhones = it.blockedPhones + normalized) }
        logSecurityAlert(
            alertType = "ACCOUNT_BLOCKED",
            severity = "HIGH",
            messageHi = "सुरक्षा: संदिग्ध नंबर को तुरंत फ्रीज़ / ब्लॉक किया गया",
            messageEn = "Suspicious account frozen by Admin.",
            actorPhone = normalized,
            actionTaken = "Frozen"
        )
        _snackbarEvents.tryEmit("नंबर ••••••${normalized.takeLast(4)} सुरक्षा के लिए फ्रीज़ कर दिया गया।")
    }

    fun unblockPhone(phone: String) {
        if (!isAdminPanelAuthorized()) return
        updateSecuritySettings { it.copy(blockedPhones = it.blockedPhones - phone) }
        logSecurityAlert(
            alertType = "SHIELD_STATUS",
            severity = "INFO",
            messageHi = "सूचना: ब्लॉक किए गए नंबर को अनफ्रीज़ किया गया",
            messageEn = "Account unfrozen by Admin.",
            actorPhone = phone,
            actionTaken = "Unfrozen"
        )
    }

    private data class DbBundle(
        val listings: List<RoomListingEntity>,
        val features: List<DynamicFeatureEntity>,
        val tickets: List<SupportTicketEntity>,
        val msgCounts: Map<Long, Int>,
        val allChatCounts: Map<Long, Int>,
        val appointments: List<RoomAppointmentEntity>,
        val payments: List<PaymentTransactionEntity>,
        val alerts: List<SecurityAlertEntity>,
        val appUsers: List<AppUserEntity>
    )

    class Factory(
        private val repository: RoomMitraRepository,
        private val preferences: LanguagePreferences,
        private val aiService: MitraAiService,
        private val cloudSync: FirestoreCloudSync? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RoomMitraViewModel(repository, preferences, aiService, cloudSync) as T
        }
    }
}
