package com.example.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ChecklistExportHelper
import com.example.data.DeadlineNotificationHelper
import com.example.data.DocumentReadinessState
import com.example.data.SchemeCatalog
import com.example.data.SchemeDeadlineHelper
import com.example.model.*
import com.example.ui.UiState
import com.example.ui.components.ApplicationModePill
import com.example.ui.components.ReadinessVaultCard
import com.example.ui.displayPortalHost
import com.example.ui.formatInrCompact
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.openOfficialPortalUrl

@Composable
fun TrackerScreen(
    trackedState: UiState<List<TrackedSchemeDoc>>,
    readinessState: DocumentReadinessState? = null,
    onUpdateReadiness: ((DocumentReadinessState) -> Unit)? = null,
    onToggleDoc: (TrackedSchemeDoc, String) -> Unit,
    onUpdateStatus: (TrackedSchemeDoc, TrackingStatus, String?) -> Unit,
    onRemove: (String) -> Unit,
    onOpenScheme: (Scheme) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    when (trackedState) {
        is UiState.Loading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is UiState.Error -> {
            Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(trackedState.message, color = MaterialTheme.colorScheme.error)
            }
        }
        is UiState.Success -> {
            val trackedList = trackedState.data
            if (trackedList.isEmpty()) {
                LazyColumn(
                    modifier = modifier
                        .fillMaxSize()
                        .testTag("tracker_empty_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (readinessState != null && onUpdateReadiness != null) {
                        item {
                            ReadinessVaultCard(
                                state = readinessState,
                                onUpdateState = onUpdateReadiness
                            )
                        }
                    }
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChecklistRtl,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = strings.noTrackedTitle,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = strings.noTrackedSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onExploreClick,
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text(strings.browseSchemesCta)
                            }
                        }
                    }
                }
            } else {
                val totalTrackedBenefit = trackedList.sumOf { doc ->
                    SchemeCatalog.getSchemeById(doc.schemeId)?.maxAnnualValueRupees ?: 0
                }

                LazyColumn(
                    modifier = modifier
                        .fillMaxSize()
                        .testTag("tracker_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = strings.trackedPipelineLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "${trackedList.size} ${strings.activeSchemesSuffix}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = strings.combinedCapLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = formatInrCompact(totalTrackedBenefit),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    if (readinessState != null && onUpdateReadiness != null) {
                        item {
                            DeadlineAlertsBanner(
                                trackedSchemes = trackedList,
                                alertsEnabled = readinessState.deadlineAlertsEnabled,
                                onToggleAlerts = { enabled ->
                                    onUpdateReadiness(readinessState.copy(deadlineAlertsEnabled = enabled))
                                }
                            )
                        }
                        item {
                            ReadinessVaultCard(
                                state = readinessState,
                                onUpdateState = onUpdateReadiness
                            )
                        }
                    }

                    items(trackedList, key = { it.schemeId }) { tracked ->
                        TrackedSchemeCard(
                            tracked = tracked,
                            readinessState = readinessState,
                            onToggleDoc = { docName -> onToggleDoc(tracked, docName) },
                            onUpdateStatus = { status, note -> onUpdateStatus(tracked, status, note) },
                            onRemove = { onRemove(tracked.schemeId) },
                            onOpenScheme = {
                                SchemeCatalog.getSchemeById(tracked.schemeId)?.let(onOpenScheme)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeadlineAlertsBanner(
    trackedSchemes: List<TrackedSchemeDoc>,
    alertsEnabled: Boolean,
    onToggleAlerts: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var scheduledCount by remember { mutableStateOf(0) }

    LaunchedEffect(alertsEnabled, trackedSchemes) {
        scheduledCount = if (alertsEnabled && DeadlineNotificationHelper.hasNotificationPermission(context)) {
            DeadlineNotificationHelper.scheduleRemindersForTrackedSchemes(context, trackedSchemes)
        } else {
            if (!alertsEnabled) {
                DeadlineNotificationHelper.cancelAllTrackedReminders(context, trackedSchemes)
            }
            0
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleAlerts(true)
            val count = DeadlineNotificationHelper.scheduleRemindersForTrackedSchemes(context, trackedSchemes)
            scheduledCount = count
            DeadlineNotificationHelper.sendPreviewNotification(context, trackedSchemes)
        } else {
            onToggleAlerts(false)
            Toast.makeText(
                context,
                "Notification permission denied. Enable in Settings for automatic alerts.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tracker_deadline_alerts_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (alertsEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsNone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Column {
                        Text(
                            text = "Automatic Deadline Alerts (7d & 1d)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (alertsEnabled) {
                                "$scheduledCount local reminder(s) scheduled for your tracked schemes"
                            } else {
                                "Get local reminders 7 days & 1 day before closing"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = alertsEnabled,
                    onCheckedChange = { wantEnabled ->
                        if (wantEnabled) {
                            if (DeadlineNotificationHelper.hasNotificationPermission(context)) {
                                onToggleAlerts(true)
                                scheduledCount = DeadlineNotificationHelper.scheduleRemindersForTrackedSchemes(context, trackedSchemes)
                                Toast.makeText(
                                    context,
                                    "Scheduled $scheduledCount deadline reminder(s).",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        } else {
                            DeadlineNotificationHelper.cancelAllTrackedReminders(context, trackedSchemes)
                            scheduledCount = 0
                            onToggleAlerts(false)
                        }
                    },
                    modifier = Modifier.testTag("deadline_alerts_switch")
                )
            }

            if (alertsEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            val sent = DeadlineNotificationHelper.sendPreviewNotification(context, trackedSchemes)
                            if (!sent) {
                                Toast.makeText(
                                    context,
                                    "Enable notification permission to preview alerts.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Send Test Alert")
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackedSchemeCard(
    tracked: TrackedSchemeDoc,
    readinessState: DocumentReadinessState?,
    onToggleDoc: (String) -> Unit,
    onUpdateStatus: (TrackingStatus, String?) -> Unit,
    onRemove: () -> Unit,
    onOpenScheme: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val scheme = SchemeCatalog.getSchemeById(tracked.schemeId)
    val mode = ApplicationMode.entries.firstOrNull { it.name == tracked.applicationMode } ?: ApplicationMode.FRESH
    val status = TrackingStatus.fromRaw(tracked.status)
    val requiredDocs = if (mode == ApplicationMode.RENEWAL) {
        scheme?.renewalDocuments ?: emptyList()
    } else {
        scheme?.freshDocuments ?: emptyList()
    }

    var noteText by remember(tracked.schemeId, tracked.personalNote) {
        mutableStateOf(tracked.personalNote ?: "")
    }
    var expanded by remember { mutableStateOf(true) }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tracked_card_${tracked.schemeId}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    ApplicationModePill(mode = mode)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = tracked.schemeName,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Row {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Expand checklist"
                        )
                    }
                    IconButton(onClick = onRemove) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Remove tracked scheme",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TrackingStatus.entries.forEach { s ->
                    FilterChip(
                        selected = status == s,
                        onClick = { onUpdateStatus(s, noteText.takeIf { it.isNotBlank() }) },
                        label = { Text(s.label) }
                    )
                }
            }

            DbtStagePipelineBar(status = status, scheme = scheme)

            if (expanded && requiredDocs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                val doneCount = requiredDocs.count { it in tracked.checkedDocs }
                Text(
                    text = "${if (mode == ApplicationMode.RENEWAL) "Renewal" else "Fresh"} Document Checklist ($doneCount/${requiredDocs.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                requiredDocs.forEach { docName ->
                    val checked = docName in tracked.checkedDocs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onToggleDoc(docName) }
                        )
                        Text(
                            text = docName,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { if (it.length <= 500) noteText = it },
                        label = { Text("RD No. / Application ID Note") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalButton(
                        onClick = { onUpdateStatus(status, noteText) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Save")
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        ChecklistExportHelper.printChecklistPdf(context, tracked, scheme, readinessState)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("print_checklist_${tracked.schemeId}")
                ) {
                    Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Print PDF", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        ChecklistExportHelper.shareChecklist(context, tracked, scheme, readinessState)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("share_checklist_${tracked.schemeId}")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share List", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onOpenScheme,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Eligibility & Steps")
                }
                if (scheme != null) {
                    TextButton(
                        onClick = { openOfficialPortalUrl(context, scheme.portalUrl) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("tracker_official_link_${tracked.schemeId}")
                    ) {
                        Text(
                            text = "${strings.officialPortalCta} • ${displayPortalHost(scheme.portalUrl)}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open ${scheme.portalUrl}",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DbtStagePipelineBar(
    status: TrackingStatus,
    scheme: Scheme?
) {
    val activeStep = when (status) {
        TrackingStatus.SAVED -> 0
        TrackingStatus.PREPARING -> 1
        TrackingStatus.APPLIED -> 2
        TrackingStatus.SANCTIONED -> 4
    }
    val stageLabels = listOf("Saved", "Docs", "Applied", "Taluk/E-Sign", "DBT")
    val disbursalEstimate = scheme?.let { SchemeDeadlineHelper.computeDeadline(it).estimatedDisbursalNote }

    Spacer(modifier = Modifier.height(8.dp))
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dbt_pipeline_stepper")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                stageLabels.forEachIndexed { idx, label ->
                    val reached = idx <= activeStep
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (reached) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = label,
                            tint = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (disbursalEstimate != null) {
                Text(
                    text = "Timeline: $disbursalEstimate",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
