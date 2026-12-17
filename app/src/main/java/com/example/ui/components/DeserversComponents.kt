package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DeadlineUrgency
import com.example.data.SchemeDeadlineHelper
import com.example.model.ApplicationMode
import com.example.model.Scheme
import com.example.ui.displayPortalHost
import com.example.ui.formatInrCompact
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.openOfficialPortalUrl
import com.example.ui.theme.*

@Composable
fun DeserversBrandWordmark(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 28.dp else 40.dp)
                .clip(RoundedCornerShape(if (compact) 8.dp else 10.dp))
                .background(Color(0xFF1E1E54))
                .border(1.5.dp, GoldAccent, RoundedCornerShape(if (compact) 8.dp else 10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_deservers_logo),
                contentDescription = "Deservers emblem",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "DESERVERS",
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = if (compact) {
                        MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 15.sp,
                            letterSpacing = 0.8.sp
                        )
                    } else {
                        MaterialTheme.typography.displaySmall.copy(
                            fontSize = 26.sp,
                            letterSpacing = 2.0.sp
                        )
                    },
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(if (compact) 4.dp else 6.dp))
                Box(
                    modifier = Modifier
                        .size(if (compact) 6.dp else 7.dp)
                        .clip(CircleShape)
                        .background(GoldAccent)
                )
            }
            if (!compact) {
                Text(
                    text = "KARNATAKA & ALL-INDIA AID",
                    maxLines = 1,
                    softWrap = false,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun ApplicationModePill(
    mode: ApplicationMode,
    modifier: Modifier = Modifier
) {
    val (bg, fg, icon) = when (mode) {
        ApplicationMode.FRESH -> Triple(FreshBlueBg, FreshBlue, Icons.Filled.FiberNew)
        ApplicationMode.RENEWAL -> Triple(RenewalAmberBg, RenewalAmber, Icons.Filled.Autorenew)
        ApplicationMode.ELIGIBLE_ANY_YEAR -> Triple(EligibleGreenBg, EligibleGreen, Icons.Filled.CheckCircle)
        ApplicationMode.INELIGIBLE -> Triple(BlockedCoralBg, BlockedCoral, Icons.Filled.Block)
    }

    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = mode.badgeLabel,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = mode.badgeLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SchemeSummaryCard(
    scheme: Scheme,
    isTracked: Boolean,
    missedYearBadge: ApplicationMode? = null,
    isComparedForCompare: Boolean = false,
    onCompareClick: (() -> Unit)? = null,
    onCardClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val deadlineWindow = SchemeDeadlineHelper.computeDeadline(scheme)
    val deadlineBg = when (deadlineWindow.urgency) {
        DeadlineUrgency.CLOSING_SOON -> BlockedCoralBg
        DeadlineUrgency.ACTIVE_WINDOW -> RenewalAmberBg
        DeadlineUrgency.ROLLING, DeadlineUrgency.UPCOMING -> EligibleGreenBg
    }
    val deadlineFg = when (deadlineWindow.urgency) {
        DeadlineUrgency.CLOSING_SOON -> BlockedCoral
        DeadlineUrgency.ACTIVE_WINDOW -> RenewalAmber
        DeadlineUrgency.ROLLING, DeadlineUrgency.UPCOMING -> EligibleGreen
    }

    val categoryAccent = when {
        scheme.eligibility.girlsOnly -> MaterialTheme.colorScheme.tertiary
        scheme.isLoan -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("scheme_card_${scheme.id}")
            .clickable(onClick = onCardClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.5.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(categoryAccent, categoryAccent.copy(alpha = 0.35f))
                    )
                )
        )
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = if (scheme.isLoan) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = scheme.category.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (scheme.isLoan) MaterialTheme.colorScheme.onSecondaryContainer
                            else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = deadlineBg,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = deadlineWindow.shortBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = deadlineFg,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                    if (scheme.eligibility.karnatakaDomicileRequired) {
                        Surface(
                            color = SaffronContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "KA",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSaffronContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (scheme.eligibility.girlsOnly) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Girls",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onCompareClick != null) {
                        IconButton(
                            onClick = onCompareClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("compare_${scheme.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CompareArrows,
                                contentDescription = if (isComparedForCompare) "Remove from compare" else "Compare scheme",
                                tint = if (isComparedForCompare) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = onBookmarkClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("bookmark_${scheme.id}")
                    ) {
                        Icon(
                            imageVector = if (isTracked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isTracked) "Saved to tracker" else "Save scheme",
                            tint = if (isTracked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = scheme.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AccountBalance,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = scheme.provider,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = scheme.benefitSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (scheme.isLoan) "Max / Rate" else "Max Benefit",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (scheme.isLoan && scheme.interestRateLabel != null) {
                                "${formatInrCompact(scheme.maxAnnualValueRupees)} • ${scheme.interestRateLabel}"
                            } else {
                                "${formatInrCompact(scheme.maxAnnualValueRupees)} / yr"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (missedYearBadge != null) {
                        ApplicationModePill(mode = missedYearBadge)
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Criteria & Docs",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { openOfficialPortalUrl(context, scheme.portalUrl) }
                    .padding(horizontal = 4.dp, vertical = 8.dp)
                    .testTag("official_link_${scheme.id}"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${scheme.portalName} • ${displayPortalHost(scheme.portalUrl)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = strings.officialPortalCta,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "${strings.officialPortalCta}: ${scheme.portalUrl}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

