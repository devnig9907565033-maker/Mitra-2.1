package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.SecuritySettings
import com.example.data.model.DynamicFeatureEntity
import com.example.data.model.PaymentCopy
import com.example.data.model.RoomListingEntity
import com.example.data.model.SupportTicketEntity
import com.example.ui.theme.RoomMitraThemeDefaults

@Composable
fun AdminUpiAndFeeTab(
    currentUpiId: String,
    currentQrPath: String?,
    currentFeeInr: Int,
    currentSupportPhone: String,
    paymentCopy: PaymentCopy,
    onPickQrImage: (android.net.Uri) -> Unit,
    onRemoveQrImage: () -> Unit,
    onSave: (upiId: String, feeText: String, supportPhone: String) -> Unit
) {
    val ext = RoomMitraThemeDefaults.colors
    var upiDraft by remember(currentUpiId) { mutableStateOf(currentUpiId) }
    var feeDraft by remember(currentFeeInr) { mutableStateOf(currentFeeInr.toString()) }
    var phoneDraft by remember(currentSupportPhone) { mutableStateOf(currentSupportPhone) }

    val qrPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onPickQrImage(uri) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QrImagePreview(
                    qrFilePath = currentQrPath,
                    emptyText = paymentCopy.qrEmptyHint,
                    modifier = Modifier
                        .size(190.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, ext.subtleBorder, RoundedCornerShape(14.dp))
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { qrPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("admin_upload_qr_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (currentQrPath == null) paymentCopy.uploadQrButton else paymentCopy.replaceQrButton)
                    }
                    if (currentQrPath != null) {
                        OutlinedButton(
                            onClick = onRemoveQrImage,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ext.dangerText.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("admin_remove_qr_button")
                        ) {
                            Icon(imageVector = Icons.Rounded.DeleteOutline, contentDescription = "Remove QR", tint = ext.dangerText)
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = upiDraft,
            onValueChange = { upiDraft = it },
            label = { Text(paymentCopy.upiIdLabel) },
            leadingIcon = { Icon(imageVector = Icons.Rounded.AccountBalanceWallet, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_upi_input")
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = feeDraft,
                onValueChange = { feeDraft = it.filter { c -> c.isDigit() }.take(4) },
                label = { Text("Unlock Fee (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("admin_fee_input")
            )
            OutlinedTextField(
                value = phoneDraft,
                onValueChange = { phoneDraft = it },
                label = { Text("Support Phone") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1.4f)
                    .testTag("admin_support_phone_input")
            )
        }
        Button(
            onClick = { onSave(upiDraft, feeDraft, phoneDraft) },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ext.callButtonBg),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("admin_save_button")
        ) {
            Icon(imageVector = Icons.Rounded.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(paymentCopy.saveAdminSettings, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AdminFeaturesTab(
    features: List<DynamicFeatureEntity>,
    onToggle: (DynamicFeatureEntity, Boolean) -> Unit,
    onAdd: (titleEn: String, titleHi: String, desc: String, category: String, priceInr: Int) -> Unit,
    onDelete: (Long) -> Unit
) {
    val ext = RoomMitraThemeDefaults.colors
    var titleEn by remember { mutableStateOf("") }
    var titleHi by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("module") }
    var priceText by remember { mutableStateOf("49") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        features.forEach { feat ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, ext.subtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${feat.titleEn}" + if (feat.category == "membership") " • ₹${feat.priceInr}" else "",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${feat.category.uppercase()} • ${feat.description}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.textMuted
                        )
                    }
                    Switch(
                        checked = feat.isEnabled,
                        onCheckedChange = { onToggle(feat, it) }
                    )
                    if (!feat.isBuiltIn) {
                        IconButton(onClick = { onDelete(feat.id) }) {
                            Icon(imageVector = Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = ext.dangerText)
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = ext.subtleBorder)
        Text("+ Add New Feature / Membership Plan", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = category == "module", onClick = { category = "module" }, label = { Text("Module") })
            FilterChip(selected = category == "membership", onClick = { category = "membership" }, label = { Text("Membership Plan") })
        }
        OutlinedTextField(
            value = titleEn,
            onValueChange = { titleEn = it },
            label = { Text("Title (English)") },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = titleHi,
                onValueChange = { titleHi = it },
                label = { Text("Title (Hindi)") },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            )
            if (category == "membership") {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { c -> c.isDigit() }.take(5) },
                    label = { Text("Price (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(0.7f)
                )
            }
        }
        OutlinedTextField(
            value = desc,
            onValueChange = { desc = it },
            label = { Text("Description") },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                onAdd(titleEn, titleHi, desc, category, priceText.toIntOrNull() ?: 0)
                titleEn = ""
                titleHi = ""
                desc = ""
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("admin_add_feature_button")
        ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Feature / Plan")
        }
    }
}

@Composable
fun AdminSecurityAndModerationTab(
    security: SecuritySettings,
    listings: List<RoomListingEntity>,
    onUpdateSecurity: ((SecuritySettings) -> SecuritySettings) -> Unit,
    onModerate: (roomId: Long, status: String) -> Unit,
    onDeleteRoom: (Long) -> Unit
) {
    val ext = RoomMitraThemeDefaults.colors
    var pinDraft by remember(security.adminPin) { mutableStateOf(security.adminPin) }
    var twoFaDraft by remember(security.admin2faCode) { mutableStateOf(security.admin2faCode) }
    var radiusDraft by remember(security.radiusKm) { mutableStateOf(security.radiusKm.toString()) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SecurityToggleRow("AI Fraud Shield", "Scan new listings for scams & spam", security.aiFraudEnabled) {
            onUpdateSecurity { s -> s.copy(aiFraudEnabled = it) }
        }
        SecurityToggleRow("AI Photo Verification", "Block stock, watermarked & fake images", security.aiPhotoVerifyEnabled) {
            onUpdateSecurity { s -> s.copy(aiPhotoVerifyEnabled = it) }
        }
        SecurityToggleRow("Auto-Block Fake Listings", "Hold high-risk posts (score ≥ 70)", security.autoBlockFakeListings) {
            onUpdateSecurity { s -> s.copy(autoBlockFakeListings = it) }
        }
        SecurityToggleRow("Require OTP + PIN Lock", "Enable Layer-1 Admin Mobile OTP", security.otpPinLockEnabled) {
            onUpdateSecurity { s -> s.copy(otpPinLockEnabled = it) }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = pinDraft,
                onValueChange = { pinDraft = it.filter { c -> c.isDigit() }.take(6) },
                label = { Text("Admin PIN") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = twoFaDraft,
                onValueChange = { twoFaDraft = it.filter { c -> c.isDigit() }.take(6) },
                label = { Text("2FA Code") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = radiusDraft,
                onValueChange = { radiusDraft = it.filter { c -> c.isDigit() }.take(2) },
                label = { Text("Radius km") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(0.9f)
            )
        }
        Button(
            onClick = {
                onUpdateSecurity {
                    it.copy(
                        adminPin = pinDraft.ifBlank { "1234" },
                        admin2faCode = twoFaDraft.ifBlank { "8899" },
                        radiusKm = radiusDraft.toIntOrNull()?.coerceIn(1, 50) ?: 5
                    )
                }
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Text("Save Security Settings")
        }

        HorizontalDivider(color = ext.subtleBorder)
        Text("Listing Moderation (${listings.size})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

        listings.forEach { room ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, if (room.moderationStatus == "blocked") ext.dangerText else ext.subtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${room.title} • ${room.moderationStatus.uppercase()} (Risk ${room.aiRiskScore})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (room.moderationStatus == "blocked") ext.dangerText else MaterialTheme.colorScheme.onSurface
                    )
                    Text(text = room.aiVerificationNote, style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onModerate(room.id, "approved") },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = ext.callButtonBg)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Approve", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { onModerate(room.id, "blocked") },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(16.dp), tint = ext.dangerText)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Block", style = MaterialTheme.typography.labelSmall, color = ext.dangerText)
                        }
                        IconButton(onClick = { onDeleteRoom(room.id) }) {
                            Icon(imageVector = Icons.Rounded.DeleteOutline, contentDescription = "Delete room", tint = ext.dangerText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SecurityToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val ext = RoomMitraThemeDefaults.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, ext.subtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
fun AdminTicketsTab(
    tickets: List<SupportTicketEntity>,
    onReply: (ticketId: Long, reply: String) -> Unit
) {
    val ext = RoomMitraThemeDefaults.colors
    if (tickets.isEmpty()) {
        Text("No customer support tickets or fraud reports yet.", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        tickets.forEach { t ->
            var replyDraft by remember(t.id) { mutableStateOf(t.adminReply.orEmpty()) }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, ext.subtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = "${t.category} • ${t.state} • +91 ${t.userPhone}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = t.status,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (t.status == "Resolved") ext.priceBadgeText else ext.mitraNoteText
                        )
                    }
                    if (!t.relatedRoomTitle.isNullOrBlank()) {
                        Text("Room: ${t.relatedRoomTitle}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(t.message, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = replyDraft,
                        onValueChange = { replyDraft = it },
                        label = { Text("Admin Reply") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onReply(t.id, replyDraft) },
                        enabled = replyDraft.isNotBlank(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Send Reply & Mark Resolved")
                    }
                }
            }
        }
    }
}
