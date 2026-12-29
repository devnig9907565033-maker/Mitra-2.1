package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppUserEntity
import com.example.data.model.RoomAppointmentEntity
import com.example.data.model.RoomListingEntity
import com.example.data.model.SupportTicketEntity
import com.example.ui.theme.RoomMitraThemeDefaults
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val UsersHeroStart = Color(0xFF1A3A7A)
private val UsersHeroEnd = Color(0xFF008B8B)
private val UsersActiveGreen = Color(0xFF16A34A)
private val UsersActiveGreenBg = Color(0xFFDCFCE7)
private val UsersOwnerBlue = Color(0xFF1D4ED8)
private val UsersOwnerBlueBg = Color(0xFFDBEAFE)
private val UsersTenantTeal = Color(0xFF0F766E)
private val UsersTenantTealBg = Color(0xFFCCFBF1)
private val UsersNeutralBg = Color(0xFFF1F5F9)
private val UsersNeutralText = Color(0xFF334155)
private val UsersInfoBg = Color(0xFFEFF6FF)
private val UsersInfoBorder = Color(0xFFBFDBFE)
private val UsersInfoText = Color(0xFF1E3A8A)

private const val ACTIVE_WINDOW_MS = 15 * 60_000L

private fun normalizePhone10(raw: String?): String =
    raw.orEmpty().filter { it.isDigit() }.takeLast(10)

private fun maskPhoneDisplay(phoneKey: String): String {
    val clean = normalizePhone10(phoneKey)
    return if (clean.length == 10) "••••••${clean.takeLast(4)}" else "••••••"
}

