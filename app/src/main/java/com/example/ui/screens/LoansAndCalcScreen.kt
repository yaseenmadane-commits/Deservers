package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Savings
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
import com.example.model.Scheme
import com.example.ui.components.SchemeSummaryCard
import com.example.ui.formatInr
import com.example.ui.formatInrCompact
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.openOfficialPortalUrl
import com.example.ui.theme.EligibleGreen
import com.example.ui.theme.EligibleGreenBg
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun LoansAndCalcScreen(
    trackedIds: Set<String>,
    onSchemeClick: (Scheme) -> Unit,
    onBookmarkClick: (Scheme) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val loanSchemes = remember { SchemeCatalog.allSchemes.filter { it.isLoan } }

    var principalLakhs by remember { mutableStateOf(6.0f) }
    var roiPercent by remember { mutableStateOf(8.5f) }
    var courseDurationPlus1 by remember { mutableStateOf(4) }
    var repaymentYears by remember { mutableStateOf(7) }

    val simulation = remember(principalLakhs, roiPercent, courseDurationPlus1, repaymentYears) {
        EligibilityEngine.simulateLoan(
            principalRupees = (principalLakhs * 100000).toInt(),
            annualInterestPercent = roiPercent.toDouble(),
            coursePlusMoratoriumYears = courseDurationPlus1,
            repaymentYears = repaymentYears
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("loans_calc_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Calculate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = strings.loanCalcTitle,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "${strings.loanAmountLabel}: ${formatInrCompact((principalLakhs * 100000).toInt())}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = principalLakhs,
                        onValueChange = { principalLakhs = (it * 2).roundToInt() / 2f },
                        valueRange = 1f..40f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ROI: ${String.format(Locale.US, "%.2f", roiPercent)}%",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AssistChip(onClick = { roiPercent = 2.0f }, label = { Text("Arivu 2%") })
                            AssistChip(onClick = { roiPercent = 8.15f }, label = { Text("SBI 8.15%") })
                            AssistChip(onClick = { roiPercent = 10.5f }, label = { Text("NBFC 10.5%") })
                        }
                    }
                    Slider(
                        value = roiPercent,
                        onValueChange = { roiPercent = (it * 20).roundToInt() / 20f },
                        valueRange = 2.0f..14.0f
                    )

                    Text(
                        text = "Moratorium (Course + 1 yr): $courseDurationPlus1 yrs • Repayment: $repaymentYears yrs",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = repaymentYears.toFloat(),
                        onValueChange = { repaymentYears = it.roundToInt() },
                        valueRange = 3f..15f
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = EligibleGreenBg,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Est. Monthly EMI", style = MaterialTheme.typography.labelSmall, color = EligibleGreen)
                                    Text(
                                        text = "${formatInr(simulation.monthlyEmi)}/mo",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = EligibleGreen
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("CSIS Savings (<=4.5LPA)", style = MaterialTheme.typography.labelSmall, color = EligibleGreen)
                                    Text(
                                        text = formatInrCompact(simulation.moratoriumInterestSavedWithCsis),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = EligibleGreen
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "PM-Vidyalaxmi 3% Subvention: ${formatInrCompact(simulation.subventionSavingsPmVidyalaxmi)} • Sec 80E Tax Relief (20% slab): ${formatInrCompact(simulation.estimatedSection80ETaxSaved)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = EligibleGreen
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Government & Commercial Education Loans (${loanSchemes.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(loanSchemes, key = { it.id }) { loan ->
            SchemeSummaryCard(
                scheme = loan,
                isTracked = loan.id in trackedIds,
                missedYearBadge = loan.yearPathRule.missedFirstYearMode,
                onCardClick = { onSchemeClick(loan) },
                onBookmarkClick = { onBookmarkClick(loan) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Savings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(strings.taxBenefitsTitle, style = MaterialTheme.typography.titleLarge)
            }
        }

        items(SchemeCatalog.taxBenefits, key = { it.sectionCode }) { tax ->
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(tax.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(tax.benefitSummary, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(tax.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(strings.officialPortalsTitle, style = MaterialTheme.typography.titleLarge)
            }
        }

        items(SchemeCatalog.essentialPortals, key = { it.name }) { portal ->
            ElevatedCard(
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        openOfficialPortalUrl(context, portal.url)
                    }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(portal.name, style = MaterialTheme.typography.titleMedium)
                            Text(portal.url, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open ${portal.name}",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(portal.schemesCovered, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tip: ${portal.karnatakaTip}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
