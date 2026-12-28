package com.example.yeddit.campus.events

import com.example.yeddit.auth.AuthLanguage
import com.example.yeddit.auth.currentAppLanguage
import com.example.yeddit.auth.appLocale
import com.example.yeddit.auth.appText
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.yeddit.R
import com.example.yeddit.campus.data.TR
import com.example.yeddit.campus.ui.CampusColors
import com.example.yeddit.campus.ui.CampusText
import com.example.yeddit.campus.ui.CardShape
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle

private val WeekdayLabels = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
private val WeekdayLabelsEn = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

// Monthly calendar shown above the event list.
// Days with events get a dot; the selected day is a filled maroon circle.
@Composable
fun EventCalendar(
    month: YearMonth,
    eventDays: Set<LocalDate>,
    selectedDate: LocalDate?,
    onSelectDate: (LocalDate) -> Unit,
    onMonthChange: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now()
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CampusColors.Surface)
            .padding(horizontal = 12.dp, vertical = 14.dp)
    ) {
        // Month header with arrows
        Row(verticalAlignment = Alignment.CenterVertically) {
            MonthArrow(R.drawable.campus_ic_chevron_left, appText("Previous month", "Önceki ay")) {
                onMonthChange(month.minusMonths(1))
            }
            Text(
                monthTitle(month, appLocale()),
                style = CampusText.CalendarMonth,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            MonthArrow(R.drawable.campus_ic_chevron_right, appText("Next month", "Sonraki ay")) {
                onMonthChange(month.plusMonths(1))
            }
        }

        Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp)) {
            (if (currentAppLanguage() == AuthLanguage.EN) WeekdayLabelsEn else WeekdayLabels).forEach { label ->
                Text(
                    label,
                    style = CampusText.CalendarWeekday,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        monthGrid(month).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    Box(Modifier.weight(1f).aspectRatio(1f), contentAlignment = Alignment.Center) {
                        if (day != null) {
                            DayCell(
                                day = day,
                                hasEvent = day in eventDays,
                                isSelected = day == selectedDate,
                                isToday = day == today,
                                isPast = day.isBefore(today),
                                onClick = { onSelectDate(day) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: LocalDate,
    hasEvent: Boolean,
    isSelected: Boolean,
    isToday: Boolean,
    isPast: Boolean,
    onClick: () -> Unit
) {
    val textColor = when {
        isSelected -> Color.White
        isPast -> CampusColors.TextMuted.copy(alpha = 0.6f)
        else -> CampusColors.TextPrimary
    }
    Column(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .then(
                when {
                    isSelected -> Modifier.background(CampusColors.Maroon)
                    hasEvent -> Modifier.background(CampusColors.ChipBackground)
                    else -> Modifier
                }
            )
            .then(if (isToday && !isSelected) Modifier.border(1.5.dp, CampusColors.Maroon, CircleShape) else Modifier)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("${day.dayOfMonth}", style = CampusText.CalendarDay.copy(color = textColor))
        if (hasEvent) {
            Box(
                Modifier
                    .padding(top = 2.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color.White else CampusColors.Maroon)
            )
        } else {
            Spacer(Modifier.height(7.dp))
        }
    }
}

@Composable
private fun MonthArrow(icon: Int, description: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(CampusColors.ChipBackground)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(icon),
            contentDescription = description,
            tint = CampusColors.Maroon,
            modifier = Modifier.size(20.dp)
        )
    }
}

fun monthTitle(month: YearMonth, locale: java.util.Locale = TR): String {
    val name = month.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
        .replaceFirstChar { it.titlecase(locale) }
    return "$name ${month.year}"
}

// Weeks of the month, Monday first; null cells pad the first and last week
fun monthGrid(month: YearMonth): List<List<LocalDate?>> {
    val first = month.atDay(1)
    val leading = (first.dayOfWeek.value - DayOfWeek.MONDAY.value)
    val cells = MutableList<LocalDate?>(leading) { null }
    for (d in 1..month.lengthOfMonth()) cells += month.atDay(d)
    while (cells.size % 7 != 0) cells += null
    return cells.chunked(7)
}
