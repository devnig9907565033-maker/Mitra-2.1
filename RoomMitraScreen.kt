package com.example.ui.screen

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.maskDocumentNumber
import com.example.data.model.AppLanguage
import com.example.data.model.RoomListingEntity
import com.example.data.model.copy
import com.example.data.model.paymentCopy
import com.example.data.model.v2Copy
import com.example.ui.components.AdminControlScreen
import com.example.ui.components.AdminMultiLayerGateDialog
import com.example.ui.components.CustomerOnboardingDialog
import com.example.ui.components.HelpSupportScreen
import com.example.ui.components.ImportantNoticeDialog
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.LoginScreenContent
import com.example.ui.components.MembershipPlansTab
import com.example.ui.components.MitraChatSheet
import com.example.ui.components.OwnerPostFormSection
import com.example.ui.components.PaymentGateSheet
import com.example.ui.components.PaymentPendingScreenDialog
import com.example.ui.components.ProfileTab
import com.example.ui.components.RoleProfileScreen
import com.example.ui.components.RoleSelectionDashboard
import com.example.ui.components.RoomCard
import com.example.ui.components.RoomDetailSheet
import com.example.ui.components.RoomMitraHeader
import com.example.ui.components.ShareAppSheet
import com.example.ui.state.AdminAuthStep
import com.example.ui.state.BottomTab
import com.example.ui.state.PendingPaymentAction
import com.example.ui.state.ProfileRole
import com.example.ui.state.RoomMitraViewModel
import com.example.ui.state.SubScreen
import com.example.ui.theme.RoomMitraThemeDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomMitraScreen(viewModel: RoomMitraViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.activeChatMessages.collectAsStateWithLifecycle()
    val copy = uiState.language.copy()
    val v2 = uiState.language.v2Copy()
    val payCopy = uiState.language.paymentCopy()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showShareSheet by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshLocation(context)
    }

    val ownerPhotosPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(6)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addOwnerPhotosFromUris(context, uris)
        }
    }

    val ownerVideoGalleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setOwnerVideoFromUri(context, uri)
        }
    }

    val ownerVideoCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data
        if (result.resultCode == Activity.RESULT_OK && uri != null) {
            viewModel.setOwnerVideoFromUri(context, uri)
        }
    }

    var pendingPhotoRole by remember { mutableStateOf(ProfileRole.OWNER) }

    val profilePhotoGalleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setRoleProfilePhotoFromUri(context, pendingPhotoRole, uri)
        }
    }

    val profilePhotoCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.setRoleProfilePhotoFromBitmap(context, pendingPhotoRole, bitmap)
        }
    }

    val requestGps: () -> Unit = {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    LaunchedEffect(Unit) {
        viewModel.refreshLocation(context)
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = uiState.subScreen != SubScreen.NONE) {
        if (uiState.subScreen == SubScreen.ADMIN_PANEL) {
            viewModel.closeAdminPanel()
        } else {
            viewModel.closeSubScreen()
        }
    }

    val safeCallOwner: (RoomListingEntity) -> Unit = { room ->
        val bookedByMe = viewModel.isRoomBookedByCurrentUser(room)
        if (room.isBooked && !bookedByMe) {
            viewModel.emitSnackbar(
                if (uiState.language == AppLanguage.HINDI) "यह रूम बुक हो चुका है। इसकी जानकारी केवल बुक करने वाले किरायेदार को दिखेगी।"
                else "This room is already booked. Only the booked tenant can contact the owner."
            )
        } else if (!uiState.isSessionPaid && !bookedByMe) {
            viewModel.openTenantPaymentGate()
        } else {
            dialPhone(context, room.ownerPhone) {
                viewModel.emitSnackbar(copy.noDialerSnackbar)
            }
        }
    }

    val openTicketsCount = uiState.supportTickets.count { it.status != "Resolved" }
    val notificationBadgeCount = openTicketsCount + if (!uiState.isSessionPaid) 1 else 0
    val ext = RoomMitraThemeDefaults.colors
    val navColors = NavigationBarItemDefaults.colors(
        selectedIconColor = ext.headerStart,
        selectedTextColor = ext.headerStart,
        indicatorColor = ext.headerStart.copy(alpha = 0.10f),
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
    val isHindi = uiState.language == AppLanguage.HINDI

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            RoomMitraHeader(
                selectedLanguage = uiState.language,
                notificationCount = notificationBadgeCount,
                onToggleLanguage = { showLanguageDialog = true },
                onNotificationsClick = { showNotificationsSheet = true },
                onHiddenAdminTrigger = viewModel::openAdminGate,
                onShareClick = { showShareSheet = true },
                isAdminUser = uiState.isAdminUser
            )
        },
        bottomBar = {
            if (uiState.isLoggedIn) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = ext.subtleBorder, thickness = 1.dp)
                    NavigationBar(
                        containerColor = Color.White,
                        tonalElevation = 0.dp,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        NavigationBarItem(
                            selected = uiState.subScreen == SubScreen.NONE && uiState.activeTab == BottomTab.HOME,
                            onClick = { viewModel.selectTab(BottomTab.HOME) },
                            colors = navColors,
                            icon = {
                                Icon(
                                    if (uiState.subScreen == SubScreen.NONE && uiState.activeTab == BottomTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                                    contentDescription = v2.navHome
                                )
                            },
                            label = {
                                Text(
                                    v2.navHome,
                                    maxLines = 1,
                                    fontSize = 11.sp,
                                    fontWeight = if (uiState.subScreen == SubScreen.NONE && uiState.activeTab == BottomTab.HOME) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier.testTag("nav_home")
                        )
                        val isLockedOwner = !uiState.isAdminUser && uiState.lockedRole == ProfileRole.OWNER
                        if (isLockedOwner) {
                            val studioHighlighted = uiState.subScreen == SubScreen.OWNER_STUDIO
                            NavigationBarItem(
                                selected = studioHighlighted,
                                onClick = viewModel::openOwnerStudio,
                                colors = navColors,
                                icon = {
                                    Icon(
                                        Icons.Rounded.HomeWork,
                                        contentDescription = "Owner Studio"
                                    )
                                },
                                label = {
                                    Text(
                                        if (isHindi) "मेरे रूम" else "My Rooms",
                                        maxLines = 1,
                                        fontSize = 11.sp,
                                        fontWeight = if (studioHighlighted) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                modifier = Modifier.testTag("nav_owner_studio")
                            )
                        } else {
                            NavigationBarItem(
                                selected = uiState.subScreen == SubScreen.NONE && uiState.activeTab == BottomTab.SEARCH,
                                onClick = {
                                    if (uiState.lockedRole == null && !uiState.isAdminUser) {
                                        viewModel.requestEnterRole(ProfileRole.TENANT)
                                    } else {
                                        viewModel.selectTab(BottomTab.SEARCH)
                                        if (!uiState.locationPermissionGranted) requestGps()
                                    }
                                },
                                colors = navColors,
                                icon = {
                                    Icon(
                                        if (uiState.subScreen == SubScreen.NONE && uiState.activeTab == BottomTab.SEARCH) Icons.Rounded.Search else Icons.Outlined.Search,
                                        contentDescription = v2.navSearch
                                    )
                                },
                                label = {
                                    Text(
                                        v2.navSearch,
                                        maxLines = 1,
                                        fontSize = 11.sp,
                                        fontWeight = if (uiState.subScreen == SubScreen.NONE && uiState.activeTab == BottomTab.SEARCH) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                modifier = Modifier.testTag("nav_search")
                            )
                            NavigationBarItem(
                                selected = uiState.subScreen == SubScreen.NONE && uiState.activeTab == BottomTab.FAVORITES,
                                onClick = { viewModel.selectTab(BottomTab.FAVORITES) },
                                colors = navColors,
                                icon = {
                                    Icon(
                                        if (uiState.subScreen == SubScreen.NONE && uiState.activeTab == BottomTab.FAVORITES) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = v2.navFavorites
                                    )
                                },
                                label = {
                                    Text(
                                        v2.navFavorites,
                                        maxLines = 1,
                                        fontSize = 11.sp,
                                        fontWeight = if (uiState.subScreen == SubScreen.NONE && uiState.activeTab == BottomTab.FAVORITES) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                modifier = Modifier.testTag("nav_favorites")
                            )
                        }
                        NavigationBarItem(
                            selected = uiState.subScreen == SubScreen.NONE && uiState.activeTab == BottomTab.MEMBERSHIP,
                            onClick = { viewModel.selectTab(BottomTab.MEMBERSHIP) },
                            colors = navColors,
                            icon = {
                                Icon(
                                    if (uiState.subScreen == SubScreen.NONE && uiState.activeTab == BottomTab.MEMBERSHIP) Icons.Rounded.WorkspacePremium else Icons.Outlined.WorkspacePremium,
                                    contentDescription = v2.navMembership
                                )
                            },
                            label = {
                                Text(
                                    v2.navMembership,
                                    maxLines = 1,
                                    fontSize = 11.sp,
                                    fontWeight = if (uiState.subScreen == SubScreen.NONE && uiState.activeTab == BottomTab.MEMBERSHIP) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier.testTag("nav_membership")
                        )
                        val profileHighlighted = (uiState.subScreen == SubScreen.NONE && uiState.activeTab == BottomTab.PROFILE) ||
                            uiState.subScreen == SubScreen.ADMIN_PANEL
                        NavigationBarItem(
                            selected = profileHighlighted,
                            onClick = { viewModel.selectTab(BottomTab.PROFILE) },
                            colors = navColors,
                            icon = {
                                val icon = when {
                                    uiState.subScreen == SubScreen.ADMIN_PANEL -> Icons.Rounded.Settings
                                    profileHighlighted -> Icons.Rounded.Person
                                    else -> Icons.Outlined.Person
                                }
                                Icon(icon, contentDescription = v2.navProfile)
                            },
                            label = {
                                Text(
                                    v2.navProfile,
                                    maxLines = 1,
                                    fontSize = 11.sp,
                                    fontWeight = if (profileHighlighted) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier.testTag("nav_profile")
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWideScreen = maxWidth >= 700.dp
            val containerMaxWidth = if (isWideScreen) 960.dp else 640.dp

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (!uiState.isLoggedIn && uiState.subScreen != SubScreen.HELP_SUPPORT) {
                LoginScreenContent(
                    loginState = uiState.loginState,
                    copy = copy,
                    onPhoneChange = viewModel::updatePhoneInput,
                    onOtpChange = viewModel::updateOtpInput,
                    onSendOtp = viewModel::sendOtp,
                    onVerifyAndLogin = viewModel::verifyAndLogin,
                    onChangeNumber = viewModel::resetOtpStep,
                    onGoogleAuthSuccess = viewModel::onFirebaseGoogleSignInSuccess,
                    onGoogleAuthError = { msg -> viewModel.emitSnackbar(msg) }
                )
            } else {
                when {
                        uiState.subScreen == SubScreen.ADMIN_PANEL &&
                            uiState.isAdminUser &&
                            uiState.adminState.authStep == AdminAuthStep.UNLOCKED -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AdminControlScreen(
                                    adminState = uiState.adminState,
                                    features = uiState.dynamicFeatures,
                                    listings = uiState.allListings,
                                    tickets = uiState.supportTickets,
                                    paymentCopy = payCopy,
                                    onBack = viewModel::closeAdminPanel,
                                    onPickQrImage = { uri -> viewModel.saveAdminQrFromUri(context, uri) },
                                    onRemoveQrImage = viewModel::removeAdminQr,
                                    onSaveUpiAndFee = viewModel::saveAdminUpiAndFee,
                                    onToggleFeature = viewModel::toggleDynamicFeature,
                                    onAddFeature = viewModel::addDynamicFeature,
                                    onDeleteFeature = viewModel::deleteDynamicFeature,
                                    onUpdateSecurity = viewModel::updateSecuritySettings,
                                    onSaveSecuritySettings = viewModel::saveSecuritySettingsWithFeedback,
                                    onModerateListing = viewModel::moderateListing,
                                    onDeleteRoom = { id ->
                                        uiState.allListings.firstOrNull { it.id == id }
                                            ?.let { viewModel.requestDeleteListing(it) }
                                    },
                                    onReplyTicket = viewModel::replyToSupportTicket,
                                    onOpenSupportChat = { viewModel.openHelpSupport(0) },
                                    onCallSupport = {
                                        dialPhone(context, uiState.adminState.security.supportPhone) {
                                            viewModel.emitSnackbar(copy.noDialerSnackbar)
                                        }
                                    },
                                    ownerProfile = uiState.ownerProfile,
                                    tenantProfile = uiState.tenantProfile,
                                    appointments = uiState.appointments,
                                    paymentTransactions = uiState.paymentTransactions,
                                    securityAlerts = uiState.securityAlerts,
                                    appUsers = uiState.appUsers,
                                    onToggleShieldActive = viewModel::toggleSecurityShieldActive,
                                    onToggleEmergencyLockdown = viewModel::toggleEmergencyLockdown,
                                    onToggleAntiScreenshot = viewModel::toggleAntiScreenshot,
                                    onBlockPhone = viewModel::blockSuspiciousPhone,
                                    onUnblockPhone = viewModel::unblockPhone,
                                    onSendChangeMobileOtp = viewModel::sendChangeAdminMobileOtp,
                                    onClearChangeMobileState = viewModel::clearChangeAdminMobileState,
                                    onChangeAdminMobile = viewModel::changeAdminMobileNumber,
                                    onApprovePayment = viewModel::approvePaymentTransaction,
                                    onRejectPayment = { tx -> viewModel.rejectPaymentTransaction(tx) },
                                    onRejectPaymentWithReason = { tx, reason -> viewModel.rejectPaymentTransaction(tx, reason) },
                                    chatMessageCounts = uiState.allChatMessageCounts,
                                    onDeleteChatForRoom = viewModel::deleteChatForRoom,
                                    onDeleteAllChats = viewModel::deleteAllChats,
                                    onDeleteAppointment = viewModel::deleteAppointment,
                                    onOpenOwnerStudio = viewModel::openOwnerStudio,
                                    importantNotice = uiState.importantNotice,
                                    onSaveImportantNotice = viewModel::saveImportantNotice,
                                    onClearImportantNotice = viewModel::clearImportantNotice
                                )
                            }
                        }

                        uiState.subScreen == SubScreen.HELP_SUPPORT -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                HelpSupportScreen(
                                    supportState = uiState.supportState,
                                    tickets = uiState.supportTickets,
                                    supportPhone = uiState.adminState.security.supportPhone,
                                    v2 = v2,
                                    onBack = viewModel::closeSubScreen,
                                    onTabChange = viewModel::setSupportTab,
                                    onCallSupport = {
                                        dialPhone(context, uiState.adminState.security.supportPhone) {
                                            viewModel.emitSnackbar(copy.noDialerSnackbar)
                                        }
                                    },
                                    onChatInputChange = viewModel::updateSupportChatInput,
                                    onSendChat = viewModel::sendSupportChatMessage,
                                    onUpdateReport = viewModel::updateReportFields,
                                    onSubmitReport = viewModel::submitSupportTicket
                                )
                            }
                        }

                        uiState.subScreen == SubScreen.OWNER_PROFILE || uiState.subScreen == SubScreen.TENANT_PROFILE -> {
                            val activeRole = if (uiState.subScreen == SubScreen.OWNER_PROFILE) ProfileRole.OWNER else ProfileRole.TENANT
                            val activeProfile = if (activeRole == ProfileRole.OWNER) uiState.ownerProfile else uiState.tenantProfile
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                RoleProfileScreen(
                                    role = activeRole,
                                    profile = activeProfile,
                                    isHindi = isHindi,
                                    onBack = viewModel::closeSubScreen,
                                    onSwitchRole = { targetRole ->
                                        viewModel.openRoleProfile(targetRole, SubScreen.NONE)
                                    },
                                    onPickGalleryPhoto = {
                                        pendingPhotoRole = activeRole
                                        profilePhotoGalleryPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    onTakeCameraPhoto = {
                                        pendingPhotoRole = activeRole
                                        runCatching {
                                            profilePhotoCameraLauncher.launch(null)
                                        }.onFailure {
                                            viewModel.emitSnackbar(
                                                if (isHindi) "कैमरा उपलब्ध नहीं है, कृपया गैलरी से फोटो चुनें।"
                                                else "Camera unavailable, please pick a photo from gallery."
                                            )
                                        }
                                    },
                                    onRemovePhoto = { viewModel.removeRoleProfilePhoto(activeRole) },
                                    onSaveProfile = { updated -> viewModel.saveRoleProfile(activeRole, updated) },
                                    selectedLanguage = uiState.language,
                                    lockedRole = uiState.lockedRole,
                                    isAdminUser = uiState.isAdminUser
                                )
                            }
                        }

                        uiState.subScreen == SubScreen.OWNER_STUDIO -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 680.dp)
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = viewModel::closeSubScreen,
                                        modifier = Modifier.testTag("owner_back_button")
                                    ) {
                                        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(copy.ownerDashboardTitle, fontWeight = FontWeight.Bold)
                                    }
                                }
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                                ) {
                                    item {
                                        OwnerPostFormSection(
                                            form = uiState.postForm,
                                            currentLocation = uiState.currentLocation,
                                            unlockFeeInr = uiState.adminState.security.unlockFeeInr,
                                            isSessionPaid = uiState.isSessionPaid,
                                            aiPhotoVerifyEnabled = uiState.adminState.security.aiPhotoVerifyEnabled,
                                            ownerListings = uiState.ownerListings,
                                            ownerProfile = uiState.ownerProfile,
                                            copy = copy,
                                            v2 = v2,
                                            paymentCopy = payCopy,
                                            selectedLanguage = uiState.language,
                                            onUpdateForm = viewModel::updateForm,
                                            onOpenOwnerProfile = {
                                                viewModel.openRoleProfile(ProfileRole.OWNER, returnTo = SubScreen.OWNER_STUDIO)
                                            },
                                            onRequestGps = requestGps,
                                            onPickPhotos = {
                                                ownerPhotosPicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            onRemovePhoto = viewModel::removeOwnerPhoto,
                                            onPickVideoFromGallery = {
                                                ownerVideoGalleryPicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                                )
                                            },
                                            onRecordVideo = {
                                                val intent = Intent(MediaStore.ACTION_VIDEO_CAPTURE).apply {
                                                    putExtra(MediaStore.EXTRA_DURATION_LIMIT, 20)
                                                    putExtra(MediaStore.EXTRA_VIDEO_QUALITY, 1)
                                                }
                                                runCatching {
                                                    ownerVideoCameraLauncher.launch(intent)
                                                }.onFailure {
                                                    viewModel.emitSnackbar(
                                                        if (isHindi) "कैमरा उपलब्ध नहीं है, कृपया गैलरी से वीडियो चुनें।"
                                                        else "Camera unavailable, please pick a video from gallery."
                                                    )
                                                }
                                            },
                                            onRemoveVideo = viewModel::removeOwnerVideo,
                                            onVerifyPhotosAi = viewModel::verifySelectedPhotosWithAi,
                                            onToggleFacility = viewModel::toggleFacility,
                                            onAddCustomFacility = viewModel::addCustomFacility,
                                            onPublish = viewModel::publishListing,
                                            onViewLiveListings = { viewModel.selectTab(BottomTab.SEARCH) },
                                            onRequestDelete = viewModel::requestDeleteListing,
                                            onOpenRoom = viewModel::openRoomDetail,
                                            modifier = Modifier.widthIn(max = 680.dp),
                                            appointments = uiState.appointments,
                                            onCallTenant = { tenantPhone ->
                                                dialPhone(context, tenantPhone) {
                                                    viewModel.emitSnackbar(copy.noDialerSnackbar)
                                                }
                                            },
                                            onToggleRoomBooked = viewModel::toggleRoomBookedStatus,
                                            onDeleteAppointment = viewModel::deleteAppointment
                                        )
                                    }
                                    item { Spacer(modifier = Modifier.height(20.dp)) }
                                }
                            }
                        }

                        uiState.activeTab == BottomTab.HOME -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                RoleSelectionDashboard(
                                    phoneNumber = uiState.loggedInPhone.orEmpty().ifBlank { uiState.loggedInEmail.orEmpty() },
                                    language = uiState.language,
                                    totalLiveRooms = uiState.allListings.count { it.moderationStatus != "blocked" },
                                    myListingsCount = uiState.ownerListings.size,
                                    isSessionPaid = uiState.isSessionPaid,
                                    sadasyataEnabled = uiState.sadasyataEnabled,
                                    aiFraudEnabled = uiState.adminState.security.aiFraudEnabled,
                                    locationLabel = uiState.currentLocation.label,
                                    onSelectOwner = {
                                        viewModel.requestEnterRole(ProfileRole.OWNER)
                                    },
                                    onSelectTenant = {
                                        viewModel.requestEnterRole(ProfileRole.TENANT)
                                        if (!uiState.locationPermissionGranted && uiState.lockedRole == ProfileRole.TENANT) {
                                            requestGps()
                                        }
                                    },
                                    onOpenMembership = { viewModel.selectTab(BottomTab.MEMBERSHIP) },
                                    onOpenSupport = { viewModel.openHelpSupport(0) },
                                    onLogout = viewModel::logout,
                                    lockedRole = uiState.lockedRole,
                                    isAdminUser = uiState.isAdminUser
                                )
                            }
                        }

                        uiState.activeTab == BottomTab.SEARCH && (uiState.isAdminUser || uiState.lockedRole != ProfileRole.OWNER) -> {
                            SearchTabContent(
                                rooms = uiState.filteredListings,
                                distancesKm = uiState.roomDistancesKm,
                                currentLocation = uiState.currentLocation,
                                unlockFeeInr = uiState.adminState.security.unlockFeeInr,
                                radiusKm = uiState.adminState.security.radiusKm,
                                radiusModuleEnabled = uiState.radiusFilterModuleEnabled,
                                chatCallEnabled = uiState.chatCallModuleEnabled,
                                isSessionPaid = uiState.isSessionPaid,
                                bookedRoomIds = uiState.bookedRoomIds,
                                adminQrPath = uiState.adminState.qrImagePath,
                                filters = uiState.filters,
                                messageCounts = uiState.userMessageCounts,
                                copy = copy,
                                v2 = v2,
                                paymentCopy = payCopy,
                                isWideScreen = isWideScreen,
                                maxWidthDp = containerMaxWidth,
                                onRequestGps = requestGps,
                                onQueryChange = viewModel::updateSearchQuery,
                                onStateSelected = viewModel::selectState,
                                onRoomTypeSelected = viewModel::selectRoomType,
                                onToggleRadiusFilter = viewModel::toggleRadiusFilter,
                                onReset = viewModel::resetFilters,
                                onCardClick = viewModel::openRoomDetail,
                                onToggleSave = viewModel::toggleSaved,
                                onUnlockClick = { viewModel.openTenantPaymentGate() },
                                onChatClick = viewModel::openChat,
                                onCallClick = safeCallOwner,
                                onBookClick = viewModel::bookRoom,
                                onReportClick = { room -> viewModel.openHelpSupport(2, room.title) },
                                tenantProfile = uiState.tenantProfile,
                                onOpenTenantProfile = {
                                    viewModel.openRoleProfile(ProfileRole.TENANT, returnTo = SubScreen.NONE)
                                },
                                appointments = uiState.appointments,
                                onCallOwnerPhone = { ownerPhone ->
                                    dialPhone(context, ownerPhone) {
                                        viewModel.emitSnackbar(copy.noDialerSnackbar)
                                    }
                                },
                                isBookedByMe = viewModel::isRoomBookedByCurrentUser,
                                onOpenOwnerStudio = {
                                    viewModel.requestEnterRole(ProfileRole.OWNER)
                                },
                                onDeleteAppointment = viewModel::deleteAppointment,
                                showPostRoomCta = uiState.isAdminUser || uiState.lockedRole != ProfileRole.TENANT
                            )
                        }

                        uiState.activeTab == BottomTab.FAVORITES && (uiState.isAdminUser || uiState.lockedRole != ProfileRole.OWNER) -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (uiState.favoriteListings.isEmpty()) {
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .widthIn(max = 560.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(28.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.FavoriteBorder,
                                                    contentDescription = v2.favoritesEmptyTitle,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(44.dp)
                                                )
                                                Text(v2.favoritesEmptyTitle, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                                                Text(v2.favoritesEmptySubtitle, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                                                Button(onClick = { viewModel.selectTab(BottomTab.SEARCH) }) {
                                                    Text(v2.searchRoomsButton)
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    items(uiState.favoriteListings, key = { it.id }) { room ->
                                        val bookedByMe = viewModel.isRoomBookedByCurrentUser(room)
                                        RoomCard(
                                            room = room,
                                            distanceKm = uiState.roomDistancesKm[room.id],
                                            unlockFeeInr = uiState.adminState.security.unlockFeeInr,
                                            isSessionPaid = uiState.isSessionPaid,
                                            isBooked = room.isBooked || room.id in uiState.bookedRoomIds,
                                            chatCallEnabled = uiState.chatCallModuleEnabled,
                                            userMessageCount = uiState.userMessageCounts[room.id] ?: 0,
                                            copy = copy,
                                            v2 = v2,
                                            paymentCopy = payCopy,
                                            onCardClick = { viewModel.openRoomDetail(room) },
                                            onToggleSave = { viewModel.toggleSaved(room) },
                                            onUnlockClick = { viewModel.openTenantPaymentGate() },
                                            onChatClick = { viewModel.openChat(room) },
                                            onCallClick = { safeCallOwner(room) },
                                            onBookClick = { viewModel.bookRoom(room) },
                                            onReportClick = { viewModel.openHelpSupport(2, room.title) },
                                            modifier = Modifier.widthIn(max = containerMaxWidth),
                                            isBookedByMe = bookedByMe,
                                            isBookedByOther = room.isBooked && !bookedByMe
                                        )
                                    }
                                }
                            }
                        }

                        uiState.activeTab == BottomTab.MEMBERSHIP -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                MembershipPlansTab(
                                    plans = uiState.dynamicFeatures.filter { it.category == "membership" },
                                    language = uiState.language,
                                    isSessionPaid = uiState.isSessionPaid,
                                    v2 = v2,
                                    onSelectPlan = { plan ->
                                        viewModel.openTenantPaymentGate(
                                            planTitle = if (uiState.language.code == "hi") plan.titleHi else plan.titleEn,
                                            feeOverride = plan.priceInr
                                        )
                                    }
                                )
                            }
                        }

                        else -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ProfileTab(
                                    phoneNumber = uiState.loggedInPhone.orEmpty().ifBlank { uiState.loggedInEmail.orEmpty() },
                                    isSessionPaid = uiState.isSessionPaid,
                                    aiFraudEnabled = uiState.adminState.security.aiFraudEnabled,
                                    tickets = uiState.supportTickets,
                                    ownerProfile = uiState.ownerProfile,
                                    tenantProfile = uiState.tenantProfile,
                                    v2 = v2,
                                    onOpenRoleProfile = { role ->
                                        viewModel.openRoleProfile(role, returnTo = SubScreen.NONE)
                                    },
                                    onOpenSupport = { tab -> viewModel.openHelpSupport(tab) },
                                    onOpenUnlockGate = { viewModel.openTenantPaymentGate() },
                                    onLogout = viewModel::logout,
                                    onHiddenAdminTrigger = viewModel::openAdminGate,
                                    onShareApp = { showShareSheet = true },
                                    isAdminUser = uiState.isAdminUser,
                                    lockedRole = uiState.lockedRole,
                                    selectedLanguage = uiState.language,
                                    onOpenLanguagePicker = { showLanguageDialog = true }
                                )
                            }
                        }
                }
            }
        }
    }

    // Strictly Hidden Multi-Layer Admin Security Gate (authorized Admin session ONLY)
    if (uiState.isAdminUser && uiState.adminState.showGateDialog) {
        AdminMultiLayerGateDialog(
            adminState = uiState.adminState,
            v2 = v2,
            cancelLabel = copy.cancelButton,
            onInputsChange = viewModel::updateAdminGateInputs,
            onSendOtp = viewModel::sendAdminOtp,
            onVerifyOtp = viewModel::verifyAdminOtpStep,
            onVerifyPin = viewModel::verifyAdminPinStep,
            onVerify2fa = viewModel::verifyAdmin2faStep,
            onDeviceCredentialVerified = viewModel::unlockAdminPanel,
            onDismiss = viewModel::dismissAdminGate
        )
    }

    // Live Notifications Bottom Sheet
    if (showNotificationsSheet) {
        NotificationsSheet(
            aiFraudEnabled = uiState.adminState.security.aiFraudEnabled,
            isSessionPaid = uiState.isSessionPaid,
            unlockFeeInr = uiState.adminState.security.unlockFeeInr,
            liveRoomsCount = uiState.allListings.count { it.moderationStatus != "blocked" },
            openTicketsCount = openTicketsCount,
            isHindi = isHindi,
            onUnlockClick = {
                showNotificationsSheet = false
                viewModel.openTenantPaymentGate()
            },
            onOpenSupport = {
                showNotificationsSheet = false
                viewModel.openHelpSupport(0)
            },
            onDismiss = { showNotificationsSheet = false }
        )
    }

    // Share Mitra App Sheet (WhatsApp, Facebook, Instagram, Copy Link & More)
    if (showShareSheet) {
        ShareAppSheet(
            isHindi = isHindi,
            onFeedback = { msg -> viewModel.emitSnackbar(msg) },
            onDismiss = { showShareSheet = false }
        )
    }

    // 10-Language Indian State Language Picker Dialog
    if (showLanguageDialog) {
        LanguagePickerDialog(
            selectedLanguage = uiState.language,
            onSelectLanguage = { lang ->
                viewModel.selectLanguage(lang)
                viewModel.emitSnackbar("${lang.menuLabel} selected")
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    // One-Time UPI QR Payment Gate
    if (uiState.paymentGate.isVisible) {
        PaymentGateSheet(
            isOwnerFlow = uiState.paymentGate.pendingAction == PendingPaymentAction.PUBLISH_ROOM,
            feeInr = uiState.effectiveUnlockFee,
            planTitle = uiState.paymentGate.planTitle,
            adminUpiId = uiState.adminState.upiId,
            adminQrPath = uiState.adminState.qrImagePath,
            utrInput = uiState.paymentGate.utrInput,
            errorMessage = uiState.paymentGate.errorMessage,
            paymentCopy = payCopy,
            onUtrChange = viewModel::updatePaymentUtr,
            onVerifyAndUnlock = viewModel::verifyPaymentAndProceed,
            onUpiCopied = { viewModel.emitSnackbar(payCopy.upiCopiedSnackbar) },
            onDismiss = viewModel::dismissPaymentGate,
            proofImagePath = uiState.paymentGate.proofImagePath,
            isVerifying = uiState.paymentGate.isVerifying,
            onPickProofScreenshot = { uri -> viewModel.attachPaymentProofFromUri(context, uri) },
            onRemoveProofScreenshot = viewModel::removePaymentProof
        )
    }

    // Verification Pending / Rejected Screen (access locked until Admin approves)
    if (uiState.paymentPending.isVisible) {
        PaymentPendingScreenDialog(
            status = uiState.paymentPending.status,
            transaction = uiState.paymentPending.transaction,
            rejectionReason = uiState.paymentPending.rejectionReason,
            isRefreshing = uiState.paymentPending.isRefreshing,
            onRefreshStatus = viewModel::refreshPaymentApprovalStatus,
            onResubmitProof = viewModel::resubmitRejectedPayment,
            onCloseLockedBrowse = viewModel::dismissPaymentPendingScreen
        )
    }

    // Priority #1 on login: Admin Important Notice popup shown FIRST to all users
    if (uiState.isLoggedIn && uiState.showImportantNoticeDialog && uiState.importantNotice.hasDisplayableMessage) {
        ImportantNoticeDialog(
            notice = uiState.importantNotice,
            onDismiss = viewModel::dismissImportantNoticeDialog
        )
    } else if (uiState.isLoggedIn && uiState.showCustomerOnboarding) {
        // Mandatory post-login Customer Profile Notification (Mobile + Full Address/Pata required)
        val prefillName = uiState.tenantProfile.fullName.ifBlank { uiState.ownerProfile.fullName }
        val prefillAddress = uiState.tenantProfile.cityAddress.ifBlank { uiState.ownerProfile.cityAddress }
        CustomerOnboardingDialog(
            initialPhone = uiState.loggedInPhone.orEmpty(),
            initialName = prefillName,
            initialAddress = prefillAddress,
            onComplete = viewModel::completeCustomerOnboarding
        )
    }

    // Mandatory Profile-First Notification when clicking Room Owner or Tenant before completing profile
    uiState.pendingRoleProfilePrompt?.let { promptRole ->
        val isOwnerPrompt = promptRole == ProfileRole.OWNER
        val accent = if (isOwnerPrompt) ext.headerStart else ext.headerEnd
        AlertDialog(
            onDismissRequest = viewModel::dismissRoleProfilePrompt,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = "Complete profile notification",
                    tint = accent,
                    modifier = Modifier.size(30.dp)
                )
            },
            title = {
                Text(
                    text = if (isOwnerPrompt) "रूम ओनर प्रोफाइल पूरी करें"
                    else "किरायेदार प्रोफाइल पूरी करें",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = if (isOwnerPrompt) {
                        "रूम ओनर हैं तो कृपया अपनी पूरी प्रोफाइल (नाम, मोबाइल नंबर, पूरा पता और अपनी असली फोटो) पहले कंप्लीट करें, उसके बाद इस ऑप्शन का चयन करें।\n\nध्यान दें: प्रोफाइल पूरी होते ही आपका डैशबोर्ड केवल रूम ओनर में ही दिखेगा।"
                    } else {
                        "किरायेदार हैं तो कृपया अपनी पूरी प्रोफाइल (नाम, मोबाइल नंबर, पूरा पता और अपनी असली फोटो) पहले कंप्लीट करें, उसके बाद ही किरायेदार ऑप्शन में प्रवेश मिलेगा।\n\nध्यान दें: प्रोफाइल पूरी होते ही आपका खाता केवल किरायेदार मोड में लॉक रहेगा।"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::proceedToRoleProfileFromPrompt,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                        .testTag("role_prompt_complete_profile_button")
                ) {
                    Text("प्रोफाइल पूरी करें • Complete Profile", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::dismissRoleProfilePrompt,
                    modifier = Modifier.testTag("role_prompt_later_button")
                ) {
                    Text("बाद में • Later")
                }
            }
        )
    }

    // Room Detail Sheet
    uiState.selectedDetailRoom?.let { detailRoom ->
        val bookedByMe = viewModel.isRoomBookedByCurrentUser(detailRoom)
        RoomDetailSheet(
            room = detailRoom,
            distanceKm = uiState.roomDistancesKm[detailRoom.id],
            unlockFeeInr = uiState.adminState.security.unlockFeeInr,
            isSessionPaid = uiState.isSessionPaid,
            isBooked = detailRoom.isBooked || detailRoom.id in uiState.bookedRoomIds,
            copy = copy,
            v2 = v2,
            paymentCopy = payCopy,
            onToggleSave = { viewModel.toggleSaved(detailRoom) },
            onUnlockClick = { viewModel.openTenantPaymentGate() },
            onChatClick = { viewModel.openChat(detailRoom) },
            onCallClick = { safeCallOwner(detailRoom) },
            onBookClick = { viewModel.bookRoom(detailRoom) },
            onReportClick = { viewModel.openHelpSupport(2, detailRoom.title) },
            onDismiss = viewModel::closeRoomDetail,
            isBookedByMe = bookedByMe,
            chatCallEnabled = uiState.chatCallModuleEnabled
        )
    }

    // Direct Owner-Tenant Chat Sheet (strictly blocked unless Admin enables Live Chat & Call)
    uiState.activeChatRoom?.takeIf { uiState.isSessionPaid && uiState.chatCallModuleEnabled }?.let { chatRoom ->
        MitraChatSheet(
            room = chatRoom,
            messages = chatMessages,
            inputText = uiState.chatInputText,
            copy = copy,
            onInputChange = viewModel::updateChatInput,
            onSendMessage = viewModel::sendChatMessage,
            onCallClick = { safeCallOwner(chatRoom) },
            onSmsClick = {
                sendSms(
                    context = context,
                    phone = chatRoom.ownerPhone,
                    message = "Hi ${chatRoom.ownerName}, I'm interested in your Mitra listing: ${chatRoom.title}."
                ) { viewModel.emitSnackbar(copy.noDialerSnackbar) }
            },
            onDismiss = viewModel::closeChat
        )
    }

    // Booking Confirmed Dialog
    uiState.bookingConfirmedRoom?.let { bookedRoom ->
        val ext = RoomMitraThemeDefaults.colors
        AlertDialog(
            onDismissRequest = viewModel::dismissBookingConfirmation,
            icon = { Icon(imageVector = Icons.Rounded.BookmarkAdded, contentDescription = null, tint = ext.callButtonBg, modifier = Modifier.size(32.dp)) },
            title = { Text(payCopy.bookingConfirmedTitle, textAlign = TextAlign.Center) },
            text = {
                val safeOwnerMaskedDoc = bookedRoom.ownerMaskedDoc.ifBlank {
                    maskDocumentNumber(bookedRoom.ownerIdType, "")
                }
                Text(
                    text = "${bookedRoom.title}\n" +
                        "${copy.ownerPrefix}: ${bookedRoom.ownerName}\n" +
                        "Owner ID: $safeOwnerMaskedDoc\n" +
                        "Mobile: ${bookedRoom.ownerPhone}\n" +
                        "Address: ${bookedRoom.landmark}, ${bookedRoom.locality}, ${bookedRoom.city}\n\n" +
                        "🔒 Privacy: Only name & masked document are shared with the other party.\n" +
                        "${payCopy.bookingConfirmedBody}",
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissBookingConfirmation()
                        safeCallOwner(bookedRoom)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ext.callButtonBg)
                ) { Text(copy.callButton) }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissBookingConfirmation) { Text(payCopy.okButton) }
            }
        )
    }

    // Delete Listing Confirmation Dialog
    uiState.pendingDeleteRoom?.let { pendingRoom ->
        val ext = RoomMitraThemeDefaults.colors
        AlertDialog(
            onDismissRequest = viewModel::cancelDeleteListing,
            title = { Text(copy.deleteDialogTitle) },
            text = { Text("${pendingRoom.title}\n\n${copy.deleteDialogBody}") },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmDeleteListing,
                    colors = ButtonDefaults.buttonColors(containerColor = ext.dangerText),
                    modifier = Modifier.testTag("confirm_delete_listing")
                ) { Text(copy.deleteButton) }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelDeleteListing) { Text(copy.cancelButton) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificationsSheet(
    aiFraudEnabled: Boolean,
    isSessionPaid: Boolean,
    unlockFeeInr: Int,
    liveRoomsCount: Int,
    openTicketsCount: Int,
    isHindi: Boolean,
    onUnlockClick: () -> Unit,
    onOpenSupport: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = RoomMitraThemeDefaults.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = ext.headerStart
                )
                Text(
                    text = if (isHindi) "सूचनाएं और अलर्ट" else "Notifications & Alerts",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = if (aiFraudEnabled) ext.callButtonBg else ext.textMuted
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (aiFraudEnabled) "AI Fraud Shield Active • AI सुरक्षा चालू" else "AI Fraud Shield Paused",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "$liveRoomsCount verified rooms available nearby",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = if (isSessionPaid) ext.callButtonBg else ext.goldBannerEnd
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSessionPaid) "Session Unlocked • सभी संपर्क अनलॉक" else "Unlock Contacts • ₹$unlockFeeInr One-Time",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (isSessionPaid) "Call & chat with owners anytime this session." else "Pay once per session to call, chat & publish rooms.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!isSessionPaid) {
                        TextButton(onClick = onUnlockClick) {
                            Text("Pay ₹$unlockFeeInr", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Surface(
                onClick = onOpenSupport,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SupportAgent,
                        contentDescription = null,
                        tint = ext.headerEnd
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "24x7 Mitra Help & Support",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (openTicketsCount > 0) "$openTicketsCount open support ticket(s)" else "Instant AI chat & fraud reporting",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun dialPhone(context: Context, phone: String, onUnavailable: () -> Unit) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
    runCatching { context.startActivity(intent) }.onFailure { onUnavailable() }
}

private fun sendSms(context: Context, phone: String, message: String, onUnavailable: () -> Unit) {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$phone")).apply {
        putExtra("sms_body", message)
    }
    runCatching { context.startActivity(intent) }.onFailure { onUnavailable() }
}
