package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DocumentReadinessState
import com.example.data.EligibilityEngine
import com.example.data.SchemeCatalog
import com.example.model.*
import com.example.ui.UiState
import com.example.ui.components.AboutLegalAndAccountCard
import com.example.ui.components.ApplicationModePill
import com.example.ui.components.ReadinessVaultCard
import com.example.ui.formatInrCompact
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.*
import java.util.Locale
import kotlin.math.roundToInt

private enum class ProfileApplicationFilter(val label: String) {
    ALL("All"),
    APPLYING("Applying Now"),
    SANCTIONED("Sanctioned")
}

@Composable
fun ProfileScreen(
    isAuthenticated: Boolean,
    displayName: String,
    userEmail: String?,
    profile: StudentProfileInput,
    trackedState: UiState<List<TrackedSchemeDoc>>?,
    readinessState: DocumentReadinessState? = null,
    onUpdateReadiness: ((DocumentReadinessState) -> Unit)? = null,
    onDisplayNameChange: (String) -> Unit,
    onProfileUpdate: ((StudentProfileInput) -> StudentProfileInput) -> Unit,
    onSaveProfile: () -> Unit,
    onAddSchemeToApplying: (Scheme, ApplicationMode) -> Unit,
    onUpdateTrackedStatus: (TrackedSchemeDoc, TrackingStatus, String?) -> Unit,
    onRemoveTracked: (String) -> Unit,
    onOpenSchemeDetail: (Scheme) -> Unit,
    onOpenFullTracker: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onThemeModeSelect: (AppThemeMode) -> Unit = {},
    onOpenThemePicker: () -> Unit = {},
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val currentLanguage = LocalAppLanguage.current
    var showAddSheet by remember { mutableStateOf(false) }
    var appFilter by remember { mutableStateOf(ProfileApplicationFilter.APPLYING) }

    val trackedList = (trackedState as? UiState.Success)?.data ?: emptyList()
    val applyingCount = trackedList.count {
        val status = TrackingStatus.fromRaw(it.status)
        status == TrackingStatus.SAVED || status == TrackingStatus.PREPARING || status == TrackingStatus.APPLIED
    }
    val sanctionedCount = trackedList.count { TrackingStatus.fromRaw(it.status) == TrackingStatus.SANCTIONED }
    val totalValue = trackedList.sumOf { doc ->
        SchemeCatalog.getSchemeById(doc.schemeId)?.maxAnnualValueRupees ?: 0
    }

    val displayedApps = remember(trackedList, appFilter) {
        when (appFilter) {
            ProfileApplicationFilter.ALL -> trackedList
            ProfileApplicationFilter.APPLYING -> trackedList.filter {
                val st = TrackingStatus.fromRaw(it.status)
                st == TrackingStatus.SAVED || st == TrackingStatus.PREPARING || st == TrackingStatus.APPLIED
            }
            ProfileApplicationFilter.SANCTIONED -> trackedList.filter {
                TrackingStatus.fromRaw(it.status) == TrackingStatus.SANCTIONED
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ProfileIdentityHeaderCard(
                isAuthenticated = isAuthenticated,
                displayName = displayName,
                userEmail = userEmail,
                applyingCount = applyingCount,
                onSignInClick = onSignInClick,
                onSignOutClick = onSignOutClick
            )
        }

        item {
            ProfileLanguageCard(
                currentLanguage = currentLanguage,
                appLanguageLabel = strings.appLanguageLabel,
                chooseLanguageTitle = strings.chooseLanguageTitle,
                chooseLanguageSubtitle = strings.chooseLanguageSubtitle,
                onOpenLanguagePicker = onOpenLanguagePicker
            )
        }

        item {
            ProfileThemeCard(
                selectedMode = themeMode,
                onSelectMode = onThemeModeSelect,
                onOpenThemePicker = onOpenThemePicker
            )
        }

        if (readinessState != null && onUpdateReadiness != null) {
            item {
                ReadinessVaultCard(
                    state = readinessState,
                    onUpdateState = onUpdateReadiness
                )
            }
        }

        item {
            AcademicDetailsCard(
                isAuthenticated = isAuthenticated,
                displayName = displayName,
                profile = profile,
                onDisplayNameChange = onDisplayNameChange,
                onProfileUpdate = onProfileUpdate,
                onSaveProfile = onSaveProfile
            )
        }

        item {
            ApplyingOverviewCard(
                isAuthenticated = isAuthenticated,
                totalCount = trackedList.size,
                applyingCount = applyingCount,
                sanctionedCount = sanctionedCount,
                totalValueRupees = totalValue,
                selectedFilter = appFilter,
                onSelectFilter = { appFilter = it },
                onAddClick = {
                    if (isAuthenticated) showAddSheet = true else onSignInClick()
                },
                onOpenFullTracker = onOpenFullTracker
            )
        }

        if (!isAuthenticated) {
            item {
                ElevatedCard(
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudSync,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Sign In to Save & Track Applications",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Back up your academic details and track which scholarships you're applying for across devices.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onSignInClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("profile_signin_cta")
                        ) {
                            Text("Sign in with Google")
                        }
                    }
                }
            }
        } else {
            when (trackedState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Text(
                            text = trackedState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                is UiState.Success, null -> {
                    if (displayedApps.isEmpty()) {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AssignmentTurnedIn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (trackedList.isEmpty()) "No applications tracked yet" else "No schemes in '${appFilter.label}'",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Tap '+ Add Scholarship' above to track the schemes you're applying for.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(displayedApps, key = { "prof_${it.schemeId}" }) { tracked ->
                            ProfileTrackedScholarshipCard(
                                tracked = tracked,
                                onUpdateStatus = { newStatus ->
                                    onUpdateTrackedStatus(tracked, newStatus, tracked.personalNote)
                                },
                                onRemove = { onRemoveTracked(tracked.schemeId) },
                                onOpenDetail = {
                                    SchemeCatalog.getSchemeById(tracked.schemeId)?.let(onOpenSchemeDetail)
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            AboutLegalAndAccountCard(
                isAuthenticated = isAuthenticated,
                onDeleteAccountClick = onDeleteAccountClick
            )
        }
    }

    if (showAddSheet) {
        QuickAddScholarshipSheet(
            profile = profile,
            alreadyTrackedIds = trackedList.map { it.schemeId }.toSet(),
            onAddScheme = { scheme, mode ->
                onAddSchemeToApplying(scheme, mode)
                showAddSheet = false
            },
            onDismiss = { showAddSheet = false }
        )
    }
}

@Composable
private fun ProfileIdentityHeaderCard(
    isAuthenticated: Boolean,
    displayName: String,
    userEmail: String?,
    applyingCount: Int,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S"
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(listOf(EmeraldPrimary, NavySecondary))
            )
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(GoldAccent)
                        .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.headlineMedium,
                        color = NavySecondary
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName.ifBlank { "Karnataka Student" },
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isAuthenticated) {
                            userEmail ?: "Signed in with Google"
                        } else {
                            "Guest Mode • Local Preview"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "$applyingCount ACTIVE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isAuthenticated) {
                        "Email stays private and is never published."
                    } else {
                        "Sign in to sync academic details & tracked aid."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.weight(1f)
                )
                if (isAuthenticated) {
                    TextButton(
                        onClick = onSignOutClick,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                        modifier = Modifier.testTag("profile_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = LocalAppStrings.current.signOutButton,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(LocalAppStrings.current.signOutButton)
                    }
                } else {
                    FilledTonalButton(onClick = onSignInClick) {
                        Text(LocalAppStrings.current.signInButton)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileLanguageCard(
    currentLanguage: AppLanguage,
    appLanguageLabel: String,
    chooseLanguageTitle: String,
    chooseLanguageSubtitle: String,
    onOpenLanguagePicker: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenLanguagePicker)
            .testTag("profile_language_card")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Translate,
                        contentDescription = appLanguageLabel,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$appLanguageLabel: ${currentLanguage.nativeLabel}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = chooseLanguageSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            FilledTonalButton(
                onClick = onOpenLanguagePicker,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("profile_language_button")
            ) {
                Text(currentLanguage.shortBadge)
            }
        }
    }
}

@Composable
private fun ProfileThemeCard(
    selectedMode: AppThemeMode,
    onSelectMode: (AppThemeMode) -> Unit,
    onOpenThemePicker: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_theme_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Contrast,
                            contentDescription = "App Theme",
                            tint = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "App Theme: ${selectedMode.label}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = selectedMode.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FilledTonalButton(
                    onClick = onOpenThemePicker,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("profile_theme_dialog_button")
                ) {
                    Text(selectedMode.shortLabel)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = selectedMode == mode,
                        onClick = { onSelectMode(mode) },
                        label = { Text(mode.label, maxLines = 1) },
                        modifier = Modifier.testTag("profile_theme_chip_${mode.code}")
                    )
                }
            }
        }
    }
}

