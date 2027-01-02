package com.example.yeddit.campus.ui

import com.example.yeddit.auth.appLocale
import com.example.yeddit.auth.appText
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.yeddit.BackButtonArrow
import com.example.yeddit.BackButtonRed
import com.example.yeddit.R
import com.example.yeddit.campus.data.TR
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as DateTextStyle

val CardShape = RoundedCornerShape(20.dp)

// Header: page title left, settings / bookmark / bell right,
// thin white line underneath. No logo (team decision).
@Composable
fun YedditHeader(
    title: String,
    modifier: Modifier = Modifier,
    savedOnly: Boolean = false,          // true = bookmark icon drawn filled
    notificationsOnly: Boolean = false,  // true = bell icon drawn filled
    hasUnread: Boolean = false,          // dot on the bell
    onBack: (() -> Unit)? = null,
    onSettingsClick: () -> Unit = {},
    onBookmarkClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    Column(modifier.fillMaxWidth().background(CampusColors.Background)) {
        Row(
            Modifier.fillMaxWidth().height(72.dp).padding(start = 20.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                Box(
                    Modifier
                        .padding(end = 12.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(BackButtonRed)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(R.drawable.campus_ic_chevron_left),
                        contentDescription = appText("Back", "Geri"),
                        tint = BackButtonArrow,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                title,
                style = CampusText.PageTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            HeaderIcon(R.drawable.campus_ic_settings, appText("Settings", "Ayarlar"), onSettingsClick)
            HeaderSeparator()
            HeaderIcon(
                if (savedOnly) R.drawable.campus_ic_bookmark_filled else R.drawable.campus_ic_bookmark,
                appText("Saved", "Kaydedilenler"),
                onBookmarkClick
            )
            HeaderSeparator()
            HeaderIcon(if (notificationsOnly) R.drawable.campus_ic_bell_filled else R.drawable.campus_ic_bell, appText("Notifications", "Bildirimler"), onNotificationsClick, showDot = hasUnread)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(CampusColors.HeaderDivider))
    }
}

@Composable
private fun HeaderIcon(@DrawableRes icon: Int, description: String, onClick: () -> Unit, showDot: Boolean = false) {
    Box(
        Modifier
            .size(width = 52.dp, height = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(icon),
            contentDescription = description,
            tint = CampusColors.Maroon,
            modifier = Modifier.size(27.dp)
        )
        if (showDot) Box(
            Modifier.align(Alignment.TopEnd).padding(top = 9.dp, end = 11.dp).size(9.dp)
                .clip(CircleShape).background(CampusColors.Maroon)
        )
    }
}

@Composable
private fun HeaderSeparator() {
    Box(Modifier.width(1.dp).height(40.dp).background(CampusColors.HeaderSeparator))
}

// "6 KAS / CUMA" badge on the event photo
@Composable
fun DateBadge(date: LocalDate, modifier: Modifier = Modifier) {
    val locale = appLocale()
    val month = date.month.getDisplayName(DateTextStyle.SHORT, locale).uppercase(locale)
    val day = date.dayOfWeek.getDisplayName(DateTextStyle.FULL, locale).uppercase(locale)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CampusColors.Button.copy(alpha = 0.92f))
            .padding(horizontal = 11.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("${date.dayOfMonth} $month", style = CampusText.BadgeDay)
        Text(day, style = CampusText.BadgeWeekday)
    }
}

// Round translucent bookmark button in the photo's top-right corner
@Composable
fun BookmarkCircle(
    saved: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(CampusColors.ImageButton)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(
                if (saved) R.drawable.campus_ic_bookmark_filled else R.drawable.campus_ic_bookmark
            ),
            contentDescription = if (saved) appText("Remove from saved", "Kaydedilenlerden çıkar") else appText("Save", "Kaydet"),
            tint = CampusColors.Maroon,
            modifier = Modifier.size(18.dp)
        )
    }
}

// Event photo; falls back to a gradient when the event has no photo
@Composable
fun EventCover(
    @DrawableRes image: Int?,
    colors: Pair<Long, Long>,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {}
) {
    Box(modifier) {
        if (image != null) {
            Image(
                painter = painterResource(image),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.linearGradient(listOf(Color(colors.first), Color(colors.second)))
                )
            )
        }
        content()
    }
}

