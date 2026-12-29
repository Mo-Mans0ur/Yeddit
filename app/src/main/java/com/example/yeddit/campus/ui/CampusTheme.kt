package com.example.yeddit.campus.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.yeddit.R

// Values measured from the Figma "etkinlik" frame (412 x 917) at 100-400% zoom.
// Kept inside the campus package so the shared theme is not changed;
// can move to ui/theme once the team agrees on one palette.
object CampusColors {
    val Maroon = Color(0xFF721E2B)          // Katıl button, + button, badge, accents
    val Background = Color(0xFFF7F3F2)      // screen + header background
    val Surface = Color(0xFFFFFFFF)         // cards
    val ChipBackground = Color(0xFFF8E3E8)  // "Öğrenci etkinliği" chip
    val NumberBadge = Color(0xFFF5EFEF)     // "01" on the event of the day
    val NoticeBackground = Color(0xFFF4E5E8) // event box and icon circle in notifications
    val TextPrimary = Color(0xFF2F282A)     // titles
    val TextSecondary = Color(0xFF76676A)   // time / location rows
    val TextBody = Color(0xFF76676A)        // description
    val CalendarDay = Color(0xFF6B6265)     // days and weekday names
    val TextMuted = Color(0xFF76676A)       // "Ücretsiz"
    val IconGrey = Color(0xFF595554)        // pin / camera icons
    val HeaderDivider = Color(0xFFFFFCFB)
    val HeaderSeparator = Color(0x80FFFFFF)
    val NavBar = Color(0xFF721E2B)          // translucent pink pill
    val ImageButton = Color(0xB3FFFFFF)     // bookmark circle on photos
    val Divider = Color(0xFFEFE7E6)
    val Open = Color(0xFF2E7D4F)
    val Closed = Color(0xFFB3261E)
    val AttendeeDots = listOf(Color(0xFFC9A99A), Color(0xFFA1706B), Color(0xFF805044))
}

val Manrope = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
    Font(R.font.manrope_extrabold, FontWeight.ExtraBold)
)

// The "forum" (feed) frame in Figma uses Inter
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

private val CampusColorScheme = lightColorScheme(
    primary = CampusColors.Maroon,
    onPrimary = Color.White,
    primaryContainer = CampusColors.ChipBackground,
    onPrimaryContainer = CampusColors.Maroon,
    secondary = CampusColors.Maroon,
    onSecondary = Color.White,
    background = CampusColors.Background,
    onBackground = CampusColors.TextPrimary,
    surface = CampusColors.Surface,
    onSurface = CampusColors.TextPrimary,
    surfaceVariant = CampusColors.ChipBackground,
    onSurfaceVariant = CampusColors.TextSecondary,
    outline = CampusColors.Divider,
    outlineVariant = CampusColors.Divider
)

private fun TextStyle.manrope() = copy(fontFamily = Manrope)

private val CampusTypography = Typography().run {
    Typography(
        displayLarge = displayLarge.manrope(),
        displayMedium = displayMedium.manrope(),
        displaySmall = displaySmall.manrope(),
        headlineLarge = headlineLarge.manrope(),
        headlineMedium = headlineMedium.manrope(),
        headlineSmall = headlineSmall.manrope(),
        titleLarge = titleLarge.manrope(),
        titleMedium = titleMedium.manrope(),
        titleSmall = titleSmall.manrope(),
        bodyLarge = bodyLarge.manrope(),
        bodyMedium = bodyMedium.manrope(),
        bodySmall = bodySmall.manrope(),
        labelLarge = labelLarge.manrope(),
        labelMedium = labelMedium.manrope(),
        labelSmall = labelSmall.manrope()
    )
}

// Text styles used by the campus screens (sizes measured from Figma)
object CampusText {
    val CardTitle = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold,
        fontSize = 20.sp, lineHeight = 28.sp, color = CampusColors.TextPrimary
    )
    val CompactTitle = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold,
        fontSize = 17.sp, lineHeight = 24.sp, color = CampusColors.TextPrimary
    )
    val Meta = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Normal,
        fontSize = 13.sp, lineHeight = 18.sp, color = CampusColors.TextSecondary
    )
    val Body = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 20.sp, color = CampusColors.TextBody
    )
    val Chip = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 16.sp, color = CampusColors.Maroon
    )
    val Club = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Medium,
        fontSize = 14.sp, lineHeight = 18.sp, color = CampusColors.Maroon
    )
    val Attendees = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp, lineHeight = 16.sp, color = CampusColors.TextPrimary
    )
    val Price = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Normal,
        fontSize = 12.sp, lineHeight = 16.sp, color = CampusColors.TextMuted
    )
    val Button = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp, lineHeight = 18.sp
    )
    val BadgeDay = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.ExtraBold,
        fontSize = 16.sp, lineHeight = 20.sp, color = Color.White
    )
    val BadgeWeekday = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Medium,
        fontSize = 11.sp, lineHeight = 14.sp, color = Color.White
    )
    // Feed ("forum" frame)
    val PostAuthor = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp, lineHeight = 20.sp, color = CampusColors.TextPrimary
    )
    val PostMeta = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.Normal,
        fontSize = 13.sp, lineHeight = 16.sp, color = CampusColors.TextSecondary
    )
    val PostBody = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.Normal,
        fontSize = 16.sp, lineHeight = 24.sp, color = CampusColors.TextPrimary
    )
    val PostCount = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 18.sp, color = CampusColors.TextPrimary
    )
    val AnnouncementLabel = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp,
        color = CampusColors.TextPrimary
    )
    val AnnouncementTitle = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp, lineHeight = 22.sp, color = CampusColors.TextPrimary
    )
    val CommentAuthor = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp, lineHeight = 18.sp, color = CampusColors.TextPrimary
    )
    val CommentBody = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 20.sp, color = CampusColors.TextPrimary
    )
    // Calendar
    val CalendarMonth = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold,
        fontSize = 17.sp, lineHeight = 24.sp, color = CampusColors.TextPrimary
    )
    val CalendarWeekday = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp, lineHeight = 16.sp, color = CampusColors.CalendarDay
    )
    val CalendarDay = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp, lineHeight = 18.sp, color = CampusColors.TextPrimary
    )
    val PageTitle = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp, lineHeight = 30.sp, color = CampusColors.TextPrimary
    )
    val SectionTitle = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold,
        fontSize = 18.sp, lineHeight = 24.sp, color = CampusColors.TextPrimary
    )
}

@Composable
fun CampusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CampusColorScheme,
        typography = CampusTypography,
        content = content
    )
}
