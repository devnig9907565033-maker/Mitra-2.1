package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.RoleProfileData
import com.example.data.local.maskDocumentNumber
import com.example.data.model.AppLanguage
import com.example.data.model.multilingualInputHint
import com.example.ui.state.ProfileRole
import com.example.ui.theme.RoomMitraThemeDefaults

@Composable
fun RoleProfileAvatar(
    photoPath: String?,
    accentColor: Color,
    avatarSize: Dp,
    modifier: Modifier = Modifier,
    showCameraBadge: Boolean = true,
    contentDescription: String = "Profile photo",
    onClick: (() -> Unit)? = null
) {
    val bmp by ImageUtils.rememberScaledBitmap(photoPath, maxDim = 320)
    val containerModifier = if (onClick != null) {
        modifier
            .size(avatarSize + if (showCameraBadge) 8.dp else 0.dp)
            .clickable { onClick() }
    } else {
        modifier.size(avatarSize + if (showCameraBadge) 8.dp else 0.dp)
    }

    Box(modifier = containerModifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.12f))
                .border(2.dp, accentColor.copy(alpha = if (bmp != null) 0.9f else 0.45f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (bmp != null) {
                Image(
                    bitmap = bmp!!,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = contentDescription,
                    tint = accentColor,
                    modifier = Modifier.size(avatarSize * 0.56f)
                )
            }
        }
        if (showCameraBadge) {
            val badgeSize = (avatarSize * 0.34f).coerceIn(22.dp, 36.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(badgeSize)
                    .clip(CircleShape)
                    .background(accentColor)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = "Add or change photo",
                    tint = Color.White,
                    modifier = Modifier.size(badgeSize * 0.56f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoleProfileScreen(
    role: ProfileRole,
    profile: RoleProfileData,
    isHindi: Boolean,
    onBack: () -> Unit,
    onSwitchRole: (ProfileRole) -> Unit,
    onPickGalleryPhoto: () -> Unit,
    onTakeCameraPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onSaveProfile: (RoleProfileData) -> Unit,
    modifier: Modifier = Modifier,
    selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
    lockedRole: ProfileRole? = null,
    isAdminUser: Boolean = false
) {
    val ext = RoomMitraThemeDefaults.colors
    val isOwner = role == ProfileRole.OWNER
    val accent = if (isOwner) ext.headerStart else ext.headerEnd
    val softBg = if (isOwner) Color(0xFFEEF4FF) else Color(0xFFEAF7F5)
    val verifiedGreen = Color(0xFF15803D)

    var fullName by remember(role) { mutableStateOf(profile.fullName) }
    var phone by remember(role) { mutableStateOf(profile.phone) }
    var cityAddress by remember(role) { mutableStateOf(profile.cityAddress) }
    var occupationOrProperty by remember(role) { mutableStateOf(profile.occupationOrProperty) }
    var idType by remember(role) { mutableStateOf(profile.idType) }
    var idNumber by remember(role) { mutableStateOf(profile.idNumber) }
    var showIdNumber by remember(role) { mutableStateOf(false) }
    var prefOrRules by remember(role) { mutableStateOf(profile.preferredBudgetOrRules) }
    var aboutBio by remember(role) { mutableStateOf(profile.aboutBio) }
    var showPhotoChooser by remember { mutableStateOf(false) }

    // Keep text fields synced when switching roles or profile loads
    LaunchedEffect(role, profile.phone) {
        if (phone.isBlank() && profile.phone.isNotBlank()) {
            phone = profile.phone
        }
    }

    val idOptions = listOf("Aadhaar Card", "Voter ID", "PAN Card", "Driving License", "Office / College ID")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Back bar + title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onBack,
                modifier = Modifier.testTag("role_profile_back_button")
            ) {
                Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isHindi) "वापस" else "Back", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.weight(1f))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = softBg,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isOwner) Icons.Rounded.HomeWork else Icons.Rounded.Person,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isOwner) "Owner Profile" else "Kirayedar Profile",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = accent
                    )
                }
            }
        }

        // Heading
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = if (isOwner) "Room Owner Profile • रूम ओनर प्रोफाइल"
                else "Kirayedar Profile • किरायेदार प्रोफाइल",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (isOwner) {
                    "Add your real photo & complete details so tenants trust your rooms • असली फोटो और पूरी पहचान जोड़ें"
                } else {
                    "Add your real photo & personal details for faster room approval • अपनी पहचान और फोटो लगाएं"
                },
                style = MaterialTheme.typography.bodySmall,
                color = ext.textMuted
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
                    color = ext.headerStart,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }
        }

        // Mandatory profile completion & single-role lock notice when incomplete
        val liveComplete = fullName.isNotBlank() &&
            phone.isNotBlank() &&
            cityAddress.isNotBlank() &&
            !profile.photoPath.isNullOrBlank()
        if (!liveComplete) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFEF3C7),
                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("role_profile_incomplete_banner")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = if (isOwner) {
                            "कृपया अपनी पूरी रूम ओनर प्रोफाइल पहले कंप्लीट करें"
                        } else {
                            "कृपया अपनी पूरी किरायेदार प्रोफाइल पहले कंप्लीट करें"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFF78350F)
                    )
                    Text(
                        text = "नाम, मोबाइल नंबर, पूरा पता और अपनी असली फोटो जोड़ना अनिवार्य है। प्रोफाइल पूरी होते ही आपका खाता केवल इसी ऑप्शन में लॉक हो जाएगा।",
                        style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                        color = Color(0xFF92400E)
                    )
                }
            }
        } else if (!isAdminUser && lockedRole != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = softBg,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.Lock, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (isOwner) "आपका खाता केवल रूम ओनर मोड में लॉक है।"
                        else "आपका खाता केवल किरायेदार मोड में लॉक है।",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                }
            }
        }

        // Role Switcher Tabs (ONLY visible when role is NOT locked or user is Admin)
        if (isAdminUser || lockedRole == null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.subtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val ownerSelected = isOwner
                    Surface(
                        onClick = { onSwitchRole(ProfileRole.OWNER) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (ownerSelected) ext.headerStart else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("switch_to_owner_profile")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HomeWork,
                                contentDescription = null,
                                tint = if (ownerSelected) Color.White else ext.headerStart,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Room Owner • ओनर",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (ownerSelected) Color.White else ext.headerStart,
                                maxLines = 1
                            )
                        }
                    }
                    val tenantSelected = !isOwner
                    Surface(
                        onClick = { onSwitchRole(ProfileRole.TENANT) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (tenantSelected) ext.headerEnd else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("switch_to_tenant_profile")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = if (tenantSelected) Color.White else ext.headerEnd,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Kirayedar • किरायेदार",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (tenantSelected) Color.White else ext.headerEnd,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Prominent Real Photo Card with Camera Badge Icon
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.4.dp, accent.copy(alpha = 0.5f)),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RoleProfileAvatar(
                    photoPath = profile.photoPath,
                    accentColor = accent,
                    avatarSize = 104.dp,
                    showCameraBadge = true,
                    contentDescription = if (isOwner) "Owner profile photo" else "Kirayedar profile photo",
                    onClick = { showPhotoChooser = true },
                    modifier = Modifier.testTag("role_profile_photo_avatar")
                )

                val hasPhoto = !profile.photoPath.isNullOrBlank()
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (hasPhoto) Color(0xFFECFDF5) else Color(0xFFFEF3C7)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (hasPhoto) Icons.Rounded.Verified else Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = if (hasPhoto) verifiedGreen else Color(0xFF92400E),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (hasPhoto) "Real Photo Added • असली फोटो जुड़ा ✓"
                            else "Add Your Real Photo • अपनी असली फोटो लगाएं",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (hasPhoto) verifiedGreen else Color(0xFF92400E)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onTakeCameraPhoto,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("role_profile_camera_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHindi) "कैमरा फोटो" else "Take Photo", maxLines = 1, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onPickGalleryPhoto,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, accent),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("role_profile_gallery_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHindi) "गैलरी फोटो" else "Gallery", maxLines = 1, fontWeight = FontWeight.Bold)
                    }
                }

                if (hasPhoto) {
                    TextButton(
                        onClick = onRemovePhoto,
                        modifier = Modifier.testTag("role_profile_remove_photo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = ext.dangerText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isHindi) "फोटो हटाएं" else "Remove Photo",
                            color = ext.dangerText,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        // Complete Personal / Identity Details Form
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isOwner) "Owner Details • मकान मालिक की जानकारी"
                    else "Tenant Details • किरायेदार की जानकारी",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = accent
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text(if (isOwner) "Full Name (Owner) • पूरा नाम" else "Full Name (Tenant) • पूरा नाम") },
                    leadingIcon = { Icon(imageVector = Icons.Rounded.Person, contentDescription = null, tint = accent) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("role_profile_name_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Mobile Number • मोबाइल नंबर") },
                    leadingIcon = { Icon(imageVector = Icons.Rounded.Phone, contentDescription = null, tint = accent) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("role_profile_phone_input")
                )

                OutlinedTextField(
                    value = cityAddress,
                    onValueChange = { cityAddress = it },
                    label = { Text(if (isOwner) "House Address & City • मकान का पूरा पता" else "Hometown / Address & City • पूरा पता व शहर") },
                    leadingIcon = { Icon(imageVector = Icons.Rounded.LocationOn, contentDescription = null, tint = accent) },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("role_profile_address_input")
                )

                OutlinedTextField(
                    value = occupationOrProperty,
                    onValueChange = { occupationOrProperty = it },
                    label = {
                        Text(
                            if (isOwner) "Property / House Name • मकान / भवन का नाम"
                            else "Occupation / Company / College • काम / पढ़ाई"
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (isOwner) Icons.Rounded.HomeWork else Icons.Rounded.WorkOutline,
                            contentDescription = null,
                            tint = accent
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("role_profile_occ_input")
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(imageVector = Icons.Rounded.Badge, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Identity Type (For Trust Badge) • पहचान प्रकार",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        idOptions.forEach { option ->
                            val selected = idType == option
                            Surface(
                                onClick = { idType = if (selected) "" else option },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) softBg else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, if (selected) accent else ext.subtleBorder),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (selected) {
                                        Icon(imageVector = Icons.Rounded.Check, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                                    }
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = idNumber,
                        onValueChange = { idNumber = it.take(18) },
                        label = {
                            Text(
                                if (idType.contains("PAN", ignoreCase = true)) "PAN Number (Private) • पैन नंबर"
                                else if (idType.contains("Aadhaar", ignoreCase = true)) "Aadhaar Number (Private) • आधार नंबर"
                                else "Document Number (Private) • डॉक्यूमेंट नंबर"
                            )
                        },
                        placeholder = { Text(if (idType.contains("PAN", ignoreCase = true)) "ABCDE1234F" else "XXXX XXXX XXXX") },
                        singleLine = true,
                        visualTransformation = if (showIdNumber) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(
                                onClick = { showIdNumber = !showIdNumber },
                                modifier = Modifier.testTag("toggle_id_number_visibility")
                            ) {
                                Icon(
                                    imageVector = if (showIdNumber) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showIdNumber) "Hide ID number" else "View your own ID number",
                                    tint = accent
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("role_profile_id_number_input")
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF0FDFA),
                        border = BorderStroke(1.dp, ext.headerEnd.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Privacy Protected • सिर्फ आप अपना असली नंबर देख सकते हैं",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF0F4C46)
                            )
                            Text(
                                text = "Others see: ${fullName.ifBlank { "Your Name" }} • ${maskDocumentNumber(idType, idNumber)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF1E635C)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = prefOrRules,
                    onValueChange = { prefOrRules = it },
                    label = {
                        Text(
                            if (isOwner) "House Rules / Tenant Preference • नियम (परिवार/छात्र)"
                            else "Budget & Room Preference • बजट व रूम टाइप"
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = aboutBio,
                    onValueChange = { aboutBio = it },
                    label = { Text(if (isOwner) "About You / Landlord Note • अपने बारे में" else "About You • अपने बारे में लिखें") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Save Profile CTA Button
        Button(
            onClick = {
                onSaveProfile(
                    RoleProfileData(
                        fullName = fullName.trim(),
                        phone = phone.trim(),
                        cityAddress = cityAddress.trim(),
                        occupationOrProperty = occupationOrProperty.trim(),
                        idType = idType,
                        idNumber = idNumber.trim(),
                        preferredBudgetOrRules = prefOrRules.trim(),
                        aboutBio = aboutBio.trim(),
                        photoPath = profile.photoPath
                    )
                )
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
            contentPadding = PaddingValues(vertical = 15.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("save_role_profile_button")
        ) {
            Icon(imageVector = Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isOwner) "Save Owner Profile • ओनर प्रोफाइल सेव करें"
                else "Save Kirayedar Profile • किरायेदार प्रोफाइल सेव करें",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }

        if (profile.isComplete) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null, tint = verifiedGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (isOwner) "Verified Owner Identity Active • ओनर पहचान सक्रिय"
                    else "Verified Kirayedar Identity Active • किरायेदार पहचान सक्रिय",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = verifiedGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showPhotoChooser) {
        AlertDialog(
            onDismissRequest = { showPhotoChooser = false },
            icon = {
                Icon(imageVector = Icons.Rounded.CameraAlt, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
            },
            title = {
                Text(
                    text = "Add Real Profile Photo • असली फोटो लगाएं",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isOwner) "Upload your real photo so tenants can recognize & trust you."
                        else "Upload your real photo to build trust with room owners.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textMuted,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = {
                            showPhotoChooser = false
                            onTakeCameraPhoto()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(imageVector = Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Take Photo with Camera • कैमरे से लें", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            showPhotoChooser = false
                            onPickGalleryPhoto()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, accent),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(imageVector = Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Choose from Gallery • गैलरी से चुनें", fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPhotoChooser = false }) {
                    Text(if (isHindi) "रद्द करें" else "Cancel")
                }
            }
        )
    }
}
