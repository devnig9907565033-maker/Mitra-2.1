package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PaymentCopy
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.RoomMitraThemeDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentGateSheet(
    isOwnerFlow: Boolean,
    feeInr: Int,
    planTitle: String?,
    adminUpiId: String,
    adminQrPath: String?,
    utrInput: String,
    errorMessage: String?,
    paymentCopy: PaymentCopy,
    onUtrChange: (String) -> Unit,
    onVerifyAndUnlock: () -> Unit,
    onUpiCopied: () -> Unit,
    onDismiss: () -> Unit,
    proofImagePath: String? = null,
    isVerifying: Boolean = false,
    onPickProofScreenshot: (android.net.Uri) -> Unit = {},
    onRemoveProofScreenshot: () -> Unit = {}
) {
    val extendedColors = RoomMitraThemeDefaults.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val proofPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onPickProofScreenshot(uri) }
    val proofBitmap by ImageUtils.rememberScaledBitmap(proofImagePath, maxDim = 640)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extendedColors.priceBadgeBg,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.QrCodeScanner,
                                contentDescription = null,
                                tint = extendedColors.callButtonBg
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = planTitle ?: "Scan & Pay ₹$feeInr • ₹$feeInr भुगतान करें",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (isOwnerFlow) paymentCopy.paymentSheetSubtitleOwner else paymentCopy.paymentSheetSubtitleTenant,
                            style = MaterialTheme.typography.bodySmall,
                            color = extendedColors.textMuted
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_payment_sheet")
                ) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "Close payment sheet")
                }
            }

            // Amount Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extendedColors.priceBadgeBg,
                border = BorderStroke(1.dp, extendedColors.callButtonBg.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = paymentCopy.amountLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = extendedColors.priceBadgeText
                        )
                        Text(
                            text = "GPay • PhonePe • Paytm",
                            style = MaterialTheme.typography.labelSmall,
                            color = extendedColors.priceBadgeText.copy(alpha = 0.8f)
                        )
                    }
                    Text(
                        text = "₹$feeInr",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = extendedColors.priceBadgeText
                    )
                }
            }

            // Admin Uploaded QR Code
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, extendedColors.subtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QrImagePreview(
                        qrFilePath = adminQrPath,
                        emptyText = paymentCopy.noQrUploadedWarning,
                        modifier = Modifier
                            .size(210.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.5.dp, extendedColors.subtleBorder, RoundedCornerShape(14.dp))
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = extendedColors.tagBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = adminUpiId,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = extendedColors.tagText,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(adminUpiId))
                                    onUpiCopied()
                                },
                                modifier = Modifier.testTag("copy_upi_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = paymentCopy.copyUpiButton,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(paymentCopy.copyUpiButton)
                            }
                        }
                    }

                    Text(
                        text = paymentCopy.scanQrInstruction,
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.textMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // 12-Digit UTR Input
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(text = paymentCopy.utrLabel, style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(
                    value = utrInput,
                    onValueChange = onUtrChange,
                    placeholder = {
                        Text(text = paymentCopy.utrPlaceholder, style = MaterialTheme.typography.bodyMedium)
                    },
                    supportingText = {
                        Text(
                            text = "${utrInput.length}/12",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End
                        )
                    },
                    isError = errorMessage != null,
                    enabled = !isVerifying,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OutfitFontFamily,
                        letterSpacing = 1.5.sp
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = extendedColors.callButtonBg,
                        unfocusedBorderColor = extendedColors.subtleBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_utr_input")
                )
            }

            // Payment Screenshot Upload (for manual Admin verification)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, extendedColors.subtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "पेमेंट स्क्रीनशॉट अपलोड करें (AI + Admin सत्यापन अनिवार्य)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (proofBitmap != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                bitmap = proofBitmap!!,
                                contentDescription = "Uploaded payment screenshot",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, extendedColors.subtleBorder, RoundedCornerShape(10.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "स्क्रीनशॉट संलग्न हो गया",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = extendedColors.priceBadgeText
                                )
                                Text(
                                    text = "AI आपके दर्ज UTR का स्क्रीनशॉट से मिलान करेगा। दोनों मिलने पर Admin अप्रूवल पेंडिंग होगा।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extendedColors.textMuted
                                )
                            }
                            IconButton(
                                onClick = onRemoveProofScreenshot,
                                enabled = !isVerifying,
                                modifier = Modifier.testTag("remove_payment_proof_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove screenshot",
                                    tint = extendedColors.dangerText
                                )
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                proofPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !isVerifying,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("upload_payment_proof_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.UploadFile,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("GPay / PhonePe स्क्रीनशॉट चुनें (अनिवार्य)")
                        }
                    }
                }
            }

            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = extendedColors.dangerBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.labelMedium,
                        color = extendedColors.dangerText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = onVerifyAndUnlock,
                enabled = !isVerifying,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extendedColors.callButtonBg,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("verify_payment_button")
            ) {
                if (isVerifying) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI स्क्रीनशॉट और UTR जाँच रहा है...",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                } else {
                    Icon(imageVector = Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isOwnerFlow) paymentCopy.verifyPublishButton else paymentCopy.verifyUnlockButton,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Direct transfer • One-time ₹$feeInr per login session",
                    style = MaterialTheme.typography.labelSmall,
                    color = extendedColors.textMuted
                )
            }
        }
    }
}
