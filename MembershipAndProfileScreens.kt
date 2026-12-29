package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.RoleProfileData
import com.example.data.model.AppLanguage
import com.example.data.model.DynamicFeatureEntity
import com.example.data.model.MitraV2Copy
import com.example.data.model.SupportTicketEntity
import com.example.ui.state.ProfileRole
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.RoomMitraThemeDefaults

@Composable
fun MembershipPlansTab(
    plans: List<DynamicFeatureEntity>,
    language: AppLanguage,
    isSessionPaid: Boolean,
    v2: MitraV2Copy,
    onSelectPlan: (DynamicFeatureEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = RoomMitraThemeDefaults.colors
    val isHindi = language == AppLanguage.HINDI

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Golden Sadasyata Hero Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(colors = listOf(ext.goldBannerStart, ext.goldBannerEnd)))
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.30f), modifier = Modifier.size(52.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = v2.membershipTitle,
                                tint = ext.goldBannerText,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = v2.membershipTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = ext.goldBannerText
                        )
                        Text(
                            text = v2.membershipSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.goldBannerText.copy(alpha = 0.90f)
                        )
                    }
                }
            }
        }

        // Session Status Strip
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isSessionPaid) ext.priceBadgeBg else MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, if (isSessionPaid) ext.callButtonBg else ext.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isSessionPaid) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (isSessionPaid) ext.callButtonBg else ext.mitraNoteIcon,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isSessionPaid) v2.sessionUnlockedLabel else v2.sessionLockedLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (isSessionPaid) ext.priceBadgeText else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Dynamic Admin-Managed Plans
        plans.filter { it.isEnabled }.forEach { plan ->
            val title = if (isHindi) plan.titleHi else plan.titleEn
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, ext.subtleBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                        Surface(shape = RoundedCornerShape(10.dp), color = ext.priceBadgeBg) {
                            Text(
                                text = "₹${plan.priceInr}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = ext.priceBadgeText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Text(text = plan.description, style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                    Button(
                        onClick = { onSelectPlan(plan) },
                        enabled = !isSessionPaid,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSessionPaid) ext.callButtonBg else MaterialTheme.colorScheme.primary
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("plan_activate_${plan.id}")
                    ) {
                        Icon(
                            imageVector = if (isSessionPaid) Icons.Rounded.CheckCircle else Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSessionPaid) v2.planActiveLabel else v2.activatePlanButton(plan.priceInr),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileTab(
    phoneNumber: String,
    isSessionPaid: Boolean,
    aiFraudEnabled: Boolean,
    tickets: List<SupportTicketEntity>,
    ownerProfile: RoleProfileData,
    tenantProfile: RoleProfileData,
    v2: MitraV2Copy,
    onOpenRoleProfile: (ProfileRole) -> Unit,
    onOpenSupport: (Int) -> Unit,
    onOpenUnlockGate: () -> Unit,
    onLogout: () -> Unit,
    onHiddenAdminTrigger: () -> Unit,
    onShareApp: () -> Unit = {},
    modifier: Modifier = Modifier,
    isAdminUser: Boolean = false,
    lockedRole: ProfileRole? = null,
    selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
    onOpenLanguagePicker: () -> Unit = {}
) {
    val ext = RoomMitraThemeDefaults.colors
    var versionTapCount by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Account Header Strip
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (phoneNumber.contains("@")) phoneNumber else "+91 $phoneNumber",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${v2.verifiedMemberLabel} • अलग-अलग प्रोफाइल चुनें",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        val showOwnerCard = isAdminUser || lockedRole == null || lockedRole == ProfileRole.OWNER
        val showTenantCard = isAdminUser || lockedRole == null || lockedRole == ProfileRole.TENANT

        Text(
            text = when {
                isAdminUser || lockedRole == null -> "Your Separate Profiles • अलग-अलग प्रोफाइल"
                lockedRole == ProfileRole.OWNER -> "Room Owner Profile (Locked) • रूम ओनर प्रोफाइल"
                else -> "Kirayedar Profile (Locked) • किरायेदार प्रोफाइल"
            },
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onBackground
        )

        if (!isAdminUser && lockedRole != null) {
            val lockAccent = if (lockedRole == ProfileRole.OWNER) ext.headerStart else ext.headerEnd
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = lockAccent.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, lockAccent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.Lock, contentDescription = null, tint = lockAccent, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (lockedRole == ProfileRole.OWNER) {
                            "आपका खाता केवल रूम ओनर मोड में लॉक है।"
                        } else {
                            "आपका खाता केवल किरायेदार मोड में लॉक है।"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = lockAccent
                    )
                }
            }
        }

        if (showOwnerCard) {
            SeparateProfileSummaryCard(
                title = "Room Owner Profile • रूम ओनर",
                name = ownerProfile.fullName,
                subtitle = if (ownerProfile.occupationOrProperty.isNotBlank()) ownerProfile.occupationOrProperty
                else "Add real photo & owner identity details • असली फोटो व पहचान जोड़ें",
                photoPath = ownerProfile.photoPath,
                isComplete = ownerProfile.isComplete,
                accentColor = ext.headerStart,
                onClick = { onOpenRoleProfile(ProfileRole.OWNER) },
                testTag = "profile_open_owner_card"
            )
        }

        if (showTenantCard) {
            SeparateProfileSummaryCard(
                title = "Kirayedar / Tenant Profile • किरायेदार",
                name = tenantProfile.fullName,
                subtitle = if (tenantProfile.occupationOrProperty.isNotBlank()) tenantProfile.occupationOrProperty
                else "Add real photo & tenant details • अपनी फोटो व जानकारी लगाएं",
                photoPath = tenantProfile.photoPath,
                isComplete = tenantProfile.isComplete,
                accentColor = ext.headerEnd,
                onClick = { onOpenRoleProfile(ProfileRole.TENANT) },
                testTag = "profile_open_tenant_card"
            )
        }

        // Session Unlock Card
        Surface(
            onClick = { if (!isSessionPaid) onOpenUnlockGate() },
            shape = RoundedCornerShape(16.dp),
            color = if (isSessionPaid) ext.priceBadgeBg else ext.mitraNoteBg,
            border = BorderStroke(1.dp, if (isSessionPaid) ext.callButtonBg else ext.mitraNoteBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isSessionPaid) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (isSessionPaid) ext.callButtonBg else ext.mitraNoteIcon
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = v2.sessionStatusTitle, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = if (isSessionPaid) v2.sessionUnlockedLabel else v2.sessionLockedLabel,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // AI Fraud Shield Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(text = v2.securityShieldTitle, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = if (aiFraudEnabled) v2.aiShieldShortDesc else "AI Shield currently paused by admin.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Support & Fraud Report Menu
        ProfileActionRow(
            icon = Icons.Rounded.SupportAgent,
            title = v2.helpCenterMenuTitle,
            subtitle = v2.helpCenterMenuSubtitle,
            onClick = { onOpenSupport(0) },
            testTag = "profile_help_button"
        )
        ProfileActionRow(
            icon = Icons.Rounded.Flag,
            title = v2.reportFraudMenuTitle,
            subtitle = if (tickets.isNotEmpty()) "${tickets.size} ticket(s) submitted" else "Direct admin escalation",
            onClick = { onOpenSupport(2) },
            testTag = "profile_report_button"
        )
        ProfileActionRow(
            icon = Icons.Rounded.Language,
            title = "App Language • भाषा चुनें (${selectedLanguage.badgeLabel})",
            subtitle = "${selectedLanguage.menuLabel} • 10 Indian languages available",
            onClick = onOpenLanguagePicker,
            testTag = "profile_language_button"
        )
        ProfileActionRow(
            icon = Icons.Rounded.Share,
            title = "Share Mitra App • ऐप शेयर करें",
            subtitle = "Share on WhatsApp, Facebook, Instagram & more",
            onClick = onShareApp,
            testTag = "profile_share_app_button"
        )
        if (isAdminUser) {
            ProfileActionRow(
                icon = Icons.Rounded.AdminPanelSettings,
                title = "Admin Control Panel • एडमिन पैनल",
                subtitle = "Authorized Admin controls (QR, fees, features, users & AI)",
                onClick = onHiddenAdminTrigger,
                testTag = "profile_admin_panel_button"
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedButton(
            onClick = onLogout,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ext.dangerText.copy(alpha = 0.6f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.dangerText),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("profile_logout_button")
        ) {
            Icon(imageVector = Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Logout (Session lock resets)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        }

        // Strictly Hidden Owner-Only Admin Gate: Tap version footer 5 times
        Text(
            text = v2.versionFooterLabel,
            style = MaterialTheme.typography.labelSmall,
            color = ext.textMuted.copy(alpha = 0.72f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveTouchArea()
                .clickable(enabled = isAdminUser) {
                    if (isAdminUser) {
                        versionTapCount++
                        if (versionTapCount >= 5) {
                            versionTapCount = 0
                            onHiddenAdminTrigger()
                        }
                    }
                }
                .padding(vertical = 14.dp)
                .testTag("profile_version_footer")
        )
    }
}

private fun Modifier.minimumInteractiveTouchArea(): Modifier = this.heightIn(min = 48.dp)

@Composable
private fun ProfileActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = RoomMitraThemeDefaults.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.subtleBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
            }
            Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = ext.textMuted)
        }
    }
}

@Composable
private fun SeparateProfileSummaryCard(
    title: String,
    name: String,
    subtitle: String,
    photoPath: String?,
    isComplete: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = RoomMitraThemeDefaults.colors
    val verifiedGreen = Color(0xFF15803D)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.3.dp, accentColor.copy(alpha = 0.45f)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoleProfileAvatar(
                photoPath = photoPath,
                accentColor = accentColor,
                avatarSize = 58.dp,
                showCameraBadge = true,
                contentDescription = title
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = accentColor
                )
                Text(
                    text = name.ifBlank { "Create Profile • प्रोफाइल बनाएं" },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textMuted,
                    maxLines = 2
                )
                if (isComplete) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null, tint = verifiedGreen, modifier = Modifier.size(14.dp))
                        Text(
                            text = "Real Photo & Details Saved ✓",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = verifiedGreen
                        )
                    }
                }
            }
            Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Open profile", tint = accentColor)
        }
    }
}
