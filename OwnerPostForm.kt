package com.example.ui.components

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.RoleProfileData
import com.example.data.local.maskDocumentNumber
import com.example.data.model.AppLanguage
import com.example.data.model.LocalizedCopy
import com.example.data.model.MitraV2Copy
import com.example.data.model.PaymentCopy
import com.example.data.model.RoomAppointmentEntity
import com.example.data.model.RoomFilterOptions
import com.example.data.model.RoomListingEntity
import com.example.data.model.formatRupees
import com.example.data.model.multilingualInputHint
import com.example.location.GeoPoint
import com.example.location.LocationHelper
import com.example.ui.state.MAX_OWNER_ROOM_POSTS
import com.example.ui.state.PhotoVerifyStatus
import com.example.ui.state.PostRoomFormState
import com.example.ui.state.UploadedPhotoItem
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.RoomMitraThemeDefaults
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerPostFormSection(
    form: PostRoomFormState,
    currentLocation: GeoPoint,
    unlockFeeInr: Int,
    isSessionPaid: Boolean,
    aiPhotoVerifyEnabled: Boolean,
    ownerListings: List<RoomListingEntity>,
    ownerProfile: RoleProfileData,
    copy: LocalizedCopy,
    v2: MitraV2Copy,
    paymentCopy: PaymentCopy,
    onUpdateForm: ((PostRoomFormState) -> PostRoomFormState) -> Unit,
    onOpenOwnerProfile: () -> Unit,
    onRequestGps: () -> Unit,
    onPickPhotos: () -> Unit,
    onRemovePhoto: (UploadedPhotoItem) -> Unit,
    onPickVideoFromGallery: () -> Unit,
    onRecordVideo: () -> Unit,
    onRemoveVideo: () -> Unit,
    onVerifyPhotosAi: () -> Unit,
    onToggleFacility: (String) -> Unit,
    onAddCustomFacility: () -> Unit,
    onPublish: () -> Unit,
    onViewLiveListings: () -> Unit,
    onRequestDelete: (RoomListingEntity) -> Unit,
    onOpenRoom: (RoomListingEntity) -> Unit,
    modifier: Modifier = Modifier,
    appointments: List<RoomAppointmentEntity> = emptyList(),
    onCallTenant: (String) -> Unit = {},
    onToggleRoomBooked: (RoomListingEntity) -> Unit = {},
    selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
    onDeleteAppointment: (RoomAppointmentEntity) -> Unit = {}
) {
    val ext = RoomMitraThemeDefaults.colors
    val deepBlue = Color(0xFF1A3A7A)
    val teal = ext.headerEnd
    val verifiedGreen = Color(0xFF15803D)
    var stateDropdownExpanded by remember { mutableStateOf(false) }
    var pendingDeleteAppt by remember { mutableStateOf<RoomAppointmentEntity?>(null) }
    var typeDropdownExpanded by remember { mutableStateOf(false) }
    var showCustomFacilityInput by remember { mutableStateOf(false) }
    var showVideoChooserDialog by remember { mutableStateOf(false) }
    var previewVideoPath by remember { mutableStateOf<String?>(null) }
    val isPostLimitReached = ownerListings.size >= MAX_OWNER_ROOM_POSTS
    val isFirstRoomFree = ownerListings.isEmpty()
    val bookedCount = remember(ownerListings) { ownerListings.count { it.isBooked } }
    val vacantCount = ownerListings.size - bookedCount

    val allFacilities = remember(form.selectedFacilities) {
        (listOf("WiFi", "RO Water", "Attached Washroom", "24x7 Power") + form.selectedFacilities.toList()).distinct()
    }

    // Local synchronous text states eliminate async StateFlow IME round-trip double-typing
    var titleDraft by remember { mutableStateOf(form.title) }
    var cityAreaDraft by remember { mutableStateOf(form.cityArea) }
    var ownerNameDraft by remember { mutableStateOf(form.ownerName) }
    var ownerPhoneDraft by remember { mutableStateOf(form.ownerPhone) }
    var mitraNoteDraft by remember { mutableStateOf(form.mitraNote) }
    var rentDraft by remember { mutableStateOf(form.rentText) }
    var customFacDraft by remember { mutableStateOf(form.customFacilityInput) }

    LaunchedEffect(form.lastPublishedTitle) {
        if (form.lastPublishedTitle != null) {
            titleDraft = ""
            cityAreaDraft = ""
            mitraNoteDraft = ""
            rentDraft = ""
            customFacDraft = ""
        }
    }
    LaunchedEffect(form.ownerName) {
        if (ownerNameDraft.isBlank() && form.ownerName.isNotBlank()) ownerNameDraft = form.ownerName
    }
    LaunchedEffect(form.ownerPhone) {
        if (ownerPhoneDraft.isBlank() && form.ownerPhone.isNotBlank()) ownerPhoneDraft = form.ownerPhone
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Breadcrumb & Heading matching Screenshot 3
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Room Owner / रूम ओनर > Post Your Room • कमरा पोस्ट करें",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "List Your Room • अपना रूम लिस्ट करें",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFEAF7F7),
                border = BorderStroke(1.dp, Color(0xFFB5E0E0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            ) {
                Text(
                    text = multilingualInputHint(selectedLanguage),
                    style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                    color = deepBlue,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }
        }

        // Dedicated Room Owner Profile Card (Real Photo + Camera Icon) right inside Owner Flow
        Surface(
            onClick = onOpenOwnerProfile,
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, deepBlue.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("owner_studio_profile_card")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RoleProfileAvatar(
                    photoPath = ownerProfile.photoPath,
                    accentColor = deepBlue,
                    avatarSize = 50.dp,
                    showCameraBadge = true,
                    contentDescription = "Owner profile photo"
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = ownerProfile.fullName.ifBlank { "My Owner Profile • मेरी ओनर प्रोफाइल" },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = deepBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (ownerProfile.isComplete) {
                            "Photo & details verified • फोटो व पहचान अपडेट करें"
                        } else {
                            "Tap to add your real photo & full details • असली फोटो लगाएं"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (ownerProfile.isComplete) verifiedGreen else ext.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFEEF4FF)
                ) {
                    Text(
                        text = if (ownerProfile.isComplete) "Edit • बदलें" else "Open • खोलें",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = deepBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Dynamic 5-Room Pricing Banner: 1st Room FREE, Rooms 2–5 ₹unlockFeeInr each
        val bannerBg = when {
            isPostLimitReached -> ext.dangerBg
            isFirstRoomFree -> Color(0xFFECFDF5)
            else -> Color(0xFFFFFBEB)
        }
        val bannerAccent = when {
            isPostLimitReached -> ext.dangerText
            isFirstRoomFree -> verifiedGreen
            else -> Color(0xFFB45309)
        }
        val bannerBodyColor = when {
            isPostLimitReached -> ext.dangerText
            isFirstRoomFree -> Color(0xFF14532D)
            else -> Color(0xFF78350F)
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = bannerBg,
            border = BorderStroke(width = 1.4.dp, color = bannerAccent.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("owner_post_limit_banner")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(bannerAccent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HomeWork,
                        contentDescription = "Room post limit and pricing",
                        tint = bannerAccent,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            isPostLimitReached -> "5/5 Room Limit Reached • सीमा पूर्ण"
                            isFirstRoomFree -> "5 Rooms Max: 1st FREE • पहला रूम फ्री (₹0)"
                            else -> "Next Room Post: ₹$unlockFeeInr • अगला रूम पोस्ट ₹$unlockFeeInr"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = bannerAccent
                    )
                    Text(
                        text = when {
                            isPostLimitReached -> "Delete an old room to post a new one • नया रूम जोड़ने के लिए पहले पुराना हटाएं"
                            isFirstRoomFree -> "1st room free, rooms 2–5 charge ₹$unlockFeeInr each • बाकी रूम पर ₹$unlockFeeInr शुल्क लगेगा"
                            else -> "Room #${ownerListings.size + 1} of $MAX_OWNER_ROOM_POSTS requires ₹$unlockFeeInr UPI payment • ₹$unlockFeeInr पेमेंट आवश्यक"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = bannerBodyColor
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = bannerAccent
                ) {
                    Text(
                        text = when {
                            isPostLimitReached -> "$MAX_OWNER_ROOM_POSTS/$MAX_OWNER_ROOM_POSTS MAX"
                            isFirstRoomFree -> "0/$MAX_OWNER_ROOM_POSTS • 1st FREE"
                            else -> "${ownerListings.size}/$MAX_OWNER_ROOM_POSTS • ₹$unlockFeeInr/Post"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = OutfitFontFamily
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Teal AI Fraud Shield Active Banner matching Screenshot 3
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFEAF7F5),
            border = BorderStroke(1.2.dp, teal.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(teal.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = "AI Fraud Shield",
                        tint = teal,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI Fraud Shield Active • AI सुरक्षा चालू",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFF0F4C46)
                    )
                    Text(
                        text = "Protected from fake listings & fraud • फर्जी लिस्टिंग और धोखाधड़ी से सुरक्षित ✓",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF1E635C)
                    )
                }
            }
        }

        // Publish success banner
        AnimatedVisibility(visible = form.lastPublishedTitle != null) {
            form.lastPublishedTitle?.let { publishedTitle ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFECFDF5),
                    border = BorderStroke(1.5.dp, verifiedGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("publish_success_banner")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null, tint = verifiedGreen)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(copy.publishSuccessTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = verifiedGreen)
                        }
                        Text("“$publishedTitle” ${copy.publishSuccessSubtitle}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF14532D))
                        Text(
                            text = "Listing live (${ownerListings.size}/$MAX_OWNER_ROOM_POSTS) • किरायेदार के बुक करते ही नाम व मास्क डॉक्यूमेंट यहां दिखेगा।",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = verifiedGreen
                        )
                    }
                }
            }
        }

        // Fraud block banner
        AnimatedVisibility(visible = form.lastFraudBlockMessage != null) {
            form.lastFraudBlockMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.dangerBg,
                    border = BorderStroke(1.5.dp, ext.dangerText),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Rounded.Warning, contentDescription = null, tint = ext.dangerText)
                        Column {
                            Text(v2.aiBlockedTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ext.dangerText)
                            Text(msg, style = MaterialTheme.typography.bodySmall, color = ext.dangerText)
                        }
                    }
                }
            }
        }

        // 1. Live GPS Location • लाइव GPS लोकेशन (Screenshot 3 layout)
        Text(
            text = "1. Live GPS Location • लाइव GPS लोकेशन",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Surface(
            onClick = onRequestGps,
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("owner_detect_gps_button")
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactMapPinBox(modifier = Modifier.size(width = 88.dp, height = 74.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Auto-detected via GPS • स्थान सत्यापित",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Verified GPS",
                            tint = teal,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = if (currentLocation.isLiveGps) currentLocation.label else "${LocationHelper.formatCoord(currentLocation.latitude)}, ${LocationHelper.formatCoord(currentLocation.longitude)} • ${currentLocation.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Verified on-site for tenant trust • किरायेदार के विश्वास के लिए स्थान सत्यापित",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.textMuted
                    )
                }
            }
        }

        // 2. Room Photos • रूम की फोटो (Horizontal 3-slot grid matching Screenshot 3)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "2. Room Photos & Video • फोटो और वीडियो",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground
            )
            if (aiPhotoVerifyEnabled && form.uploadedPhotos.size >= 2) {
                TextButton(
                    onClick = onVerifyPhotosAi,
                    enabled = form.photoVerifyStatus != PhotoVerifyStatus.VERIFYING,
                    modifier = Modifier.testTag("verify_photos_ai_button")
                ) {
                    if (form.photoVerifyStatus == PhotoVerifyStatus.VERIFYING) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (form.photoVerifyStatus == PhotoVerifyStatus.VERIFYING) "Checking..." else "AI Verify", fontWeight = FontWeight.Bold)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            form.uploadedPhotos.forEach { photo ->
                val bmp by ImageUtils.rememberScaledBitmap(photo.localPath, maxDim = 320)
                Box(
                    modifier = Modifier
                        .size(width = 112.dp, height = 98.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, ext.subtleBorder, RoundedCornerShape(12.dp))
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp!!,
                            contentDescription = "Room photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    // Top-left green AI Verified badge matching Screenshot 3
                    val isFlagged = form.photoVerifyStatus == PhotoVerifyStatus.FLAGGED
                    Surface(
                        shape = RoundedCornerShape(bottomEnd = 8.dp),
                        color = if (isFlagged) ext.dangerText else verifiedGreen,
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = if (isFlagged) "Flagged" else "AI Verified ✓",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    // Remove photo button (bottom-right)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(3.dp)
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.65f))
                            .clickable { onRemovePhoto(photo) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Rounded.Close, contentDescription = "Remove photo", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }

            // Dashed Add Photo / फोटो जोड़ें tile matching Screenshot 3
            Box(
                modifier = Modifier
                    .size(width = 112.dp, height = 98.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .drawBehind {
                        drawRoundRect(
                            color = Color(0xFF94A3B8),
                            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                            style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f))
                        )
                    }
                    .clickable { onPickPhotos() }
                    .testTag("owner_pick_photos_button"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(imageVector = Icons.Rounded.CameraAlt, contentDescription = "Add Photo", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(26.dp))
                    Text("Add Photo", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    Text("फोटो जोड़ें", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                }
            }

            // Video Preview Tile when owner attaches a 10–20s room video
            form.uploadedVideo?.let { vid ->
                val thumbBmp by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
                    initialValue = vid.thumbnailPath?.let { ImageUtils.getCachedBitmap(it, 320)?.asImageBitmap() },
                    key1 = vid.localPath,
                    key2 = vid.thumbnailPath
                ) {
                    val loaded = withContext(Dispatchers.IO) {
                        val fromThumb = vid.thumbnailPath?.let { ImageUtils.decodeScaledBitmap(it, 320) }
                        (fromThumb ?: ImageUtils.extractVideoThumbnail(vid.localPath))?.asImageBitmap()
                    }
                    value = loaded
                }
                Box(
                    modifier = Modifier
                        .size(width = 112.dp, height = 98.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0F172A))
                        .border(1.5.dp, teal, RoundedCornerShape(12.dp))
                        .clickable { previewVideoPath = vid.localPath }
                        .testTag("owner_video_preview_tile")
                ) {
                    if (thumbBmp != null) {
                        Image(
                            bitmap = thumbBmp!!,
                            contentDescription = "Room video thumbnail",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.28f))
                    )
                    // Centered Play icon overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.92f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play video preview",
                            tint = deepBlue,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    // Top-left duration pill
                    Surface(
                        shape = RoundedCornerShape(bottomEnd = 8.dp),
                        color = teal,
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "${vid.durationSec}s Video",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    // Remove video button (48dp touch target, crisp 24dp visual badge)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(48.dp)
                            .clickable { onRemoveVideo() }
                            .testTag("owner_remove_video_button"),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.72f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove video",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Dashed Add Video / वीडियो जोड़ें (10–20s) tile RIGHT beside Add Photo
            Box(
                modifier = Modifier
                    .size(width = 112.dp, height = 98.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF0FDFA))
                    .drawBehind {
                        drawRoundRect(
                            color = teal,
                            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                            style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f))
                        )
                    }
                    .clickable { showVideoChooserDialog = true }
                    .testTag("owner_add_video_button"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = "Add Video",
                        tint = teal,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = if (form.uploadedVideo == null) "Add Video" else "Change Video",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF0F4C46),
                        maxLines = 1
                    )
                    Text(
                        text = if (form.uploadedVideo == null) "वीडियो (10–20s)" else "वीडियो बदलें",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = teal,
                        maxLines = 1
                    )
                }
            }
        }
        Text(
            text = "Minimum 2 photos • Optional 10–20 sec video (कम से कम 2 फोटो ${form.uploadedPhotos.size}/6 • 10–20 सेकंड वीडियो)",
            style = MaterialTheme.typography.labelSmall,
            color = if (form.uploadedPhotos.size < 2) ext.mitraNoteIcon else verifiedGreen
        )

        // AI photo result note if available
        if (form.photoVerifyResult != null) {
            val res = form.photoVerifyResult
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (res.isAuthentic) Color(0xFFECFDF5) else ext.dangerBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "AI (${res.confidence}%): ${res.summary}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (res.isAuthentic) Color(0xFF14532D) else ext.dangerText,
                    modifier = Modifier.padding(10.dp)
                )
            }
        } else if (form.photoVerifyError != null) {
            Text(text = form.photoVerifyError, style = MaterialTheme.typography.labelSmall, color = ext.dangerText)
        }

        // 3. Room Details & Facilities • रूम की जानकारी व सुविधाएं (Screenshot 3 table card)
        Text(
            text = "3. Room Details & Facilities • रूम की जानकारी व सुविधाएं",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onBackground
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                // Row 1: Rent / किराया | ₹ [4500] | / month
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rent / किराया",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.width(120.dp)
                    )
                    Text("₹ ", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    BasicTextField(
                        value = rentDraft,
                        onValueChange = { v ->
                            val clean = v.filter { c -> c.isDigit() }
                            rentDraft = clean
                            onUpdateForm { it.copy(rentText = clean) }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = TextStyle(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(deepBlue),
                        decorationBox = { inner ->
                            if (rentDraft.isEmpty()) Text("4,500", color = ext.textMuted)
                            inner()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("post_rent_input")
                    )
                    Text("/ month", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                }
                HorizontalDivider(color = ext.subtleBorder)

                // Row 2: Room Type Dropdown
                Box {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .clickable { typeDropdownExpanded = true }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("post_room_type_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Room Type",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(120.dp)
                        )
                        Text(
                            text = form.roomType,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.weight(1f)
                        )
                        Icon(imageVector = Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = ext.textMuted)
                    }
                    DropdownMenu(expanded = typeDropdownExpanded, onDismissRequest = { typeDropdownExpanded = false }) {
                        RoomFilterOptions.postableRoomTypes.forEach { t ->
                            DropdownMenuItem(text = { Text(t) }, onClick = {
                                typeDropdownExpanded = false
                                onUpdateForm { it.copy(roomType = t) }
                            })
                        }
                    }
                }
            }
        }

        // Check-marked Amenity Chips + Dashed "+ Custom Facility / अन्य सुविधा जोड़ें" chip
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            allFacilities.forEach { fac ->
                val selected = fac in form.selectedFacilities
                Surface(
                    onClick = { onToggleFacility(fac) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) Color(0xFFEAF7F5) else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, if (selected) teal.copy(alpha = 0.55f) else ext.subtleBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (selected) {
                            Icon(imageVector = Icons.Rounded.Check, contentDescription = null, tint = teal, modifier = Modifier.size(14.dp))
                        }
                        Text(
                            text = fac,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (selected) Color(0xFF0F4C46) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .drawBehind {
                        drawRoundRect(
                            color = Color(0xFF94A3B8),
                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                            style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f))
                        )
                    }
                    .clickable { showCustomFacilityInput = !showCustomFacilityInput }
                    .padding(horizontal = 10.dp, vertical = 7.dp)
                    .testTag("toggle_custom_facility")
            ) {
                Text(
                    text = "+ Custom Facility / अन्य सुविधा जोड़ें",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = deepBlue
                )
            }
        }

        AnimatedVisibility(visible = showCustomFacilityInput) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customFacDraft,
                    onValueChange = { v ->
                        customFacDraft = v
                        onUpdateForm { it.copy(customFacilityInput = v) }
                    },
                    placeholder = { Text(v2.addCustomFacilityPlaceholder, style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_facility_input")
                )
                Button(
                    onClick = {
                        onAddCustomFacility()
                        customFacDraft = ""
                        showCustomFacilityInput = false
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 50.dp)
                        .testTag("add_custom_facility_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(v2.addButton)
                }
            }
        }

        // Additional required fields card (Title, City/Area, State, Owner Name, Phone, Mitra Note)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = titleDraft,
                    onValueChange = { v ->
                        titleDraft = v
                        onUpdateForm { it.copy(title = v) }
                    },
                    label = { Text(copy.fieldTitleLabel) },
                    isError = form.showValidationError && titleDraft.isBlank(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("post_title_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cityAreaDraft,
                        onValueChange = { v ->
                            cityAreaDraft = v
                            onUpdateForm { it.copy(cityArea = v) }
                        },
                        label = { Text(copy.fieldCityAreaLabel) },
                        isError = form.showValidationError && cityAreaDraft.isBlank(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("post_city_area_input")
                    )
                    Box(modifier = Modifier.weight(0.9f)) {
                        OutlinedTextField(
                            value = form.state,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(copy.stateLabel) },
                            trailingIcon = { Icon(imageVector = Icons.Rounded.KeyboardArrowDown, contentDescription = null) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { stateDropdownExpanded = true }
                        )
                        DropdownMenu(expanded = stateDropdownExpanded, onDismissRequest = { stateDropdownExpanded = false }) {
                            RoomFilterOptions.postableStates.forEach { st ->
                                DropdownMenuItem(text = { Text(st) }, onClick = {
                                    stateDropdownExpanded = false
                                    onUpdateForm { it.copy(state = st) }
                                })
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ownerNameDraft,
                        onValueChange = { v ->
                            ownerNameDraft = v
                            onUpdateForm { it.copy(ownerName = v) }
                        },
                        label = { Text(copy.fieldOwnerNameLabel) },
                        isError = form.showValidationError && ownerNameDraft.isBlank(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("post_owner_name_input")
                    )
                    OutlinedTextField(
                        value = ownerPhoneDraft,
                        onValueChange = { v ->
                            ownerPhoneDraft = v
                            onUpdateForm { it.copy(ownerPhone = v) }
                        },
                        label = { Text(copy.fieldOwnerPhoneLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = form.showValidationError && ownerPhoneDraft.isBlank(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("post_owner_phone_input")
                    )
                }
                OutlinedTextField(
                    value = mitraNoteDraft,
                    onValueChange = { v ->
                        mitraNoteDraft = v
                        onUpdateForm { it.copy(mitraNote = v) }
                    },
                    label = { Text(copy.fieldMitraNoteLabel) },
                    isError = form.showValidationError && mitraNoteDraft.isBlank(),
                    minLines = 2,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ext.mitraNoteBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("post_mitra_note_input")
                )
            }
        }

        // Full-width Deep Royal Blue CTA Button matching Screenshot 3
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Button(
                onClick = onPublish,
                enabled = !form.isScanningFraud && !isPostLimitReached,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = deepBlue,
                    contentColor = Color.White,
                    disabledContainerColor = if (isPostLimitReached) ext.dangerBg else deepBlue.copy(alpha = 0.45f),
                    disabledContentColor = if (isPostLimitReached) ext.dangerText else Color.White.copy(alpha = 0.8f)
                ),
                contentPadding = PaddingValues(vertical = 15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("publish_listing_button")
            ) {
                if (form.isScanningFraud) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(v2.aiFraudScanningLabel, fontWeight = FontWeight.Bold)
                } else if (isPostLimitReached) {
                    Icon(imageVector = Icons.Rounded.Warning, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "5/5 Room Post Limit Reached • सीमा पूर्ण",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                } else if (isFirstRoomFree) {
                    Icon(imageVector = Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Publish 1st Room FREE • पहला रूम फ्री पोस्ट करें",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                } else {
                    Icon(imageVector = Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pay ₹$unlockFeeInr & Publish Room • ₹$unlockFeeInr देकर रूम पोस्ट करें",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
            Text(
                text = when {
                    isPostLimitReached -> "5/5 limit reached • पहले कोई पुराना रूम हटाएं"
                    isFirstRoomFree -> "1st room FREE • Rooms 2–5 ₹$unlockFeeInr each • पहला रूम फ्री, बाकी ₹$unlockFeeInr प्रति रूम"
                    else -> "Room #${ownerListings.size + 1}/$MAX_OWNER_ROOM_POSTS • ₹$unlockFeeInr UPI payment required • ₹$unlockFeeInr पेमेंट के बाद लाइव होगा"
                },
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    isPostLimitReached -> ext.dangerText
                    isFirstRoomFree -> verifiedGreen
                    else -> Color(0xFFB45309)
                },
                textAlign = TextAlign.Center
            )
        }

        // Tenant Appointments Received (Automatic full Kirayedar details after ₹10 tenant payment!)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = Icons.Rounded.EventAvailable, contentDescription = null, tint = teal, modifier = Modifier.size(20.dp))
            Text(
                text = "Tenant Appointments • आए हुए किरायेदार अपॉइंटमेंट (${appointments.size})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (appointments.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF0FDFA),
                border = BorderStroke(1.dp, teal.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No appointments yet. When a Kirayedar pays ₹10 and books your room, their full profile photo, phone, work & address will automatically appear here. • जब किरायेदार अपॉइंटमेंट बुक करेगा तब उसकी पूरी डिटेल और फोटो यहां अपने-आप आ जाएगी।",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF0F4C46),
                    modifier = Modifier.padding(12.dp)
                )
            }
        } else {
            appointments.forEach { appt ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, teal.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("owner_appointment_card_${appt.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RoleProfileAvatar(
                                photoPath = appt.tenantPhotoPath,
                                accentColor = teal,
                                avatarSize = 52.dp,
                                showCameraBadge = false,
                                contentDescription = "Kirayedar photo"
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = appt.tenantName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = appt.tenantPhone,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = OutfitFontFamily
                                    ),
                                    color = teal
                                )
                                Text(
                                    text = "${appt.tenantOccupation.ifBlank { "Kirayedar" }} • ${appt.tenantIdType}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.textMuted
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFECFDF5)
                            ) {
                                Text(
                                    text = appt.status,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = verifiedGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        // Masked Document Privacy Pill (NEVER exposes raw Aadhaar/PAN digits!)
                        val safeMaskedTenantDoc = appt.tenantMaskedDoc.ifBlank {
                            maskDocumentNumber(appt.tenantIdType, "")
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFEEF4FF),
                            border = BorderStroke(1.dp, deepBlue.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = "Masked document",
                                    tint = deepBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${appt.tenantName} • $safeMaskedTenantDoc",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = deepBlue,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = "Room: ${appt.roomTitle} (${formatRupees(appt.roomRent)}/mo)\nTenant Address: ${appt.tenantAddress}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onCallTenant(appt.tenantPhone) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ext.callButtonBg, contentColor = Color.White),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("call_tenant_button_${appt.id}")
                            ) {
                                Icon(imageVector = Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("कॉल करें • Call", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { pendingDeleteAppt = appt },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ext.dangerText.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("owner_delete_appointment_${appt.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete appointment",
                                    tint = ext.dangerText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("हटाएं", color = ext.dangerText, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Owner Listings Management with Booked / Vacant home-status pills & toggle
        if (ownerListings.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.HomeWork, contentDescription = null, tint = deepBlue, modifier = Modifier.size(18.dp))
                    Text(
                        "${copy.myListingsTitle} (${ownerListings.size}/$MAX_OWNER_ROOM_POSTS)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFEEF4FF),
                    border = BorderStroke(1.dp, deepBlue.copy(alpha = 0.2f))
                ) {
                    Text(
                        text = "$bookedCount Booked • $vacantCount Vacant",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = deepBlue,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
            ownerListings.forEach { listing ->
                val bookedColor = Color(0xFFB45309)
                val bookedBg = Color(0xFFFEF3C7)
                Surface(
                    onClick = { onOpenRoom(listing) },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.2.dp,
                        if (listing.isBooked) bookedColor.copy(alpha = 0.5f) else verifiedGreen.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            ) {
                                RoomListingPhoto(room = listing, modifier = Modifier.fillMaxSize())
                                if (listing.isBooked) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.45f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Home,
                                            contentDescription = "Booked",
                                            tint = Color(0xFFFDE68A),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(listing.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${formatRupees(listing.rentPerMonth)}/mo • ${listing.moderationStatus.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (listing.moderationStatus == "blocked") ext.dangerText else ext.textMuted
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (listing.isBooked) bookedBg else Color(0xFFECFDF5)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Home,
                                            contentDescription = null,
                                            tint = if (listing.isBooked) bookedColor else verifiedGreen,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = if (listing.isBooked) "BOOKED • बुक है" else "VACANT • खाली है",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                                            color = if (listing.isBooked) bookedColor else verifiedGreen
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = { onRequestDelete(listing) },
                                modifier = Modifier.testTag("delete_listing_${listing.id}")
                            ) {
                                Icon(imageVector = Icons.Rounded.DeleteOutline, contentDescription = copy.deleteButton, tint = ext.dangerText)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (listing.isBooked) {
                                    "Hidden from other tenants • अन्य किरायेदारों से सुरक्षित"
                                } else {
                                    "Visible to nearby tenants • किरायेदारों को दिख रहा है"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (listing.isBooked) bookedColor else verifiedGreen,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            OutlinedButton(
                                onClick = { onToggleRoomBooked(listing) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (listing.isBooked) verifiedGreen else bookedColor
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("toggle_booked_${listing.id}")
                            ) {
                                Text(
                                    text = if (listing.isBooked) "Mark Vacant • खाली करें" else "Mark Booked • बुक करें",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (listing.isBooked) verifiedGreen else bookedColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDeleteAppt?.let { appt ->
        AlertDialog(
            onDismissRequest = { pendingDeleteAppt = null },
            title = { Text("अपॉइंटमेंट हटाएं? • Delete Appointment?") },
            text = {
                Text("क्या आप \"${appt.tenantName}\" का \"${appt.roomTitle}\" के लिए अपॉइंटमेंट हटाना चाहते हैं? रूम फिर से खाली हो जाएगा।")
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

    // Video Source Chooser Dialog: Record (10–20s) or Pick from Gallery
    if (showVideoChooserDialog) {
        AlertDialog(
            onDismissRequest = { showVideoChooserDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Videocam,
                    contentDescription = null,
                    tint = teal,
                    modifier = Modifier.size(30.dp)
                )
            },
            title = {
                Text(
                    text = "Add Room Video (10–20s) • वीडियो जोड़ें",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Record a 10–20 second room tour or select a short video from your gallery. • 10 से 20 सेकंड का रूम वीडियो बनाएं या गैलरी से चुनें।",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textMuted,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = {
                            showVideoChooserDialog = false
                            onRecordVideo()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = teal, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("video_record_option")
                    ) {
                        Icon(imageVector = Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Record Video (10–20s) • वीडियो बनाएं", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            showVideoChooserDialog = false
                            onPickVideoFromGallery()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, deepBlue),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = deepBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("video_gallery_option")
                    ) {
                        Icon(imageVector = Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Choose from Gallery • गैलरी से चुनें", fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showVideoChooserDialog = false }) {
                    Text(copy.cancelButton)
                }
            }
        )
    }

    previewVideoPath?.let { path ->
        RoomVideoPlayerDialog(
            videoPath = path,
            onDismiss = { previewVideoPath = null }
        )
    }
}

@Composable
fun RoomVideoPlayerDialog(
    videoPath: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF0F172A),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = null,
                            tint = Color(0xFF2DD4BF),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Room Video • रूम वीडियो",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_video_player_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close video",
                            tint = Color.White
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(9f / 12f)
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    val file = remember(videoPath) { File(videoPath) }
                    if (file.exists()) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    val controller = MediaController(ctx)
                                    controller.setAnchorView(this)
                                    setMediaController(controller)
                                    setVideoURI(Uri.fromFile(file))
                                    setOnPreparedListener { mp ->
                                        mp.isLooping = false
                                        start()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = "Video file not available • वीडियो उपलब्ध नहीं है",
                            color = Color.White.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactMapPinBox(modifier: Modifier = Modifier) {
    val gridColor = Color(0xFFCBD5E1)
    val roadColor = Color(0xFFFFFFFF)
    val ringBlue = Color(0xFF3B82F6)
    val pinRed = Color(0xFFEF4444)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFE5EDF5))
            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(roadColor, Offset(0f, size.height * 0.35f), Offset(size.width, size.height * 0.35f), strokeWidth = 6.dp.toPx())
            drawLine(roadColor, Offset(size.width * 0.38f, 0f), Offset(size.width * 0.38f, size.height), strokeWidth = 6.dp.toPx())
            drawLine(gridColor, Offset(0f, size.height * 0.72f), Offset(size.width, size.height * 0.72f), strokeWidth = 2.dp.toPx())
            drawLine(gridColor, Offset(size.width * 0.75f, 0f), Offset(size.width * 0.75f, size.height), strokeWidth = 2.dp.toPx())
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(color = ringBlue.copy(alpha = 0.22f), radius = 26.dp.toPx(), center = c)
            drawCircle(color = ringBlue.copy(alpha = 0.38f), radius = 14.dp.toPx(), center = c)
        }
        Icon(
            imageVector = Icons.Rounded.LocationOn,
            contentDescription = "GPS Pin",
            tint = pinRed,
            modifier = Modifier.size(28.dp)
        )
    }
}
