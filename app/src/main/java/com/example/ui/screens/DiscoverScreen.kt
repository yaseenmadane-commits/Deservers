package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SchemeCatalog
import com.example.model.DiscoverFilterGroup
import com.example.model.Scheme
import com.example.ui.AiStudioSectionTab
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.components.SchemeSummaryCard
import java.util.Locale
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavySecondary

private val quickSearchKeywords = listOf(
    "Arivu",
    "SSP",
    "KMDC",
    "Social Welfare",
    "BCWD",
    "Minority",
    "Labour",
    "AICTE",
    "DTE",
    "NSP",
    "CSR",
    "Girls",
    "Abroad"
)

@Composable
fun DiscoverScreen(
    schemes: List<Scheme>,
    trackedIds: Set<String>,
    compareIds: List<String> = emptyList(),
    liveUpdatesCount: Int = 0,
    searchQuery: String,
    selectedCategory: DiscoverFilterGroup?,
    onlyKarnataka: Boolean,
    onlyMissedFriendly: Boolean,
    onlyGirlsOnly: Boolean,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (DiscoverFilterGroup?) -> Unit,
    onToggleKarnataka: () -> Unit,
    onToggleMissedFriendly: () -> Unit,
    onToggleGirlsOnly: () -> Unit,
    onSchemeClick: (Scheme) -> Unit,
    onBookmarkClick: (Scheme) -> Unit,
    onToggleCompare: (Scheme) -> Unit = {},
    onOpenCompareSheet: () -> Unit = {},
    onOpenLiveUpdatesSheet: () -> Unit = {},
    onOpenSolverTab: () -> Unit,
    onOpenAiStudioTab: (AiStudioSectionTab) -> Unit = {},
    onOpenCentersMap: () -> Unit = {},
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onOpenThemePicker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val focusManager = LocalFocusManager.current
    val allSchemes = SchemeCatalog.allSchemes
    val govtSchlCount = remember(allSchemes) { allSchemes.count { DiscoverFilterGroup.GOVT_SCHOLARSHIPS.matches(it) } }
    val stateGovtCount = remember(allSchemes) { allSchemes.count { DiscoverFilterGroup.STATE_GOVT.matches(it) } }
    val centralGovtCount = remember(allSchemes) { allSchemes.count { DiscoverFilterGroup.CENTRAL_GOVT.matches(it) } }
    val privateSchlCount = remember(allSchemes) { allSchemes.count { DiscoverFilterGroup.PRIVATE_CSR.matches(it) } }
    val govtLoansCount = remember(allSchemes) { allSchemes.count { DiscoverFilterGroup.GOVT_LOAN.matches(it) } }
    val pvtLoansCount = remember(allSchemes) { allSchemes.count { DiscoverFilterGroup.BANK_NBFC_LOAN.matches(it) } }
    val girlsCount = remember(allSchemes) { allSchemes.count { it.eligibility.girlsOnly } }
    val hasActiveFilters = searchQuery.isNotBlank() ||
        selectedCategory != null ||
        onlyKarnataka ||
        onlyMissedFriendly ||
        onlyGirlsOnly

    Column(modifier = modifier.fillMaxSize()) {
        // Pinned Search Bar at the very top of the Home Screen
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = strings.searchPlaceholder,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search scholarships by name or department") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("clear_search_button")
                            ) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discover_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    quickSearchKeywords.forEach { keyword ->
                        val active = searchQuery.equals(keyword, ignoreCase = true)
                        AssistChip(
                            onClick = {
                                onSearchChange(if (active) "" else keyword)
                            },
                            label = { Text(keyword) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (active) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                }
                            ),
                            modifier = Modifier.testTag("quick_keyword_${keyword.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("discover_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AnimatedVisibility(visible = !hasActiveFilters) {
                    HeroBannerCard(
                        totalSchemes = SchemeCatalog.allSchemes.size,
                        onOpenSolverClick = onOpenSolverTab
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickFeatureTile(
                        title = "Chat & Web",
                        subtitle = "Live Search",
                        icon = Icons.Filled.Public,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { onOpenAiStudioTab(AiStudioSectionTab.CHAT_SEARCH) },
                        modifier = Modifier.testTag("launch_ai_chat_search_button")
                    )
                    QuickFeatureTile(
                        title = "Voice & Mic",
                        subtitle = "Live + Transcribe",
                        icon = Icons.Filled.Mic,
                        accent = MaterialTheme.colorScheme.tertiary,
                        onClick = { onOpenAiStudioTab(AiStudioSectionTab.VOICE_TRANSCRIBE) },
                        modifier = Modifier.testTag("launch_voice_transcribe_button")
                    )
                    QuickFeatureTile(
                        title = "Image Studio",
                        subtitle = "Create & Edit",
                        icon = Icons.Filled.Palette,
                        accent = Color(0xFF9333EA),
                        onClick = { onOpenAiStudioTab(AiStudioSectionTab.IMAGE_STUDIO) },
                        modifier = Modifier.testTag("launch_image_studio_button")
                    )
                    QuickFeatureTile(
                        title = "Centers Map",
                        subtitle = "KA Helpdesks",
                        icon = Icons.Filled.Map,
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = onOpenCentersMap,
                        modifier = Modifier.testTag("launch_centers_map_button")
                    )
                    QuickFeatureTile(
                        title = "Theme",
                        subtitle = themeMode.shortLabel,
                        icon = Icons.Filled.Contrast,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = onOpenThemePicker,
                        modifier = Modifier.testTag("launch_theme_picker_button")
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == null && !onlyGirlsOnly,
                            onClick = {
                                onCategorySelect(null)
                                if (onlyGirlsOnly) onToggleGirlsOnly()
                            },
                            label = { Text("${strings.allLabel} (${allSchemes.size})") },
                            modifier = Modifier.testTag("filter_cat_all")
                        )
                        FilterChip(
                            selected = selectedCategory == DiscoverFilterGroup.GOVT_SCHOLARSHIPS,
                            onClick = {
                                onCategorySelect(
                                    if (selectedCategory == DiscoverFilterGroup.GOVT_SCHOLARSHIPS) null
                                    else DiscoverFilterGroup.GOVT_SCHOLARSHIPS
                                )
                            },
                            label = { Text("Govt Schl ($govtSchlCount)") },
                            modifier = Modifier.testTag("filter_cat_govt_schl")
                        )
                        FilterChip(
                            selected = selectedCategory == DiscoverFilterGroup.PRIVATE_CSR,
                            onClick = {
                                onCategorySelect(
                                    if (selectedCategory == DiscoverFilterGroup.PRIVATE_CSR) null
                                    else DiscoverFilterGroup.PRIVATE_CSR
                                )
                            },
                            label = { Text("Private Schl ($privateSchlCount)") },
                            modifier = Modifier.testTag("filter_cat_private_schl")
                        )
                        FilterChip(
                            selected = selectedCategory == DiscoverFilterGroup.GOVT_LOAN,
                            onClick = {
                                onCategorySelect(
                                    if (selectedCategory == DiscoverFilterGroup.GOVT_LOAN) null
                                    else DiscoverFilterGroup.GOVT_LOAN
                                )
                            },
                            label = { Text("Govt Loans ($govtLoansCount)") },
                            modifier = Modifier.testTag("filter_cat_govt_loans")
                        )
                        FilterChip(
                            selected = selectedCategory == DiscoverFilterGroup.BANK_NBFC_LOAN,
                            onClick = {
                                onCategorySelect(
                                    if (selectedCategory == DiscoverFilterGroup.BANK_NBFC_LOAN) null
                                    else DiscoverFilterGroup.BANK_NBFC_LOAN
                                )
                            },
                            label = { Text("Pvt Loans ($pvtLoansCount)") },
                            modifier = Modifier.testTag("filter_cat_pvt_loans")
                        )
                        FilterChip(
                            selected = onlyGirlsOnly,
                            onClick = onToggleGirlsOnly,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Female,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Girls ($girlsCount)") },
                            modifier = Modifier.testTag("filter_girls_only")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == DiscoverFilterGroup.STATE_GOVT,
                            onClick = {
                                onCategorySelect(
                                    if (selectedCategory == DiscoverFilterGroup.STATE_GOVT) null
                                    else DiscoverFilterGroup.STATE_GOVT
                                )
                            },
                            label = { Text("KA State ($stateGovtCount)") },
                            modifier = Modifier.testTag("filter_cat_STATE_GOVT")
                        )
                        FilterChip(
                            selected = selectedCategory == DiscoverFilterGroup.CENTRAL_GOVT,
                            onClick = {
                                onCategorySelect(
                                    if (selectedCategory == DiscoverFilterGroup.CENTRAL_GOVT) null
                                    else DiscoverFilterGroup.CENTRAL_GOVT
                                )
                            },
                            label = { Text("Central ($centralGovtCount)") },
                            modifier = Modifier.testTag("filter_cat_CENTRAL_GOVT")
                        )
                        FilterChip(
                            selected = onlyKarnataka,
                            onClick = onToggleKarnataka,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(strings.kaDomicileOnly) },
                            modifier = Modifier.testTag("filter_ka_only")
                        )
                        FilterChip(
                            selected = onlyMissedFriendly,
                            onClick = onToggleMissedFriendly,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Autorenew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(strings.missedFirstYrFriendly) },
                            modifier = Modifier.testTag("filter_missed_friendly")
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (hasActiveFilters) {
                            String.format(Locale.US, strings.showingCountPattern, schemes.size, SchemeCatalog.allSchemes.size)
                        } else {
                            String.format(Locale.US, strings.allSchemesCountPattern, schemes.size)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("discover_results_count")
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onOpenLiveUpdatesSheet,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .testTag("discover_live_updates_button")
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (liveUpdatesCount > 0) "Live ($liveUpdatesCount)" else "Deadlines",
                                maxLines = 1
                            )
                        }
                        if (hasActiveFilters) {
                            TextButton(
                                onClick = {
                                    onSearchChange("")
                                    onCategorySelect(null)
                                    if (onlyKarnataka) onToggleKarnataka()
                                    if (onlyMissedFriendly) onToggleMissedFriendly()
                                    if (onlyGirlsOnly) onToggleGirlsOnly()
                                },
                                modifier = Modifier.testTag("reset_filters_button")
                            ) {
                                Text(strings.resetLabel)
                            }
                        }
                    }
                }
            }

            if (schemes.isEmpty()) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SearchOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = strings.noMatchingSchemes,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = strings.noMatchingHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(schemes, key = { it.id }) { scheme ->
                    SchemeSummaryCard(
                        scheme = scheme,
                        isTracked = scheme.id in trackedIds,
                        missedYearBadge = scheme.yearPathRule.missedFirstYearMode,
                        isComparedForCompare = scheme.id in compareIds,
                        onCompareClick = { onToggleCompare(scheme) },
                        onCardClick = { onSchemeClick(scheme) },
                        onBookmarkClick = { onBookmarkClick(scheme) }
                    )
                }
            }
        }

        AnimatedVisibility(visible = compareIds.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("discover_compare_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Comparing ${compareIds.size}/2 scheme(s)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onOpenCompareSheet,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("open_compare_sheet_button")
                    ) {
                        Icon(Icons.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Compare Now")
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickFeatureTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        shadowElevation = 2.dp,
        modifier = modifier.defaultMinSize(minWidth = 118.dp, minHeight = 56.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    totalSchemes: Int,
    onOpenSolverClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    Surface(
        onClick = onOpenSolverClick,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp)
            .testTag("hero_solver_banner")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_deservers),
                contentDescription = "Karnataka and All-India Scholarship Bridge",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF1E1B4B).copy(alpha = 0.95f),
                                Color(0xFF3730A3).copy(alpha = 0.82f),
                                Color(0xFF0F766E).copy(alpha = 0.52f)
                            )
                        )
                    )
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(0xFF2DD4BF).copy(alpha = 0.18f),
                    radius = size.height * 0.65f,
                    center = Offset(size.width * 0.92f, size.height * 0.15f)
                )
                drawCircle(
                    color = GoldAccent.copy(alpha = 0.16f),
                    radius = size.height * 0.45f,
                    center = Offset(size.width * 0.78f, size.height * 0.95f)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = GoldAccent,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "$totalSchemes ${strings.heroBadgeSuffix}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF1E1B4B),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "Rule Solver ->",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Column {
                    Text(
                        text = strings.heroTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.heroSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 2
                    )
                }
            }
        }
    }
}
