package com.example.ui.components

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SecuritySettings
import com.example.data.model.DynamicFeatureEntity
import com.example.data.model.MitraV2Copy
import com.example.data.model.PaymentCopy
import com.example.data.model.RoomListingEntity
import com.example.data.model.SupportTicketEntity
import com.example.ui.state.AdminAuthStep
import com.example.ui.state.AdminState
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.RoomMitraThemeDefaults
import java.io.File

@Composable
fun AdminMultiLayerGateDialog(
    adminState: AdminState,
    v2: MitraV2Copy,
    cancelLabel: String,
    onInputsChange: (mobile: String?, otp: String?, pin: String?, twoFa: String?) -> Unit,
    onSendOtp: () -> Unit,
    onVerifyOtp: () -> Unit,
    onVerifyPin: () -> Unit,
    onVerify2fa: () -> Unit,
    onDeviceCredentialVerified: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = RoomMitraThemeDefaults.colors
    val context = LocalContext.current

    val keyguardLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            onDeviceCredentialVerified()
        }
    }

    val keyguardManager = remember { context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager }
    val hasDeviceLock = keyguardManager?.isDeviceSecure == true

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.AdminPanelSettings,
                contentDescription = v2.adminGateTitle,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = v2.adminGateTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
                val stepLabel = when (adminState.authStep) {
                    AdminAuthStep.MOBILE_OTP -> v2.adminLayer1Title
                    AdminAuthStep.CUSTOM_PIN -> v2.adminLayer2Title
                    else -> v2.adminLayer3Title
                }
                Text(text = stepLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (adminState.authStep) {
                    AdminAuthStep.MOBILE_OTP -> {
                        Text(
                            text = v2.adminDemoMobileHint(adminState.security.adminMobile),
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.textMuted
                        )
                        OutlinedTextField(
                            value = adminState.mobileInput,
                            onValueChange = { onInputsChange(it, null, null, null) },
                            label = { Text("Admin Mobile (+91)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_mobile_input")
                        )
                        if (adminState.otpSent) {
                            adminState.generatedOtpCode?.let { code ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFECFDF5),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "OTP sent to +91 ••••••${adminState.security.adminMobile.takeLast(4)} • Verification Code: $code",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF15803D),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = adminState.otpInput,
                                onValueChange = { onInputsChange(null, it, null, null) },
                                label = { Text("4-Digit Admin OTP") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = OutfitFontFamily,
                                    textAlign = TextAlign.Center,
                                    letterSpacing = 8.sp
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_otp_input")
                            )
                        }
                    }

                    AdminAuthStep.CUSTOM_PIN -> {
                        Text(
                            text = "Enter your custom Admin Security PIN.\nअपना एडमिन सिक्योरिटी PIN दर्ज करें।",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.textMuted
                        )
                        OutlinedTextField(
                            value = adminState.pinInput,
                            onValueChange = { onInputsChange(null, null, it, null) },
                            label = { Text("Security PIN") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            textStyle = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = OutfitFontFamily,
                                textAlign = TextAlign.Center,
                                letterSpacing = 10.sp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_pin_input")
                        )
                    }

                    else -> {
                        if (hasDeviceLock) {
                            OutlinedButton(
                                onClick = {
                                    @Suppress("DEPRECATION")
                                    val intent = keyguardManager?.createConfirmDeviceCredentialIntent(
                                        "Mitra Admin Verification",
                                        "Confirm biometric or screen lock to open Admin Panel"
                                    )
                                    if (intent != null) {
                                        keyguardLauncher.launch(intent)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(imageVector = Icons.Rounded.Fingerprint, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(v2.adminUseDeviceLockBtn, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Text(text = v2.adminDemo2faHint, style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                        OutlinedTextField(
                            value = adminState.twoFaInput,
                            onValueChange = { onInputsChange(null, null, null, it) },
                            label = { Text("2FA Backup Code") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            textStyle = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = OutfitFontFamily,
                                textAlign = TextAlign.Center,
                                letterSpacing = 8.sp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_2fa_input")
                        )
                    }
                }

                if (adminState.authError != null) {
                    Text(
                        text = adminState.authError,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.dangerText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            when (adminState.authStep) {
                AdminAuthStep.MOBILE_OTP -> {
                    if (!adminState.otpSent) {
                        Button(onClick = onSendOtp, modifier = Modifier.testTag("admin_send_otp_button")) {
                            Text(v2.adminSendOtpBtn)
                        }
                    } else {
                        Button(onClick = onVerifyOtp, modifier = Modifier.testTag("admin_verify_otp_button")) {
                            Text(v2.adminVerifyOtpBtn)
                        }
                    }
                }
                AdminAuthStep.CUSTOM_PIN -> {
                    Button(onClick = onVerifyPin, modifier = Modifier.testTag("admin_pin_submit")) {
                        Text(v2.adminVerifyPinBtn)
                    }
                }
                else -> {
                    Button(onClick = onVerify2fa, modifier = Modifier.testTag("admin_verify_2fa_button")) {
                        Text(v2.adminVerify2faBtn)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(cancelLabel) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminControlPanelSheet(
    adminState: AdminState,
    features: List<DynamicFeatureEntity>,
    listings: List<RoomListingEntity>,
    tickets: List<SupportTicketEntity>,
    v2: MitraV2Copy,
    paymentCopy: PaymentCopy,
    onPickQrImage: (android.net.Uri) -> Unit,
    onRemoveQrImage: () -> Unit,
    onSaveUpiAndFee: (upiId: String, feeText: String, supportPhone: String) -> Unit,
    onToggleFeature: (DynamicFeatureEntity, Boolean) -> Unit,
    onAddFeature: (String, String, String, String, Int) -> Unit,
    onDeleteFeature: (Long) -> Unit,
    onUpdateSecurity: ((SecuritySettings) -> SecuritySettings) -> Unit,
    onModerateListing: (Long, String) -> Unit,
    onDeleteRoom: (Long) -> Unit,
    onReplyTicket: (Long, String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = RoomMitraThemeDefaults.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(v2.adminTabUpi, v2.adminTabFeatures, v2.adminTabSecurity, "${v2.adminTabTickets} (${tickets.size})")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(shape = RoundedCornerShape(12.dp), color = ext.tagBg, modifier = Modifier.size(42.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(imageVector = Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = v2.adminPanelTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_admin_panel")) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "Close admin panel")
                }
            }

            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 0.dp) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, maxLines = 1) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (selectedTab) {
                    0 -> AdminUpiAndFeeTab(
                        currentUpiId = adminState.upiId,
                        currentQrPath = adminState.qrImagePath,
                        currentFeeInr = adminState.security.unlockFeeInr,
                        currentSupportPhone = adminState.security.supportPhone,
                        paymentCopy = paymentCopy,
                        onPickQrImage = onPickQrImage,
                        onRemoveQrImage = onRemoveQrImage,
                        onSave = onSaveUpiAndFee
                    )
                    1 -> AdminFeaturesTab(
                        features = features,
                        onToggle = onToggleFeature,
                        onAdd = onAddFeature,
                        onDelete = onDeleteFeature
                    )
                    2 -> AdminSecurityAndModerationTab(
                        security = adminState.security,
                        listings = listings,
                        onUpdateSecurity = onUpdateSecurity,
                        onModerate = onModerateListing,
                        onDeleteRoom = onDeleteRoom
                    )
                    else -> AdminTicketsTab(
                        tickets = tickets,
                        onReply = onReplyTicket
                    )
                }
            }
        }
    }
}

@Composable
fun QrImagePreview(
    qrFilePath: String?,
    emptyText: String,
    modifier: Modifier = Modifier
) {
    val extendedColors = RoomMitraThemeDefaults.colors
    val imageBitmap by ImageUtils.rememberScaledBitmap(qrFilePath, maxDim = 512)

    Box(
        modifier = modifier
            .background(Color.White)
            .aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap!!,
                contentDescription = "UPI QR Code",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )
        } else {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.QrCode2,
                    contentDescription = "QR Code placeholder",
                    tint = extendedColors.textMuted.copy(alpha = 0.55f),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.labelSmall,
                    color = extendedColors.textMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