@Composable
fun AdminAppUsersOverviewSection(
    appUsers: List<AppUserEntity>,
    listings: List<RoomListingEntity>,
    appointments: List<RoomAppointmentEntity>,
    tickets: List<SupportTicketEntity>,
    modifier: Modifier = Modifier
) {
    val ext = RoomMitraThemeDefaults.colors
    var showRecentActivity by remember { mutableStateOf(false) }
    val timeFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    val stats = remember(appUsers, listings, appointments, tickets) {
        val now = System.currentTimeMillis()
        val trackedOwnerPhones = appUsers
            .filter { it.role == "OWNER" || it.role == "BOTH" }
            .map { normalizePhone10(it.phoneKey) }
            .filter { it.length == 10 }
            .toSet()
        val listingOwnerPhones = listings
            .map { normalizePhone10(it.ownerPhone) }
            .filter { it.length == 10 }
            .toSet()
        val ownerPhones = trackedOwnerPhones + listingOwnerPhones

        val trackedTenantPhones = appUsers
            .filter { it.role == "TENANT" || it.role == "BOTH" }
            .map { normalizePhone10(it.phoneKey) }
            .filter { it.length == 10 }
            .toSet()
        val appointmentTenantPhones = appointments
            .map { normalizePhone10(it.tenantPhone) }
            .filter { it.length == 10 }
            .toSet()
        val tenantPhones = trackedTenantPhones + appointmentTenantPhones

        val trackedAllPhones = appUsers
            .map { normalizePhone10(it.phoneKey) }
            .filter { it.length == 10 }
            .toSet()
        val ticketPhones = tickets
            .map { normalizePhone10(it.userPhone) }
            .filter { it.length == 10 }
            .toSet()
        val allUniquePhones = trackedAllPhones + ownerPhones + tenantPhones + ticketPhones

        val activeNowCount = appUsers.count {
            it.isCurrentlyActive || (now - it.lastActiveAt) <= ACTIVE_WINDOW_MS
        }

        // Honest on-device install count: current installation is at least 1, or unique tracked accounts if more
        val trackedInstalls = maxOf(appUsers.size, 1)

        UserOverviewStats(
            totalInstalls = trackedInstalls,
            activeNow = activeNowCount,
            totalPeople = maxOf(allUniquePhones.size, trackedInstalls),
            ownerCount = ownerPhones.size,
            tenantCount = tenantPhones.size,
            bothCount = ownerPhones.intersect(tenantPhones).size,
            listingOwners = listingOwnerPhones.size
        )
    }

    val sortedUsers = remember(appUsers) {
        appUsers.sortedByDescending { it.lastActiveAt }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_users_overview_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Group,
                contentDescription = "Users and Installs Overview",
                tint = UsersHeroStart,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "App Installs & Users • इंस्टॉल और यूज़र रिपोर्ट",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Hero Banner Card showing Total People + Active Status Pill
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(UsersHeroStart, UsersHeroEnd)))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "कुल लोग / यूज़र (Total People)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Text(
                            text = stats.totalPeople.toString(),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 34.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "इस डिवाइस का वास्तविक रिकॉर्ड (Real Local Count)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (stats.activeNow > 0) Color(0xFF4ADE80) else Color(0xFFCBD5E1))
                            )
                            Text(
                                text = "${stats.activeNow} चालू (Active)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // 4 KPI Tiles (2x2 Grid)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UsersStatTile(
                label = "कुल इंस्टॉल",
                sublabel = "On-Device Installs",
                value = stats.totalInstalls.toString(),
                icon = Icons.Rounded.DownloadDone,
                tint = UsersHeroStart,
                bg = UsersOwnerBlueBg.copy(alpha = 0.55f),
                modifier = Modifier.weight(1f)
            )
            UsersStatTile(
                label = "अभी चला रहे हैं",
                sublabel = "Active Now (15m)",
                value = stats.activeNow.toString(),
                icon = Icons.Rounded.WifiTethering,
                tint = UsersActiveGreen,
                bg = UsersActiveGreenBg.copy(alpha = 0.7f),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UsersStatTile(
                label = "मकान मालिक",
                sublabel = "Room Owners",
                value = stats.ownerCount.toString(),
                icon = Icons.Rounded.HomeWork,
                tint = UsersOwnerBlue,
                bg = UsersOwnerBlueBg.copy(alpha = 0.65f),
                modifier = Modifier.weight(1f)
            )
            UsersStatTile(
                label = "किरायेदार",
                sublabel = "Tenants / Kirayedar",
                value = stats.tenantCount.toString(),
                icon = Icons.Rounded.PersonSearch,
                tint = UsersTenantTeal,
                bg = UsersTenantTealBg.copy(alpha = 0.75f),
                modifier = Modifier.weight(1f)
            )
        }

        // Role Breakdown + Expandable Recent User Activity
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { showRecentActivity = !showRecentActivity }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("toggle_recent_users_activity"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "हाल की यूज़र एक्टिविटी (Recent Activity)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${sortedUsers.size} लॉगिन अकाउंट रिकॉर्ड • फोन नंबर सुरक्षित (मास्क)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = if (showRecentActivity) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (showRecentActivity) "Hide user list" else "Show user list",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedVisibility(visible = showRecentActivity) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HorizontalDivider(color = ext.subtleBorder)
                        if (sortedUsers.isEmpty()) {
                            Text(
                                text = "अभी इस डिवाइस पर कोई अतिरिक्त लॉगिन गतिविधि दर्ज नहीं है।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            sortedUsers.forEachIndexed { idx, user ->
                                val isActive = user.isCurrentlyActive ||
                                    (System.currentTimeMillis() - user.lastActiveAt) <= ACTIVE_WINDOW_MS
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (isActive) UsersActiveGreen else Color(0xFF94A3B8))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = buildString {
                                                append(maskPhoneDisplay(user.phoneKey))
                                                if (user.displayName.isNotBlank()) {
                                                    append(" • ")
                                                    append(user.displayName)
                                                }
                                            },
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "लॉगिन: ${user.loginCount} बार • अंतिम सक्रिय: ${timeFormat.format(Date(user.lastActiveAt))}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    RoleBadgeChip(role = user.role)
                                }
                                if (idx != sortedUsers.lastIndex) {
                                    HorizontalDivider(color = ext.subtleBorder.copy(alpha = 0.6f))
                                }
                            }
                        }
                        if (stats.bothCount > 0) {
                            Text(
                                text = "नोट: ${stats.bothCount} यूज़र ने मकान मालिक और किरायेदार दोनों भूमिकाओं का उपयोग किया है।",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                            )
                        } else {
                            Spacer(modifier = Modifier.size(6.dp))
                        }
                    }
                }
            }
        }

        // Transparent Real-Data Notice
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = UsersInfoBg,
            border = BorderStroke(1.dp, UsersInfoBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = UsersInfoText,
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(16.dp)
                )
                Text(
                    text = "नोट: ये आंकड़े इस फोन पर दर्ज वास्तविक डेटा (Real Local Data) पर आधारित हैं — कोई नकली संख्या नहीं दिखाई जाती। पूरे भारत में Play Store इंस्टॉल और लाइव सभी यूज़र्स की संख्या देखने के लिए Firebase Cloud Sync या Google Play Console Analytics जोड़ना आवश्यक है।",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                    color = UsersInfoText
                )
            }
        }
    }
}

private data class UserOverviewStats(
    val totalInstalls: Int,
    val activeNow: Int,
    val totalPeople: Int,
    val ownerCount: Int,
    val tenantCount: Int,
    val bothCount: Int,
    val listingOwners: Int
)

@Composable
private fun UsersStatTile(
    label: String,
    sublabel: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    val ext = RoomMitraThemeDefaults.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.subtleBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = sublabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RoleBadgeChip(role: String) {
    val (label, bg, fg) = when (role.uppercase(Locale.US)) {
        "OWNER" -> Triple("मालिक", UsersOwnerBlueBg, UsersOwnerBlue)
        "TENANT" -> Triple("किरायेदार", UsersTenantTealBg, UsersTenantTeal)
        "BOTH" -> Triple("दोनों", UsersActiveGreenBg, UsersActiveGreen)
        else -> Triple("यूज़र", UsersNeutralBg, UsersNeutralText)
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}
