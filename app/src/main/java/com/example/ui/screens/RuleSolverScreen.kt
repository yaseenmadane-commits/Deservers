package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.EligibilityEngine
import com.example.data.SchemeCatalog
import com.example.model.*
import com.example.ui.components.ApplicationModePill
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.displayPortalHost
import com.example.ui.formatInrCompact
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.openOfficialPortalUrl
import com.example.ui.theme.*
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun RuleSolverScreen(
    profile: StudentProfileInput,
    results: List<EligibilityResult>,
    stackSelectedIds: Set<String>,
    stackAnalysis: EligibilityEngine.StackAnalysis,
    onProfileUpdate: ((StudentProfileInput) -> StudentProfileInput) -> Unit,
    onSyncProfile: () -> Unit,
    onToggleStackScheme: (String) -> Unit,
    onOpenSchemeDetail: (Scheme) -> Unit,
    modifier: Modifier = Modifier
) {
    var showStackBuilder by remember { mutableStateOf(false) }
    var solverSearchQuery by remember { mutableStateOf("") }
    val strings = LocalAppStrings.current
    val focusManager = LocalFocusManager.current

    val eligibleResults = remember(results, solverSearchQuery) {
        results.filter {
            it.matchStatus == MatchStatus.ELIGIBLE &&
                SchemeCatalog.matchesSearchQuery(it.scheme, solverSearchQuery)
        }
    }
    val missedWindowResults = remember(results, solverSearchQuery) {
        results.filter {
            it.matchStatus == MatchStatus.MISSED_WINDOW &&
                SchemeCatalog.matchesSearchQuery(it.scheme, solverSearchQuery)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("rule_solver_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.solverTitle,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = strings.solverSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = onSyncProfile,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("sync_profile_button")
                        ) {
                            Icon(Icons.Filled.CloudDone, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.syncButton)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Study Year + Missed 1st Year Switch (Core Differentiator)
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "${strings.studyYearLabel}: ${profile.currentStudyYear}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                (1..5).forEach { yr ->
                                    FilterChip(
                                        selected = profile.currentStudyYear == yr,
                                        onClick = {
                                            onProfileUpdate {
                                                it.copy(
                                                    currentStudyYear = yr,
                                                    missedFirstYear = if (yr == 1) false else it.missedFirstYear
                                                )
                                            }
                                        },
                                        label = { Text("${yr}Yr") },
                                        modifier = Modifier.testTag("study_year_$yr")
                                    )
                                }
                            }

                            if (profile.currentStudyYear >= 2) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.missedFirstYearQuestion,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = "Auto-checks Arivu Renewal vs SSP Fresh vs NSP 1st-year locks.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = profile.missedFirstYear,
                                        onCheckedChange = { checked ->
                                            onProfileUpdate {
                                                it.copy(
                                                    missedFirstYear = checked,
                                                    receivedLastYear = if (checked) false else it.receivedLastYear
                                                )
                                            }
                                        },
                                        modifier = Modifier.testTag("missed_first_year_switch")
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = strings.receivedLastYearQuestion,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Switch(
                                        checked = profile.receivedLastYear,
                                        onCheckedChange = { checked ->
                                            onProfileUpdate {
                                                it.copy(
                                                    receivedLastYear = checked,
                                                    missedFirstYear = if (checked) false else it.missedFirstYear
                                                )
                                            }
                                        }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = strings.lateralEntryQuestion,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Switch(
                                        checked = profile.isLateralEntry,
                                        onCheckedChange = { checked ->
                                            onProfileUpdate { it.copy(isLateralEntry = checked) }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Category, Minority, Course Level, Seat, Income
                    Text("Category", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StudentCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = profile.category == cat,
                                onClick = { onProfileUpdate { it.copy(category = cat) } },
                                label = { Text(cat.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Religious Minority (for Arivu / Minority Dept)", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MinorityGroup.entries.forEach { min ->
                            FilterChip(
                                selected = profile.minorityGroup == min,
                                onClick = { onProfileUpdate { it.copy(minorityGroup = min) } },
                                label = { Text(min.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Course & Seat Quota", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        EducationLevel.entries.forEach { level ->
                            FilterChip(
                                selected = profile.educationLevel == level,
                                onClick = { onProfileUpdate { it.copy(educationLevel = level) } },
                                label = { Text(level.label) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SeatType.entries.forEach { seat ->
                            FilterChip(
                                selected = profile.seatType == seat,
                                onClick = { onProfileUpdate { it.copy(seatType = seat) } },
                                label = { Text(seat.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Family Income: ₹${String.format(Locale.US, "%.1f", profile.annualIncomeLakhs)} LPA",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "Prev Marks: ${profile.previousExamPercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = profile.annualIncomeLakhs.toFloat(),
                        onValueChange = { valF ->
                            val rounded = (valF * 2).roundToInt() / 2.0
                            onProfileUpdate { it.copy(annualIncomeLakhs = rounded) }
                        },
                        valueRange = 0.5f..16f
                    )
                    Slider(
                        value = profile.previousExamPercent.toFloat(),
                        onValueChange = { valF ->
                            onProfileUpdate { it.copy(previousExamPercent = valF.roundToInt()) }
                        },
                        valueRange = 40f..98f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = profile.domicileKarnataka,
                            onClick = { onProfileUpdate { it.copy(domicileKarnataka = !it.domicileKarnataka) } },
                            label = { Text("KA Domicile") }
                        )
                        FilterChip(
                            selected = profile.gender == StudentGender.FEMALE,
                            onClick = {
                                onProfileUpdate {
                                    it.copy(gender = if (it.gender == StudentGender.FEMALE) StudentGender.MALE else StudentGender.FEMALE)
                                }
                            },
                            label = { Text("Girl Student") }
                        )
                        FilterChip(
                            selected = profile.isDifferentlyAbled,
                            onClick = { onProfileUpdate { it.copy(isDifferentlyAbled = !it.isDifferentlyAbled) } },
                            label = { Text("UDID >=40%") }
                        )
                    }
                }
            }
        }

        // Interactive Scholarship + Loan Stack Maximizer Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showStackBuilder = !showStackBuilder },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Aid Stack Maximizer (${stackSelectedIds.size} selected)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Combined Potential: ${formatInrCompact(stackAnalysis.totalAnnualCoverageRupees)} / yr",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { showStackBuilder = !showStackBuilder }) {
                            Icon(
                                imageVector = if (showStackBuilder) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = "Toggle Stack Builder"
                            )
                        }
                    }

                    AnimatedVisibility(visible = showStackBuilder) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            Text(
                                text = "Grants: ${formatInrCompact(stackAnalysis.scholarshipPortionRupees)} • Loans: ${formatInrCompact(stackAnalysis.loanPortionRupees)}",
                                style = MaterialTheme.typography.labelMedium
                            )
                            stackAnalysis.conflictWarnings.forEach { warning ->
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    color = RenewalAmberBg,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "⚠ $warning",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RenewalAmber,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tap '+ Stack' on any eligible result below to test valid combinations without double-dipping.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = solverSearchQuery,
                onValueChange = { solverSearchQuery = it },
                placeholder = {
                    Text(
                        text = strings.searchPlaceholder,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Filter results by name or department") },
                trailingIcon = {
                    if (solverSearchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { solverSearchQuery = "" },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("solver_clear_search_button")
                        ) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear filter")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("solver_search_input")
            )
        }

        item {
            Text(
                text = "${strings.eligibleMatchesTitle} (${eligibleResults.size})",
                style = MaterialTheme.typography.titleLarge,
                color = EligibleGreen
            )
        }

        items(eligibleResults, key = { "elig_${it.scheme.id}" }) { res ->
            SolverVerdictCard(
                result = res,
                inStack = res.scheme.id in stackSelectedIds,
                onToggleStack = { onToggleStackScheme(res.scheme.id) },
                onClick = { onOpenSchemeDetail(res.scheme) }
            )
        }

        if (missedWindowResults.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${strings.missedWindowTitle} (${missedWindowResults.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = BlockedCoral
                )
            }
            items(missedWindowResults, key = { "missed_${it.scheme.id}" }) { res ->
                SolverVerdictCard(
                    result = res,
                    inStack = false,
                    onToggleStack = {},
                    onClick = { onOpenSchemeDetail(res.scheme) }
                )
            }
        }
    }
}

@Composable
private fun SolverVerdictCard(
    result: EligibilityResult,
    inStack: Boolean,
    onToggleStack: () -> Unit,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("verdict_card_${result.scheme.id}"),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ApplicationModePill(mode = result.recommendedMode)
                if (result.matchStatus == MatchStatus.ELIGIBLE) {
                    TextButton(
                        onClick = onToggleStack,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (inStack) Icons.Filled.CheckBox else Icons.Filled.AddBox,
                            contentDescription = "Toggle in stack",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (inStack) "In Stack" else "+ Stack")
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = result.scheme.name,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "${result.scheme.portalName} • ${formatInrCompact(result.scheme.maxAnnualValueRupees)}/yr",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = result.simpleAnswer,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Checklist & Trap Warnings ->",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = { openOfficialPortalUrl(context, result.scheme.portalUrl) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("solver_official_link_${result.scheme.id}")
                ) {
                    Text(
                        text = "${strings.officialPortalCta} (${displayPortalHost(result.scheme.portalUrl)})",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open ${result.scheme.portalUrl}",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
