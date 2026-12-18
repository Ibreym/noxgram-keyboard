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
import helium314.keyboard.latin.R

@Composable
fun Theme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val material3 = Typography()
    val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (dark) iosDark()
        else iosLight()
    } else {
        // todo (later): more colors
        if (dark) darkColorScheme(
            primary = colorResource(R.color.accent),
        )
        else lightColorScheme(
            primary = colorResource(R.color.accent)
        )
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(
            titleLarge = material3.titleLarge.copy(fontWeight = FontWeight.Bold),
            titleMedium = material3.titleMedium.copy(fontWeight = FontWeight.Bold),
            titleSmall = material3.titleSmall.copy(fontWeight = FontWeight.Bold)
        ),
        //shapes = Shapes(),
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
