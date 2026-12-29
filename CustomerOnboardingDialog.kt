package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.state.ProfileRole
import com.example.ui.theme.RoomMitraThemeDefaults

/**
 * Mandatory post-login customer profile notification dialog.
 * Blocks proceeding into the app until Name, 10-digit Mobile Number, and Full Address/Pata are completed.
 */
@Composable
fun CustomerOnboardingDialog(
    initialPhone: String,
    initialName: String,
    initialAddress: String,
    onComplete: (role: ProfileRole, fullName: String, phone: String, address: String) -> Unit
) {
    val ext = RoomMitraThemeDefaults.colors
    var selectedRole by remember { mutableStateOf<ProfileRole?>(null) }
    var fullName by remember { mutableStateOf(initialName) }
    var phone by remember {
        mutableStateOf(initialPhone.filter { it.isDigit() }.takeLast(10))
    }
    var address by remember { mutableStateOf(initialAddress) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = { /* Mandatory — cannot dismiss until details are saved */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 10.dp,
            border = BorderStroke(1.2.dp, ext.headerEnd.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp)
                .testTag("customer_onboarding_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Top notification header banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(ext.headerStart, ext.headerEnd))
                        )
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = "Mandatory profile notification",
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "पहले अपना विवरण पूरा करें",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "Complete your Mobile & Address to continue",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFEF3C7),
                        border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "सूचना: सुरक्षा और असली सेवा के लिए आगे बढ़ने से पहले अपना मोबाइल नंबर और पूरा पता (एरिया, शहर, लैंडमार्क) भरना अनिवार्य है।",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 16.sp
                            ),
                            color = Color(0xFF78350F),
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Text(
                        text = "अपनी सदस्यता / रोल चुनें • Select Role (अनिवार्य) *",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoleSelectChip(
                            title = "किरायेदार",
                            subtitle = "Tenant",
                            icon = Icons.Rounded.Search,
                            selected = selectedRole == ProfileRole.TENANT,
                            accent = ext.headerEnd,
                            onClick = {
                                selectedRole = ProfileRole.TENANT
                                errorMsg = null
                            },
                            testTag = "onboarding_role_tenant",
                            modifier = Modifier.weight(1f)
                        )
                        RoleSelectChip(
                            title = "रूम मालिक",
                            subtitle = "Room Owner",
                            icon = Icons.Rounded.Home,
                            selected = selectedRole == ProfileRole.OWNER,
                            accent = ext.headerStart,
                            onClick = {
                                selectedRole = ProfileRole.OWNER
                                errorMsg = null
                            },
                            testTag = "onboarding_role_owner",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            errorMsg = null
                        },
                        label = { Text("पूरा नाम / Full Name *") },
                        placeholder = { Text("जैसे: राहुल शर्मा") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Rounded.Person, contentDescription = null)
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input")
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = {
                            phone = it.filter { ch -> ch.isDigit() }.take(10)
                            errorMsg = null
                        },
                        label = { Text("मोबाइल नंबर / Mobile Number *") },
                        placeholder = { Text("10 अंकों का मोबाइल नंबर") },
                        prefix = { Text("+91 ") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Rounded.Phone, contentDescription = null)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_phone_input")
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = {
                            address = it
                            errorMsg = null
                        },
                        label = { Text("पूरा पता / Full Address & Area *") },
                        placeholder = { Text("मकान नं., गली/एरिया, शहर, लैंडमार्क") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Rounded.LocationOn, contentDescription = null)
                        },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_address_input")
                    )

                    if (!errorMsg.isNullOrBlank()) {
                        Text(
                            text = errorMsg.orEmpty(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ext.dangerText,
                            modifier = Modifier.testTag("onboarding_error_text")
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = {
                            val chosenRole = selectedRole
                            val cleanName = fullName.trim()
                            val cleanPhone = phone.filter { it.isDigit() }.takeLast(10)
                            val cleanAddress = address.trim()
                            when {
                                chosenRole == null -> {
                                    errorMsg = "कृपया पहले चुनें कि आप 'किरायेदार' हैं या 'रूम मालिक'।"
                                }
                                cleanName.length < 2 -> {
                                    errorMsg = "कृपया अपना सही पूरा नाम लिखें। / Please enter your full name."
                                }
                                cleanPhone.length != 10 -> {
                                    errorMsg = "कृपया सही 10-अंकों का मोबाइल नंबर दर्ज करें। / Enter a valid 10-digit mobile number."
                                }
                                cleanAddress.length < 6 -> {
                                    errorMsg = "कृपया अपना पूरा पता (एरिया, शहर, लैंडमार्क) लिखें। / Enter your complete address & area."
                                }
                                else -> {
                                    onComplete(chosenRole, cleanName, "+91$cleanPhone", cleanAddress)
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ext.headerStart,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("onboarding_submit_button")
                    ) {
                        Text(
                            text = "सेव करें और आगे बढ़ें • Save & Continue",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleSelectChip(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(if (selected) 1.6.dp else 1.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .heightIn(min = 52.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = subtitle,
                tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) accent else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
