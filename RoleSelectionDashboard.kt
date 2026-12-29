package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.ui.state.ProfileRole
import com.example.ui.theme.RoomMitraThemeDefaults

@Composable
fun RoleSelectionDashboard(
    phoneNumber: String,
    language: AppLanguage,
    totalLiveRooms: Int,
    myListingsCount: Int,
    isSessionPaid: Boolean,
    sadasyataEnabled: Boolean,
    aiFraudEnabled: Boolean,
    locationLabel: String,
    onSelectOwner: () -> Unit,
    onSelectTenant: () -> Unit,
    onOpenMembership: () -> Unit,
    onOpenSupport: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    lockedRole: ProfileRole? = null,
    isAdminUser: Boolean = false
) {
    val ext = RoomMitraThemeDefaults.colors
    val navy = ext.headerStart
    val teal = ext.headerEnd
    val goldStart = ext.goldBannerStart
    val goldEnd = ext.goldBannerEnd

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Greeting Header matching Screenshot 1
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "Namaste! नमस्ते!",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (phoneNumber.contains("@")) {
                    "Welcome to Mitra • मित्र में आपका स्वागत है ($phoneNumber)"
                } else {
                    "Welcome to Mitra • मित्र में आपका स्वागत है (+91 $phoneNumber)"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val showBoth = isAdminUser || lockedRole == null
        val showOwnerOnly = !showBoth && lockedRole == ProfileRole.OWNER
        val showTenantOnly = !showBoth && lockedRole == ProfileRole.TENANT

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (showBoth) {
                Text(
                    text = "Who are you looking as?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "आप किस रूप में जुड़ना चाहते हैं? (चयन से पहले पूरी प्रोफाइल अनिवार्य है)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val badgeBg = if (showOwnerOnly) Color(0xFFEEF4FF) else Color(0xFFEAF7F5)
                val badgeColor = if (showOwnerOnly) navy else teal
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = badgeBg,
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("locked_role_dashboard_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Role locked",
                            tint = badgeColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (showOwnerOnly) {
                                "रूम ओनर खाता लॉक है • Only Room Owner Mode Active"
                            } else {
                                "किरायेदार खाता लॉक है • Only Tenant Mode Active"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = badgeColor
                        )
                    }
                }
            }
        }

        if (showBoth) {
            // Two SIDE-BY-SIDE vertical role cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SideBySideRoleCard(
                    titleLine1 = "Room Owner",
                    titleLine2 = "रूम ओनर",
                    subtitle = "Post room only (5 FREE) /\nकेवल रूम पोस्ट करें (5 फ्री)",
                    accentColor = navy,
                    swooshPrimary = navy,
                    swooshSecondary = teal,
                    illustration = { OwnerKeyHouseGraphic(navy = navy, gold = goldStart) },
                    onClick = onSelectOwner,
                    testTag = "role_owner_card",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                SideBySideRoleCard(
                    titleLine1 = "Kirayedar / Tenant",
                    titleLine2 = "किरायेदार",
                    subtitle = "Find room near you /\nनियर लोकेशन पर रूम खोजें",
                    accentColor = teal,
                    swooshPrimary = goldStart,
                    swooshSecondary = teal,
                    illustration = { TenantSearchBuildingGraphic(navy = navy, teal = teal) },
                    onClick = onSelectTenant,
                    testTag = "role_tenant_card",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        } else if (showOwnerOnly) {
            SideBySideRoleCard(
                titleLine1 = "Room Owner Dashboard",
                titleLine2 = "रूम ओनर डैशबोर्ड ($myListingsCount रूम)",
                subtitle = "अपने रूम जोड़ें, एडिट करें और अपॉइंटमेंट संभालें • Manage your real rooms & appointments",
                accentColor = navy,
                swooshPrimary = navy,
                swooshSecondary = teal,
                illustration = { OwnerKeyHouseGraphic(navy = navy, gold = goldStart) },
                onClick = onSelectOwner,
                testTag = "role_owner_card",
                modifier = Modifier.fillMaxWidth()
            )
        } else if (showTenantOnly) {
            SideBySideRoleCard(
                titleLine1 = "Kirayedar / Tenant Dashboard",
                titleLine2 = "किरायेदार डैशबोर्ड",
                subtitle = "नियर लोकेशन पर असली रूम खोजें और अपॉइंटमेंट बुक करें • Find verified rooms near you",
                accentColor = teal,
                swooshPrimary = goldStart,
                swooshSecondary = teal,
                illustration = { TenantSearchBuildingGraphic(navy = navy, teal = teal) },
                onClick = onSelectTenant,
                testTag = "role_tenant_card",
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Highlighted Royal Blue + Metallic Gold Sadasyata Banner directly below the 2 cards
        if (sadasyataEnabled) {
            Surface(
                onClick = onOpenMembership,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(2.dp, goldStart),
                shadowElevation = 5.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sadasyata_golden_banner")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF172C66), Color(0xFF23408E))
                            )
                        )
                ) {
                    // Gold curved corner accent swooshes
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val w = size.width
                        val h = size.height
                        drawCircle(
                            color = goldStart.copy(alpha = 0.25f),
                            radius = h * 0.95f,
                            center = Offset(w * 0.98f, h * 0.05f)
                        )
                        val swoosh = Path().apply {
                            moveTo(w * 0.65f, 0f)
                            quadraticTo(w * 0.78f, h * 0.55f, w, h * 0.25f)
                            lineTo(w, 0f)
                            close()
                        }
                        drawPath(
                            path = swoosh,
                            brush = Brush.linearGradient(
                                colors = listOf(goldStart.copy(alpha = 0.85f), goldEnd.copy(alpha = 0.55f))
                            )
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Golden Crown/Medal Badge
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(colors = listOf(Color(0xFFFDE68A), goldStart, goldEnd))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = "Sadasyata Gold Badge",
                                tint = Color(0xFF5A2E00),
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Sadasyata (सदस्यता)",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                ),
                                color = Color(0xFFFDE047)
                            )
                            Text(
                                text = "Premium Membership Plans / प्रीमियम सदस्यता प्लान",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White
                            )
                            Text(
                                text = "Explore exclusive tenant & owner benefits • विशेष फायदे देखें",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.86f)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Brush.horizontalGradient(listOf(Color(0xFFFACC15), goldEnd)))
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = "Explore / देखें →",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color(0xFF3E1F00)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Kirayedar-Only Nearby Room Search Card (STRICTLY hidden when locked as Room Owner)
        if (isAdminUser || lockedRole != ProfileRole.OWNER) {
            Surface(
                onClick = onSelectTenant,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.subtleBorder),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_quick_search_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Find Room Near You • रूम खोजें",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "For Kirayedar • अपने नियर लोकेशन पर $totalLiveRooms रूम देखें",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = locationLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = teal
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Find Room Near You",
                                tint = teal,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SideBySideRoleCard(
    titleLine1: String,
    titleLine2: String,
    subtitle: String,
    accentColor: Color,
    swooshPrimary: Color,
    swooshSecondary: Color,
    illustration: @Composable () -> Unit,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.55f)),
        shadowElevation = 3.dp,
        modifier = modifier.testTag(testTag)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Decorative curved corner swooshes in top-right (matching Screenshot 1)
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    color = swooshPrimary.copy(alpha = 0.85f),
                    radius = w * 0.42f,
                    center = Offset(w * 0.94f, h * 0.04f)
                )
                drawCircle(
                    color = swooshSecondary.copy(alpha = 0.72f),
                    radius = w * 0.30f,
                    center = Offset(w * 0.99f, h * 0.24f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.height(62.dp), contentAlignment = Alignment.CenterStart) {
                        illustration()
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = titleLine1,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp
                            ),
                            color = accentColor
                        )
                        Text(
                            text = titleLine2,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = accentColor.copy(alpha = 0.92f)
                        )
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Next",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = accentColor
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OwnerKeyHouseGraphic(navy: Color, gold: Color) {
    Box(modifier = Modifier.size(62.dp)) {
        Icon(
            imageVector = Icons.Rounded.Home,
            contentDescription = "Room Owner house",
            tint = navy,
            modifier = Modifier
                .size(44.dp)
                .align(Alignment.BottomEnd)
        )
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0xFFFEF3C7))
                .align(Alignment.TopStart),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Key,
                contentDescription = null,
                tint = gold,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun TenantSearchBuildingGraphic(navy: Color, teal: Color) {
    Box(modifier = Modifier.size(64.dp)) {
        Icon(
            imageVector = Icons.Rounded.Apartment,
            contentDescription = "Tenant building search",
            tint = navy.copy(alpha = 0.85f),
            modifier = Modifier
                .size(44.dp)
                .align(Alignment.CenterEnd)
        )
        Icon(
            imageVector = Icons.Rounded.Person,
            contentDescription = null,
            tint = teal,
            modifier = Modifier
                .size(34.dp)
                .align(Alignment.BottomStart)
        )
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(Color.White)
                .align(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = navy,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
