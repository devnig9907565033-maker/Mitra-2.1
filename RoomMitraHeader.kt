package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.ui.theme.RoomMitraThemeDefaults

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RoomMitraHeader(
    selectedLanguage: AppLanguage,
    notificationCount: Int,
    onToggleLanguage: () -> Unit,
    onNotificationsClick: () -> Unit,
    onHiddenAdminTrigger: () -> Unit,
    onShareClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    isAdminUser: Boolean = false
) {
    val ext = RoomMitraThemeDefaults.colors
    val haptic = LocalHapticFeedback.current
    val isHindi = selectedLanguage == AppLanguage.HINDI

    Surface(
        color = Color.White,
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 960.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Handshake-in-roof Logo + Stacked "Mitra / मित्र"
                    // Hidden Admin trigger: long-press the Mitra logo
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .combinedClickable(
                                onClick = {},
                                onLongClick = {
                                    if (isAdminUser) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onHiddenAdminTrigger()
                                    }
                                }
                            )
                            .padding(end = 8.dp)
                            .testTag("mitra_header_logo")
                    ) {
                        MitraLogoMark(
                            size = 50.dp,
                            badgeColor = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Mitra",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    lineHeight = 21.sp
                                ),
                                color = ext.headerStart,
                                maxLines = 1
                            )
                            Text(
                                text = "मित्र",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    lineHeight = 18.sp
                                ),
                                color = ext.headerStart.copy(alpha = 0.90f),
                                maxLines = 1
                            )
                        }
                    }

                    // Right: Pill "EN / हिंदी" toggle + Notifications bell
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            Surface(
                                onClick = onToggleLanguage,
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, ext.subtleBorder),
                                modifier = Modifier
                                    .testTag("language_toggle_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Language,
                                        contentDescription = "Choose app language",
                                        tint = ext.headerStart,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (selectedLanguage == AppLanguage.ENGLISH) "EN/भाषा" else selectedLanguage.badgeLabel,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDropDown,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = onShareClick,
                                modifier = Modifier.testTag("header_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = "Share Mitra app",
                                    tint = ext.headerStart,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            IconButton(
                                onClick = onNotificationsClick,
                                modifier = Modifier.testTag("header_notifications_button")
                            ) {
                            Box {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(25.dp)
                                )
                                if (notificationCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .align(Alignment.TopEnd)
                                            .clip(CircleShape)
                                            .background(ext.goldBannerEnd)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = ext.subtleBorder, thickness = 1.dp)
        }
    }
}
