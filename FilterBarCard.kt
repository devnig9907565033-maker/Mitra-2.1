package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.LocalizedCopy
import com.example.data.model.MitraV2Copy
import com.example.data.model.RoomFilterOptions
import com.example.ui.state.RoomFilterState
import com.example.ui.theme.RoomMitraThemeDefaults

@Composable
fun FilterBarCard(
    filters: RoomFilterState,
    radiusKm: Int,
    radiusModuleEnabled: Boolean,
    resultCount: Int,
    copy: LocalizedCopy,
    v2: MitraV2Copy,
    onQueryChange: (String) -> Unit,
    onStateSelected: (String) -> Unit,
    onRoomTypeSelected: (String) -> Unit,
    onToggleRadiusFilter: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = RoomMitraThemeDefaults.colors
    var stateDropdownExpanded by remember { mutableStateOf(false) }
    var queryDraft by remember { mutableStateOf(filters.query) }
    androidx.compose.runtime.LaunchedEffect(filters.query) {
        if (filters.query.isEmpty() && queryDraft.isNotEmpty()) queryDraft = ""
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, extendedColors.subtleBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            OutlinedTextField(
                value = queryDraft,
                onValueChange = { next ->
                    queryDraft = next
                    onQueryChange(next)
                },
                placeholder = {
                    Text(
                        text = copy.searchPlaceholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extendedColors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search rooms",
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (queryDraft.isNotEmpty()) {
                        IconButton(onClick = {
                            queryDraft = ""
                            onQueryChange("")
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = extendedColors.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = extendedColors.subtleBorder,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, extendedColors.subtleBorder),
                        onClick = { stateDropdownExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("state_filter_dropdown")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationCity,
                                    contentDescription = copy.stateLabel,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (filters.selectedState == "All States") copy.allStatesLabel else filters.selectedState,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Open state list",
                                tint = extendedColors.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = stateDropdownExpanded,
                        onDismissRequest = { stateDropdownExpanded = false },
                        modifier = Modifier.heightIn(max = 320.dp)
                    ) {
                        RoomFilterOptions.indianStates.forEach { stateName ->
                            val label = if (stateName == "All States") copy.allStatesLabel else stateName
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = label,
                                        fontWeight = if (filters.selectedState == stateName) FontWeight.Bold else FontWeight.Normal,
                                        color = if (filters.selectedState == stateName) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                },
                                onClick = {
                                    stateDropdownExpanded = false
                                    onStateSelected(stateName)
                                }
                            )
                        }
                    }
                }

                if (radiusModuleEnabled) {
                    FilterChip(
                        selected = filters.useRadiusFilter,
                        onClick = onToggleRadiusFilter,
                        label = {
                            Text(
                                text = v2.radiusChipLabel(radiusKm),
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier.testTag("radius_filter_chip")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoomFilterOptions.roomTypes.forEach { roomType ->
                    val selected = filters.selectedRoomType == roomType
                    val displayLabel = if (roomType == "All") copy.allTypesLabel else roomType
                    FilterChip(
                        selected = selected,
                        onClick = { onRoomTypeSelected(roomType) },
                        label = { Text(text = displayLabel, style = MaterialTheme.typography.labelMedium) },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = extendedColors.tagBg,
                            labelColor = extendedColors.tagText
                        ),
                        border = null,
                        modifier = Modifier.testTag("type_chip_$roomType")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$resultCount ${if (resultCount == 1) copy.roomsFoundSingular else copy.roomsFoundPlural}",
                    style = MaterialTheme.typography.labelMedium,
                    color = extendedColors.textMuted
                )

                if (filters.isActive) {
                    TextButton(
                        onClick = onReset,
                        modifier = Modifier.testTag("reset_filters_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = copy.resetFilters, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
