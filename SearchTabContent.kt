package com.example.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.RoleProfileData
import com.example.data.local.maskDocumentNumber
import com.example.data.model.LocalizedCopy
import com.example.data.model.MitraV2Copy
import com.example.data.model.PaymentCopy
import com.example.data.model.RoomAppointmentEntity
import com.example.data.model.RoomListingEntity
import com.example.data.model.formatRupees
import com.example.location.GeoPoint
import com.example.ui.components.FilterBarCard
import com.example.ui.components.QrImagePreview
import com.example.ui.components.RoleProfileAvatar
import com.example.ui.components.RoomCard
import com.example.ui.state.RoomFilterState
import com.example.ui.theme.RoomMitraThemeDefaults

@Composable
fun SearchTabContent(
    rooms: List<RoomListingEntity>,
    distancesKm: Map<Long, Double>,
    currentLocation: GeoPoint,
    unlockFeeInr: Int,
    radiusKm: Int,
    radiusModuleEnabled: Boolean,
    chatCallEnabled: Boolean,
    isSessionPaid: Boolean,
    bookedRoomIds: Set<Long>,
    adminQrPath: String?,
    filters: RoomFilterState,
    messageCounts: Map<Long, Int>,
    copy: LocalizedCopy,
    v2: MitraV2Copy,
    paymentCopy: PaymentCopy,
    isWideScreen: Boolean,
    maxWidthDp: Dp,
    onRequestGps: () -> Unit,
    onQueryChange: (String) -> Unit,
    onStateSelected: (String) -> Unit,
    onRoomTypeSelected: (String) -> Unit,
    onToggleRadiusFilter: () -> Unit,
    onReset: () -> Unit,
    onCardClick: (RoomListingEntity) -> Unit,
    onToggleSave: (RoomListingEntity) -> Unit,
    onUnlockClick: () -> Unit,
    onChatClick: (RoomListingEntity) -> Unit,
    onCallClick: (RoomListingEntity) -> Unit,
    onBookClick: (RoomListingEntity) -> Unit,
    onReportClick: (RoomListingEntity) -> Unit,
    tenantProfile: RoleProfileData = RoleProfileData(),
    onOpenTenantProfile: () -> Unit = {},
    appointments: List<RoomAppointmentEntity> = emptyList(),
    onCallOwnerPhone: (String) -> Unit = {},
    isBookedByMe: (RoomListingEntity) -> Boolean = { it.id in bookedRoomIds },
    onOpenOwnerStudio: () -> Unit = {},
    onDeleteAppointment: (RoomAppointmentEntity) -> Unit = {},
    showPostRoomCta: Boolean = true
) {
    val ext = RoomMitraThemeDefaults.colors
    var showFilters by remember { mutableStateOf(false) }
    var pendingDeleteAppt by remember { mutableStateOf<RoomAppointmentEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Breadcrumb & Heading matching Screenshot 2
        item(key = "search_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxWidthDp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Kirayedar Only • किरायेदार के लिए > Nearby Rooms",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Find Room Near You • नियर लोकेशन पर रूम खोजें",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { showFilters = !showFilters },
                        modifier = Modifier.testTag("toggle_filters_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Tune, contentDescription = "Filters", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Filter")
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                // Compact Kirayedar Profile Card with Real Photo Avatar + Camera Icon
                Surface(
                    onClick = onOpenTenantProfile,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.1.dp, ext.headerEnd.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tenant_search_profile_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RoleProfileAvatar(
                            photoPath = tenantProfile.photoPath,
                            accentColor = ext.headerEnd,
                            avatarSize = 44.dp,
                            showCameraBadge = true,
                            contentDescription = "Kirayedar profile photo"
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tenantProfile.fullName.ifBlank { "My Kirayedar Profile • मेरी प्रोफाइल" },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = ext.headerEnd,
                                maxLines = 1
                            )
                            Text(
                                text = if (tenantProfile.isComplete) {
                                    "Photo & details saved • फोटो व जानकारी बदलें"
                                } else {
                                    "Tap to add your real photo & tenant details • अपनी फोटो लगाएं"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textMuted,
                                maxLines = 1
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFEAF7F5)
                        ) {
                            Text(
                                text = if (tenantProfile.isComplete) "Edit" else "Profile",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.headerEnd,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Tenant Booked Appointments showing full Owner details (after ₹10 payment)
        if (appointments.isNotEmpty() && isSessionPaid) {
            item(key = "tenant_booked_appointments") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = maxWidthDp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(imageVector = Icons.Rounded.EventAvailable, contentDescription = null, tint = ext.headerEnd, modifier = Modifier.size(18.dp))
                        Text(
                            text = "My Appointments • मेरे अपॉइंटमेंट (${appointments.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    appointments.take(5).forEach { appt ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFECFDF5),
                            border = BorderStroke(1.dp, ext.callButtonBg.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${appt.roomTitle} • ${formatRupees(appt.roomRent)}/mo",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color(0xFF14532D)
                                    )
                                    Text(
                                        text = "Owner: ${appt.ownerName} • ${appt.ownerPhone}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ext.callButtonBg
                                    )
                                    Text(
                                        text = "${appt.ownerProperty} • ${appt.ownerAddress}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF166534)
                                    )
                                    val safeOwnerMasked = appt.ownerMaskedDoc.ifBlank {
                                        maskDocumentNumber(appt.ownerIdType, "")
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shield,
                                            contentDescription = "Masked Owner ID",
                                            tint = Color(0xFF1A3A7A),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "Owner ID: $safeOwnerMasked",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF1A3A7A)
                                        )
                                    }
                                    Text(
                                        text = "Your name & masked doc sent to owner ✓",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ext.callButtonBg
                                    )
                                }
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Button(
                                        onClick = { onCallOwnerPhone(appt.ownerPhone) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ext.callButtonBg),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(imageVector = Icons.Rounded.Call, contentDescription = "Call Owner", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = { pendingDeleteAppt = appt },
                                        modifier = Modifier.testTag("tenant_delete_appointment_${appt.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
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

        // Screenshot 2 hero QR card: "Unlock Rooms Near You (5 km)"
        item(key = "unlock_card") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, ext.headerEnd.copy(alpha = 0.7f)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxWidthDp)
                    .testTag("tenant_unlock_qr_card")
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Curved corner accent swooshes
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = ext.headerStart.copy(alpha = 0.12f),
                            radius = size.width * 0.28f,
                            center = Offset(size.width * 0.96f, size.height * 0.08f)
                        )
                        drawCircle(
                            color = ext.headerEnd.copy(alpha = 0.18f),
                            radius = size.width * 0.20f,
                            center = Offset(size.width * 0.98f, size.height * 0.26f)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top Row: Lock icon + Unlock title + GPS refresh button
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
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFFEF3C7),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = Color(0xFF78350F),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Unlock Rooms Near You ($radiusKm km)",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "अपने आस-पास के रूम देखें • ${currentLocation.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.textMuted
                                    )
                                }
                            }
                            TextButton(
                                onClick = onRequestGps,
                                modifier = Modifier.testTag("search_gps_button")
                            ) {
                                Icon(imageVector = Icons.Rounded.MyLocation, contentDescription = "GPS", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("GPS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                        }

                        // Framed QR + "Scan & Pay ₹10 (One-Time Unlock) ₹10 भुगतान करें"
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.subtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                QrImagePreview(
                                    qrFilePath = adminQrPath,
                                    emptyText = "UPI QR",
                                    modifier = Modifier
                                        .size(86.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, ext.subtleBorder, RoundedCornerShape(10.dp))
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Scan & Pay",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFFFDE68A)
                                        ) {
                                            Text(
                                                text = "₹$unlockFeeInr",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                                color = Color(0xFF451A03),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "(One-Time Unlock)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "₹$unlockFeeInr भुगतान करें",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // UPI App Badges Row matching Screenshot 2
                        Text(
                            text = "UPI Payment • scan with any app",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.textMuted
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UpiBadgePill("GPay", Color(0xFFE8F0FE), Color(0xFF1967D2))
                            UpiBadgePill("PhonePe", Color(0xFFF3E8FF), Color(0xFF5F259F))
                            UpiBadgePill("Paytm", Color(0xFFE0F2FE), Color(0xFF002970))
                            UpiBadgePill("BHIM UPI", Color(0xFFECFDF5), Color(0xFF047857))
                        }

                        // Payment Status Strip OR Unlock CTA Button
                        if (isSessionPaid) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFECFDF5),
                                border = BorderStroke(1.dp, Color(0xFF6EE7B7)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF16A34A)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Verified",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Payment Verified • भुगतान सफल",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color(0xFF14532D)
                                        )
                                        Text(
                                            text = "All $radiusKm km room contacts unlocked! • इस लॉगिन में $radiusKm किमी के सभी रूम मालिकों से कॉल/चैट करें",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF166534)
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "1 बार ₹$unlockFeeInr पेमेंट करें और इस लॉगिन में $radiusKm किमी के सभी रूम व मालिकों के नंबर अनलॉक करें (लॉगआउट के बाद नए लॉगिन पर दोबारा पेमेंट होगा)।",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = onUnlockClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ext.headerStart,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("search_unlock_cta")
                            ) {
                                Text(
                                    text = "Pay ₹$unlockFeeInr Once & Unlock • ₹$unlockFeeInr भुगतान सत्यापित करें",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Expandable Filter Bar Card
        item(key = "filter_bar_wrapper") {
            AnimatedVisibility(visible = showFilters || filters.isActive) {
                FilterBarCard(
                    filters = filters,
                    radiusKm = radiusKm,
                    radiusModuleEnabled = radiusModuleEnabled,
                    resultCount = rooms.size,
                    copy = copy,
                    v2 = v2,
                    onQueryChange = onQueryChange,
                    onStateSelected = onStateSelected,
                    onRoomTypeSelected = onRoomTypeSelected,
                    onToggleRadiusFilter = onToggleRadiusFilter,
                    onReset = onReset,
                    modifier = Modifier.widthIn(max = maxWidthDp)
                )
            }
        }

        // Section Heading with live Vacant • Booked counts
        item(key = "results_heading") {
            val vacantCount = rooms.count { !it.isBooked }
            val bookedCount = rooms.size - vacantCount
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxWidthDp)
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Rooms within $radiusKm km (${rooms.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFEEF4FF),
                    border = BorderStroke(1.dp, ext.headerStart.copy(alpha = 0.25f)),
                    modifier = Modifier.testTag("search_status_counts_pill")
                ) {
                    Text(
                        text = "$vacantCount Vacant • $bookedCount Booked",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ext.headerStart,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Room Cards
        if (rooms.isEmpty()) {
            item(key = "empty_search") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .widthIn(max = maxWidthDp)
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Rounded.SearchOff, contentDescription = null, tint = ext.headerStart, modifier = Modifier.size(38.dp))
                        if (!filters.isActive) {
                            Text(
                                text = "अभी कोई रियल रूम पोस्ट नहीं हुआ है",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "यह बिल्कुल फ्रेश ऐप है — यहाँ कोई फर्जी रूम या फर्जी ऐड नहीं दिखाया जाता। केवल असली फोटो व पते वाले रूम ही दिखेंगे।",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textMuted,
                                textAlign = TextAlign.Center
                            )
                            if (showPostRoomCta) {
                                Button(
                                    onClick = onOpenOwnerStudio,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ext.headerStart),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("empty_state_add_room_button")
                                ) {
                                    Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("पहला रियल रूम जोड़ें • Post Real Room")
                                }
                            }
                        } else {
                            Text(copy.emptySearchTitle, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                            Text(copy.emptySearchSubtitle, style = MaterialTheme.typography.bodySmall, color = ext.textMuted, textAlign = TextAlign.Center)
                            Button(onClick = onReset, shape = RoundedCornerShape(10.dp), modifier = Modifier.heightIn(min = 48.dp)) {
                                Text(copy.resetFilters)
                            }
                        }
                    }
                }
            }
        } else if (isWideScreen) {
            val rows = rooms.chunked(2)
            items(rows, key = { pair -> pair.joinToString("-") { it.id.toString() } }) { rowRooms ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = maxWidthDp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowRooms.forEach { room ->
                        val bookedByMe = isBookedByMe(room)
                        RoomCard(
                            room = room,
                            distanceKm = distancesKm[room.id],
                            unlockFeeInr = unlockFeeInr,
                            isSessionPaid = isSessionPaid,
                            isBooked = room.isBooked || room.id in bookedRoomIds,
                            chatCallEnabled = chatCallEnabled,
                            userMessageCount = messageCounts[room.id] ?: 0,
                            copy = copy,
                            v2 = v2,
                            paymentCopy = paymentCopy,
                            onCardClick = { onCardClick(room) },
                            onToggleSave = { onToggleSave(room) },
                            onUnlockClick = onUnlockClick,
                            onChatClick = { onChatClick(room) },
                            onCallClick = { onCallClick(room) },
                            onBookClick = { onBookClick(room) },
                            onReportClick = { onReportClick(room) },
                            modifier = Modifier.weight(1f),
                            isBookedByMe = bookedByMe,
                            isBookedByOther = room.isBooked && !bookedByMe
                        )
                    }
                    if (rowRooms.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        } else {
            items(rooms, key = { it.id }) { room ->
                val bookedByMe = isBookedByMe(room)
                RoomCard(
                    room = room,
                    distanceKm = distancesKm[room.id],
                    unlockFeeInr = unlockFeeInr,
                    isSessionPaid = isSessionPaid,
                    isBooked = room.isBooked || room.id in bookedRoomIds,
                    chatCallEnabled = chatCallEnabled,
                    userMessageCount = messageCounts[room.id] ?: 0,
                    copy = copy,
                    v2 = v2,
                    paymentCopy = paymentCopy,
                    onCardClick = { onCardClick(room) },
                    onToggleSave = { onToggleSave(room) },
                    onUnlockClick = onUnlockClick,
                    onChatClick = { onChatClick(room) },
                    onCallClick = { onCallClick(room) },
                    onBookClick = { onBookClick(room) },
                    onReportClick = { onReportClick(room) },
                    modifier = Modifier.widthIn(max = maxWidthDp),
                    isBookedByMe = bookedByMe,
                    isBookedByOther = room.isBooked && !bookedByMe
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    pendingDeleteAppt?.let { appt ->
        AlertDialog(
            onDismissRequest = { pendingDeleteAppt = null },
            title = { Text("अपॉइंटमेंट हटाएं? • Delete Appointment?") },
            text = { Text("क्या आप \"${appt.roomTitle}\" का अपॉइंटमेंट रद्द करके हटाना चाहते हैं?") },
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
}

@Composable
private fun UpiBadgePill(label: String, bg: Color, textColor: Color) {
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = textColor,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}
