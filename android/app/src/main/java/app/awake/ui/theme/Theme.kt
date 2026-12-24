package app.awake.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object AwakeColors {
    val Background = Color(0xFF0D0E12)
    val Surface = Color(0xFF16181F)
    val SurfaceElevated = Color(0xFF1E212B)
    val BorderSubtle = Color(0x14FFFFFF)
    val TextPrimary = Color(0xFFF4F2EE)
    val TextSecondary = Color(0xFF9C9FA9)
    val TextMuted = Color(0xFF6D717D)
    val Amber = Color(0xFFF5A65B)
    val Coral = Color(0xFFFF7E6B)
    val Sage = Color(0xFF68C7A0)
    val Lavender = Color(0xFF9B8CFF)
    val Sky = Color(0xFF64B5F6)
    val Rose = Color(0xFFF06A78)
}

private val DarkScheme = darkColorScheme(
    primary = AwakeColors.Amber,
    onPrimary = AwakeColors.Background,
    secondary = AwakeColors.Coral,
    onSecondary = AwakeColors.Background,
    tertiary = AwakeColors.Sage,
    background = AwakeColors.Background,
    onBackground = AwakeColors.TextPrimary,
    surface = AwakeColors.Surface,
    onSurface = AwakeColors.TextPrimary,
    surfaceVariant = AwakeColors.SurfaceElevated,
    onSurfaceVariant = AwakeColors.TextSecondary,
    error = AwakeColors.Rose
)

private val AwakeTypography = Typography(
    displayLarge = TextStyle(
        fontSize = 44.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1.5).sp,
        color = AwakeColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.5).sp,
        color = AwakeColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = AwakeColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = AwakeColors.TextSecondary
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.6.sp,
        color = AwakeColors.TextMuted
    )
)

@Composable
fun AwakeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        typography = AwakeTypography,
        content = content
    )
}
