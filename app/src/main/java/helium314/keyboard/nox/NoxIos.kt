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
    /** iOS-оформление включено (стиль Rounded) */
    @JvmStatic
    fun enabled(): Boolean = try {
        Settings.getValues().mColors.themeStyle == helium314.keyboard.keyboard.KeyboardTheme.STYLE_ROUNDED
    } catch (e: Exception) {
        false
    }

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
        "ru" to arrayOf("пробел", "ввод", "перейти", "найти", "отпр.", "далее", "готово", "назад", "Поиск эмодзи"),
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

    // порядок как в EmojiCategory.Category: недавние, смайлы, люди, природа, еда, путешествия,
    // занятия, предметы, символы, флаги, эмотиконы
    private val emojiCategories: Map<String, Array<String>> = mapOf(
        "ru" to arrayOf("Часто используемые", "Смайлы", "Люди", "Животные и природа", "Еда и напитки", "Путешествия и места", "Занятия", "Предметы", "Символы", "Флаги", "Эмотиконы"),
        "uk" to arrayOf("Часто вживані", "Смайли", "Люди", "Тварини і природа", "Їжа і напої", "Подорожі й місця", "Заняття", "Предмети", "Символи", "Прапори", "Емотикони"),
        "be" to arrayOf("Часта ўжываныя", "Смайлы", "Людзі", "Жывёлы і прырода", "Ежа і напоі", "Падарожжы і месцы", "Заняткі", "Прадметы", "Сімвалы", "Сцягі", "Эматыконы"),
        "kk" to arrayOf("Жиі қолданылатын", "Смайлдар", "Адамдар", "Жануарлар мен табиғат", "Тағам мен сусын", "Саяхат және орындар", "Әрекеттер", "Заттар", "Таңбалар", "Жалаулар", "Эмотикондар"),
        "en" to arrayOf("Frequently Used", "Smileys", "People", "Animals & Nature", "Food & Drink", "Travel & Places", "Activities", "Objects", "Symbols", "Flags", "Emoticons"),
        "de" to arrayOf("Häufig benutzt", "Smileys", "Personen", "Tiere & Natur", "Essen & Trinken", "Reisen & Orte", "Aktivitäten", "Objekte", "Symbole", "Flaggen", "Emoticons"),
        "fr" to arrayOf("Fréquemment utilisés", "Smileys", "Personnes", "Animaux et nature", "Nourriture et boissons", "Voyages et lieux", "Activités", "Objets", "Symboles", "Drapeaux", "Émoticônes"),
        "es" to arrayOf("Usados con frecuencia", "Emoticonos", "Personas", "Animales y naturaleza", "Comida y bebida", "Viajes y lugares", "Actividades", "Objetos", "Símbolos", "Banderas", "Emoticonos de texto"),
        "it" to arrayOf("Usate di frequente", "Faccine", "Persone", "Animali e natura", "Cibo e bevande", "Viaggi e luoghi", "Attività", "Oggetti", "Simboli", "Bandiere", "Emoticon"),
        "pt" to arrayOf("Usados frequentemente", "Smileys", "Pessoas", "Animais e natureza", "Comida e bebida", "Viagens e lugares", "Atividades", "Objetos", "Símbolos", "Bandeiras", "Emoticons"),
        "pl" to arrayOf("Często używane", "Buźki", "Ludzie", "Zwierzęta i natura", "Jedzenie i picie", "Podróże i miejsca", "Aktywności", "Przedmioty", "Symbole", "Flagi", "Emotikony"),
        "tr" to arrayOf("Sık Kullanılanlar", "Suratlar", "İnsanlar", "Hayvanlar ve Doğa", "Yiyecek ve İçecek", "Seyahat ve Yerler", "Etkinlikler", "Nesneler", "Semboller", "Bayraklar", "İfadeler"),
    )

    /** Название категории эмодзи на языке раскладки, null — если неизвестно. */
    @JvmStatic
    fun emojiCategory(index: Int, locale: Locale? = null): String? {
        val lang = (locale ?: currentLocale()).language
        return (emojiCategories[lang] ?: emojiCategories["en"]!!).getOrNull(index)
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
    ).replaceFirstChar { it.titlecase(locale ?: Locale.getDefault()) }

    /** Работающая клавиатура; ставится в LatinIME.onCreate. */
    private var current: java.lang.ref.WeakReference<LatinIME>? = null

    @JvmStatic
    fun setIme(ime: LatinIME?) {
        current = ime?.let { java.lang.ref.WeakReference(it) }
    }

    /**
     * Поиск LatinIME вверх по цепочке контекстов, иначе — работающая клавиатура.
     * На Android 12 и ниже вид клавиатуры создаётся через createDisplayContext(): такой контекст
     * не ведёт к LatinIME, и глобус, микрофон и поиск эмодзи молча ничего не делали.
     */
    @JvmStatic
    fun ime(context: Context?): LatinIME? {
        var c = context
        while (c is ContextWrapper && c !is LatinIME) c = c.baseContext
        return (c as? LatinIME) ?: current?.get()
    }
}
