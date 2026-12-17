package com.example.data

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.widget.Toast
import com.example.model.Scheme
import com.example.model.SchemeCategory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

enum class DeadlineUrgency {
    CLOSING_SOON,
    ACTIVE_WINDOW,
    ROLLING,
    UPCOMING
}

data class DeadlineWindow(
    val shortBadge: String,
    val detailLabel: String,
    val urgency: DeadlineUrgency,
    val daysRemaining: Long,
    val targetEpochMs: Long,
    val estimatedDisbursalNote: String
)

object SchemeDeadlineHelper {

    fun computeDeadline(
        scheme: Scheme,
        nowMillis: Long = System.currentTimeMillis()
    ): DeadlineWindow {
        if (scheme.isLoan || scheme.category == SchemeCategory.GOVT_LOAN || scheme.category == SchemeCategory.BANK_NBFC_LOAN) {
            val targetCal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, 14)
                set(Calendar.HOUR_OF_DAY, 10)
                set(Calendar.MINUTE, 0)
            }
            val disbursalNote = if (scheme.id == "arivu_loan") {
                "~21–45 days post KMDC district verification"
            } else {
                "~7–21 days after branch / Vidya Lakshmi sanction"
            }
            return DeadlineWindow(
                shortBadge = "Rolling Open",
                detailLabel = "Accepting applications year-round (apply 30 days before fee due date)",
                urgency = DeadlineUrgency.ROLLING,
                daysRemaining = 365L,
                targetEpochMs = targetCal.timeInMillis,
                estimatedDisbursalNote = disbursalNote
            )
        }

        val (targetMonthZeroBased, targetDay, windowTitle) = when (scheme.category) {
            SchemeCategory.STATE_GOVT -> {
                if (scheme.id.contains("vidyasiri") || scheme.id.contains("ssp")) {
                    Triple(Calendar.MARCH, 31, "SSP Post-Matric / Vidyasiri Cycle")
                } else if (scheme.id.contains("prabuddha") || scheme.id.contains("abroad")) {
                    Triple(Calendar.OCTOBER, 31, "Overseas Admission Batch Window")
                } else {
                    Triple(Calendar.MARCH, 15, "Karnataka State Portal Window")
                }
            }
            SchemeCategory.CENTRAL_GOVT -> {
                if (scheme.id.contains("aicte") || scheme.id.contains("pragati") || scheme.id.contains("saksham")) {
                    Triple(Calendar.OCTOBER, 31, "AICTE / NSP Cycle")
                } else if (scheme.id.contains("inspire") || scheme.id.contains("ugc")) {
                    Triple(Calendar.DECEMBER, 31, "National / Central Cycle")
                } else {
                    Triple(Calendar.NOVEMBER, 30, "NSP Central Sector Window")
                }
            }
            SchemeCategory.PRIVATE_CSR -> {
                when (abs(scheme.id.hashCode()) % 4) {
                    0 -> Triple(Calendar.SEPTEMBER, 30, "Autumn CSR Cohort")
                    1 -> Triple(Calendar.DECEMBER, 31, "Winter CSR Cohort")
                    2 -> Triple(Calendar.FEBRUARY, 28, "Spring CSR Cohort")
                    else -> Triple(Calendar.MAY, 31, "Summer CSR Cohort")
                }
            }
            else -> Triple(Calendar.MARCH, 31, "Annual Window")
        }

        val targetCal = nextAnnualOccurrence(nowMillis, targetMonthZeroBased, targetDay)
        val daysLeft = TimeUnit.MILLISECONDS.toDays(targetCal.timeInMillis - nowMillis).coerceAtLeast(0L)
        val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.US).format(targetCal.time)

        val urgency = when {
            daysLeft <= 30 -> DeadlineUrgency.CLOSING_SOON
            daysLeft <= 105 -> DeadlineUrgency.ACTIVE_WINDOW
            else -> DeadlineUrgency.UPCOMING
        }
        val shortBadge = when (urgency) {
            DeadlineUrgency.CLOSING_SOON -> if (daysLeft == 0L) "Due Today" else "Closes in ${daysLeft}d"
            DeadlineUrgency.ACTIVE_WINDOW -> "${daysLeft}d left • $formattedDate"
            DeadlineUrgency.UPCOMING -> "Next: $formattedDate"
            DeadlineUrgency.ROLLING -> "Rolling Open"
        }

        val disbursalNote = when (scheme.category) {
            SchemeCategory.STATE_GOVT -> "~45–90 days post college e-Attestation via PFMS / DBT"
            SchemeCategory.CENTRAL_GOVT -> "~60–120 days after institute & state NSP verification"
            SchemeCategory.PRIVATE_CSR -> "~30–60 days after interview / Buddy4Study tele-round"
            else -> "~21–45 days post verification"
        }

        return DeadlineWindow(
            shortBadge = shortBadge,
            detailLabel = "$windowTitle • Target closing $formattedDate (${daysLeft} days left)",
            urgency = urgency,
            daysRemaining = daysLeft,
            targetEpochMs = targetCal.timeInMillis,
            estimatedDisbursalNote = disbursalNote
        )
    }

    private fun nextAnnualOccurrence(nowMillis: Long, monthZeroBased: Int, dayOfMonth: Int): Calendar {
        val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val candidate = Calendar.getInstance().apply {
            set(Calendar.YEAR, nowCal.get(Calendar.YEAR))
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, dayOfMonth.coerceAtMost(getActualMaximum(Calendar.DAY_OF_MONTH)))
            set(Calendar.HOUR_OF_DAY, 18)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (candidate.timeInMillis < nowMillis) {
            candidate.add(Calendar.YEAR, 1)
            val maxDay = candidate.getActualMaximum(Calendar.DAY_OF_MONTH)
            candidate.set(Calendar.DAY_OF_MONTH, dayOfMonth.coerceAtMost(maxDay))
        }
        return candidate
    }

    fun openCalendarReminderIntent(context: Context, scheme: Scheme) {
        val window = computeDeadline(scheme)
        val reminderStart = (window.targetEpochMs - TimeUnit.DAYS.toMillis(3))
            .coerceAtLeast(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(2))
        val reminderEnd = reminderStart + TimeUnit.HOURS.toMillis(1)

        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, "Scholarship Deadline: ${scheme.shortName}")
            putExtra(CalendarContract.Events.EVENT_LOCATION, scheme.portalUrl)
            putExtra(
                CalendarContract.Events.DESCRIPTION,
                "Portal: ${scheme.portalName} (${scheme.portalUrl})\n" +
                    "Window: ${window.detailLabel}\n" +
                    "Rule Tip: ${scheme.yearPathRule.missedFirstYearSimpleAnswer}"
            )
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, reminderStart)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, reminderEnd)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "No Calendar app found to set reminder (${window.shortBadge}).",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
