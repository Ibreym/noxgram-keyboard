// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.nox

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwitchColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** Цвета iOS для Compose */
object NoxColors {
    val Green = Color(0xFF34C759)
    val TrackOffLight = Color(0xFFE9E9EA)
    val TrackOffDark = Color(0xFF39393D)
}

@Composable
private fun isDarkScheme() = MaterialTheme.colorScheme.background.luminance() < 0.5f

/**
 * Переключатель как на iPhone: дорожка 51×31, крупная белая ручка, пружинная анимация.
 * Совместим по параметрам с material3.Switch (лишние параметры игнорируются).
 */
@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") colors: SwitchColors? = null,
) {
    val dark = isDarkScheme()
    val track by animateColorAsState(
        if (checked) NoxColors.Green else if (dark) NoxColors.TrackOffDark else NoxColors.TrackOffLight,
        label = "nox_switch_track"
    )
    val thumbX by animateDpAsState(
        if (checked) 22.dp else 2.dp,
        spring(dampingRatio = 0.72f, stiffness = 700f),
        label = "nox_switch_thumb"
    )
    val toggle = if (onCheckedChange != null) Modifier.toggleable(
        value = checked,
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        enabled = enabled,
        role = Role.Switch,
        onValueChange = onCheckedChange
    ) else Modifier
    Box(
        modifier
            .size(51.dp, 31.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(CircleShape)
            .background(track)
            .then(toggle)
    ) {
        Box(
            Modifier
                .offset(x = thumbX, y = 2.dp)
                .size(27.dp)
                .shadow(2.5.dp, CircleShape)
                .background(Color.White, CircleShape)
        )
    }
}

/**
 * Ползунок как на iPhone: тонкая дорожка, синяя заполненная часть, крупная белая круглая ручка.
 * Совместим по основным параметрам с material3.Slider.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
) {
    val blue = MaterialTheme.colorScheme.primary
    val inactive = if (isDarkScheme()) NoxColors.TrackOffDark else Color(0xFFE5E5EA)
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    androidx.compose.material3.Slider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        onValueChangeFinished = onValueChangeFinished,
        steps = steps,
        valueRange = valueRange,
        thumb = {
            Box(
                Modifier
                    .size(28.dp)
                    .shadow(3.dp, CircleShape)
                    .background(Color.White, CircleShape)
            )
        },
        track = { state ->
            val r = state.valueRange
            val frac = if (r.endInclusive > r.start)
                ((state.value - r.start) / (r.endInclusive - r.start)).coerceIn(0f, 1f) else 0f
            androidx.compose.foundation.Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(4.dp)
            ) {
                val y = size.height / 2
                val w = 4.dp.toPx()
                val cap = androidx.compose.ui.graphics.StrokeCap.Round
                drawLine(inactive, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), w, cap)
                val start = if (rtl) size.width else 0f
                val end = if (rtl) size.width * (1 - frac) else size.width * frac
                drawLine(blue, androidx.compose.ui.geometry.Offset(start, y), androidx.compose.ui.geometry.Offset(end, y), w, cap)
            }
        }
    )
}