@Composable
private fun AcademicDetailsCard(
    isAuthenticated: Boolean,
    displayName: String,
    profile: StudentProfileInput,
    onDisplayNameChange: (String) -> Unit,
    onProfileUpdate: ((StudentProfileInput) -> StudentProfileInput) -> Unit,
    onSaveProfile: () -> Unit
) {
    val strings = LocalAppStrings.current
    ElevatedCard(
        shape = MaterialTheme.shapes.large,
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.academicDetailsTitle,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = strings.academicDetailsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedTextField(
                value = displayName,
                onValueChange = onDisplayNameChange,
                label = { Text(strings.studentNameLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_name_input")
            )

            Text("Domicile State", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = profile.domicileKarnataka,
                    onClick = { onProfileUpdate { it.copy(domicileKarnataka = true) } },
                    label = { Text("Karnataka Domicile") }
                )
                FilterChip(
                    selected = !profile.domicileKarnataka,
                    onClick = { onProfileUpdate { it.copy(domicileKarnataka = false) } },
                    label = { Text("Other State (All-India)") }
                )
            }

            Text("Course / Academic Level", style = MaterialTheme.typography.labelLarge)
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

            Text("${strings.studyYearLabel}: ${profile.currentStudyYear}", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                        label = { Text("${yr}Yr") }
                    )
                }
            }

            if (profile.currentStudyYear >= 2) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        ProfileToggleRow(
                            label = strings.missedFirstYearQuestion,
                            checked = profile.missedFirstYear,
                            onCheckedChange = { checked ->
                                onProfileUpdate {
                                    it.copy(
                                        missedFirstYear = checked,
                                        receivedLastYear = if (checked) false else it.receivedLastYear
                                    )
                                }
                            }
                        )
                        ProfileToggleRow(
                            label = strings.receivedLastYearQuestion,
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
                        ProfileToggleRow(
                            label = strings.lateralEntryQuestion,
                            checked = profile.isLateralEntry,
                            onCheckedChange = { checked ->
                                onProfileUpdate { it.copy(isLateralEntry = checked) }
                            }
                        )
                    }
                }
            }

            Text("Seat Quota", style = MaterialTheme.typography.labelLarge)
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

            Text("Social Category", style = MaterialTheme.typography.labelLarge)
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

            Text("Minority Status", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MinorityGroup.entries.forEach { group ->
                    FilterChip(
                        selected = profile.minorityGroup == group,
                        onClick = { onProfileUpdate { it.copy(minorityGroup = group) } },
                        label = { Text(group.label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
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
                    onProfileUpdate { it.copy(annualIncomeLakhs = (valF * 2).roundToInt() / 2.0) }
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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    label = { Text("UDID >= 40%") }
                )
            }

            Button(
                onClick = onSaveProfile,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("save_profile_button")
            ) {
                Icon(Icons.Filled.CloudDone, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isAuthenticated) strings.saveAcademicDetailsCta else strings.signInToSaveCta)
            }
        }
    }
}

