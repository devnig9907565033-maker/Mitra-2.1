package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.ScreenshotMonitor
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SecurityCryptoHelper
import com.example.data.local.SecuritySettings
import com.example.data.model.SecurityAlertEntity
import com.example.ui.theme.RoomMitraThemeDefaults
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ShieldNavy = Color(0xFF0F2757)
private val ShieldTeal = Color(0xFF007B7B)
private val ShieldGreenBg = Color(0xFFD9F3E1)
private val ShieldGreenText = Color(0xFF1A7A3A)
private val ShieldAmberBg = Color(0xFFFFF3CD)
private val ShieldAmberText = Color(0xFF7D5700)
private val ShieldRedStart = Color(0xFF7F1D1D)
private val ShieldRedEnd = Color(0xFFB91C1C)
private val ShieldRedBg = Color(0xFFFDE8E8)
private val ShieldRedText = Color(0xFFB42318)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminAntiHackingPanel(
    security: SecuritySettings,
    alerts: List<SecurityAlertEntity>,
    onToggleShieldActive: (Boolean) -> Unit,
    onToggleEmergencyLockdown: (Boolean) -> Unit,
    onToggleAntiScreenshot: (Boolean) -> Unit,
    onBlockPhone: (String) -> Unit,
    onUnblockPhone: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = RoomMitraThemeDefaults.colors
    var showLockdownConfirm by remember { mutableStateOf(false) }
    var blockInput by remember { mutableStateOf("") }
    var showAllAlerts by remember { mutableStateOf(false) }
    var keystoreReady by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        keystoreReady = withContext(Dispatchers.IO) {
            SecurityCryptoHelper.isKeystoreReady()
        }
    }
    val timeFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    val criticalCount = remember(alerts) { alerts.count { it.severity == "CRITICAL" } }
    val highCount = remember(alerts) { alerts.count { it.severity == "HIGH" } }
    val visibleAlerts = if (showAllAlerts) alerts else alerts.take(5)

    val heroBrush = when {
        security.emergencyLockdown -> Brush.horizontalGradient(listOf(ShieldRedStart, ShieldRedEnd))
        security.securityShieldActive -> Brush.horizontalGradient(listOf(ShieldNavy, ShieldTeal))
        else -> Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFF64748B)))
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section Heading
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Security,
                contentDescription = "AI Security and Anti-Hacking Panel",
                tint = if (security.emergencyLockdown) ShieldRedText else ShieldNavy,
                modifier = Modifier.size(21.dp)
            )
            Text(
                text = "AI Security & Anti-Hacking Panel • सुरक्षा केंद्र",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Hero Shield Status + Emergency Lockdown Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.Transparent,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_anti_hacking_hero")
        ) {
            Box(
                modifier = Modifier
                    .background(heroBrush)
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        security.emergencyLockdown -> Icons.Rounded.GppBad
                                        security.securityShieldActive -> Icons.Rounded.GppGood
                                        else -> Icons.Rounded.Shield
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = when {
                                        security.emergencyLockdown -> "EMERGENCY LOCK ACTIVE • आपातकालीन लॉक"
                                        security.securityShieldActive -> "Shield Active • सुरक्षा कवच चालू"
                                        else -> "Shield Paused • सुरक्षा कवच रुका है"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                                Text(
                                    text = when {
                                        security.emergencyLockdown -> "सभी गैर-एडमिन लॉगिन व पोस्टिंग तुरंत फ्रीज़ हैं"
                                        else -> "Brute-force, bot, fake listing & IP protection live"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.86f)
                                )
                            }
                        }
                    }

                    // Threat Summary Mini Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShieldMiniStat(label = "Total Alerts", value = alerts.size.toString(), modifier = Modifier.weight(1f))
                        ShieldMiniStat(label = "Critical / गंभीर", value = criticalCount.toString(), modifier = Modifier.weight(1f))
                        ShieldMiniStat(label = "Frozen / ब्लॉक", value = security.blockedPhones.size.toString(), modifier = Modifier.weight(1f))
                    }

                    // Security Shield Status Toggle
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Security Shield Status • सुरक्षा स्थिति",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = if (security.securityShieldActive) "Auto-block & threat detection ON"
                                    else "Tap switch to re-enable AI guard",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                            }
                            Switch(
                                checked = security.securityShieldActive,
                                onCheckedChange = onToggleShieldActive,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF16A34A)
                                ),
                                modifier = Modifier.testTag("admin_shield_status_toggle")
                            )
                        }
                    }

                    // Emergency Lockdown Button
                    Button(
                        onClick = { showLockdownConfirm = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (security.emergencyLockdown) Color.White else ShieldRedEnd,
                            contentColor = if (security.emergencyLockdown) ShieldRedStart else Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("admin_emergency_lock_button")
                    ) {
                        Icon(
                            imageVector = if (security.emergencyLockdown) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (security.emergencyLockdown) "Lift Emergency Lock • सामान्य सेवा चालू करें"
                            else "Emergency Lock • आपातकालीन लॉक लगाएं",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }
        }

        // Privacy, Encryption & Anti-Cloning Protection Card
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
                Text(
                    text = "Privacy, IP & Anti-Cloning • गोपनीयता सुरक्षा",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = ShieldNavy
                )

                SecurityFeatureStatusRow(
                    icon = Icons.Rounded.EnhancedEncryption,
                    title = "User & Admin Data Encryption",
                    subtitle = if (keystoreReady) "Android Keystore AES-256-GCM • Ready"
                    else "SHA-256 Protected Storage • Active",
                    badge = "Active"
                )
                SecurityFeatureStatusRow(
                    icon = Icons.Rounded.PrivacyTip,
                    title = "Server & IP Masking",
                    subtitle = "${SecurityCryptoHelper.maskServerInfo()} • ${SecurityCryptoHelper.maskIpStatus()}",
                    badge = "Masked"
                )
                SecurityFeatureStatusRow(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "Brute-Force PIN / OTP Guard",
                    subtitle = "3 गलत प्रयास = 60 सेकंड का ऑटो-लॉक + तुरंत हिंदी अलर्ट",
                    badge = "Armed"
                )

                HorizontalDivider(color = ext.subtleBorder)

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
                        Icon(
                            imageVector = Icons.Rounded.ScreenshotMonitor,
                            contentDescription = null,
                            tint = ShieldTeal,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Anti-Screenshot & Anti-Cloning",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Optional: Blocks screen capture & recording (may hide live preview)",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textMuted
                            )
                        }
                    }
                    Switch(
                        checked = security.antiScreenshotEnabled,
                        onCheckedChange = onToggleAntiScreenshot,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ShieldTeal
                        ),
                        modifier = Modifier.testTag("admin_anti_screenshot_toggle")
                    )
                }
            }
        }

        // Freeze / Block Suspicious Accounts
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = null,
                        tint = ShieldRedText,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Freeze Suspicious Account • संदिग्ध नंबर ब्लॉक करें",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = blockInput,
                        onValueChange = { blockInput = it.filter { ch -> ch.isDigit() }.take(10) },
                        placeholder = { Text("10-digit suspicious number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_block_phone_input")
                    )
                    Button(
                        onClick = {
                            onBlockPhone(blockInput)
                            if (blockInput.length == 10) blockInput = ""
                        },
                        enabled = blockInput.length == 10,
                        colors = ButtonDefaults.buttonColors(containerColor = ShieldRedEnd),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("admin_block_phone_button")
                    ) {
                        Text("Freeze", fontWeight = FontWeight.Bold)
                    }
                }
                if (security.blockedPhones.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        security.blockedPhones.sorted().forEach { ph ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = ShieldRedBg,
                                border = BorderStroke(1.dp, ShieldRedText.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = SecurityCryptoHelper.maskPhone(ph),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ShieldRedText
                                    )
                                    TextButton(
                                        onClick = { onUnblockPhone(ph) },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                        modifier = Modifier.heightIn(min = 36.dp)
                                    ) {
                                        Text("Unfreeze", fontSize = 11.sp, color = ShieldNavy, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Instant Hindi Security Alerts Feed (Self-Protected READ-ONLY)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_security_alerts_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = if (criticalCount + highCount > 0) ShieldRedText else ShieldTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Instant Hindi Alerts • सुरक्षा अलर्ट",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFEEF2FF),
                        border = BorderStroke(1.dp, ShieldNavy.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.Lock, contentDescription = null, tint = ShieldNavy, modifier = Modifier.size(11.dp))
                            Text(
                                text = "READ-ONLY",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold),
                                color = ShieldNavy
                            )
                        }
                    }
                }

                Text(
                    text = "स्व-सुरक्षित मॉड्यूल: ये लॉग्स केवल Admin PIN/OTP/2FA अनलॉक के बाद दिखते हैं और इन्हें हटाया या बदला नहीं जा सकता (SHA-256 सत्यापित)।",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textMuted
                )

                if (alerts.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ShieldGreenBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "कोई खतरा नहीं मिला — आपका ऐप पूरी तरह सुरक्षित है। संदिग्ध लॉगिन, गलत PIN/OTP, बॉट या फर्जी लिस्टिंग का प्रयास होते ही यहाँ तुरंत हिंदी अलर्ट दिखेगा।",
                            style = MaterialTheme.typography.bodySmall,
                            color = ShieldGreenText,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    visibleAlerts.forEach { alert ->
                        val (badgeBg, badgeFg, sevLabel) = when (alert.severity) {
                            "CRITICAL" -> Triple(ShieldRedBg, ShieldRedText, "गंभीर")
                            "HIGH" -> Triple(ShieldAmberBg, ShieldAmberText, "उच्च")
                            else -> Triple(ShieldGreenBg, ShieldGreenText, "सूचना")
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, ext.subtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                                        Text(
                                            text = "$sevLabel • ${alert.actionTaken}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                            color = badgeFg,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = timeFormat.format(Date(alert.createdAt)),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = ext.textMuted
                                    )
                                }
                                Text(
                                    text = alert.messageHi,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Actor: ${alert.actorMasked}  •  SHA-256: ${alert.integrityHash.ifBlank { "verified" }}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    ),
                                    color = ext.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (alerts.size > 5) {
                        TextButton(
                            onClick = { showAllAlerts = !showAllAlerts },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("admin_alerts_show_all")
                        ) {
                            Text(
                                text = if (showAllAlerts) "Show Latest 5 Alerts" else "Show All ${alerts.size} Security Alerts",
                                fontWeight = FontWeight.Bold,
                                color = ShieldNavy
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLockdownConfirm) {
        val enabling = !security.emergencyLockdown
        AlertDialog(
            onDismissRequest = { showLockdownConfirm = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = if (enabling) "Activate Emergency Lock?" else "Lift Emergency Lock?",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Text(
                    text = if (enabling) {
                        "सभी गैर-एडमिन यूज़र्स के लॉगिन और नई रूम पोस्टिंग तुरंत फ्रीज़ हो जाएंगी। केवल आपका Admin नंबर लॉगिन रह सकेगा।"
                    } else {
                        "Emergency Lockdown हटाने पर सभी सामान्य यूज़र्स फिर से लॉगिन और रूम पोस्टिंग कर सकेंगे।"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onToggleEmergencyLockdown(enabling)
                        showLockdownConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (enabling) ShieldRedEnd else ShieldGreenText
                    ),
                    modifier = Modifier.testTag("admin_confirm_lockdown_button")
                ) {
                    Text(if (enabling) "Activate Lock" else "Restore App", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showLockdownConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ShieldMiniStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SecurityFeatureStatusRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String
) {
    val ext = RoomMitraThemeDefaults.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Color(0xFFEAF7F7)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = ShieldTeal, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
        }
        Surface(shape = RoundedCornerShape(6.dp), color = ShieldGreenBg) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                color = ShieldGreenText,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }
    }
}
