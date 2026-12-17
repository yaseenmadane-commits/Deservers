package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ManagementSchemeDirectory
import com.example.data.ManagementTrack
import com.example.data.SchemeCatalog
import com.example.model.Scheme
import com.example.model.StudentProfileInput
import com.example.ui.components.SchemeSummaryCard
import com.example.ui.displayPortalHost
import com.example.ui.formatInrCompact
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.openOfficialPortalUrl
import com.example.ui.theme.*

private enum class ManagementColumnFocus {
    BOTH,
    GOVERNMENT_ONLY,
    PRIVATE_ONLY
}

@Composable
fun ManagementStudentsScreen(
    profile: StudentProfileInput,
    trackedIds: Set<String>,
    onSchemeClick: (Scheme) -> Unit,
    onBookmarkClick: (Scheme) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val focusManager = LocalFocusManager.current

    var selectedTrack by remember { mutableStateOf(ManagementTrack.MANAGEMENT_QUOTA) }
    var searchQuery by remember { mutableStateOf("") }
    var onlyProfileMatches by remember { mutableStateOf(false) }
    var includeLoans by remember { mutableStateOf(true) }
    var columnFocus by remember { mutableStateOf(ManagementColumnFocus.BOTH) }

    val partitioned = remember(
        selectedTrack,
        searchQuery,
        onlyProfileMatches,
        includeLoans,
        profile
    ) {
        ManagementSchemeDirectory.partition(
            schemes = SchemeCatalog.allSchemes,
            track = selectedTrack,
            searchQuery = searchQuery,
            onlyProfileMatches = onlyProfileMatches,
            includeLoans = includeLoans,
            profile = profile
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header + Track Switcher + Search
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(NavySecondary, EmeraldPrimary)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.managementTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = strings.managementSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                        Surface(
                            color = GoldAccent,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${partitioned.governmentSchemes.size + partitioned.privateSchemes.size}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = NavySecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Track selector + Search
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = selectedTrack == ManagementTrack.MANAGEMENT_QUOTA,
                        onClick = { selectedTrack = ManagementTrack.MANAGEMENT_QUOTA },
                        leadingIcon = {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(strings.managementQuotaTrack) },
                        modifier = Modifier.testTag("mgmt_track_quota")
                    )
                    FilterChip(
                        selected = selectedTrack == ManagementTrack.BBA_MBA_COURSES,
                        onClick = { selectedTrack = ManagementTrack.BBA_MBA_COURSES },
                        leadingIcon = {
                            Icon(Icons.Filled.BusinessCenter, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(strings.managementCoursesTrack) },
                        modifier = Modifier.testTag("mgmt_track_courses")
                    )
                    FilterChip(
                        selected = onlyProfileMatches,
                        onClick = { onlyProfileMatches = !onlyProfileMatches },
                        leadingIcon = {
                            Icon(Icons.Filled.PersonSearch, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("${strings.matchProfileFilter} (${partitioned.eligibleIdsForProfile.size})") },
                        modifier = Modifier.testTag("mgmt_match_profile_chip")
                    )
                    FilterChip(
                        selected = !includeLoans,
                        onClick = { includeLoans = !includeLoans },
                        leadingIcon = {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Grants Only") },
                        modifier = Modifier.testTag("mgmt_grants_only_chip")
                    )
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = strings.searchPlaceholder,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search management schemes") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("management_search_input")
                )
            }
        }

        // Two-Column Section Header Selector (Government | Private)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SectionColumnHeaderCard(
                title = strings.governmentSectionLabel,
                subtitle = "State & Central",
                count = partitioned.governmentSchemes.size,
                icon = Icons.Filled.AccountBalance,
                accentColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                isHighlighted = columnFocus != ManagementColumnFocus.PRIVATE_ONLY,
                isSingleFocused = columnFocus == ManagementColumnFocus.GOVERNMENT_ONLY,
                onClick = {
                    columnFocus = if (columnFocus == ManagementColumnFocus.GOVERNMENT_ONLY) {
                        ManagementColumnFocus.BOTH
                    } else {
                        ManagementColumnFocus.GOVERNMENT_ONLY
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mgmt_govt_column_header")
            )

            SectionColumnHeaderCard(
                title = strings.privateSectionLabel,
                subtitle = "CSR, Trusts & Banks",
                count = partitioned.privateSchemes.size,
                icon = Icons.Filled.CorporateFare,
                accentColor = NavySecondary,
                containerColor = GoldAccent.copy(alpha = 0.22f),
                isHighlighted = columnFocus != ManagementColumnFocus.GOVERNMENT_ONLY,
                isSingleFocused = columnFocus == ManagementColumnFocus.PRIVATE_ONLY,
                onClick = {
                    columnFocus = if (columnFocus == ManagementColumnFocus.PRIVATE_ONLY) {
                        ManagementColumnFocus.BOTH
                    } else {
                        ManagementColumnFocus.PRIVATE_ONLY
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mgmt_private_column_header")
            )
        }

        // Body: Two Columns Side-by-Side (Government | Private) or Focused Single Column
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        ) {
            val isWide = maxWidth >= 600.dp

            when (columnFocus) {
                ManagementColumnFocus.BOTH -> {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Column 1: Government Eligible Schemes
                        ManagementSchemeColumnList(
                            schemes = partitioned.governmentSchemes,
                            trackedIds = trackedIds,
                            eligibleIdsForProfile = partitioned.eligibleIdsForProfile,
                            isGovernment = true,
                            isWideCard = isWide,
                            emptyLabel = "No Govt schemes match filter",
                            onSchemeClick = onSchemeClick,
                            onBookmarkClick = onBookmarkClick,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("mgmt_govt_column_list")
                        )

                        VerticalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxHeight()
                        )

                        // Column 2: Private Eligible Schemes
                        ManagementSchemeColumnList(
                            schemes = partitioned.privateSchemes,
                            trackedIds = trackedIds,
                            eligibleIdsForProfile = partitioned.eligibleIdsForProfile,
                            isGovernment = false,
                            isWideCard = isWide,
                            emptyLabel = "No Private schemes match filter",
                            onSchemeClick = onSchemeClick,
                            onBookmarkClick = onBookmarkClick,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("mgmt_private_column_list")
                        )
                    }
                }

                ManagementColumnFocus.GOVERNMENT_ONLY -> {
                    FullWidthSingleSectionList(
                        schemes = partitioned.governmentSchemes,
                        trackedIds = trackedIds,
                        onShowBothColumns = { columnFocus = ManagementColumnFocus.BOTH },
                        onSchemeClick = onSchemeClick,
                        onBookmarkClick = onBookmarkClick,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("mgmt_govt_focused_list")
                    )
                }

                ManagementColumnFocus.PRIVATE_ONLY -> {
                    FullWidthSingleSectionList(
                        schemes = partitioned.privateSchemes,
                        trackedIds = trackedIds,
                        onShowBothColumns = { columnFocus = ManagementColumnFocus.BOTH },
                        onSchemeClick = onSchemeClick,
                        onBookmarkClick = onBookmarkClick,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("mgmt_private_focused_list")
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionColumnHeaderCard(
    title: String,
    subtitle: String,
    count: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    containerColor: Color,
    isHighlighted: Boolean,
    isSingleFocused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isHighlighted) containerColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(
            width = if (isSingleFocused) 2.dp else 1.dp,
            color = if (isHighlighted) accentColor.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.defaultMinSize(minHeight = 56.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        color = accentColor,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "$count",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = if (isSingleFocused) "Tap to show 2 cols" else subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ManagementSchemeColumnList(
    schemes: List<Scheme>,
    trackedIds: Set<String>,
    eligibleIdsForProfile: Set<String>,
    isGovernment: Boolean,
    isWideCard: Boolean,
    emptyLabel: String,
    onSchemeClick: (Scheme) -> Unit,
    onBookmarkClick: (Scheme) -> Unit,
    modifier: Modifier = Modifier
) {
    if (schemes.isEmpty()) {
        Box(
            modifier = modifier.padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.SearchOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = emptyLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(top = 4.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(schemes, key = { it.id }) { scheme ->
            if (isWideCard) {
                SchemeSummaryCard(
                    scheme = scheme,
                    isTracked = scheme.id in trackedIds,
                    missedYearBadge = scheme.yearPathRule.missedFirstYearMode,
                    onCardClick = { onSchemeClick(scheme) },
                    onBookmarkClick = { onBookmarkClick(scheme) }
                )
            } else {
                CompactManagementColumnCard(
                    scheme = scheme,
                    isTracked = scheme.id in trackedIds,
                    matchesProfile = scheme.id in eligibleIdsForProfile,
                    isGovernment = isGovernment,
                    onCardClick = { onSchemeClick(scheme) },
                    onBookmarkClick = { onBookmarkClick(scheme) }
                )
            }
        }
    }
}

@Composable
private fun CompactManagementColumnCard(
    scheme: Scheme,
    isTracked: Boolean,
    matchesProfile: Boolean,
    isGovernment: Boolean,
    onCardClick: () -> Unit,
    onBookmarkClick: () -> Unit
) {
    val context = LocalContext.current
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mgmt_card_${scheme.id}")
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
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
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isGovernment) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    } else {
                        GoldAccent.copy(alpha = 0.25f)
                    }
                ) {
                    Text(
                        text = if (scheme.isLoan) "${scheme.category.shortLabel} • Loan" else scheme.category.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isGovernment) MaterialTheme.colorScheme.onPrimaryContainer else NavySecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                IconButton(
                    onClick = onBookmarkClick,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("mgmt_bookmark_${scheme.id}")
                ) {
                    Icon(
                        imageVector = if (isTracked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isTracked) "Saved" else "Save",
                        tint = if (isTracked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = scheme.shortName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = scheme.provider,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "Up to ${formatInrCompact(scheme.maxAnnualValueRupees)}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = EligibleGreen
            )

            if (matchesProfile) {
                Surface(
                    color = EligibleGreenBg,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "Matches Profile",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = EligibleGreen,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Surface(
                onClick = { openOfficialPortalUrl(context, scheme.portalUrl) },
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 36.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open ${scheme.portalUrl}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = displayPortalHost(scheme.portalUrl),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FullWidthSingleSectionList(
    schemes: List<Scheme>,
    trackedIds: Set<String>,
    onShowBothColumns: () -> Unit,
    onSchemeClick: (Scheme) -> Unit,
    onBookmarkClick: (Scheme) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(top = 4.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onShowBothColumns) {
                    Icon(Icons.Filled.ViewColumn, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Show Government & Private 2 Columns")
                }
            }
        }
        items(schemes, key = { it.id }) { scheme ->
            SchemeSummaryCard(
                scheme = scheme,
                isTracked = scheme.id in trackedIds,
                missedYearBadge = scheme.yearPathRule.missedFirstYearMode,
                onCardClick = { onSchemeClick(scheme) },
                onBookmarkClick = { onBookmarkClick(scheme) }
            )
        }
    }
}
