package com.example.yeddit.campus.ui

import com.example.yeddit.ui.theme.AppTheme
import com.example.yeddit.ui.theme.DarkScheme
import com.example.yeddit.ui.theme.DarkPalette
import com.example.yeddit.ui.theme.themed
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
    val Maroon get() = themed(Color(0xFF721E2B), DarkPalette.Accent)          // Katıl button, + button, badge, accents
    val Button get() = themed(Color(0xFF721E2B), DarkPalette.Button)      // filled areas with white text
    val Background get() = themed(Color(0xFFF7F3F2), DarkPalette.Background)      // screen + header background
    val Surface get() = themed(Color(0xFFFFFFFF), DarkPalette.Surface)         // cards
    val ChipBackground get() = themed(Color(0xFFF8E3E8), DarkPalette.Chip)  // "Öğrenci etkinliği" chip
    val NumberBadge get() = themed(Color(0xFFF5EFEF), DarkPalette.SurfaceRaised)     // "01" on the event of the day
    val NoticeBackground get() = themed(Color(0xFFF4E5E8), DarkPalette.SurfaceRaised) // event box and icon circle in notifications
    val TextPrimary get() = themed(Color(0xFF2F282A), DarkPalette.Text)     // titles
    val TextSecondary get() = themed(Color(0xFF76676A), DarkPalette.TextMuted)   // time / location rows
    val TextBody get() = themed(Color(0xFF76676A), DarkPalette.TextMuted)        // description
    val CalendarDay get() = themed(Color(0xFF6B6265), DarkPalette.TextMuted)     // days and weekday names
    val TextMuted get() = themed(Color(0xFF76676A), DarkPalette.TextMuted)       // "Ücretsiz"
    val IconGrey get() = themed(Color(0xFF595554), DarkPalette.TextMuted)        // pin / camera icons
    val HeaderDivider get() = themed(Color(0xFFFFFCFB), DarkPalette.Line)
    val HeaderSeparator get() = themed(Color(0x80FFFFFF), DarkPalette.Line)
    val NavBar get() = themed(Color(0xFF721E2B), DarkPalette.NavBar)          // translucent pink pill
    val ImageButton get() = themed(Color(0xB3FFFFFF), DarkPalette.Surface.copy(alpha = 0.8f))     // bookmark circle on photos
    val Divider get() = themed(Color(0xFFEFE7E6), DarkPalette.Line)
    val Open get() = themed(Color(0xFF2E7D4F), DarkPalette.Success)
    val Closed get() = themed(Color(0xFFB3261E), DarkPalette.Error)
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

private val CampusLightScheme get() = lightColorScheme(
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
    val CardTitle get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold,
        fontSize = 20.sp, lineHeight = 28.sp, color = CampusColors.TextPrimary
    )
    val CompactTitle get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold,
        fontSize = 17.sp, lineHeight = 24.sp, color = CampusColors.TextPrimary
    )
    val Meta get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Normal,
        fontSize = 13.sp, lineHeight = 18.sp, color = CampusColors.TextSecondary
    )
    val Body get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 20.sp, color = CampusColors.TextBody
    )
    val Chip get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 16.sp, color = CampusColors.Maroon
    )
    val Club get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Medium,
        fontSize = 14.sp, lineHeight = 18.sp, color = CampusColors.Maroon
    )
    val Attendees get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp, lineHeight = 16.sp, color = CampusColors.TextPrimary
    )
    val Price get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Normal,
        fontSize = 12.sp, lineHeight = 16.sp, color = CampusColors.TextMuted
    )
    val Button get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp, lineHeight = 18.sp
    )
    val BadgeDay get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.ExtraBold,
        fontSize = 16.sp, lineHeight = 20.sp, color = Color.White
    )
    val BadgeWeekday get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Medium,
        fontSize = 11.sp, lineHeight = 14.sp, color = Color.White
    )
    // Feed ("forum" frame)
    val PostAuthor get() = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp, lineHeight = 20.sp, color = CampusColors.TextPrimary
    )
    val PostMeta get() = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.Normal,
        fontSize = 13.sp, lineHeight = 16.sp, color = CampusColors.TextSecondary
    )
    val PostBody get() = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.Normal,
        fontSize = 16.sp, lineHeight = 24.sp, color = CampusColors.TextPrimary
    )
    val PostCount get() = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 18.sp, color = CampusColors.TextPrimary
    )
    val AnnouncementLabel get() = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp,
        color = CampusColors.TextPrimary
    )
    val AnnouncementTitle get() = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp, lineHeight = 22.sp, color = CampusColors.TextPrimary
    )
    val CommentAuthor get() = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp, lineHeight = 18.sp, color = CampusColors.TextPrimary
    )
    val CommentBody get() = TextStyle(
        fontFamily = Inter, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 20.sp, color = CampusColors.TextPrimary
    )
    // Calendar
    val CalendarMonth get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold,
        fontSize = 17.sp, lineHeight = 24.sp, color = CampusColors.TextPrimary
    )
    val CalendarWeekday get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp, lineHeight = 16.sp, color = CampusColors.CalendarDay
    )
    val CalendarDay get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp, lineHeight = 18.sp, color = CampusColors.TextPrimary
    )
    val PageTitle get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp, lineHeight = 30.sp, color = CampusColors.TextPrimary
    )
    val SectionTitle get() = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold,
        fontSize = 18.sp, lineHeight = 24.sp, color = CampusColors.TextPrimary
    )
}

@Composable
fun CampusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (AppTheme.isDark) DarkScheme else CampusLightScheme,
        typography = CampusTypography,
        content = content
    )
}
