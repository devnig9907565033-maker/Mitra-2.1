package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.RoomFilterOptions
import com.example.data.model.RoomListingEntity
import com.example.data.model.SupportTicketEntity
import com.example.data.model.formatRupees
import com.example.ui.theme.RoomMitraThemeDefaults
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val WalletBlueStart = Color(0xFF17367A)
private val WalletBlueEnd = Color(0xFF007B7B)
private val WalletTeal = Color(0xFF008B8B)
private val WalletTealBg = Color(0xFFEAF7F7)
private val WalletGreenBg = Color(0xFFD9F3E1)
private val WalletGreenText = Color(0xFF1A7A3A)
private val WalletAmberBg = Color(0xFFFFF3CD)
private val WalletAmberText = Color(0xFF7D5700)

private data class DailySummary(
    val dateKey: String,
    val totalInr: Int,
    val count: Int,
    val latestTimestamp: Long
)

private data class StateInsight(
    val stateName: String,
    val totalRooms: Int,
    val bookedRooms: Int,
    val vacantRooms: Int,
    val tickets: List<SupportTicketEntity>
) {
    val openTicketCount: Int get() = tickets.count { it.status != "Resolved" }
    val hasActivity: Boolean get() = totalRooms > 0 || tickets.isNotEmpty()
}

