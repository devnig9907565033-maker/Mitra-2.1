package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.formatRupees
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.RoomMitraThemeDefaults
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PendingAmberBg = Color(0xFFFFF4D6)
private val PendingAmberAccent = Color(0xFFB4690E)
private val VerifiedGreenBg = Color(0xFFDDF5E4)
private val VerifiedGreenText = Color(0xFF157A3B)
private val RejectRedBg = Color(0xFFFDE8E8)
private val RejectRedText = Color(0xFFB91C1C)

@Composable
fun PaymentPendingScreenDialog(
    status: String,
    transaction: PaymentTransactionEntity?,
    rejectionReason: String?,
    isRefreshing: Boolean,
    onRefreshStatus: () -> Unit,
    onResubmitProof: () -> Unit,
    onCloseLockedBrowse: () -> Unit
) {
    val ext = RoomMitraThemeDefaults.colors
    val timeFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val isRejected = status == "REJECTED"
    val isApproved = status == "APPROVED"

    Dialog(
        onDismissRequest = onCloseLockedBrowse,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("payment_verification_pending_screen"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Status Icon Badge
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isApproved -> VerifiedGreenBg
                                isRejected -> RejectRedBg
                                else -> PendingAmberBg
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            isApproved -> Icons.Rounded.CheckCircle
                            isRejected -> Icons.Rounded.Cancel
                            else -> Icons.Rounded.HourglassTop
                        },
                        contentDescription = null,
                        tint = when {
                            isApproved -> VerifiedGreenText
                            isRejected -> RejectRedText
                            else -> PendingAmberAccent
                        },
                        modifier = Modifier.size(46.dp)
                    )
                }

                // Title & Subtitle
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when {
                            isApproved -> "Payment Approved!\nपेमेंट अप्रूव हो गया"
                            isRejected -> "Payment Rejected\nपेमेंट अस्वीकार किया गया"
                            else -> "Verification Pending\nWaiting for Admin Approval"
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 30.sp
                        ),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = when {
                            isApproved -> "आपका एक्सेस अब पूरी तरह खुल चुका है।"
                            isRejected -> "कृपया सही पेमेंट स्क्रीनशॉट और UTR के साथ दोबारा सबमिट करें।"
                            else -> "सत्यापन पेंडिंग — एडमिन अप्रूवल का इंतज़ार करें।\nआपका कॉन्टैक्ट व पोस्ट एक्सेस तब तक लॉक रहेगा।"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = ext.textMuted
                    )
                }

                // Rejection Reason Alert
                if (isRejected) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RejectRedBg,
                        border = BorderStroke(1.dp, RejectRedText.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "अस्वीकार का कारण • Rejection Reason",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = RejectRedText
                            )
                            Text(
                                text = rejectionReason?.takeIf { it.isNotBlank() }
                                    ?: "Fake Receipt / Payment Not Received",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = RejectRedText
                            )
                        }
                    }
                }

                // Submitted Proof Summary Card
                if (transaction != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.subtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "पेमेंट विवरण • Submitted Proof",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = when {
                                        isApproved -> VerifiedGreenBg
                                        isRejected -> RejectRedBg
                                        else -> PendingAmberBg
                                    }
                                ) {
                                    Text(
                                        text = when {
                                            isApproved -> "APPROVED"
                                            isRejected -> "REJECTED"
                                            else -> "PENDING_APPROVAL"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = when {
                                            isApproved -> VerifiedGreenText
                                            isRejected -> RejectRedText
                                            else -> PendingAmberAccent
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = ext.subtleBorder.copy(alpha = 0.7f))
                            PendingDetailRow(label = "राशि (Amount)", value = formatRupees(transaction.amountInr))
                            PendingDetailRow(
                                label = "भूमिका (Role)",
                                value = transaction.payerRole.ifBlank { "Tenant" }
                            )
                            PendingDetailRow(
                                label = "दर्ज UTR (Typed UTR)",
                                value = transaction.utrRef.ifBlank { "—" },
                                mono = true
                            )
                            if (transaction.aiDetectedUtr.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "AI UTR जाँच",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.textMuted
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (transaction.utrMatched) VerifiedGreenBg else PendingAmberBg
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Verified,
                                                contentDescription = null,
                                                tint = if (transaction.utrMatched) VerifiedGreenText else PendingAmberAccent,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (transaction.utrMatched) "Verified Match ✓" else transaction.aiDetectedUtr,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (transaction.utrMatched) VerifiedGreenText else PendingAmberAccent
                                            )
                                        }
                                    }
                                }
                            }
                            PendingDetailRow(
                                label = "समय (Submitted)",
                                value = timeFormat.format(Date(transaction.createdAt))
                            )
                        }
                    }
                }

                // Access Locked Note (when pending)
                if (!isApproved && !isRejected) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, ext.subtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = PendingAmberAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "सुरक्षा के लिए एडमिन के अप्रूव करने तक नंबर, चैट और नई रूम पोस्ट लॉक रहती है।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Primary Action Button
                if (isRejected) {
                    Button(
                        onClick = onResubmitProof,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ext.callButtonBg,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("resubmit_payment_proof_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.UploadFile,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "नया पेमेंट प्रूफ सबमिट करें • Submit Again",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                } else {
                    Button(
                        onClick = onRefreshStatus,
                        enabled = !isRefreshing,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isApproved) VerifiedGreenText else ext.headerStart,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("refresh_payment_status_button")
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "जाँच हो रही है...",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        } else {
                            Icon(
                                imageVector = if (isApproved) Icons.Rounded.CheckCircle else Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isApproved) "ऐप में वापस जाएँ • Continue" else "स्थिति रीफ्रेश करें • Refresh Status",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                if (!isApproved) {
                    OutlinedButton(
                        onClick = onCloseLockedBrowse,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("close_pending_screen_button")
                    ) {
                        Text(
                            text = "लॉक मोड में ऐप देखें • Browse Locked App",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    TextButton(
                        onClick = onCloseLockedBrowse,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("बंद करें")
                    }
                }
            }
        }
    }
}

@Composable
private fun PendingDetailRow(
    label: String,
    value: String,
    mono: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = RoomMitraThemeDefaults.colors.textMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = if (mono) OutfitFontFamily else MaterialTheme.typography.bodyMedium.fontFamily
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
