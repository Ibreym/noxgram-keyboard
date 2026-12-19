// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.utils

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import helium314.keyboard.latin.R

@Composable
fun Theme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    // Noxgram: цвета и шрифты как в настройках iPhone на всех версиях Android
    val colorScheme = if (dark) iosDark() else iosLight()
    val inter = androidx.compose.ui.text.font.FontFamily(
        androidx.compose.ui.text.font.Font(R.font.nox_inter_regular, FontWeight.Normal),
        androidx.compose.ui.text.font.Font(R.font.nox_inter_semibold, FontWeight.SemiBold),
        androidx.compose.ui.text.font.Font(R.font.nox_inter_semibold, FontWeight.Bold),
    )
    val base = Typography()
    fun androidx.compose.ui.text.TextStyle.i() = copy(fontFamily = inter)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(
            displayLarge = base.displayLarge.i(), displayMedium = base.displayMedium.i(), displaySmall = base.displaySmall.i(),
            // большой заголовок экрана (34 pt на iPhone)
            headlineLarge = base.headlineLarge.i().copy(fontSize = 34.sp, lineHeight = 41.sp, fontWeight = FontWeight.Bold),
            headlineMedium = base.headlineMedium.i().copy(fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold),
            headlineSmall = base.headlineSmall.i().copy(fontWeight = FontWeight.SemiBold),
            // заголовок свёрнутой панели (17 pt semibold)
            titleLarge = base.titleLarge.i().copy(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
            titleMedium = base.titleMedium.i().copy(fontWeight = FontWeight.SemiBold),
            titleSmall = base.titleSmall.i().copy(fontWeight = FontWeight.SemiBold),
            bodyLarge = base.bodyLarge.i().copy(fontSize = 17.sp, lineHeight = 22.sp, letterSpacing = (-0.2).sp),
            bodyMedium = base.bodyMedium.i().copy(fontSize = 15.sp, lineHeight = 20.sp),
            bodySmall = base.bodySmall.i().copy(fontSize = 13.sp, lineHeight = 18.sp),
            labelLarge = base.labelLarge.i().copy(fontSize = 17.sp),
            labelMedium = base.labelMedium.i().copy(fontSize = 13.sp),
            labelSmall = base.labelSmall.i(),
        ),
        content = content
    )
}

const val previewDark = true

private fun c(v: Long) = androidx.compose.ui.graphics.Color(v)
private val W = c(0xFFFFFFFF)
fun iosDark() = androidx.compose.material3.darkColorScheme(
    primary = c(0xFF0A84FF), onPrimary = W,
    primaryContainer = c(0xFF0A84FF), onPrimaryContainer = W,
    secondary = c(0xFF0A84FF), onSecondary = W,
    secondaryContainer = c(0xFF2C2C2E), onSecondaryContainer = W,
    tertiary = c(0xFF30D158),
    background = c(0xFF000000), onBackground = W,
    surface = c(0xFF000000), onSurface = W,
    surfaceVariant = c(0xFF1C1C1E), onSurfaceVariant = c(0xFF8E8E93),
    surfaceContainerLowest = c(0xFF000000), surfaceContainerLow = c(0xFF1C1C1E),
    surfaceContainer = c(0xFF1C1C1E), surfaceContainerHigh = c(0xFF2C2C2E),
    surfaceContainerHighest = c(0xFF3A3A3C),
    outline = c(0xFF38383A), outlineVariant = c(0xFF38383A),
)
fun iosLight() = androidx.compose.material3.lightColorScheme(
    primary = c(0xFF007AFF), onPrimary = W,
    primaryContainer = c(0xFF007AFF), onPrimaryContainer = W,
    secondary = c(0xFF007AFF), onSecondary = W,
    secondaryContainer = c(0xFFE5E5EA), onSecondaryContainer = c(0xFF000000),
    tertiary = c(0xFF34C759),
    background = c(0xFFF2F2F7), onBackground = c(0xFF000000),
    surface = c(0xFFF2F2F7), onSurface = c(0xFF000000),
    surfaceVariant = c(0xFFFFFFFF), onSurfaceVariant = c(0xFF8E8E93),
    surfaceContainerLowest = c(0xFFFFFFFF), surfaceContainerLow = c(0xFFFFFFFF),
    surfaceContainer = c(0xFFFFFFFF), surfaceContainerHigh = c(0xFFFFFFFF),
    surfaceContainerHighest = c(0xFFE5E5EA),
    outline = c(0xFFC6C6C8), outlineVariant = c(0xFFC6C6C8),
)
