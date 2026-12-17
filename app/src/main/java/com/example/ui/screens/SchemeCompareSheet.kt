package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.EligibilityEngine
import com.example.data.SchemeDeadlineHelper
import com.example.model.Scheme
import com.example.ui.formatInrCompact
import com.example.ui.openOfficialPortalUrl
import com.example.ui.theme.BlockedCoral
import com.example.ui.theme.BlockedCoralBg
import com.example.ui.theme.EligibleGreen
import com.example.ui.theme.EligibleGreenBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchemeCompareSheet(
    schemes: List<Scheme>,
    onRemoveScheme: (String) -> Unit,
    onClearAll: () -> Unit,
    onOpenDetail: (Scheme) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val stackAnalysis = EligibilityEngine.analyzeStack(schemes)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        modifier = Modifier.testTag("scheme_compare_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Side-by-Side Comparison",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Benefit, deadlines, missed-1st-year rule & legal stacking check",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = onClearAll,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Clear")
                }
            }

            if (schemes.size == 2) {
                val hasConflicts = stackAnalysis.conflictWarnings.isNotEmpty()
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (hasConflicts) BlockedCoralBg else EligibleGreenBg,
                    border = BorderStroke(
                        1.dp,
                        if (hasConflicts) BlockedCoral.copy(alpha = 0.4f) else EligibleGreen.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (hasConflicts) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = if (hasConflicts) BlockedCoral else EligibleGreen
                            )
                            Text(
                                text = if (hasConflicts) {
                                    "Mutually Exclusive Warning (Do Not Double-Claim)"
                                } else {
                                    "Legally Stackable • Combined Cap: ${formatInrCompact(stackAnalysis.totalAnnualCoverageRupees)}/yr"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (hasConflicts) BlockedCoral else EligibleGreen
                            )
                        }
                        if (hasConflicts) {
                            stackAnalysis.conflictWarnings.forEach { conflict ->
                                Text(
                                    text = "• $conflict",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BlockedCoral
                                )
                            }
                        } else {
                            Text(
                                text = "Both schemes belong to non-conflicting scholarship/loan pools and can be held together if individually eligible.",
                                style = MaterialTheme.typography.bodySmall,
                                color = EligibleGreen
                            )
                        }
                    }
                }
            }

            if (schemes.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tap the compare icon on up to 2 scholarships or loans to compare benefits, deadlines, and stacking rules.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    schemes.forEach { scheme ->
                        val deadline = SchemeDeadlineHelper.computeDeadline(scheme)
                        ElevatedCard(
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = scheme.shortName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { onRemoveScheme(scheme.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = "Remove from compare", modifier = Modifier.size(16.dp))
                                    }
                                }

                                CompareFactRow("Category", scheme.category.shortLabel)
                                CompareFactRow(
                                    "Benefit",
                                    if (scheme.isLoan && scheme.interestRateLabel != null) {
                                        "${formatInrCompact(scheme.maxAnnualValueRupees)} • ${scheme.interestRateLabel}"
                                    } else {
                                        "${formatInrCompact(scheme.maxAnnualValueRupees)} / yr"
                                    }
                                )
                                CompareFactRow("Deadline", deadline.shortBadge)
                                CompareFactRow("DBT Timeline", deadline.estimatedDisbursalNote)
                                CompareFactRow("Missed 1st Yr", scheme.yearPathRule.missedFirstYearMode.badgeLabel)
                                CompareFactRow(
                                    "Domicile",
                                    if (scheme.eligibility.karnatakaDomicileRequired) "Karnataka Only" else "All India"
                                )
                                CompareFactRow(
                                    "Income Cap",
                                    scheme.eligibility.maxIncomeLakhs?.let { "≤ Rs $it LPA" } ?: "No Cap"
                                )
                                CompareFactRow(
                                    "Min Marks",
                                    scheme.eligibility.minMarksPercent?.let { "$it%" } ?: "Pass"
                                )
                                CompareFactRow(
                                    "Seat Quotas",
                                    scheme.eligibility.allowedSeatTypes.joinToString { it.label }
                                )

                                OutlinedButton(
                                    onClick = { onOpenDetail(scheme) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Full Criteria", maxLines = 1)
                                }
                                TextButton(
                                    onClick = { openOfficialPortalUrl(context, scheme.portalUrl) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Portal", maxLines = 1)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CompareFactRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
