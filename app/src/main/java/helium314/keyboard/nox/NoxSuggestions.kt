// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.nox

import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.widget.TextView
import helium314.keyboard.keyboard.KeyboardTheme
import helium314.keyboard.latin.R
import helium314.keyboard.latin.RichInputMethodManager
import helium314.keyboard.latin.common.ColorType
import helium314.keyboard.latin.settings.Settings

/** Панель подсказок в стиле iPhone. */
object NoxSuggestions {
    @JvmStatic
    fun enabled(): Boolean = try {
        Settings.getValues().mColors.themeStyle == KeyboardTheme.STYLE_ROUNDED
    } catch (e: Exception) {
        false
    }

    /** Введённое слово в кавычках, как на iPhone: «слово» для кириллицы, “word” для остальных. */
    @JvmStatic
    fun quote(word: String): String {
        val lang = try { RichInputMethodManager.getInstance().currentSubtypeLocale.language } catch (e: Exception) { "en" }
        return when (lang) {
            "ru", "uk", "be", "kk", "fr", "es", "it", "pt", "tr" -> "«$word»"
            "de", "pl", "cs", "sk", "bg" -> "„$word“"
            else -> "“$word”"
        }
    }

    /** Автозамена выделяется светлой «плашкой», как на iPhone. */
    @JvmStatic
    fun highlight(view: TextView, on: Boolean) {
        if (!enabled()) return
        if (view.getTag(R.id.nox_orig_bg) == null) view.setTag(R.id.nox_orig_bg, view.background ?: NONE)
        if (on) {
            val dp = view.resources.displayMetrics.density
            val bubble = GradientDrawable().apply {
                cornerRadius = 7 * dp
                setColor(Settings.getValues().mColors.get(ColorType.KEY_BACKGROUND))
            }
            view.background = InsetDrawable(bubble, (4 * dp).toInt(), (5 * dp).toInt(), (4 * dp).toInt(), (5 * dp).toInt())
        } else {
            val orig = view.getTag(R.id.nox_orig_bg)
            view.background = if (orig === NONE) null else orig as? Drawable
        }
    }

    private val NONE = Any()
}
