// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.preferences
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import helium314.keyboard.nox.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import helium314.keyboard.latin.R
import helium314.keyboard.settings.IconOrImage
import helium314.keyboard.latin.utils.Theme
import helium314.keyboard.latin.utils.previewDark

// partially taken from StreetComplete / SCEE

@Composable
fun PreferenceCategory(
    title: String,
    modifier: Modifier = Modifier,
) {
    Column {
        
        Text(
            text = title.uppercase(),
            modifier = modifier.padding(top = 22.dp, start = 32.dp, end = 16.dp, bottom = 6.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
fun Preference(
    name: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    @DrawableRes icon: Int? = null,
    value: @Composable (RowScope.() -> Unit)? = null,
) {
    val separatorColor = MaterialTheme.colorScheme.outlineVariant
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .drawBehind { drawLine(separatorColor, androidx.compose.ui.geometry.Offset(if (icon != null) 58.dp.toPx() else 16.dp.toPx(), size.height), androidx.compose.ui.geometry.Offset(size.width, size.height), 0.5.dp.toPx()) }
            .heightIn(min = 48.dp)
            .padding(vertical = 10.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null)
            Box(Modifier.size(30.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(7.dp)).background(noxIconColor(icon, name)), contentAlignment = Alignment.Center) {
                CompositionLocalProvider(LocalContentColor provides androidx.compose.ui.graphics.Color.White) { IconOrImage(icon, name, 20) }
            }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, style = MaterialTheme.typography.bodyLarge)
            if (description != null) {
                CompositionLocalProvider(
                    LocalTextStyle provides MaterialTheme.typography.bodyMedium,
                    LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant
                ) {
                    Text(
                        text = description,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
        if (value != null) {
            CompositionLocalProvider(
                LocalTextStyle provides LocalTextStyle.current.copy(
                    textAlign = TextAlign.End,
                    hyphens = Hyphens.Auto
                ),
                LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(
                        space = 8.dp,
                        alignment = Alignment.End
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                ) { value() }
            }
        }
    }
}

@Preview
@Composable
private fun PreferencePreview() {
    Theme(previewDark) {
        Surface {
            Column {
                PreferenceCategory("Preference Category")
                Preference(
                    name = "Preference",
                    onClick = {},
                )
                Preference(
                    name = "Preference with icon",
                    onClick = {},
                    icon = R.drawable.ic_settings_about
                )
                SliderPreference(
                    name = "SliderPreference",
                    key = "",
                    default = 1,
                    description = { it.toString() },
                    range = -5f..5f
                )
                Preference(
                    name = "Preference with icon and description",
                    description = "some text",
                    onClick = {},
                    icon = R.drawable.ic_settings_about
                )
                Preference(
                    name = "Preference with switch",
                    onClick = {}
                ) {
                    Switch(checked = true, onCheckedChange = {})
                }
                SwitchPreference(
                    name = "SwitchPreference",
                    key = "none",
                    default = true
                )
                Preference(
                    name = "Preference",
                    onClick = {},
                    description = "A long description which may actually be several lines long, so it should wrap."
                ) {
                    Icon(painterResource(R.drawable.ic_arrow_left), null)
                }
                Preference(
                    name = "Long preference name that wraps",
                    onClick = {},
                ) {
                    Text("Long preference value")
                }
                Preference(
                    name = "Long preference name 2",
                    onClick = {},
                    description = "hello I am description"
                ) {
                    Text("Long preference value")
                }
            }
        }
    }
}

/** Noxgram: цвет плитки иконки по смыслу пункта, как в настройках iPhone */
private fun noxIconColor(@DrawableRes icon: Int, name: String): androidx.compose.ui.graphics.Color {
    val c = when (icon) {
        R.drawable.ic_settings_languages -> 0xFF0A84FF        // синий
        R.drawable.ic_settings_preferences -> 0xFF8E8E93      // серый (как «Основные»)
        R.drawable.ic_settings_appearance -> 0xFF5E5CE6       // индиго (как «Экран и яркость»)
        R.drawable.ic_settings_toolbar -> 0xFFFF9F0A          // оранжевый
        R.drawable.ic_settings_gesture -> 0xFFBF5AF2          // фиолетовый
        R.drawable.ic_settings_correction -> 0xFF30D158       // зелёный
        R.drawable.ic_settings_layout -> 0xFFFF375F           // розовый
        R.drawable.ic_settings_advanced -> 0xFF636366         // тёмно-серый
        R.drawable.ic_settings_about, R.drawable.ic_settings_about_version -> 0xFF0A84FF
        R.drawable.ic_settings_about_license -> 0xFF64D2FF
        R.drawable.ic_settings_about_github, R.drawable.ic_settings_about_community -> 0xFF1C1C1E
        R.drawable.ic_settings_about_log -> 0xFFFF453A
        else -> {
            val p = listOf(0xFF0A84FF, 0xFF30D158, 0xFFFF9F0A, 0xFFFF453A, 0xFFBF5AF2, 0xFF64D2FF, 0xFFFF375F, 0xFF5E5CE6, 0xFF8E8E93)
            p[(name.hashCode() and 0x7fffffff) % p.size]
        }
    }
    return androidx.compose.ui.graphics.Color(c)
}

/** Noxgram: значение справа серым + шеврон «›», как в настройках iPhone */
@Composable
fun RowScope.NoxValue(value: String?) {
    if (!value.isNullOrEmpty())
        Text(
            text = value,
            modifier = Modifier.weight(1f, fill = false).widthIn(max = 180.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
        )
    helium314.keyboard.latin.utils.NextScreenIcon()
}
