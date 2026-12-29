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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.formatRupees
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.RoomMitraThemeDefaults
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ApprovalGreenBg = Color(0xFFD9F3E1)
private val ApprovalGreenText = Color(0xFF157A3B)
private val ApprovalAmberBg = Color(0xFFFFF3CD)
private val ApprovalAmberText = Color(0xFF7D5700)
private val ApprovalRedBg = Color(0xFFFDE8E8)
private val ApprovalRedText = Color(0xFFB91C1C)
private val ApprovalBlue = Color(0xFF17367A)
private val ApprovalTeal = Color(0xFF008B8B)
private val ApprovalTealBg = Color(0xFFECF8F8)

private val REJECTION_PRESETS = listOf(
    "Fake Receipt / फर्जी रसीद",
    "Payment Not Received / पेमेंट नहीं मिला",
    "Amount Mismatch / राशि गलत",
    "Unclear Screenshot / स्क्रीनशॉट धुंधला"
)

fun isPendingApprovalStatus(status: String): Boolean =
    status == "PENDING_APPROVAL" || status == "PENDING"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPaymentApprovalsTab(
    transactions: List<PaymentTransactionEntity>,
    onApproveAndUnlock: (PaymentTransactionEntity) -> Unit,
    onRejectWithReason: (PaymentTransactionEntity, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = RoomMitraThemeDefaults.colors
    val timeFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    val pendingList = remember(transactions) {
        transactions.filter { isPendingApprovalStatus(it.approvalStatus) }
    }
    val approvedList = remember(transactions) {
        transactions.filter { it.approvalStatus == "APPROVED" }
    }
    val rejectedList = remember(transactions) {
        transactions.filter { it.approvalStatus == "REJECTED" }
    }

    var selectedFilter by remember { mutableIntStateOf(0) } // 0=Pending, 1=Approved, 2=Rejected, 3=All
    var previewTx by remember { mutableStateOf<PaymentTransactionEntity?>(null) }
    var rejectingTx by remember { mutableStateOf<PaymentTransactionEntity?>(null) }
    var rejectionReasonDraft by remember { mutableStateOf(REJECTION_PRESETS.first()) }

    val displayed = when (selectedFilter) {
        0 -> pendingList
        1 -> approvedList
        2 -> rejectedList
        else -> transactions
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_payment_approvals_tab"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Section Header Banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ApprovalTealBg,
            border = BorderStroke(1.dp, ApprovalTeal.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ReceiptLong,
                    contentDescription = null,
                    tint = ApprovalTeal,
                    modifier = Modifier.size(26.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Payment Approvals • पेमेंट अप्रूवल",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ApprovalBlue
                    )
                    Text(
                        text = "केवल प्राइमरी एडमिन के लिए • UTR और स्क्रीनशॉट जाँचकर Approve या Reject करें",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textMuted
                    )
                }
            }
        }

        // KPI Summary Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ApprovalMiniKpi("Pending", pendingList.size.toString(), ApprovalAmberBg, ApprovalAmberText, Modifier.weight(1f))
            ApprovalMiniKpi("Approved", approvedList.size.toString(), ApprovalGreenBg, ApprovalGreenText, Modifier.weight(1f))
            ApprovalMiniKpi("Rejected", rejectedList.size.toString(), ApprovalRedBg, ApprovalRedText, Modifier.weight(1f))
        }

        // Filter Chips
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedFilter == 0,
                onClick = { selectedFilter = 0 },
                label = { Text("Pending (${pendingList.size})") },
                modifier = Modifier.testTag("approvals_filter_pending")
            )
            FilterChip(
                selected = selectedFilter == 1,
                onClick = { selectedFilter = 1 },
                label = { Text("Approved (${approvedList.size})") },
                modifier = Modifier.testTag("approvals_filter_approved")
            )
            FilterChip(
                selected = selectedFilter == 2,
                onClick = { selectedFilter = 2 },
                label = { Text("Rejected (${rejectedList.size})") },
                modifier = Modifier.testTag("approvals_filter_rejected")
            )
            FilterChip(
                selected = selectedFilter == 3,
                onClick = { selectedFilter = 3 },
                label = { Text("All (${transactions.size})") },
                modifier = Modifier.testTag("approvals_filter_all")
            )
        }

        // Requests List
        if (displayed.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.subtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = ApprovalTeal,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = if (selectedFilter == 0) "कोई लंबित पेमेंट रिक्वेस्ट नहीं है"
                        else "इस श्रेणी में कोई रिकॉर्ड नहीं है",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (selectedFilter == 0) "No PENDING_APPROVAL requests right now."
                        else "No payment requests in this filter.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textMuted
                    )
                }
            }
        } else {
            displayed.forEach { tx ->
                PaymentApprovalRequestCard(
                    tx = tx,
                    timestampText = timeFormat.format(Date(tx.createdAt)),
                    onZoomScreenshot = { previewTx = tx },
                    onApprove = { onApproveAndUnlock(tx) },
                    onRejectClick = {
                        rejectionReasonDraft = REJECTION_PRESETS.first()
                        rejectingTx = tx
                    }
                )
            }
        }
    }

    // Full-Screen Zoomable Screenshot Preview
    previewTx?.proofImagePath?.let { path ->
        ZoomableImageDialog(
            imagePath = path,
            title = "UTR: ${previewTx?.utrRef.orEmpty()} • ${formatRupees(previewTx?.amountInr ?: 0)}",
            onDismiss = { previewTx = null }
        )
    }

    // Reject With Reason Dialog
    rejectingTx?.let { targetTx ->
        AlertDialog(
            onDismissRequest = { rejectingTx = null },
            title = {
                Text(
                    text = "पेमेंट अस्वीकार करें • Reject Request",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "UTR: ${targetTx.utrRef.ifBlank { "—" }} • ${formatRupees(targetTx.amountInr)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = ApprovalBlue
                    )
                    Text(
                        text = "अस्वीकार का कारण चुनें या लिखें:",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textMuted
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        REJECTION_PRESETS.forEach { preset ->
                            FilterChip(
                                selected = rejectionReasonDraft == preset,
                                onClick = { rejectionReasonDraft = preset },
                                label = { Text(preset, fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = rejectionReasonDraft,
                        onValueChange = { rejectionReasonDraft = it },
                        label = { Text("Reason / कारण") },
                        singleLine = false,
                        maxLines = 2,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_reject_reason_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalReason = rejectionReasonDraft.trim().ifBlank { REJECTION_PRESETS.first() }
                        onRejectWithReason(targetTx, finalReason)
                        rejectingTx = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ApprovalRedText),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_reject_payment_button")
                ) {
                    Text("Reject (अस्वीकार करें)")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { rejectingTx = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("रद्द करें")
                }
            }
        )
    }
}

@Composable
private fun ApprovalMiniKpi(
    label: String,
    value: String,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = fgColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = fgColor.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
private fun PaymentApprovalRequestCard(
    tx: PaymentTransactionEntity,
    timestampText: String,
    onZoomScreenshot: () -> Unit,
    onApprove: () -> Unit,
    onRejectClick: () -> Unit
) {
    val ext = RoomMitraThemeDefaults.colors
    val isPending = isPendingApprovalStatus(tx.approvalStatus)
    val isApproved = tx.approvalStatus == "APPROVED"
    val isRejected = tx.approvalStatus == "REJECTED"
    val isOwner = tx.payerRole.equals("Owner", ignoreCase = true)

    val purposeLabel = when (tx.purpose) {
        "OWNER_POST" -> "Owner Room Post"
        "MEMBERSHIP" -> tx.planTitle ?: "Sadasyata Plan"
        else -> "Kirayedar Contact Unlock"
    }

    val thumbBmp by ImageUtils.rememberScaledBitmap(tx.proofImagePath, maxDim = 320)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isPending) 1.5.dp else 1.dp,
            color = when {
                isPending -> ApprovalAmberText.copy(alpha = 0.45f)
                isApproved -> ApprovalGreenText.copy(alpha = 0.35f)
                else -> ApprovalRedText.copy(alpha = 0.35f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("approval_request_card_${tx.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: User Name, Mobile, Role & Amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isOwner) ApprovalTealBg else MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = if (isOwner) ApprovalTeal else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = tx.payerName.ifBlank { "Mitra User" },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isOwner) ApprovalTealBg else ApprovalAmberBg
                            ) {
                                Text(
                                    text = if (isOwner) "Owner" else "Tenant",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = if (isOwner) ApprovalTeal else ApprovalAmberText,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${tx.payerPhone} • $purposeLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatRupees(tx.amountInr),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = ApprovalBlue
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = when {
                            isApproved -> ApprovalGreenBg
                            isRejected -> ApprovalRedBg
                            else -> ApprovalAmberBg
                        }
                    ) {
                        Text(
                            text = when {
                                isApproved -> "APPROVED"
                                isRejected -> "REJECTED"
                                else -> "PENDING"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = when {
                                isApproved -> ApprovalGreenText
                                isRejected -> ApprovalRedText
                                else -> ApprovalAmberText
                            },
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Timestamp Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = ext.textMuted,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "$timestampText • ${tx.state}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textMuted
                )
            }

            // Typed UTR vs AI-Detected UTR Comparison Box
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    1.dp,
                    if (tx.utrMatched) ApprovalGreenText.copy(alpha = 0.4f) else ext.subtleBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "UTR सत्यापन तुलना",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (tx.utrMatched) ApprovalGreenBg else ApprovalAmberBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (tx.utrMatched) Icons.Rounded.Verified else Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = if (tx.utrMatched) ApprovalGreenText else ApprovalAmberText,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (tx.utrMatched) "Verified Match" else "Manual Check",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = if (tx.utrMatched) ApprovalGreenText else ApprovalAmberText
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Typed UTR", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                            Text(
                                text = tx.utrRef.ifBlank { "—" },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (tx.utrMatched) "AI-Matched UTR" else "AI-Detected UTR",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textMuted
                            )
                            Text(
                                text = tx.aiDetectedUtr.ifBlank { "Not scanned" },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (tx.utrMatched) ApprovalGreenText else ApprovalAmberText
                            )
                        }
                    }
                    if (tx.aiVerificationNote.isNotBlank()) {
                        Text(
                            text = tx.aiVerificationNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.textMuted
                        )
                    }
                }
            }

            // Zoomable Screenshot Thumbnail Preview
            if (thumbBmp != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, ext.subtleBorder, RoundedCornerShape(12.dp))
                        .clickable { onZoomScreenshot() }
                        .testTag("zoom_screenshot_thumb_${tx.id}")
                ) {
                    Image(
                        bitmap = thumbBmp!!,
                        contentDescription = "Tap to open full-screen zoomable screenshot preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Black.copy(alpha = 0.68f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ZoomIn,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "फुल-स्क्रीन ज़ूम देखें",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // Rejection Reason Display (for rejected cards)
            if (isRejected && !tx.rejectionReason.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ApprovalRedBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "कारण (Reason): ${tx.rejectionReason}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = ApprovalRedText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }

            // Action Buttons (Approve & Unlock / Reject)
            if (isPending) {
                HorizontalDivider(color = ext.subtleBorder.copy(alpha = 0.6f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRejectClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, ApprovalRedText.copy(alpha = 0.65f)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("tab_reject_payment_${tx.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = ApprovalRedText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "Reject",
                                color = ApprovalRedText,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                            Text(
                                text = "अस्वीकार करें",
                                color = ApprovalRedText,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                maxLines = 1
                            )
                        }
                    }
                    Button(
                        onClick = onApprove,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ApprovalGreenText),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1.15f)
                            .heightIn(min = 52.dp)
                            .testTag("tab_approve_payment_${tx.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "Approve & Unlock",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "अप्रूव करें",
                                color = Color.White.copy(alpha = 0.92f),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