@Composable
fun CategoryChip(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = CampusText.Chip,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(CampusColors.ChipBackground)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}

@Composable
fun IconLine(
    @DrawableRes icon: Int,
    text: String,
    modifier: Modifier = Modifier,
    iconTint: Color = CampusColors.IconGrey,
    style: TextStyle = CampusText.Meta,
    iconSize: Dp = 15.dp,
    gap: Dp = 7.dp
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
        Text(
            text = text,
            style = style,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = gap)
        )
    }
}

// Three overlapping 20dp circles, 16dp apart, as in the design
@Composable
fun AttendeeDots(modifier: Modifier = Modifier) {
    Box(modifier.size(width = 52.dp, height = 20.dp)) {
        CampusColors.AttendeeDots.forEachIndexed { index, color ->
            Box(
                Modifier
                    .offset(x = (index * 16).dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(1.5.dp, CampusColors.Surface, CircleShape)
            )
        }
    }
}

@Composable
fun MaroonPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outlined: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        colors = if (outlined) {
            ButtonDefaults.buttonColors(
                containerColor = CampusColors.ChipBackground,
                contentColor = CampusColors.Maroon
            )
        } else {
            ButtonDefaults.buttonColors(
                containerColor = CampusColors.Button,
                contentColor = Color.White
            )
        },
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = modifier.height(36.dp)
    ) { Text(text, style = CampusText.Button) }
}

enum class CampusNavItem { HOME, SEARCH, CREATE, EVENTS, PROFILE }

// Floating pill navigation bar from the bottom of the Figma frame (257 x 48dp)
@Composable
fun CampusBottomBar(
    selected: CampusNavItem,
    onSelect: (CampusNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .width(257.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(CampusColors.NavBar)
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (selected == CampusNavItem.HOME) {
            Image(
                painterResource(R.drawable.campus_ic_home_filled),
                contentDescription = appText("Home", "Ana sayfa"),
                modifier = Modifier.size(28.dp).clickable { onSelect(CampusNavItem.HOME) }
            )
        } else {
            NavIcon(R.drawable.campus_ic_home, appText("Home", "Ana sayfa"), false) {
                onSelect(CampusNavItem.HOME)
            }
        }
        NavIcon(R.drawable.campus_ic_search, appText("Search", "Ara"), selected == CampusNavItem.SEARCH) {
            onSelect(CampusNavItem.SEARCH)
        }
        Box(
            Modifier
                .size(35.dp)
                .clip(CircleShape)
                .background(CampusColors.Button)
                .clickable { onSelect(CampusNavItem.CREATE) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.campus_ic_plus),
                contentDescription = appText("Share", "Paylaş"),
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        if (selected == CampusNavItem.EVENTS) {
            Image(
                painterResource(R.drawable.campus_ic_calendar_filled),
                contentDescription = appText("Events", "Etkinlikler"),
                modifier = Modifier.size(30.dp).clickable { onSelect(CampusNavItem.EVENTS) }
            )
        } else {
            NavIcon(R.drawable.campus_ic_calendar, appText("Events", "Etkinlikler"), false) {
                onSelect(CampusNavItem.EVENTS)
            }
        }
        NavIcon(R.drawable.campus_ic_user, appText("Profile", "Profil"), selected == CampusNavItem.PROFILE) {
            onSelect(CampusNavItem.PROFILE)
        }
    }
}

@Composable
private fun NavIcon(
    @DrawableRes icon: Int,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Icon(
        painterResource(icon),
        contentDescription = description,
        tint = CampusColors.Maroon.copy(alpha = if (selected) 1f else 0.9f),
        modifier = Modifier.size(28.dp).clickable(onClick = onClick)
    )
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = CampusColors.Maroon)
    }
}

@Composable
fun ErrorBox(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, style = CampusText.Meta)
        MaroonPillButton(appText("Try again", "Tekrar dene"), onRetry, Modifier.padding(top = 12.dp))
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, trailing: String? = null) {
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 20.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, style = CampusText.SectionTitle, modifier = Modifier.weight(1f))
        if (trailing != null) Text(trailing, style = CampusText.Price)
    }
}

fun formatLongDate(date: LocalDate, locale: java.util.Locale = TR): String =
    date.format(DateTimeFormatter.ofPattern(if (locale.language == "tr") "d MMMM EEEE" else "EEEE, d MMMM", locale))
