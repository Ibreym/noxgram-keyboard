// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.nox

import helium314.keyboard.event.Event
import helium314.keyboard.latin.RichInputConnection
import helium314.keyboard.latin.WordComposer
import helium314.keyboard.latin.common.Constants
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.settings.SettingsValues
import helium314.keyboard.latin.utils.prefs

/**
 * «Умная пунктуация», как на iPhone:
 *  - `"` → «» (или “” / „“ по языку раскладки), открывающая или закрывающая по контексту
 *  - `--` → `—`
 *  - `...` → `…`
 */
object NoxPunctuation {
    const val PREF = "nox_smart_punctuation"
    const val DEFAULT = true

    @JvmStatic
    fun isEnabled(): Boolean = try {
        Settings.getCurrentContext().prefs().getBoolean(PREF, DEFAULT)
    } catch (e: Exception) {
        DEFAULT
    }

    /**
     * Возвращает событие, которое нужно обработать вместо [event] (или само [event]).
     * Если для замены нужно стереть символы перед курсором, стирает их сам.
     */
    @JvmStatic
    fun transform(event: Event, sv: SettingsValues, connection: RichInputConnection, composer: WordComposer): Event {
        val cp = event.codePoint
        if (cp != '"'.code && cp != '-'.code && cp != '.'.code) return event
        if (event.isFunctionalKeyEvent || event.isKeyRepeat) return event
        val attrs = sv.mInputAttributes
        if (!attrs.mIsGeneralTextInput || attrs.mIsPasswordField) return event
        if (connection.hasSelection()) return event
        if (!isEnabled()) return event

        val before = connection.getCodePointBeforeCursor()
        return when (cp) {
            '"'.code -> {
                val opening = composer.isComposingWord.not() && (before == Constants.NOT_A_CODE
                        || Character.isWhitespace(before) || before == '('.code || before == '['.code
                        || before == '{'.code || before == '«'.code || before == '„'.code || before == '“'.code)
                val (open, close) = quotes()
                replaceCodePoint(event, if (opening) open else close)
            }
            '-'.code -> {
                if (composer.isComposingWord || before != '-'.code) event
                else {
                    connection.deleteTextBeforeCursor(1)
                    replaceCodePoint(event, '—'.code)
                }
            }
            '.'.code -> {
                if (composer.isComposingWord || before != '.'.code || connection.getCharBeforeBeforeCursor() != '.'.code) event
                else {
                    connection.deleteTextBeforeCursor(2)
                    replaceCodePoint(event, '…'.code)
                }
            }
            else -> event
        }
    }

    private fun quotes(): Pair<Int, Int> {
        val lang = try {
            helium314.keyboard.latin.RichInputMethodManager.getInstance().currentSubtypeLocale.language
        } catch (e: Exception) { "en" }
        return when (lang) {
            "ru", "uk", "be", "kk", "fr", "es", "it", "pt", "tr" -> '«'.code to '»'.code
            "de", "pl", "cs", "sk", "bg" -> '„'.code to '“'.code
            else -> '“'.code to '”'.code
        }
    }

    private fun replaceCodePoint(event: Event, newCodePoint: Int): Event =
        Event.createSoftwareKeypressEvent(newCodePoint, event.keyCode, event.metaState, event.x, event.y, false)
}