@Composable
private fun ProfileToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ApplyingOverviewCard(
    isAuthenticated: Boolean,
    totalCount: Int,
    applyingCount: Int,
    sanctionedCount: Int,
    totalValueRupees: Int,
    selectedFilter: ProfileApplicationFilter,
    onSelectFilter: (ProfileApplicationFilter) -> Unit,
    onAddClick: () -> Unit,
    onOpenFullTracker: () -> Unit
) {
    val strings = LocalAppStrings.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.currentlyApplyingTitle,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "$applyingCount in progress • $sanctionedCount sanctioned • ${formatInrCompact(totalValueRupees)} cap",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                    )
                }
                FilledTonalButton(
                    onClick = onAddClick,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("profile_add_scholarship_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.addButton)
                }
            }

            if (isAuthenticated) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ProfileApplicationFilter.entries.forEach { filter ->
                            val count = when (filter) {
                                ProfileApplicationFilter.ALL -> totalCount
                                ProfileApplicationFilter.APPLYING -> applyingCount
                                ProfileApplicationFilter.SANCTIONED -> sanctionedCount
                            }
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick = { onSelectFilter(filter) },
                                label = { Text("${filter.label} ($count)") }
                            )
                        }
                    }
                }
                TextButton(onClick = onOpenFullTracker) {
                    Text(strings.openFullTrackerLink)
                }
            }
        }
    }
}