@Composable
fun AdminDailyPaymentWalletSection(
    transactions: List<PaymentTransactionEntity>,
    modifier: Modifier = Modifier,
    onApprovePayment: (PaymentTransactionEntity) -> Unit = {},
    onRejectPayment: (PaymentTransactionEntity) -> Unit = {},
    onOpenApprovalsTab: () -> Unit = {}
) {
    val ext = RoomMitraThemeDefaults.colors
    val dayFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    val todayKey = remember(transactions.size) { dayFormat.format(Date()) }

    val pendingTx = remember(transactions) {
        transactions.filter { isPendingApprovalStatus(it.approvalStatus) }
    }
    val approvedTx = remember(transactions) {
        transactions.filter { it.approvalStatus == "APPROVED" }
    }

    val todayTx = remember(approvedTx, todayKey) {
        approvedTx.filter { dayFormat.format(Date(it.createdAt)) == todayKey }
    }
    val todayTotalInr = remember(todayTx) { todayTx.sumOf { it.amountInr } }
    val allTimeTotalInr = remember(approvedTx) { approvedTx.sumOf { it.amountInr } }

    val tenantTotalInr = remember(approvedTx) {
        approvedTx.filter { it.purpose == "TENANT_UNLOCK" }.sumOf { it.amountInr }
    }
    val ownerPostTotalInr = remember(approvedTx) {
        approvedTx.filter { it.purpose == "OWNER_POST" }.sumOf { it.amountInr }
    }
    val membershipTotalInr = remember(approvedTx) {
        approvedTx.filter { it.purpose == "MEMBERSHIP" }.sumOf { it.amountInr }
    }

    val dailySummaries = remember(approvedTx) {
        approvedTx.groupBy { dayFormat.format(Date(it.createdAt)) }
            .map { (key, list) ->
                DailySummary(
                    dateKey = key,
                    totalInr = list.sumOf { it.amountInr },
                    count = list.size,
                    latestTimestamp = list.maxOf { it.createdAt }
                )
            }
            .sortedByDescending { it.latestTimestamp }
    }

    var showLedger by remember { mutableStateOf(false) }
    var previewProofPath by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountBalanceWallet,
                contentDescription = "Daily Payment Wallet",
                tint = WalletBlueStart,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Daily Payment Wallet • दैनिक पेमेंट वॉलेट",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Today's Revenue Hero Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.Transparent,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_daily_wallet_card")
        ) {
            Box(
                modifier = Modifier
                    .background(Brush.horizontalGradient(listOf(WalletBlueStart, WalletBlueEnd)))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Today's Collection • आज की कुल कमाई",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Text(
                                text = formatRupees(todayTotalInr),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 30.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "${todayTx.size} payments today • $todayKey",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "All-Time Wallet",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.84f)
                                )
                                Text(
                                    text = formatRupees(allTimeTotalInr),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                                Text(
                                    text = "${transactions.size} total tx",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }

                    // 3-way revenue breakdown chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WalletBreakdownPill(
                            label = "Kirayedar",
                            value = formatRupees(tenantTotalInr),
                            modifier = Modifier.weight(1f)
                        )
                        WalletBreakdownPill(
                            label = "Owner Posts",
                            value = formatRupees(ownerPostTotalInr),
                            modifier = Modifier.weight(1f)
                        )
                        WalletBreakdownPill(
                            label = "Sadasyata",
                            value = formatRupees(membershipTotalInr),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Pending Manual QR Payment Proofs Queue (Admin Approve / Reject)
        if (pendingTx.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = WalletAmberBg.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, WalletAmberText.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_pending_payments_card")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "लंबित पेमेंट सत्यापन (${pendingTx.size}) • Pending Approvals",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = WalletAmberText,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onOpenApprovalsTab,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = "सब देखें →",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = WalletBlueStart
                            )
                        }
                    }
                    pendingTx.forEach { tx ->
                        val purposeLabel = when (tx.purpose) {
                            "OWNER_POST" -> "Owner Room Post"
                            "MEMBERSHIP" -> tx.planTitle ?: "Sadasyata Plan"
                            else -> "Kirayedar Unlock"
                        }
                        val thumbBmp by ImageUtils.rememberScaledBitmap(tx.proofImagePath, maxDim = 240)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.subtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (thumbBmp != null) {
                                        Image(
                                            bitmap = thumbBmp!!,
                                            contentDescription = "Tap to view payment screenshot",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .border(1.dp, ext.subtleBorder, RoundedCornerShape(8.dp))
                                                .clickable { previewProofPath = tx.proofImagePath }
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${formatRupees(tx.amountInr)} • $purposeLabel",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = "${tx.payerPhone} • ${tx.state}\nUTR: ${tx.utrRef.ifBlank { "—" }} • ${timeFormat.format(Date(tx.createdAt))}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.textMuted
                                        )
                                        if (tx.proofImagePath != null) {
                                            Text(
                                                text = "स्क्रीनशॉट बड़ा देखने के लिए फोटो पर टैप करें",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = WalletBlueStart
                                            )
                                        } else {
                                            Text(
                                                text = "बिना स्क्रीनशॉट (केवल UTR दर्ज)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = WalletAmberText
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onRejectPayment(tx) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("reject_payment_${tx.id}")
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reject")
                                    }
                                    Button(
                                        onClick = { onApprovePayment(tx) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = WalletGreenText),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("approve_payment_${tx.id}")
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Approve")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        previewProofPath?.let { path ->
            ZoomableImageDialog(
                imagePath = path,
                title = "पेमेंट स्क्रीनशॉट प्रूफ • Payment Proof",
                onDismiss = { previewProofPath = null }
            )
        }

        // Expandable Per-Day Ledger + Recent Transactions
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showLedger = !showLedger }
                        .padding(horizontal = 4.dp)
                        .testTag("admin_wallet_ledger_toggle"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = WalletTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Per-Day Ledger & Transactions • दैनिक हिसाब",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = if (dailySummaries.isEmpty()) "No verified payments recorded yet"
                                else "${dailySummaries.size} day(s) • Tap to view details",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textMuted
                            )
                        }
                    }
                    Icon(
                        imageVector = if (showLedger) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (showLedger) "Collapse ledger" else "Expand ledger",
                        tint = ext.textMuted
                    )
                }

                AnimatedVisibility(visible = showLedger) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (transactions.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = WalletTealBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Verified UPI QR payments (₹10 Kirayedar unlocks, Owner extra room posts 2–5, and Membership plans) will appear here day-by-day.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WalletBlueStart,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            // Daily Totals
                            Text(
                                text = "Per-Day Summary • प्रतिदिन कुल",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = ext.textMuted
                            )
                            dailySummaries.forEach { day ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (day.dateKey == todayKey) WalletGreenBg else MaterialTheme.colorScheme.surfaceContainerLow)
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (day.dateKey == todayKey) "${day.dateKey} (Today)" else day.dateKey,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (day.dateKey == todayKey) WalletGreenText else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "• ${day.count} tx",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.textMuted
                                        )
                                    }
                                    Text(
                                        text = formatRupees(day.totalInr),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = if (day.dateKey == todayKey) WalletGreenText else WalletBlueStart
                                    )
                                }
                            }

                            HorizontalDivider(color = ext.subtleBorder)

                            // Recent Transactions
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ReceiptLong,
                                    contentDescription = null,
                                    tint = WalletBlueStart,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Recent Verified Payments (${transactions.take(15).size})",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ext.textMuted
                                )
                            }
                            transactions.take(15).forEach { tx ->
                                val purposeLabel = when (tx.purpose) {
                                    "OWNER_POST" -> "Owner Room Post"
                                    "MEMBERSHIP" -> tx.planTitle ?: "Sadasyata Plan"
                                    else -> "Kirayedar Unlock"
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.background,
                                    border = BorderStroke(1.dp, ext.subtleBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "$purposeLabel • ${tx.state}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${tx.payerPhone} • UTR: ${tx.utrRef.ifBlank { "—" }} • ${timeFormat.format(Date(tx.createdAt))}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                color = ext.textMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = WalletGreenBg
                                        ) {
                                            Text(
                                                text = "+${formatRupees(tx.amountInr)}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = WalletGreenText,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
    }
}

@Composable
private fun WalletBreakdownPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminStateWiseDashboardSection(
    listings: List<RoomListingEntity>,
    tickets: List<SupportTicketEntity>,
    onReplyTicket: (Long, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = RoomMitraThemeDefaults.colors
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(0) } // 0=All(36), 1=Active, 2=Booked, 3=Complaints/Suggestions
    var expandedState by remember { mutableStateOf<String?>(null) }
    var showAllStates by remember { mutableStateOf(false) }

    val stateInsights = remember(listings, tickets) {
        val allStates = RoomFilterOptions.postableStates
        allStates.map { st ->
            val stRooms = listings.filter { it.state.equals(st, ignoreCase = true) }
            val stTickets = tickets.filter { it.state.equals(st, ignoreCase = true) }
            StateInsight(
                stateName = st,
                totalRooms = stRooms.size,
                bookedRooms = stRooms.count { it.isBooked },
                vacantRooms = stRooms.count { !it.isBooked },
                tickets = stTickets
            )
        }
    }

    val allIndiaTickets = remember(tickets) {
        tickets.filter { t ->
            RoomFilterOptions.postableStates.none { it.equals(t.state, ignoreCase = true) }
        }
    }

    val totalBookedAllIndia = remember(listings) { listings.count { it.isBooked } }
    val activeStatesCount = remember(stateInsights) { stateInsights.count { it.hasActivity } }
    val totalComplaintsCount = tickets.size

    val filteredInsights = remember(stateInsights, searchQuery, activeFilter) {
        val q = searchQuery.trim().lowercase()
        stateInsights.filter { insight ->
            val matchesQuery = q.isEmpty() || insight.stateName.lowercase().contains(q)
            val matchesFilter = when (activeFilter) {
                1 -> insight.hasActivity
                2 -> insight.bookedRooms > 0
                3 -> insight.tickets.isNotEmpty()
                else -> true
            }
            matchesQuery && matchesFilter
        }.sortedWith(
            compareByDescending<StateInsight> { it.bookedRooms }
                .thenByDescending { it.tickets.size }
                .thenByDescending { it.totalRooms }
                .thenBy { it.stateName }
        )
    }

    val displayedInsights = if (showAllStates || searchQuery.isNotBlank() || activeFilter != 0) {
        filteredInsights
    } else {
        filteredInsights.take(8)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = "All-India State Reports",
                tint = WalletTeal,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "All-India State Reports • भारत के सभी राज्यों की रिपोर्ट",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // All-India Summary KPI Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InsightKpiCard(
                label = "Active States",
                value = "$activeStatesCount / ${RoomFilterOptions.postableStates.size}",
                iconTint = WalletBlueStart,
                bgColor = MaterialTheme.colorScheme.surface,
                borderColor = ext.subtleBorder,
                modifier = Modifier.weight(1f)
            )
            InsightKpiCard(
                label = "Booked Rooms",
                value = totalBookedAllIndia.toString(),
                iconTint = WalletGreenText,
                bgColor = WalletGreenBg,
                borderColor = Color(0xFFB3E3C2),
                modifier = Modifier.weight(1f)
            )
            InsightKpiCard(
                label = "Issues/सुझाव",
                value = totalComplaintsCount.toString(),
                iconTint = WalletAmberText,
                bgColor = WalletAmberBg,
                borderColor = Color(0xFFEBD28B),
                modifier = Modifier.weight(1f)
            )
        }

        // Search + Filter Container
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.subtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_state_dashboard_card")
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search any Indian state / UT (e.g. Maharashtra, UP, Bihar)...") },
                    leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = "Search states") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_state_search_input")
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = activeFilter == 0,
                        onClick = { activeFilter = 0 },
                        label = { Text("All (${RoomFilterOptions.postableStates.size})") },
                        modifier = Modifier.testTag("admin_state_filter_all")
                    )
                    FilterChip(
                        selected = activeFilter == 1,
                        onClick = { activeFilter = 1 },
                        label = { Text("Active ($activeStatesCount)") },
                        modifier = Modifier.testTag("admin_state_filter_active")
                    )
                    FilterChip(
                        selected = activeFilter == 2,
                        onClick = { activeFilter = 2 },
                        label = { Text("Booked (${stateInsights.count { it.bookedRooms > 0 }})") },
                        modifier = Modifier.testTag("admin_state_filter_booked")
                    )
                    FilterChip(
                        selected = activeFilter == 3,
                        onClick = { activeFilter = 3 },
                        label = { Text("Complaints (${stateInsights.count { it.tickets.isNotEmpty() }})") },
                        modifier = Modifier.testTag("admin_state_filter_issues")
                    )
                }

                // General / Unassigned All-India Complaints & Suggestions
                if (allIndiaTickets.isNotEmpty() && (activeFilter == 0 || activeFilter == 3) && searchQuery.isBlank()) {
                    StateInsightRow(
                        insight = StateInsight(
                            stateName = "All India (Unassigned)",
                            totalRooms = 0,
                            bookedRooms = 0,
                            vacantRooms = 0,
                            tickets = allIndiaTickets
                        ),
                        isExpanded = expandedState == "All India (Unassigned)",
                        onToggle = {
                            expandedState = if (expandedState == "All India (Unassigned)") null else "All India (Unassigned)"
                        },
                        onReplyTicket = onReplyTicket
                    )
                }

                if (displayedInsights.isEmpty()) {
                    Text(
                        text = "No matching states found.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textMuted,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    displayedInsights.forEach { insight ->
                        StateInsightRow(
                            insight = insight,
                            isExpanded = expandedState == insight.stateName,
                            onToggle = {
                                expandedState = if (expandedState == insight.stateName) null else insight.stateName
                            },
                            onReplyTicket = onReplyTicket
                        )
                    }
                }

                if (searchQuery.isBlank() && activeFilter == 0 && filteredInsights.size > 8) {
                    TextButton(
                        onClick = { showAllStates = !showAllStates },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("admin_state_show_all_button")
                    ) {
                        Text(
                            text = if (showAllStates) "Show Top 8 States"
                            else "Show All ${filteredInsights.size} States & UTs • सभी राज्य देखें",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = WalletBlueStart
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightKpiCard(
    label: String,
    value: String,
    iconTint: Color,
    bgColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = iconTint,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = iconTint.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StateInsightRow(
    insight: StateInsight,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onReplyTicket: (Long, String) -> Unit
) {
    val ext = RoomMitraThemeDefaults.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isExpanded) WalletTealBg else MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, if (isExpanded) WalletTeal.copy(alpha = 0.5f) else ext.subtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { onToggle() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = insight.stateName,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MiniCountBadge(
                            text = "Booked: ${insight.bookedRooms}",
                            bg = if (insight.bookedRooms > 0) WalletGreenBg else MaterialTheme.colorScheme.surfaceContainerLow,
                            fg = if (insight.bookedRooms > 0) WalletGreenText else ext.textMuted
                        )
                        MiniCountBadge(
                            text = "Vacant: ${insight.vacantRooms}",
                            bg = MaterialTheme.colorScheme.surfaceContainerLow,
                            fg = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        MiniCountBadge(
                            text = "Issues: ${insight.tickets.size}",
                            bg = if (insight.tickets.isNotEmpty()) WalletAmberBg else MaterialTheme.colorScheme.surfaceContainerLow,
                            fg = if (insight.tickets.isNotEmpty()) WalletAmberText else ext.textMuted
                        )
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse ${insight.stateName}" else "Expand ${insight.stateName}",
                    tint = ext.textMuted
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = ext.subtleBorder)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HomeWork,
                            contentDescription = null,
                            tint = WalletBlueStart,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Total Rooms: ${insight.totalRooms}  •  Booked: ${insight.bookedRooms}  •  Vacant: ${insight.vacantRooms}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = WalletBlueStart
                        )
                    }

                    if (insight.tickets.isEmpty()) {
                        Text(
                            text = "No complaints or suggestions from ${insight.stateName} yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textMuted
                        )
                    } else {
                        insight.tickets.forEach { ticket ->
                            StateTicketInlineCard(ticket = ticket, onReply = onReplyTicket)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniCountBadge(
    text: String,
    bg: Color,
    fg: Color
) {
    Surface(shape = RoundedCornerShape(6.dp), color = bg) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
            color = fg,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun StateTicketInlineCard(
    ticket: SupportTicketEntity,
    onReply: (Long, String) -> Unit
) {
    val ext = RoomMitraThemeDefaults.colors
    var replyDraft by remember(ticket.id) { mutableStateOf(ticket.adminReply.orEmpty()) }
    val isResolved = ticket.status == "Resolved"
    val maskedPhone = remember(ticket.userPhone) {
        val digits = ticket.userPhone.filter { it.isDigit() }.takeLast(10)
        if (digits.length == 10) "••••••${digits.takeLast(4)}" else ticket.userPhone
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.subtleBorder),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (isResolved) WalletGreenBg else WalletAmberBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isResolved) Icons.Rounded.CheckCircle else Icons.Rounded.ReportProblem,
                            contentDescription = null,
                            tint = if (isResolved) WalletGreenText else WalletAmberText,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = ticket.category,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                MiniCountBadge(
                    text = ticket.status,
                    bg = if (isResolved) WalletGreenBg else WalletAmberBg,
                    fg = if (isResolved) WalletGreenText else WalletAmberText
                )
            }
            Text(text = ticket.message, style = MaterialTheme.typography.bodySmall)
            Text(
                text = "User: $maskedPhone" + (ticket.relatedRoomTitle?.let { " • Room: $it" } ?: ""),
                style = MaterialTheme.typography.labelSmall,
                color = ext.textMuted
            )
            if (isResolved && !ticket.adminReply.isNullOrBlank()) {
                Text(
                    text = "Admin Reply: ${ticket.adminReply}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = WalletTeal
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = replyDraft,
                        onValueChange = { replyDraft = it },
                        placeholder = { Text("Write reply...", style = MaterialTheme.typography.labelSmall) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (replyDraft.isNotBlank()) onReply(ticket.id, replyDraft.trim())
                        },
                        enabled = replyDraft.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = WalletBlueStart),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("admin_state_ticket_reply_${ticket.id}")
                    ) {
                        Icon(imageVector = Icons.Rounded.Send, contentDescription = "Send reply", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
