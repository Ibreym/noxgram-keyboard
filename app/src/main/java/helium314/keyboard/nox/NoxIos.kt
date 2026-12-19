// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.nox

import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color
import android.view.inputmethod.EditorInfo
import helium314.keyboard.latin.LatinIME
import helium314.keyboard.latin.RichInputMethodManager
import helium314.keyboard.latin.common.ColorType
import helium314.keyboard.latin.settings.Settings
import java.util.Locale

/**
 * Общие помощники Noxgram для iOS-оформления: тексты по языку раскладки,
 * определение тёмной темы клавиатуры, цвета iOS.
 */
object NoxIos {
    // --- цвета iOS ---
    const val BLUE_LIGHT = 0xFF007AFF.toInt()
    const val BLUE_DARK = 0xFF0A84FF.toInt()
    const val SEPARATOR_LIGHT = 0xFFC6C6C8.toInt()
    const val SEPARATOR_DARK = 0xFF38383A.toInt()
    const val SECONDARY_LABEL_LIGHT = 0xFF6C6C70.toInt()
    const val SECONDARY_LABEL_DARK = 0xFF8E8E93.toInt()

    /** Тёмная ли текущая тема клавиатуры (по цвету текста клавиш, а не по системе). */
    @JvmStatic
    fun isKeyboardDark(context: Context? = null): Boolean {
        return try {
            val text = Settings.getValues().mColors.get(ColorType.KEY_TEXT)
            brightness(text) > 128
        } catch (e: Exception) {
            if (context == null) false
            else (context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                    android.content.res.Configuration.UI_MODE_NIGHT_YES
        }
    }

    @JvmStatic
    fun blue(dark: Boolean) = if (dark) BLUE_DARK else BLUE_LIGHT
    @JvmStatic
    fun separator(dark: Boolean) = if (dark) SEPARATOR_DARK else SEPARATOR_LIGHT
    @JvmStatic
    fun secondaryLabel(dark: Boolean) = if (dark) SECONDARY_LABEL_DARK else SECONDARY_LABEL_LIGHT

    private fun brightness(c: Int) = (Color.red(c) * 299 + Color.green(c) * 587 + Color.blue(c) * 114) / 1000

    // --- тексты по языку раскладки ---
    enum class Text { SPACE, RETURN, GO, SEARCH, SEND, NEXT, DONE, PREVIOUS, EMOJI_SEARCH }

    private val texts: Map<String, Array<String>> = mapOf(
        //          SPACE          RETURN    GO          SEARCH     SEND        NEXT      DONE       PREVIOUS   EMOJI_SEARCH
        "ru" to arrayOf("пробел", "ввод", "перейти", "найти", "отправить", "далее", "готово", "назад", "Поиск эмодзи"),
        "uk" to arrayOf("пробіл", "ввід", "перейти", "шукати", "надіслати", "далі", "готово", "назад", "Пошук емодзі"),
        "be" to arrayOf("прабел", "увод", "перайсці", "шукаць", "адправіць", "далей", "гатова", "назад", "Пошук эмодзі"),
        "kk" to arrayOf("бос орын", "енгізу", "өту", "іздеу", "жіберу", "келесі", "дайын", "артқа", "Эмодзи іздеу"),
        "en" to arrayOf("space", "return", "go", "search", "send", "next", "done", "previous", "Search Emoji"),
        "de" to arrayOf("Leerzeichen", "Return", "Öffnen", "Suchen", "Senden", "Weiter", "Fertig", "Zurück", "Emoji suchen"),
        "fr" to arrayOf("espace", "retour", "accéder", "rechercher", "envoyer", "suivant", "OK", "précédent", "Rechercher un emoji"),
        "es" to arrayOf("espacio", "intro", "ir", "buscar", "enviar", "siguiente", "OK", "anterior", "Buscar emoji"),
        "it" to arrayOf("spazio", "invio", "vai", "cerca", "invia", "avanti", "fine", "indietro", "Cerca emoji"),
        "pt" to arrayOf("espaço", "retorno", "ir", "buscar", "enviar", "seguinte", "OK", "anterior", "Buscar emoji"),
        "pl" to arrayOf("spacja", "return", "idź", "szukaj", "wyślij", "dalej", "gotowe", "wstecz", "Szukaj emoji"),
        "tr" to arrayOf("boşluk", "return", "git", "ara", "gönder", "ileri", "bitti", "geri", "Emoji ara"),
    )

    private fun currentLocale(): Locale = try {
        RichInputMethodManager.getInstance().currentSubtypeLocale
    } catch (e: Exception) {
        Locale.getDefault()
    }

    @JvmStatic
    @JvmOverloads
    fun text(t: Text, locale: Locale? = null): String {
        val lang = (locale ?: currentLocale()).language
        val row = texts[lang] ?: texts["en"]!!
        return row[t.ordinal]
    }

    /** Подпись клавиши действия, как на iPhone: слово вместо значка. */
    @JvmStatic
    fun actionLabel(imeAction: Int, locale: Locale?): String = text(
        when (imeAction) {
            EditorInfo.IME_ACTION_GO -> Text.GO
            EditorInfo.IME_ACTION_SEARCH -> Text.SEARCH
            EditorInfo.IME_ACTION_SEND -> Text.SEND
            EditorInfo.IME_ACTION_NEXT -> Text.NEXT
            EditorInfo.IME_ACTION_DONE -> Text.DONE
            EditorInfo.IME_ACTION_PREVIOUS -> Text.PREVIOUS
            else -> Text.RETURN
        }, locale
    )

    /** На iPhone клавиша действия синяя для «перейти / найти / отправить / готово», серая для «ввод» и «далее». */
    @JvmStatic
    fun isBlueAction(imeAction: Int): Boolean = when (imeAction) {
        EditorInfo.IME_ACTION_GO, EditorInfo.IME_ACTION_SEARCH, EditorInfo.IME_ACTION_SEND,
        EditorInfo.IME_ACTION_DONE -> true
        else -> false
    }

    /** Поиск LatinIME вверх по цепочке контекстов. */
    @JvmStatic
    fun ime(context: Context?): LatinIME? {
        var c = context
        while (c is ContextWrapper && c !is LatinIME) c = c.baseContext
        return c as? LatinIME
    }
}
