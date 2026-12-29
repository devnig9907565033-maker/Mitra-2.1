package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MitraV2Copy
import com.example.data.model.RoomFilterOptions
import com.example.data.model.SupportTicketEntity
import com.example.ui.state.SupportState
import com.example.ui.theme.RoomMitraThemeDefaults

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HelpSupportScreen(
    supportState: SupportState,
    tickets: List<SupportTicketEntity>,
    supportPhone: String,
    v2: MitraV2Copy,
    onBack: () -> Unit,
    onTabChange: (Int) -> Unit,
    onCallSupport: () -> Unit,
    onChatInputChange: (String) -> Unit,
    onSendChat: (String?) -> Unit,
    onUpdateReport: (category: String, roomTitle: String, message: String, state: String) -> Unit,
    onSubmitReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = RoomMitraThemeDefaults.colors
    val categories = listOf("Fraud Report", "Payment Issue", "Listing Help", "Suggestion / सुझाव", "General")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top row with Back button & Direct Call Support CTA
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onBack, modifier = Modifier.testTag("support_back_button")) {
                Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                Spacer(modifier = Modifier.width(6.dp))
                Text(v2.supportTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            }
        }

        // Helpline Call Banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(42.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(imageVector = Icons.Rounded.SupportAgent, contentDescription = null, tint = Color.White)
                        }
                    }
                    Column {
                        Text(text = v2.supportSubtitle, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        Text(text = supportPhone, style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                    }
                }
                Button(
                    onClick = onCallSupport,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("support_call_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // 3 Sub-Tabs
        TabRow(selectedTabIndex = supportState.activeTab, containerColor = MaterialTheme.colorScheme.surface) {
            Tab(
                selected = supportState.activeTab == 0,
                onClick = { onTabChange(0) },
                text = { Text(v2.supportLiveChatTab, maxLines = 1) },
                modifier = Modifier.testTag("support_tab_chat")
            )
            Tab(
                selected = supportState.activeTab == 1,
                onClick = { onTabChange(1) },
                text = { Text(v2.supportFaqTab, maxLines = 1) },
                modifier = Modifier.testTag("support_tab_faq")
            )
            Tab(
                selected = supportState.activeTab == 2,
                onClick = { onTabChange(2) },
                text = { Text(v2.supportReportTab, maxLines = 1) },
                modifier = Modifier.testTag("support_tab_report")
            )
        }

        when (supportState.activeTab) {
            0 -> {
                // 24x7 Real Streaming Gemini AI Support Chat
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        supportState.chatMessages.forEach { msg ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = if (msg.isFromUser) Alignment.CenterEnd else Alignment.CenterStart
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = when {
                                        msg.isError -> ext.dangerBg
                                        msg.isFromUser -> ext.chatUserBg
                                        else -> ext.chatOwnerBg
                                    },
                                    modifier = Modifier.widthIn(max = 290.dp)
                                ) {
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                                        color = when {
                                            msg.isError -> ext.dangerText
                                            msg.isFromUser -> ext.chatUserText
                                            else -> ext.chatOwnerText
                                        },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = supportState.chatInput,
                                onValueChange = onChatInputChange,
                                placeholder = { Text(v2.supportChatPlaceholder, style = MaterialTheme.typography.bodySmall) },
                                singleLine = true,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("support_chat_input")
                            )
                            Surface(
                                onClick = { onSendChat(null) },
                                enabled = supportState.chatInput.isNotBlank() && !supportState.isStreaming,
                                shape = CircleShape,
                                color = if (supportState.chatInput.isNotBlank() && !supportState.isStreaming) {
                                    MaterialTheme.colorScheme.primary
                                } else ext.subtleBorder,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("support_chat_send")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (supportState.isStreaming) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Send,
                                            contentDescription = "Send",
                                            tint = if (supportState.chatInput.isNotBlank()) Color.White else ext.textMuted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // Expandable Bilingual FAQ Guide
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    v2.supportFaqs.forEach { (question, answer) ->
                        var expanded by remember { mutableStateOf(false) }
                        Surface(
                            onClick = { expanded = !expanded },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.subtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.HelpOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Text(
                                            text = question,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                    Icon(
                                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        tint = ext.textMuted
                                    )
                                }
                                AnimatedVisibility(visible = expanded) {
                                    Text(
                                        text = answer,
                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                        color = ext.textMuted,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                // Report Fraud / Payment Issue Form + Ticket Tracker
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
                        Text(text = v2.reportCategoryLabel, style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = supportState.reportCategory == cat,
                                    onClick = { onUpdateReport(cat, supportState.reportRoomTitle, supportState.reportMessage, supportState.reportState) },
                                    label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                        var stateMenuOpen by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = stateMenuOpen,
                            onExpandedChange = { stateMenuOpen = it },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = supportState.reportState,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("State / राज्य चुनें") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateMenuOpen) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .testTag("support_state_dropdown")
                            )
                            ExposedDropdownMenu(
                                expanded = stateMenuOpen,
                                onDismissRequest = { stateMenuOpen = false }
                            ) {
                                RoomFilterOptions.postableStates.forEach { st ->
                                    DropdownMenuItem(
                                        text = { Text(st) },
                                        onClick = {
                                            onUpdateReport(supportState.reportCategory, supportState.reportRoomTitle, supportState.reportMessage, st)
                                            stateMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = supportState.reportRoomTitle,
                            onValueChange = { onUpdateReport(supportState.reportCategory, it, supportState.reportMessage, supportState.reportState) },
                            label = { Text(v2.reportRoomOptionalLabel) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = supportState.reportMessage,
                            onValueChange = { onUpdateReport(supportState.reportCategory, supportState.reportRoomTitle, it, supportState.reportState) },
                            label = { Text(v2.reportMessageLabel) },
                            placeholder = { Text(v2.reportMessagePlaceholder, style = MaterialTheme.typography.bodySmall) },
                            minLines = 3,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("support_report_input")
                        )
                        Button(
                            onClick = onSubmitReport,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("support_submit_report")
                        ) {
                            Icon(imageVector = Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(v2.submitReportButton, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }

                if (tickets.isNotEmpty()) {
                    Text(text = "${v2.myTicketsTitle} (${tickets.size})", style = MaterialTheme.typography.titleSmall)
                    tickets.forEach { t ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.subtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = t.category, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                        Text(text = t.state, style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (t.status == "Resolved") ext.priceBadgeBg else ext.mitraNoteBg
                                    ) {
                                        Text(
                                            text = t.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (t.status == "Resolved") ext.priceBadgeText else ext.mitraNoteText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(text = t.message, style = MaterialTheme.typography.bodySmall)
                                if (!t.adminReply.isNullOrBlank()) {
                                    Text(
                                        text = "Support Reply: ${t.adminReply}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.secondary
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