@Composable
private fun ProfileTrackedScholarshipCard(
    tracked: TrackedSchemeDoc,
    onUpdateStatus: (TrackingStatus) -> Unit,
    onRemove: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val scheme = SchemeCatalog.getSchemeById(tracked.schemeId)
    val mode = ApplicationMode.entries.firstOrNull { it.name == tracked.applicationMode } ?: ApplicationMode.FRESH
    val status = TrackingStatus.fromRaw(tracked.status)
    val requiredDocs = if (mode == ApplicationMode.RENEWAL) {
        scheme?.renewalDocuments ?: emptyList()
    } else {
        scheme?.freshDocuments ?: emptyList()
    }
    val docsDone = requiredDocs.count { it in tracked.checkedDocs }
    val progress = if (requiredDocs.isNotEmpty()) docsDone.toFloat() / requiredDocs.size else 0f

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("profile_tracked_${tracked.schemeId}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    ApplicationModePill(mode = mode)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = tracked.schemeName, style = MaterialTheme.typography.titleMedium)
                    if (scheme != null) {
                        Text(
                            text = "${scheme.portalName} • ${formatInrCompact(scheme.maxAnnualValueRupees)}/yr",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Remove scholarship",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (requiredDocs.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Documents Ready: $docsDone / ${requiredDocs.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }

            if (!tracked.personalNote.isNullOrBlank()) {
                Text(
                    text = "App / RD Note: ${tracked.personalNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TrackingStatus.entries.forEach { s ->
                    FilterChip(
                        selected = status == s,
                        onClick = { onUpdateStatus(s) },
                        label = { Text(s.label) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickAddScholarshipSheet(
    profile: StudentProfileInput,
    alreadyTrackedIds: Set<String>,
    onAddScheme: (Scheme, ApplicationMode) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val matchingSchemes = remember(query) {
        SchemeCatalog.allSchemes.filter {
            query.isBlank() ||
                it.name.contains(query, ignoreCase = true) ||
                it.provider.contains(query, ignoreCase = true) ||
                it.portalName.contains(query, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 540.dp)
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Add Scholarship or Loan You're Applying For",
                style = MaterialTheme.typography.titleLarge
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search Arivu, SSP, NSP, Kotak, SBI...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(matchingSchemes, key = { it.id }) { scheme ->
                    val isAdded = scheme.id in alreadyTrackedIds
                    val eval = EligibilityEngine.evaluateScheme(scheme, profile)
                    val modeToTrack = if (eval.recommendedMode == ApplicationMode.INELIGIBLE) {
                        ApplicationMode.FRESH
                    } else {
                        eval.recommendedMode
                    }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                ApplicationModePill(mode = eval.recommendedMode)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(scheme.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${scheme.portalName} • ${formatInrCompact(scheme.maxAnnualValueRupees)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            FilledTonalButton(
                                enabled = !isAdded,
                                onClick = { onAddScheme(scheme, modeToTrack) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text(if (isAdded) "Added" else "+ Track")
                            }
                        }
                    }
                }
            }
        }
    }
}
