package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.SchemeDeadlineHelper
import com.example.model.*
import com.example.ui.components.ApplicationModePill
import com.example.ui.copyOfficialPortalUrl
import com.example.ui.formatInrCompact
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.openOfficialPortalUrl
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchemeDetailSheet(
    scheme: Scheme,
    eligibilityResult: EligibilityResult,
    isTracked: Boolean,
    isCompared: Boolean = false,
    onDismiss: () -> Unit,
    onTrackClick: (ApplicationMode) -> Unit,
    onCompareToggle: () -> Unit = {},
    onShareExperienceClick: (Scheme) -> Unit,
    onAskAiClick: (Scheme) -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val deadlineWindow = remember(scheme.id) { SchemeDeadlineHelper.computeDeadline(scheme) }
    var docTabIndex by remember {
        mutableIntStateOf(if (eligibilityResult.recommendedMode == ApplicationMode.RENEWAL) 1 else 0)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        modifier = Modifier.testTag("scheme_detail_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = scheme.category.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = scheme.name,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = scheme.provider,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Highlighted Fresh vs Renewal / Missed-1st-Year Answer Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.missedFirstYrAnswerTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    ApplicationModePill(mode = scheme.yearPathRule.missedFirstYearMode)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = scheme.yearPathRule.missedFirstYearSimpleAnswer,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    scheme.yearPathRule.missedFirstYearSteps.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = RenewalAmberBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "⚠ ${scheme.yearPathRule.portalTrapWarning}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RenewalAmber,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Lateral Entry (DCET): ${scheme.yearPathRule.lateralEntryNote}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Benefits & Loan Terms
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (scheme.isLoan) "Loan & Repayment Structure" else "Scholarship Benefits",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Up to ${formatInrCompact(scheme.maxAnnualValueRupees)} • ${scheme.benefitSummary}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    scheme.interestRateLabel?.let {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Interest / Cost: $it", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    scheme.collateralInfo?.let {
                        Text("Collateral: $it", style = MaterialTheme.typography.bodySmall)
                    }
                    scheme.repaymentInfo?.let {
                        Text("Repayment: $it", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Application Window & DBT Disbursal Timeline + Calendar Reminder
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Deadline: ${deadlineWindow.shortBadge}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = deadlineWindow.detailLabel,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "DBT / Payout Estimate: ${deadlineWindow.estimatedDisbursalNote}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = { SchemeDeadlineHelper.openCalendarReminderIntent(context, scheme) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("detail_calendar_reminder_button")
                    ) {
                        Icon(Icons.Filled.NotificationAdd, contentDescription = "Set Calendar Reminder", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Remind Me", maxLines = 1)
                    }
                }
            }

            // Detailed Eligibility Criteria
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Detailed Eligibility Criteria", style = MaterialTheme.typography.titleMedium)
                CriteriaLine("Domicile", if (scheme.eligibility.karnatakaDomicileRequired) "Permanent Karnataka Resident" else "All India (Karnataka Students Eligible)")
                CriteriaLine("Income Cap", scheme.eligibility.maxIncomeLakhs?.let { "≤ Rs $it LPA" } ?: "No upper income cap")
                scheme.eligibility.minMarksPercent?.let {
                    CriteriaLine("Minimum Marks", "$it% in previous qualifying exam")
                }
                CriteriaLine("Seat Types", scheme.eligibility.allowedSeatTypes.joinToString { it.label })
                scheme.eligibility.extraConditions.forEach { cond ->
                    Text("• $cond", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (eligibilityResult.unmetCriteria.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(color = BlockedCoralBg, shape = RoundedCornerShape(10.dp)) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Based on your Solver Profile:", style = MaterialTheme.typography.labelMedium, color = BlockedCoral)
                            eligibilityResult.unmetCriteria.forEach { unmet ->
                                Text("• $unmet", style = MaterialTheme.typography.bodySmall, color = BlockedCoral)
                            }
                        }
                    }
                }
            }

            // Tabbed Fresh vs Renewal Document Checklist
            Column {
                Text(strings.requiredDocsTitle, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                TabRow(selectedTabIndex = docTabIndex) {
                    Tab(
                        selected = docTabIndex == 0,
                        onClick = { docTabIndex = 0 },
                        text = { Text("Fresh Docs (${scheme.freshDocuments.size})") }
                    )
                    Tab(
                        selected = docTabIndex == 1,
                        onClick = { docTabIndex = 1 },
                        text = { Text("Renewal Docs (${scheme.renewalDocuments.size})") }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                val docs = if (docTabIndex == 0) scheme.freshDocuments else scheme.renewalDocuments
                docs.forEach { doc ->
                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TaskAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(doc, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Official Website & Direct Link Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("detail_official_link_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { openOfficialPortalUrl(context, scheme.portalUrl) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.officialPortalCta}: ${scheme.portalName}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        SelectionContainer {
                            Text(
                                text = scheme.portalUrl,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    textDecoration = TextDecoration.Underline,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(
                        onClick = { copyOfficialPortalUrl(context, scheme.portalUrl) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("detail_copy_link_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy official website link",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onTrackClick(eligibilityResult.recommendedMode) },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("detail_track_button")
                ) {
                    Icon(
                        imageVector = if (isTracked) Icons.Filled.BookmarkAdded else Icons.Filled.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isTracked) strings.savedInTrackerCta else strings.trackAndChecklistCta)
                }

                OutlinedButton(
                    onClick = { openOfficialPortalUrl(context, scheme.portalUrl) },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("detail_official_link_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.officialPortalCta)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = { onAskAiClick(scheme) },
                    modifier = Modifier
                        .weight(1.3f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("detail_ask_rag_button")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.ragAskAboutSchemeCta, maxLines = 1)
                }

                OutlinedButton(
                    onClick = onCompareToggle,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("detail_compare_button")
                ) {
                    Icon(Icons.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isCompared) "Compared" else "Compare", maxLines = 1)
                }
            }

            FilledTonalButton(
                onClick = { onShareExperienceClick(scheme) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Filled.Forum, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("${strings.discussSchemeCta}: ${scheme.shortName}")
            }

            OutlinedButton(
                onClick = {
                    val shareText = buildString {
                        appendLine("DESERVERS Guide — ${scheme.name}")
                        appendLine("Provider: ${scheme.provider}")
                        appendLine("Max Aid: ${formatInrCompact(scheme.maxAnnualValueRupees)}")
                        appendLine("Missed 1st Yr Rule: ${scheme.yearPathRule.missedFirstYearMode.badgeLabel}")
                        appendLine(scheme.yearPathRule.missedFirstYearSimpleAnswer)
                        appendLine("Portal: ${scheme.portalUrl}")
                    }
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Deservers: ${scheme.shortName}")
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Share Scheme via"))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("detail_share_scheme_button")
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.sendToFriendCta)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CriteriaLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
    }
}
