package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.maskDocumentNumber
import com.example.data.model.LocalizedCopy
import com.example.data.model.MitraV2Copy
import com.example.data.model.PaymentCopy
import com.example.data.model.RoomListingEntity
import com.example.data.model.formatRupees
import com.example.location.LocationHelper
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.RoomMitraThemeDefaults

@Composable
fun RoomListingPhoto(
    room: RoomListingEntity,
    photoIndex: Int = 0,
    modifier: Modifier = Modifier
) {
    val path = room.uploadedPhotoPaths.getOrNull(photoIndex)
    val bitmap by ImageUtils.rememberScaledBitmap(path, maxDim = 640)
    if (bitmap != null) {
        Image(
            bitmap = bitmap!!,
            contentDescription = room.title,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = room.resolveDrawableRes()),
            contentDescription = room.title,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

/**
 * Compact horizontal Room Card closely matching Screenshot 2:
 * Photo on left with green "Verified ✓ • X km away" pill, details + rent on right,
 * amenity chips row, owner phone strip (locked until paid), and green Call + blue Chat buttons.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoomCard(
    room: RoomListingEntity,
    distanceKm: Double?,
    unlockFeeInr: Int,
    isSessionPaid: Boolean,
    isBooked: Boolean,
    chatCallEnabled: Boolean,
    userMessageCount: Int,
    copy: LocalizedCopy,
    v2: MitraV2Copy,
    paymentCopy: PaymentCopy,
    onCardClick: () -> Unit,
    onToggleSave: () -> Unit,
    onUnlockClick: () -> Unit,
    onChatClick: () -> Unit,
    onCallClick: () -> Unit,
    onBookClick: () -> Unit,
    onReportClick: () -> Unit,
    modifier: Modifier = Modifier,
    isBookedByMe: Boolean = isBooked,
    isBookedByOther: Boolean = room.isBooked && !isBookedByMe
) {
    val ext = RoomMitraThemeDefaults.colors
    val greenCall = Color(0xFF1F7A3E)
    val verifiedGreen = Color(0xFF2E7D32)
    val bookedAmber = Color(0xFFB45309)
    val bookedBg = Color(0xFFFEF3C7)
    val deepBlueChat = Color(0xFF163A7A)
    val canViewPrivateDetails = (isSessionPaid && !isBookedByOther) || isBookedByMe
    val heartTint by animateColorAsState(
        targetValue = if (room.isSaved) ext.favoriteTint else Color.White,
        animationSpec = spring(stiffness = 500f),
        label = "heart_tint"
    )

    Surface(
        onClick = onCardClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(
            width = if (room.isBooked) 1.3.dp else 1.dp,
            color = when {
                isBookedByOther -> bookedAmber.copy(alpha = 0.55f)
                isBookedByMe -> verifiedGreen.copy(alpha = 0.6f)
                else -> ext.subtleBorder
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("room_card_${room.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Horizontal Row: Photo Left + Details Right (Screenshot 2 layout)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 128.dp, height = 112.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    RoomListingPhoto(
                        room = room,
                        modifier = Modifier.fillMaxSize()
                    )

                    if (isBookedByOther) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF0F172A).copy(alpha = 0.52f))
                        )
                    }

                    // Top home-status badge: BOOKED vs BOOKED BY YOU vs VACANT
                    val badgeColor = when {
                        isBookedByOther -> bookedAmber
                        isBookedByMe -> Color(0xFF15803D)
                        else -> verifiedGreen
                    }
                    val badgeText = when {
                        isBookedByOther -> "BOOKED • बुक है"
                        isBookedByMe -> "BOOKED BY YOU ✓"
                        distanceKm != null -> "VACANT • ${LocationHelper.formatDistance(distanceKm).replace(" away", "")}"
                        else -> "VACANT • खाली है"
                    }
                    Surface(
                        shape = RoundedCornerShape(bottomEnd = 8.dp),
                        color = badgeColor.copy(alpha = 0.95f),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (room.isBooked) Icons.Rounded.Home else Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp
                                ),
                                color = Color.White
                            )
                        }
                    }

                    // Subtle Favorite toggle in bottom-right corner of photo (48dp touch area)
                    Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                        IconButton(
                            onClick = onToggleSave,
                            modifier = Modifier.testTag("save_room_${room.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.45f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (room.isSaved) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = if (room.isSaved) "Remove from saved" else "Save room",
                                    tint = heartTint,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Right Column: Title, Locality, Rent, Deposit
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "${room.title} • ${room.roomType}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            lineHeight = 18.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val fullRoomAddress = buildString {
                        append("${room.locality}, ${room.city}, ${room.state}")
                        if (room.landmark.isNotBlank()) append(" • ${room.landmark}")
                    }
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = "Room address",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(13.dp)
                        )
                        Text(
                            text = fullRoomAddress,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${formatRupees(room.rentPerMonth)}/month • ${formatRupees(room.rentPerMonth)}/महीना",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        ),
                        color = verifiedGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (room.deposit == 0) "No deposit / सुरक्षा जमा: ₹0" else "${copy.depositLabel}: ${formatRupees(room.deposit)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = when {
                            isBookedByOther -> bookedBg
                            isBookedByMe -> Color(0xFFDCFCE7)
                            else -> Color(0xFFECFDF5)
                        }
                    ) {
                        Text(
                            text = when {
                                isBookedByOther -> "BOOKED • बुक हो चुका है"
                                isBookedByMe -> "BOOKED BY YOU • आपने बुक किया ✓"
                                else -> "VACANT • खाली है"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            color = when {
                                isBookedByOther -> bookedAmber
                                else -> verifiedGreen
                            },
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Middle Row: Amenity Pill Chips matching Screenshot 2
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AmenityPillChip(label = room.roomType)
                room.tags.take(4).forEach { tag ->
                    AmenityPillChip(label = tag)
                }
            }

            HorizontalDivider(color = ext.subtleBorder, thickness = 1.dp)

            // Strict Privacy Branch for rooms booked by ANOTHER tenant
            if (isBookedByOther) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bookedBg,
                    border = BorderStroke(1.dp, bookedAmber.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booked_privacy_banner_${room.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Booked room privacy",
                            tint = bookedAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "This room is already booked • यह रूम बुक हो चुका है। इसकी जानकारी केवल बुक करने वाले किरायेदार को दिखेगी।",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 16.sp
                            ),
                            color = Color(0xFF78350F)
                        )
                    }
                }
            } else {
                // Owner Row with Avatar + Lock/Unlock dot + Phone + Masked ID pill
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
                        Box(modifier = Modifier.size(38.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = room.ownerName,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(15.dp)
                                    .clip(CircleShape)
                                    .background(if (canViewPrivateDetails) verifiedGreen else ext.goldBannerEnd)
                                    .align(Alignment.BottomEnd),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (canViewPrivateDetails) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(9.dp)
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "${copy.ownerPrefix}: ${room.ownerName}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (canViewPrivateDetails) {
                                    "${room.ownerPhone} • (अनलॉक संपर्क)"
                                } else {
                                    "Details locked • Pay ₹$unlockFeeInr to view & chat"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (canViewPrivateDetails) verifiedGreen else ext.mitraNoteIcon,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (canViewPrivateDetails) {
                                val safeOwnerMaskedDoc = room.ownerMaskedDoc.ifBlank {
                                    maskDocumentNumber(room.ownerIdType, "")
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = "Masked ID",
                                        tint = deepBlueChat,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "ID: $safeOwnerMaskedDoc",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.sp
                                        ),
                                        color = deepBlueChat,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    IconButton(
                        onClick = onReportClick,
                        modifier = Modifier.testTag("report_room_${room.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = v2.reportRoomLabel,
                            tint = ext.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Action Buttons: Pay ₹10 to view vacant room details OR Call/Chat
                if (!canViewPrivateDetails) {
                    Button(
                        onClick = onUnlockClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ext.goldBannerEnd, contentColor = Color.White),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("unlock_room_${room.id}")
                    ) {
                        Icon(imageVector = Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Pay ₹$unlockFeeInr to View Details & Chat",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onCallClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = greenCall, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("call_room_${room.id}")
                        ) {
                            Icon(imageVector = Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Call Now / कॉल करें",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (chatCallEnabled) {
                            Button(
                                onClick = onChatClick,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = deepBlueChat, contentColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("chat_room_${room.id}")
                            ) {
                                Icon(imageVector = Icons.Rounded.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (userMessageCount > 0) "Chat / चैट ($userMessageCount)" else "Chat / चैट",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, ext.subtleBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("chat_blocked_badge_${room.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Chat blocked",
                                        tint = ext.textMuted,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "चैट ब्लॉक है",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ext.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AmenityPillChip(label: String) {
    val ext = RoomMitraThemeDefaults.colors
    val icon = when {
        label.contains("wifi", ignoreCase = true) -> Icons.Rounded.Wifi
        label.contains("water", ignoreCase = true) || label.contains("ro", ignoreCase = true) -> Icons.Rounded.WaterDrop
        label.contains("power", ignoreCase = true) || label.contains("24x7", ignoreCase = true) -> Icons.Rounded.Bolt
        else -> Icons.Rounded.CheckCircle
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, ext.subtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun MitraNoteBox(
    label: String,
    ownerName: String,
    note: String,
    modifier: Modifier = Modifier
) {
    val extendedColors = RoomMitraThemeDefaults.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(extendedColors.mitraNoteBg)
            .drawBehind {
                val stroke = Stroke(
                    width = 1.3.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
                drawRoundRect(
                    color = extendedColors.mitraNoteBorder,
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    style = stroke
                )
            }
            .padding(horizontal = 11.dp, vertical = 9.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.VolunteerActivism,
                    contentDescription = label,
                    tint = extendedColors.mitraNoteIcon,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "$label • $ownerName",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = extendedColors.mitraNoteText
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "“$note”",
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                color = extendedColors.mitraNoteText
            )
        }
    }
}
