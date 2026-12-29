package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ImportantNoticeData
import com.example.data.local.RoleProfileData
import com.example.data.local.SecuritySettings
import com.example.data.local.maskDocumentNumber
import com.example.data.model.AppUserEntity
import com.example.data.model.DynamicFeatureEntity
import com.example.data.model.PaymentCopy
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.RoomAppointmentEntity
import com.example.data.model.RoomListingEntity
import com.example.data.model.SecurityAlertEntity
import com.example.data.model.SupportTicketEntity
import com.example.data.model.formatRupees
import com.example.ui.state.AdminState
import com.example.ui.theme.RoomMitraThemeDefaults

private val AdminTeal = Color(0xFF008B8B)
private val AdminTealLightBg = Color(0xFFECF8F8)
private val AdminTealBorder = Color(0xFFB5E0E0)
private val AdminGoldBg = Color(0xFFFCF1D1)
private val AdminGoldBorder = Color(0xFFEBD28B)
private val AdminGoldText = Color(0xFF6B4F08)
private val AdminGreenPillBg = Color(0xFFD9F3E1)
private val AdminGreenPillText = Color(0xFF1A7A3A)

@Composable
fun AdminControlScreen(
    adminState: AdminState,
    features: List<DynamicFeatureEntity>,
    listings: List<RoomListingEntity>,
    tickets: List<SupportTicketEntity>,
    paymentCopy: PaymentCopy,
    onBack: () -> Unit,
    onPickQrImage: (Uri) -> Unit,
    onRemoveQrImage: () -> Unit,
    onSaveUpiAndFee: (upiId: String, feeText: String, supportPhone: String) -> Unit,
    onToggleFeature: (DynamicFeatureEntity, Boolean) -> Unit,
    onAddFeature: (String, String, String, String, Int) -> Unit,
    onDeleteFeature: (Long) -> Unit,
    onUpdateSecurity: ((SecuritySettings) -> SecuritySettings) -> Unit,
    onSaveSecuritySettings: ((SecuritySettings) -> SecuritySettings) -> Unit = onUpdateSecurity,
    onModerateListing: (Long, String) -> Unit,
    onDeleteRoom: (Long) -> Unit,
    onReplyTicket: (Long, String) -> Unit,
    onOpenSupportChat: () -> Unit,
    onCallSupport: () -> Unit,
    modifier: Modifier = Modifier,
    ownerProfile: RoleProfileData = RoleProfileData(),
    tenantProfile: RoleProfileData = RoleProfileData(),
    appointments: List<RoomAppointmentEntity> = emptyList(),
    paymentTransactions: List<PaymentTransactionEntity> = emptyList(),
    securityAlerts: List<SecurityAlertEntity> = emptyList(),
    appUsers: List<AppUserEntity> = emptyList(),
    onToggleShieldActive: (Boolean) -> Unit = {},
    onToggleEmergencyLockdown: (Boolean) -> Unit = {},
    onToggleAntiScreenshot: (Boolean) -> Unit = {},
    onBlockPhone: (String) -> Unit = {},
    onUnblockPhone: (String) -> Unit = {},
    onSendChangeMobileOtp: () -> Unit = {},
    onClearChangeMobileState: () -> Unit = {},
    onChangeAdminMobile: (newMobile: String, useOtp: Boolean, otpInput: String, pinInput: String) -> Boolean = { _, _, _, _ -> false },
    onApprovePayment: (PaymentTransactionEntity) -> Unit = {},
    onRejectPayment: (PaymentTransactionEntity) -> Unit = {},
    onRejectPaymentWithReason: (PaymentTransactionEntity, String) -> Unit = { tx, _ -> onRejectPayment(tx) },
    chatMessageCounts: Map<Long, Int> = emptyMap(),
    onDeleteChatForRoom: (Long) -> Unit = {},
    onDeleteAllChats: () -> Unit = {},
    onDeleteAppointment: (RoomAppointmentEntity) -> Unit = {},
    onOpenOwnerStudio: () -> Unit = {},
    importantNotice: ImportantNoticeData = ImportantNoticeData(),
    onSaveImportantNotice: (title: String, message: String, active: Boolean) -> Unit = { _, _, _ -> },
    onClearImportantNotice: () -> Unit = {}
) {
    val ext = RoomMitraThemeDefaults.colors
    var upiDraft by remember(adminState.upiId) { mutableStateOf(adminState.upiId) }
    var feeDraft by remember(adminState.security.unlockFeeInr) {
        mutableStateOf(adminState.security.unlockFeeInr.toString())
    }
    var phoneDraft by remember(adminState.security.supportPhone) {
        mutableStateOf(adminState.security.supportPhone)
    }
    var showBankDetails by remember { mutableStateOf(false) }

    var showAddFeatureForm by remember { mutableStateOf(false) }
    var featTitleEn by remember { mutableStateOf("") }
    var featTitleHi by remember { mutableStateOf("") }
    var featDesc by remember { mutableStateOf("") }
    var featCategory by remember { mutableStateOf("module") }
    var featPriceText by remember { mutableStateOf("49") }

    var showSecurityAdvanced by remember { mutableStateOf(false) }
    var showChangeMobileDialog by remember { mutableStateOf(false) }
    var pinDraft by remember(adminState.security.adminPin) { mutableStateOf(adminState.security.adminPin) }
    var twoFaDraft by remember(adminState.security.admin2faCode) { mutableStateOf(adminState.security.admin2faCode) }
    var radiusDraft by remember(adminState.security.radiusKm) { mutableStateOf(adminState.security.radiusKm.toString()) }
    var showModerationQueue by remember { mutableStateOf(false) }
    var showChatsModeration by remember { mutableStateOf(true) }
    var pendingDeleteAppt by remember { mutableStateOf<RoomAppointmentEntity?>(null) }
    var showConfirmDeleteAllChats by remember { mutableStateOf(false) }
    var showNoticePreview by remember { mutableStateOf(false) }
    var noticeTitleDraft by remember(importantNotice.title) { mutableStateOf(importantNotice.title) }
    var noticeMessageDraft by remember(importantNotice.message) { mutableStateOf(importantNotice.message) }
    var noticeActiveDraft by remember(importantNotice.active, importantNotice.message) {
        mutableStateOf(importantNotice.active || importantNotice.message.isBlank())
    }
    var showTicketsQueue by remember { mutableStateOf(tickets.any { it.status != "Resolved" }) }
    var showUserDetails by remember { mutableStateOf(true) }
    var selectedAdminTab by remember { mutableIntStateOf(0) } // 0 = Control Center, 1 = Payment Approvals
    val pendingPaymentCount = remember(paymentTransactions) {
        paymentTransactions.count { isPendingApprovalStatus(it.approvalStatus) }
    }

    val qrPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onPickQrImage(uri) }

    val tealSwitchColors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = AdminTeal,
        checkedBorderColor = AdminTeal,
        uncheckedThumbColor = Color.White,
        uncheckedTrackColor = Color(0xFFCBD5E1),
        uncheckedBorderColor = Color(0xFFCBD5E1)
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Breadcrumb + Back + Title matching Screenshot 4
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "App Admin • एडमिन पैनल > Control Center",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                TextButton(
                    onClick = onBack,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("close_admin_panel")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Exit Admin Panel",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Exit", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
            Text(
                text = "Admin Control Panel • एडमिन पैनल",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Golden Owner-Only Warning Pill
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = AdminGoldBg,
            border = BorderStroke(1.dp, AdminGoldBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = AdminGoldText,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Owner Access Only • 2FA & Biometric Protected • केवल ओनर के लिए",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = AdminGoldText
                )
            }
        }

        // Dedicated Admin Tab Switcher: Control Center vs. Payment Approvals (पेमेंट अप्रूवल)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = if (selectedAdminTab == 0) ext.headerStart else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { selectedAdminTab = 0 }
                        .testTag("admin_tab_overview")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(
                            text = "Control Center",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (selectedAdminTab == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = if (selectedAdminTab == 1) AdminTeal else Color.Transparent,
                    modifier = Modifier
                        .weight(1.2f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { selectedAdminTab = 1 }
                        .testTag("admin_tab_payment_approvals")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Payment Approvals",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selectedAdminTab == 1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "पेमेंट अप्रूवल",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 10.sp),
                                color = if (selectedAdminTab == 1) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        if (pendingPaymentCount > 0) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = CircleShape,
                                color = if (selectedAdminTab == 1) Color.White else Color(0xFFB4690E)
                            ) {
                                Text(
                                    text = pendingPaymentCount.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (selectedAdminTab == 1) AdminTeal else Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (selectedAdminTab == 1) {
            AdminPaymentApprovalsTab(
                transactions = paymentTransactions,
                onApproveAndUnlock = onApprovePayment,
                onRejectWithReason = onRejectPaymentWithReason
            )
            Spacer(modifier = Modifier.height(16.dp))
        } else {
        // Quick Admin Action: Add a Real Room directly
        Button(
            onClick = onOpenOwnerStudio,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AdminTeal,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(vertical = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("admin_add_real_room_button")
        ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Add Real Room • नया रियल रूम जोड़ें",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
            )
        }

        // Important Notice Editor Card • महत्वपूर्ण सूचना (broadcast to all users on login)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFFFFBEB),
            border = BorderStroke(1.5.dp, Color(0xFFF59E0B).copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_important_notice_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFEF3C7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Campaign,
                                contentDescription = "Important Notice",
                                tint = Color(0xFFB45309),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "महत्वपूर्ण सूचना • Important Notice",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF78350F)
                            )
                            Text(
                                text = if (importantNotice.hasDisplayableMessage) {
                                    "सक्रिय — लॉगिन होते ही सभी यूज़र्स को दिखेगी"
                                } else {
                                    "बंद है — अभी कोई सूचना लाइव नहीं है"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (importantNotice.hasDisplayableMessage) AdminGreenPillText else ext.textMuted
                            )
                        }
                    }
                    Switch(
                        checked = noticeActiveDraft,
                        onCheckedChange = { noticeActiveDraft = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFFD97706)
                        ),
                        modifier = Modifier.testTag("admin_notice_active_switch")
                    )
                }

                OutlinedTextField(
                    value = noticeTitleDraft,
                    onValueChange = { noticeTitleDraft = it.take(120) },
                    label = { Text("सूचना का शीर्षक / Notice Title") },
                    placeholder = { Text("महत्वपूर्ण सूचना") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notice_title_input")
                )

                OutlinedTextField(
                    value = noticeMessageDraft,
                    onValueChange = { noticeMessageDraft = it.take(1500) },
                    label = { Text("महत्वपूर्ण सूचना संदेश / Notice Message *") },
                    placeholder = { Text("यहाँ लिखें जो लॉगिन करते ही सभी किरायेदार व रूम मालिक को सबसे पहले दिखे...") },
                    minLines = 3,
                    maxLines = 6,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notice_message_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onSaveImportantNotice(
                                noticeTitleDraft.trim().ifBlank { "महत्वपूर्ण सूचना" },
                                noticeMessageDraft.trim(),
                                noticeActiveDraft && noticeMessageDraft.isNotBlank()
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB45309),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_notice_publish_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("सेव व भेजें • Publish", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { showNoticePreview = true },
                        enabled = noticeMessageDraft.isNotBlank(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFB45309).copy(alpha = 0.6f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("admin_notice_preview_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = "Preview notice",
                            tint = Color(0xFFB45309),
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("देखें", color = Color(0xFFB45309), fontWeight = FontWeight.Bold)
                    }
                }

                if (importantNotice.message.isNotBlank() || importantNotice.active) {
                    TextButton(
                        onClick = {
                            noticeTitleDraft = "महत्वपूर्ण सूचना"
                            noticeMessageDraft = ""
                            noticeActiveDraft = false
                            onClearImportantNotice()
                        },
                        modifier = Modifier
                            .align(Alignment.End)
                            .heightIn(min = 48.dp)
                            .testTag("admin_notice_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Clear notice",
                            tint = ext.dangerText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("सूचना हटाएं • Clear Notice", color = ext.dangerText, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // App Installs, Active Users, Total People, Room Owners & Tenants Overview (Admin-Only)
        AdminAppUsersOverviewSection(
            appUsers = appUsers,
            listings = listings,
            appointments = appointments,
            tickets = tickets
        )

        // Dedicated AI Security & Anti-Hacking Panel (Self-Protected, Read-Only Hindi Alerts, Emergency Lock)
        AdminAntiHackingPanel(
            security = adminState.security,
            alerts = securityAlerts,
            onToggleShieldActive = onToggleShieldActive,
            onToggleEmergencyLockdown = onToggleEmergencyLockdown,
            onToggleAntiScreenshot = onToggleAntiScreenshot,
            onBlockPhone = onBlockPhone,
            onUnblockPhone = onUnblockPhone
        )

        // Daily Payment Wallet (Today's Total, Breakdown, Pending Proofs Approval & Per-Day Ledger)
        AdminDailyPaymentWalletSection(
            transactions = paymentTransactions,
            onApprovePayment = onApprovePayment,
            onRejectPayment = { selectedAdminTab = 1 },
            onOpenApprovalsTab = { selectedAdminTab = 1 }
        )

        // All-India 36 States & UTs Insights (Booked Rooms + State-wise Complaints & Suggestions)
        AdminStateWiseDashboardSection(
            listings = listings,
            tickets = tickets,
            onReplyTicket = onReplyTicket
        )

        // 1. Bank UPI QR & Fee Setup • बैंक QR और फीस सेटअप
        Text(
            text = "1. Bank UPI QR & Fee Setup • बैंक QR और फीस सेटअप",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left QR Preview Box with small corner accent dots
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, ext.subtleBorder, RoundedCornerShape(12.dp))
                            .background(Color.White)
                    ) {
                        QrImagePreview(
                            qrFilePath = adminState.qrImagePath,
                            emptyText = "No QR",
                            modifier = Modifier.matchParentSize()
                        )
                        // Small subtle colorful UPI indicator dot at bottom-right
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.White.copy(alpha = 0.92f))
                                .padding(horizontal = 3.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF4285F4)))
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFEA4335)))
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF34A853)))
                        }
                    }

                    // Right Upload Button + Unlock Fee Input
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                qrPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, ext.headerStart),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("admin_upload_qr_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FileUpload,
                                contentDescription = null,
                                tint = ext.headerStart,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Upload / Change Bank QR • बैंक QR बदलें",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = ext.headerStart,
                                maxLines = 2
                            )
                        }

                        // Compact One-Time Unlock Fee field
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "One-Time Unlock Fee • अनलॉक शुल्क",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = feeDraft,
                                onValueChange = { feeDraft = it.filter { c -> c.isDigit() }.take(4) },
                                prefix = { Text("₹ ", fontWeight = FontWeight.Bold) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = "Edit unlock fee",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = ext.subtleBorder,
                                    focusedBorderColor = AdminTeal
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_fee_input")
                            )
                        }
                    }
                }

                // Bottom caption + expand toggle for UPI ID / Support Phone / Save
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Funds go directly to app owner bank account • सीधे आपके बैंक खाते में",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { showBankDetails = !showBankDetails },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = if (showBankDetails) "Hide" else "UPI / Save",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = AdminTeal
                        )
                    }
                }

                AnimatedVisibility(visible = showBankDetails || feeDraft != adminState.security.unlockFeeInr.toString()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HorizontalDivider(color = ext.subtleBorder)
                        OutlinedTextField(
                            value = upiDraft,
                            onValueChange = { upiDraft = it },
                            label = { Text(paymentCopy.upiIdLabel) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_upi_input")
                        )
                        OutlinedTextField(
                            value = phoneDraft,
                            onValueChange = { phoneDraft = it },
                            label = { Text("Owner Support Phone") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_support_phone_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onSaveUpiAndFee(upiDraft, feeDraft, phoneDraft)
                                    showBankDetails = false
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AdminTeal),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_save_button")
                            ) {
                                Icon(imageVector = Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Bank Setup", fontWeight = FontWeight.Bold)
                            }
                            if (adminState.qrImagePath != null) {
                                OutlinedButton(
                                    onClick = onRemoveQrImage,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, ext.dangerText.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_remove_qr_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Remove QR",
                                        tint = ext.dangerText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Manage App Features • सुविधाएं जोड़ें या हटाएं
        Text(
            text = "2. Manage App Features • सुविधाएं जोड़ें या हटाएं",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val primaryFeatures = remember(features) {
                    features.filter {
                        it.titleEn.equals("Room Posting", true) ||
                            it.titleEn.equals("Sadasyata Plans", true) ||
                            it.titleEn.equals("5 km Radius Filter", true) ||
                            !it.isBuiltIn
                    }.sortedWith(
                        compareBy<DynamicFeatureEntity> {
                            when {
                                it.titleEn.equals("Room Posting", true) -> 0
                                it.titleEn.equals("Sadasyata Plans", true) -> 1
                                it.titleEn.equals("5 km Radius Filter", true) -> 2
                                else -> 3
                            }
                        }.thenBy { it.id }
                    )
                }
                val extraFeatures = remember(features) {
                    features.filter { f -> primaryFeatures.none { it.id == f.id } }
                }
                var showExtraFeatures by remember { mutableStateOf(false) }

                primaryFeatures.forEachIndexed { index, feat ->
                    val displayLabel = when {
                        feat.titleEn.equals("Room Posting", true) -> "Room Posting • रूम पोस्टिंग"
                        feat.titleEn.equals("Sadasyata Plans", true) -> "Membership (Sadasyata) • सदस्यता प्लान"
                        feat.titleEn.equals("5 km Radius Filter", true) -> "${adminState.security.radiusKm}km Nearby Radius • ${adminState.security.radiusKm} किमी रेंज सर्च"
                        feat.category == "membership" -> "${feat.titleEn} • ₹${feat.priceInr}"
                        else -> "${feat.titleEn} • ${feat.titleHi}"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayLabel,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (feat.category == "membership") {
                                Text(
                                    text = feat.titleHi,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (!feat.isBuiltIn) {
                            IconButton(onClick = { onDeleteFeature(feat.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete feature",
                                    tint = ext.dangerText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Switch(
                            checked = feat.isEnabled,
                            onCheckedChange = { onToggleFeature(feat, it) },
                            colors = tealSwitchColors,
                            modifier = Modifier.testTag("admin_feature_switch_${feat.id}")
                        )
                    }
                    if (index < primaryFeatures.lastIndex) {
                        HorizontalDivider(color = ext.subtleBorder.copy(alpha = 0.7f))
                    }
                }

                if (extraFeatures.isNotEmpty()) {
                    HorizontalDivider(color = ext.subtleBorder.copy(alpha = 0.7f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { showExtraFeatures = !showExtraFeatures },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Membership Plans & Chat (${extraFeatures.size})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = AdminTeal
                        )
                        Icon(
                            imageVector = if (showExtraFeatures) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle plans",
                            tint = AdminTeal,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    AnimatedVisibility(visible = showExtraFeatures) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            extraFeatures.forEachIndexed { idx, feat ->
                                val label = if (feat.category == "membership") {
                                    "${feat.titleEn} • ₹${feat.priceInr}"
                                } else {
                                    "${feat.titleEn} • ${feat.titleHi}"
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (feat.category == "membership") {
                                            Text(
                                                text = feat.titleHi,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = feat.isEnabled,
                                        onCheckedChange = { onToggleFeature(feat, it) },
                                        colors = tealSwitchColors,
                                        modifier = Modifier.testTag("admin_feature_switch_${feat.id}")
                                    )
                                }
                                if (idx < extraFeatures.lastIndex) {
                                    HorizontalDivider(color = ext.subtleBorder.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Dashed "+ Add New Feature / नई सुविधा जोड़ें" button matching Screenshot 4
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.6f))
                        .clickable { showAddFeatureForm = !showAddFeatureForm }
                        .testTag("admin_toggle_add_feature")
                ) {
                    val strokeColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawRoundRect(
                            color = strokeColor,
                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                            style = Stroke(
                                width = 1.2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                            )
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add New Feature / नई सुविधा जोड़ें",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                AnimatedVisibility(visible = showAddFeatureForm) {
                    Column(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = featCategory == "module",
                                onClick = { featCategory = "module" },
                                label = { Text("App Feature") }
                            )
                            FilterChip(
                                selected = featCategory == "membership",
                                onClick = { featCategory = "membership" },
                                label = { Text("Membership Plan") }
                            )
                        }
                        OutlinedTextField(
                            value = featTitleEn,
                            onValueChange = { featTitleEn = it },
                            label = { Text("Title (English)") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = featTitleHi,
                                onValueChange = { featTitleHi = it },
                                label = { Text("Title (हिंदी)") },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            )
                            if (featCategory == "membership") {
                                OutlinedTextField(
                                    value = featPriceText,
                                    onValueChange = { featPriceText = it.filter { c -> c.isDigit() }.take(5) },
                                    label = { Text("Price (₹)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(0.65f)
                                )
                            }
                        }
                        OutlinedTextField(
                            value = featDesc,
                            onValueChange = { featDesc = it },
                            label = { Text("Description") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                if (featTitleEn.isNotBlank()) {
                                    onAddFeature(
                                        featTitleEn,
                                        featTitleHi,
                                        featDesc,
                                        featCategory,
                                        featPriceText.toIntOrNull() ?: 0
                                    )
                                    featTitleEn = ""
                                    featTitleHi = ""
                                    featDesc = ""
                                    showAddFeatureForm = false
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ext.headerStart),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("admin_add_feature_button")
                        ) {
                            Text("Save New Feature", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. AI & App Security • ऐप सुरक्षा और AI गार्ड
        Text(
            text = "3. AI & App Security • ऐप सुरक्षा और AI गार्ड",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                AdminSecurityRow(
                    title = "AI Fraud Detection • AI धोखाधड़ी पहचान",
                    badgeText = if (adminState.security.aiFraudEnabled) "Active" else "Off",
                    badgeActive = adminState.security.aiFraudEnabled,
                    checked = adminState.security.aiFraudEnabled,
                    switchColors = tealSwitchColors,
                    onCheckedChange = { onUpdateSecurity { s -> s.copy(aiFraudEnabled = it) } }
                )
                HorizontalDivider(color = ext.subtleBorder.copy(alpha = 0.7f))
                AdminSecurityRow(
                    title = "OTP & PIN Lock • OTP व पिन लॉक",
                    checked = adminState.security.otpPinLockEnabled,
                    switchColors = tealSwitchColors,
                    onCheckedChange = { onUpdateSecurity { s -> s.copy(otpPinLockEnabled = it) } }
                )
                HorizontalDivider(color = ext.subtleBorder.copy(alpha = 0.7f))
                AdminSecurityRow(
                    title = "Fake Listing Block • फर्जी लिस्टिंग ब्लॉक",
                    checked = adminState.security.autoBlockFakeListings,
                    switchColors = tealSwitchColors,
                    onCheckedChange = { onUpdateSecurity { s -> s.copy(autoBlockFakeListings = it) } }
                )
                HorizontalDivider(color = ext.subtleBorder.copy(alpha = 0.7f))
                AdminSecurityRow(
                    title = "AI Photo Verification • AI फोटो जाँच",
                    checked = adminState.security.aiPhotoVerifyEnabled,
                    switchColors = tealSwitchColors,
                    onCheckedChange = { onUpdateSecurity { s -> s.copy(aiPhotoVerifyEnabled = it) } }
                )

                HorizontalDivider(color = ext.subtleBorder.copy(alpha = 0.7f))

                // Expandable PIN / 2FA / Radius & Moderation Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { showSecurityAdvanced = !showSecurityAdvanced },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("admin_toggle_pin_settings")
                    ) {
                        Text(
                            text = "PIN / Mobile / 2FA",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = AdminTeal
                        )
                        Icon(
                            imageVector = if (showSecurityAdvanced) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = AdminTeal,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    TextButton(
                        onClick = { showModerationQueue = !showModerationQueue },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = "Listings (${listings.size})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = ext.headerStart
                        )
                        Icon(
                            imageVector = if (showModerationQueue) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = ext.headerStart,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = showSecurityAdvanced) {
                    Column(
                        modifier = Modifier.padding(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Primary Admin Mobile card — ONLY changeable via OTP or Admin PIN verification
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AdminTealLightBg,
                            border = BorderStroke(1.dp, AdminTealBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneAndroid,
                                    contentDescription = "Primary Admin Mobile",
                                    tint = AdminTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Primary Admin Number • मुख्य एडमिन नंबर",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF0E3E42)
                                    )
                                    Text(
                                        text = "+91 ${adminState.security.adminMobile}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = ext.headerStart
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        onClearChangeMobileState()
                                        showChangeMobileDialog = true
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, AdminTeal),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_change_mobile_button")
                                ) {
                                    Text(
                                        text = "Change • बदलें",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = AdminTeal
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = pinDraft,
                                onValueChange = { pinDraft = it.filter { c -> c.isDigit() }.take(6) },
                                label = { Text("Admin PIN") },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_settings_pin_input")
                            )
                            OutlinedTextField(
                                value = twoFaDraft,
                                onValueChange = { twoFaDraft = it.filter { c -> c.isDigit() }.take(6) },
                                label = { Text("2FA Code") },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_settings_2fa_input")
                            )
                            OutlinedTextField(
                                value = radiusDraft,
                                onValueChange = { radiusDraft = it.filter { c -> c.isDigit() }.take(2) },
                                label = { Text("Radius km") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.85f)
                            )
                        }
                        Button(
                            onClick = {
                                onSaveSecuritySettings {
                                    it.copy(
                                        adminPin = pinDraft.ifBlank { it.adminPin },
                                        admin2faCode = twoFaDraft.ifBlank { it.admin2faCode },
                                        radiusKm = radiusDraft.toIntOrNull()?.coerceIn(1, 50) ?: 5
                                    )
                                }
                                showSecurityAdvanced = false
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ext.headerStart),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("admin_save_security_button")
                        ) {
                            Text("Save Security Settings • सहेजें", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                AnimatedVisibility(visible = showModerationQueue) {
                    Column(
                        modifier = Modifier.padding(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (listings.isEmpty()) {
                            Text(
                                text = "अभी कोई रूम लिस्ट नहीं है • No rooms listed yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textMuted,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        }
                        listings.forEach { room ->
                            val fullAddress = buildString {
                                append("${room.locality}, ${room.city}, ${room.state}")
                                if (room.landmark.isNotBlank()) append(" • ${room.landmark}")
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(
                                    1.dp,
                                    if (room.moderationStatus == "blocked") ext.dangerText else ext.subtleBorder
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${room.title} • ${room.moderationStatus.uppercase()} (Risk ${room.aiRiskScore})",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (room.moderationStatus == "blocked") ext.dangerText else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "पता / Address: $fullAddress",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = ext.headerStart
                                    )
                                    Text(
                                        text = room.aiVerificationNote,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { onModerateListing(room.id, "approved") },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp),
                                                tint = AdminGreenPillText
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Approve", style = MaterialTheme.typography.labelSmall)
                                        }
                                        OutlinedButton(
                                            onClick = { onModerateListing(room.id, "blocked") },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Block,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp),
                                                tint = ext.dangerText
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Block", style = MaterialTheme.typography.labelSmall, color = ext.dangerText)
                                        }
                                        OutlinedButton(
                                            onClick = { onDeleteRoom(room.id) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            border = BorderStroke(1.dp, ext.dangerText.copy(alpha = 0.6f)),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_delete_room_${room.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "Delete room",
                                                modifier = Modifier.size(15.dp),
                                                tint = ext.dangerText
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("हटाएं", style = MaterialTheme.typography.labelSmall, color = ext.dangerText)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3B. Chats Moderation • चैट हटाएं (Admin Safety Control)
        val totalChatMsgs = chatMessageCounts.values.sum()
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_chats_moderation_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { showChatsModeration = !showChatsModeration },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Chats moderation",
                            tint = ext.dangerText,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Chats Moderation • चैट हटाएं ($totalChatMsgs)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "किसी भी रूम की चैट या सभी चैट सुरक्षित रूप से हटाएं",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textMuted
                            )
                        }
                    }
                    Icon(
                        imageVector = if (showChatsModeration) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = "Toggle chats moderation"
                    )
                }

                AnimatedVisibility(visible = showChatsModeration) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val roomsWithChats = chatMessageCounts.entries.filter { it.value > 0 }
                        if (roomsWithChats.isEmpty()) {
                            Text(
                                text = "कोई चैट मौजूद नहीं है। • No chat messages stored.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textMuted
                            )
                        } else {
                            roomsWithChats.forEach { (roomId, msgCount) ->
                                val room = listings.firstOrNull { it.id == roomId }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, ext.subtleBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = room?.title ?: "Room #$roomId",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "$msgCount मैसेज • ${room?.locality ?: "Removed listing"}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.textMuted
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onDeleteChatForRoom(roomId) },
                                            border = BorderStroke(1.dp, ext.dangerText.copy(alpha = 0.6f)),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_delete_chat_room_$roomId")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "Delete chat",
                                                tint = ext.dangerText,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "चैट हटाएं",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ext.dangerText
                                            )
                                        }
                                    }
                                }
                            }
                            Button(
                                onClick = { showConfirmDeleteAllChats = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ext.dangerText,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_delete_all_chats_button")
                            ) {
                                Icon(imageVector = Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("सभी चैट हटाएं • Delete All Chats", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 4. Help & Support • ग्राहक सहायता केंद्र
        Text(
            text = "4. Help & Support • ग्राहक सहायता केंद्र",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = AdminTealLightBg,
            border = BorderStroke(1.dp, AdminTealBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // 24x7 Headset icon badge matching Screenshot 4
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.HeadsetMic,
                            contentDescription = "24x7 Support",
                            tint = AdminTeal,
                            modifier = Modifier.size(44.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AdminTealLightBg
                        ) {
                            Text(
                                text = "24x7",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 8.sp
                                ),
                                color = AdminTeal,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Customer Help & Support • ग्राहक सहायता केंद्र (24x7)",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = Color(0xFF0E3E42)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = onOpenSupportChat,
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, AdminTealBorder),
                                modifier = Modifier
                                    .weight(0.95f)
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_support_chat_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ChatBubbleOutline,
                                        contentDescription = null,
                                        tint = ext.headerStart,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "24x7 Chat",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF0E3E42),
                                        maxLines = 1
                                    )
                                }
                            }
                            Surface(
                                onClick = onCallSupport,
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, AdminTealBorder),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_call_support_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Call,
                                        contentDescription = null,
                                        tint = AdminTeal,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Call Owner Support",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF0E3E42),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (tickets.isNotEmpty()) {
                    HorizontalDivider(color = AdminTealBorder.copy(alpha = 0.7f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { showTicketsQueue = !showTicketsQueue },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val openCount = tickets.count { it.status != "Resolved" }
                        Text(
                            text = "User Reports & Tickets (${tickets.size} total • $openCount open)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF0E3E42)
                        )
                        Icon(
                            imageVector = if (showTicketsQueue) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle tickets",
                            tint = AdminTeal
                        )
                    }
                    AnimatedVisibility(visible = showTicketsQueue) {
                        AdminTicketsTab(tickets = tickets, onReply = onReplyTicket)
                    }
                }
            }
        }

        // 5. User Details & Appointments (Admin-only view, strictly respecting masked Aadhaar/PAN privacy)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable { showUserDetails = !showUserDetails },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Group,
                    contentDescription = null,
                    tint = ext.headerStart,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "5. User Details & Activity • यूज़र जानकारी",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Icon(
                imageVector = if (showUserDetails) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = "Toggle user details",
                tint = ext.headerStart
            )
        }
        AnimatedVisibility(visible = showUserDetails) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.subtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_user_details_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick Stats Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFEEF4FF),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Total Rooms", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                                Text(
                                    "${listings.size} (${listings.count { it.isBooked }} booked)",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ext.headerStart
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AdminTealLightBg,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Appointments", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                                Text(
                                    "${appointments.size} active",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = AdminTeal
                                )
                            }
                        }
                    }

                    // Owner Profile Summary (Masked ID only)
                    AdminUserProfileSummaryRow(
                        roleLabel = "Room Owner Profile • मकान मालिक",
                        profile = ownerProfile,
                        accentColor = ext.headerStart
                    )
                    HorizontalDivider(color = ext.subtleBorder.copy(alpha = 0.7f))
                    // Kirayedar Profile Summary (Masked ID only)
                    AdminUserProfileSummaryRow(
                        roleLabel = "Kirayedar Profile • किरायेदार",
                        profile = tenantProfile,
                        accentColor = AdminTeal
                    )

                    if (appointments.isNotEmpty()) {
                        HorizontalDivider(color = ext.subtleBorder.copy(alpha = 0.7f))
                        Text(
                            text = "Recent Appointments (${appointments.size})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        appointments.forEach { appt ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, ext.subtleBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_appointment_row_${appt.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "${appt.tenantName} → ${appt.ownerName} (${formatRupees(appt.roomRent)}/mo)",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Room: ${appt.roomTitle} • Tenant Phone: ${appt.tenantPhone}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.textMuted
                                        )
                                        if (appt.tenantAddress.isNotBlank()) {
                                            Text(
                                                text = "किरायेदार पता: ${appt.tenantAddress}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = ext.headerStart
                                            )
                                        }
                                        if (appt.ownerAddress.isNotBlank()) {
                                            Text(
                                                text = "रूम पता: ${appt.ownerAddress}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Shield,
                                                contentDescription = "Masked ID",
                                                tint = ext.headerStart,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "Masked ID: ${appt.tenantMaskedDoc.ifBlank { maskDocumentNumber(appt.tenantIdType, "") }}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = ext.headerStart
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { pendingDeleteAppt = appt },
                                        modifier = Modifier.testTag("admin_delete_appointment_${appt.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Delete appointment",
                                            tint = ext.dangerText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        } // end else (Control Center overview tab)
    }

    if (showChangeMobileDialog) {
        ChangeAdminMobileDialog(
            currentAdminMobile = adminState.security.adminMobile,
            otpSent = adminState.changeMobileOtpSent,
            generatedOtpCode = adminState.changeMobileOtpCode,
            errorMessage = adminState.changeMobileError,
            onSendOtp = onSendChangeMobileOtp,
            onSubmit = { newMob, useOtp, otp, pin ->
                val ok = onChangeAdminMobile(newMob, useOtp, otp, pin)
                if (ok) {
                    showChangeMobileDialog = false
                    showSecurityAdvanced = false
                }
            },
            onDismiss = {
                onClearChangeMobileState()
                showChangeMobileDialog = false
            }
        )
    }

    pendingDeleteAppt?.let { appt ->
        AlertDialog(
            onDismissRequest = { pendingDeleteAppt = null },
            title = { Text("अपॉइंटमेंट हटाएं? • Delete Appointment?") },
            text = {
                Text(
                    "क्या आप \"${appt.tenantName}\" का \"${appt.roomTitle}\" के लिए अपॉइंटमेंट हटाना चाहते हैं? रूम फिर से खाली हो जाएगा।"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAppointment(appt)
                        pendingDeleteAppt = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ext.dangerText)
                ) {
                    Text("हटाएं • Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteAppt = null }) {
                    Text("रद्द करें • Cancel")
                }
            }
        )
    }

    if (showConfirmDeleteAllChats) {
        AlertDialog(
            onDismissRequest = { showConfirmDeleteAllChats = false },
            title = { Text("सभी चैट हटाएं? • Delete All Chats?") },
            text = { Text("क्या आप सुरक्षा के लिए ऐप की सभी चैट स्थायी रूप से हटाना चाहते हैं?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAllChats()
                        showConfirmDeleteAllChats = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ext.dangerText)
                ) {
                    Text("सभी हटाएं", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDeleteAllChats = false }) {
                    Text("रद्द करें")
                }
            }
        )
    }

    if (showNoticePreview && noticeMessageDraft.isNotBlank()) {
        ImportantNoticeDialog(
            notice = ImportantNoticeData(
                title = noticeTitleDraft.trim().ifBlank { "महत्वपूर्ण सूचना" },
                message = noticeMessageDraft.trim(),
                active = true,
                updatedAtMs = System.currentTimeMillis()
            ),
            onDismiss = { showNoticePreview = false }
        )
    }
}

@Composable
private fun AdminUserProfileSummaryRow(
    roleLabel: String,
    profile: RoleProfileData,
    accentColor: Color
) {
    val ext = RoomMitraThemeDefaults.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RoleProfileAvatar(
            photoPath = profile.photoPath,
            accentColor = accentColor,
            avatarSize = 42.dp,
            showCameraBadge = false,
            contentDescription = roleLabel
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = roleLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accentColor
            )
            Text(
                text = if (profile.fullName.isNotBlank()) "${profile.fullName} • ${profile.phone}" else "Not filled yet • अभी प्रोफाइल नहीं भरी गई",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (profile.idType.isNotBlank() || profile.idNumber.isNotBlank()) {
                    "ID: ${profile.maskedDocDisplay}"
                } else {
                    "No ID submitted"
                },
                style = MaterialTheme.typography.labelSmall,
                color = ext.textMuted
            )
        }
    }
}

@Composable
private fun ChangeAdminMobileDialog(
    currentAdminMobile: String,
    otpSent: Boolean,
    generatedOtpCode: String?,
    errorMessage: String?,
    onSendOtp: () -> Unit,
    onSubmit: (newMobile: String, useOtp: Boolean, otpInput: String, pinInput: String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = RoomMitraThemeDefaults.colors
    var useOtpMode by remember { mutableStateOf(false) }
    var newMobile by remember { mutableStateOf("") }
    var pinInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.PhoneAndroid,
                contentDescription = null,
                tint = AdminTeal,
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = "Change Admin Mobile Number\nएडमिन मोबाइल नंबर बदलें",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Current Admin: +91 $currentAdminMobile\nVerify identity via Admin PIN or OTP to replace it.",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !useOtpMode,
                        onClick = { useOtpMode = false },
                        label = { Text("Admin PIN", maxLines = 1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("change_admin_mode_pin")
                    )
                    FilterChip(
                        selected = useOtpMode,
                        onClick = { useOtpMode = true },
                        label = { Text("OTP Verify", maxLines = 1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("change_admin_mode_otp")
                    )
                }

                OutlinedTextField(
                    value = newMobile,
                    onValueChange = { newMobile = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("New 10-Digit Admin Mobile") },
                    prefix = { Text("+91 ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("change_admin_new_mobile_input")
                )

                if (useOtpMode) {
                    if (!otpSent) {
                        OutlinedButton(
                            onClick = onSendOtp,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AdminTeal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("change_admin_send_otp_button")
                        ) {
                            Text("Send OTP to Current Admin • OTP भेजें", color = AdminTeal, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        generatedOtpCode?.let { code ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = AdminGreenPillBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "OTP sent to +91 ••••••${currentAdminMobile.takeLast(4)} • Code: $code",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AdminGreenPillText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = { otpInput = it.filter { c -> c.isDigit() }.take(4) },
                            label = { Text("4-Digit OTP") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("change_admin_otp_input")
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it.filter { c -> c.isDigit() }.take(6) },
                        label = { Text("Current Admin PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("change_admin_pin_input")
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ext.dangerText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(newMobile, useOtpMode, otpInput, pinInput) },
                colors = ButtonDefaults.buttonColors(containerColor = AdminTeal),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("change_admin_confirm_button")
            ) {
                Text("Update Number", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AdminSecurityRow(
    title: String,
    checked: Boolean,
    switchColors: androidx.compose.material3.SwitchColors,
    badgeText: String? = null,
    badgeActive: Boolean = false,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (badgeText != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (badgeActive) AdminGreenPillBg else MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = if (badgeActive) AdminGreenPillText else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = switchColors
        )
    }
}
