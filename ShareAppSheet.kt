package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.RoomMitraThemeDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareAppSheet(
    isHindi: Boolean,
    onFeedback: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = RoomMitraThemeDefaults.colors
    val context = LocalContext.current
    val shareUrl = stringResource(id = R.string.mitra_share_url)
    val shareText = if (isHindi) {
        "नमस्ते! Mitra (मित्र) ऐप से बिना ब्रोकर अपने आस-पास (5 किमी) वेरिफाइड रूम खोजें या किराए पर दें। अभी खोलें और शेयर करें:\n$shareUrl"
    } else {
        "Hi! Find or list verified rooms within 5 km with zero brokerage on Mitra (मित्र) — Apna Ghar, Apna Bharosa. Try it now:\n$shareUrl"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MitraLogoMark(size = 44.dp, badgeColor = Color.White)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "Mitra ऐप शेयर करें • Share App" else "Share Mitra App • ऐप शेयर करें",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isHindi) "WhatsApp, Facebook, Instagram और दोस्तों को भेजें" else "Send to WhatsApp, Facebook, Instagram & friends",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Share Message Preview Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, ext.subtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isHindi) "Mitra (मित्र) — अपना घर, अपना भरोसा" else "Mitra (मित्र) — Apna Ghar, Apna Bharosa",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ext.headerStart
                    )
                    Text(
                        text = shareUrl,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.headerEnd,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Quick Social Share Targets Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SocialShareButton(
                    label = "WhatsApp",
                    icon = Icons.Rounded.Chat,
                    circleBrush = Brush.linearGradient(listOf(Color(0xFF25D366), Color(0xFF128C7E))),
                    testTag = "share_whatsapp_button",
                    onClick = {
                        shareToPackageOrChooser(
                            context = context,
                            packageName = "com.whatsapp",
                            text = shareText,
                            chooserTitle = "Share Mitra via WhatsApp",
                            onMissingFallback = {
                                onFeedback(if (isHindi) "शेयर मेन्यू खुल रहा है…" else "Opening share options…")
                            }
                        )
                        onDismiss()
                    }
                )
                SocialShareButton(
                    label = "Facebook",
                    icon = Icons.Rounded.Public,
                    circleBrush = Brush.linearGradient(listOf(Color(0xFF1877F2), Color(0xFF0E5BBF))),
                    testTag = "share_facebook_button",
                    onClick = {
                        copyTextToClipboard(context, "Mitra App Link", shareUrl)
                        shareToPackageOrChooser(
                            context = context,
                            packageName = "com.facebook.katana",
                            text = shareText,
                            chooserTitle = "Share Mitra via Facebook",
                            onMissingFallback = {
                                onFeedback(if (isHindi) "लिंक कॉपी हुआ • शेयर मेन्यू खुल रहा है" else "Link copied • opening share options")
                            }
                        )
                        onDismiss()
                    }
                )
                SocialShareButton(
                    label = "Instagram",
                    icon = Icons.Rounded.CameraAlt,
                    circleBrush = Brush.linearGradient(
                        listOf(Color(0xFFF58529), Color(0xFFDD2A7B), Color(0xFF8134AF))
                    ),
                    testTag = "share_instagram_button",
                    onClick = {
                        copyTextToClipboard(context, "Mitra App Link", shareUrl)
                        shareToPackageOrChooser(
                            context = context,
                            packageName = "com.instagram.android",
                            text = shareText,
                            chooserTitle = "Share Mitra via Instagram",
                            onMissingFallback = {
                                onFeedback(if (isHindi) "लिंक कॉपी हुआ • Instagram/स्टोरी में पेस्ट करें" else "Link copied • paste in Instagram or Story")
                            }
                        )
                        onDismiss()
                    }
                )
                SocialShareButton(
                    label = if (isHindi) "अन्य ऐप" else "More",
                    icon = Icons.Rounded.Share,
                    circleBrush = Brush.linearGradient(listOf(ext.headerStart, ext.headerEnd)),
                    testTag = "share_more_button",
                    onClick = {
                        openSystemShareChooser(context, shareText, if (isHindi) "Mitra शेयर करें" else "Share Mitra App")
                        onDismiss()
                    }
                )
            }

            // Copy Link Outlined Button
            OutlinedButton(
                onClick = {
                    copyTextToClipboard(context, "Mitra App Link", shareUrl)
                    onFeedback(if (isHindi) "Mitra ऐप लिंक कॉपी हो गया!" else "Mitra app link copied!")
                    onDismiss()
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, ext.headerStart.copy(alpha = 0.7f)),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("share_copy_link_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = null,
                    tint = ext.headerStart,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isHindi) "ऐप लिंक कॉपी करें • Copy Link" else "Copy App Link • लिंक कॉपी करें",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = ext.headerStart
                )
            }
        }
    }
}

@Composable
private fun SocialShareButton(
    label: String,
    icon: ImageVector,
    circleBrush: Brush,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(circleBrush),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(25.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

private fun shareToPackageOrChooser(
    context: Context,
    packageName: String,
    text: String,
    chooserTitle: String,
    onMissingFallback: () -> Unit
) {
    val targeted = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Mitra (मित्र) — Apna Ghar, Apna Bharosa")
        putExtra(Intent.EXTRA_TEXT, text)
        setPackage(packageName)
    }
    val launched = runCatching {
        context.startActivity(targeted)
        true
    }.getOrDefault(false)

    if (!launched) {
        onMissingFallback()
        openSystemShareChooser(context, text, chooserTitle)
    }
}

private fun openSystemShareChooser(context: Context, text: String, title: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Mitra (मित्र) — Apna Ghar, Apna Bharosa")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching {
        context.startActivity(Intent.createChooser(sendIntent, title))
    }
}

private fun copyTextToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}
