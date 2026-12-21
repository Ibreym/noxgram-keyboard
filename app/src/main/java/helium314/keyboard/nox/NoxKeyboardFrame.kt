// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.nox

import android.content.res.ColorStateList
import android.graphics.Outline
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.ImageView
import helium314.keyboard.keyboard.KeyboardView
import helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode
import helium314.keyboard.latin.R
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Рамка клавиатуры в стиле iPhone: скруглённый верх и нижняя панель с глобусом и микрофоном
 * между клавишами и системной навигацией.
 */
object NoxKeyboardFrame {
    private const val TAG_DONE = "nox"

    /** Высота клавиатуры с буквами и пустое место под нижним рядом клавиш (там стоят глобус и микрофон).
     *  Эмодзи-панель берёт ту же высоту, чтобы клавиатура не прыгала. */
    @JvmField var keyboardHeight = 0
    @JvmField var keyboardBottomGap = 0

    @JvmStatic
    fun setup(root: View) {
        val frame = root.findViewById<View>(R.id.main_keyboard_frame) ?: return
        frame.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(v: View, o: Outline) {
                val r = 28f * v.resources.displayMetrics.density
                o.setRoundRect(0, 0, v.width, v.height + r.toInt(), r)
            }
        }
        frame.clipToOutline = true
        NoxBlur.attach(frame) // размытие за клавиатурой (Android 12+), если включено
        // тонкая светлая кромка по скруглённому верху, как на iPhone
        if (android.os.Build.VERSION.SDK_INT >= 23)
            frame.foreground = TopRimDrawable(NoxIos.isKeyboardDark(root.context), root.resources.displayMetrics.density)

        val dark = NoxIos.isKeyboardDark(root.context)
        val tint = ColorStateList.valueOf(if (dark) 0xFFFFFFFF.toInt() else 0xFF000000.toInt())
        val bar = root.findViewById<View>(R.id.nox_bottom_bar)
        if (bar != null) setupBar(root, bar)

        root.findViewById<ImageView>(R.id.nox_globe)?.let { globe ->
            // свои иконки глобуса: отдельно для тёмной и светлой темы
            globe.imageTintList = null
            globe.setImageResource(if (dark) R.drawable.nox_globe_dark else R.drawable.nox_globe_light)
            globe.setOnClickListener { v ->
                // один язык — переключать нечего: открываем выбор языков и подсказываем
                val count = try { helium314.keyboard.latin.utils.SubtypeSettings.getEnabledSubtypes(true).size } catch (_: Exception) { 2 }
                if (count < 2) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    android.widget.Toast.makeText(v.context.applicationContext, R.string.nox_choose_two_languages,
                        android.widget.Toast.LENGTH_LONG).show()
                    NoxIos.ime(v.context)?.launchSettings(helium314.keyboard.settings.SettingsDestination.Languages)
                } else sendCode(v, KeyCode.LANGUAGE_SWITCH)
            }
            // как на iPhone: долгое нажатие на глобус — список языков и клавиатур
            globe.setOnLongClickListener { v ->
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                NoxIos.ime(v.context)?.showInputPickerDialog() ?: false
            }
        }
        root.findViewById<ImageView>(R.id.nox_mic)?.let { mic ->
            // свои иконки микрофона: отдельно для тёмной и светлой темы
            mic.imageTintList = null
            mic.setImageResource(if (dark) R.drawable.nox_mic_dark else R.drawable.nox_mic_light)
            mic.setOnClickListener { v ->
                val ime = NoxIos.ime(v.context) ?: return@setOnClickListener
                // своя диктовка прямо в поле, как на iPhone. Если на телефоне нет службы распознавания
                // речи — как раньше, переключаемся на «Голосовой ввод Google», если он включён.
                if (!NoxVoice.isListening && !android.speech.SpeechRecognizer.isRecognitionAvailable(ime)
                    && (try { helium314.keyboard.latin.RichInputMethodManager.getInstance().isShortcutImeReady } catch (_: Exception) { false })
                ) sendCode(v, KeyCode.VOICE_INPUT)
                else {
                    try {
                        helium314.keyboard.latin.AudioAndHapticFeedbackManager.getInstance()
                            .performHapticAndAudioFeedback(KeyCode.VOICE_INPUT, v, helium314.keyboard.event.HapticEvent.KEY_PRESS)
                    } catch (_: Exception) { }
                    NoxVoice.toggle(ime, mic)
                }
            }
        }
    }

    /**
     * Прозрачное окно клавиатуры (видно приложение за скруглёнными углами и полупрозрачным фоном)
     * и верхняя граница клавиатуры для приложений по фактической рамке.
     */
    @JvmStatic
    fun computeInsets(window: android.view.Window?, outInsets: android.inputmethodservice.InputMethodService.Insets) {
        if (window == null) return
        try {
            window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(0))
            window.setFormat(android.graphics.PixelFormat.TRANSLUCENT)
            val frame = window.decorView.findViewById<View>(R.id.main_keyboard_frame)
            if (frame != null && frame.isShown) {
                val loc = IntArray(2)
                frame.getLocationInWindow(loc)
                outInsets.contentTopInsets = loc[1]
                outInsets.visibleTopInsets = loc[1]
                // зона касаний считается без нижней панели (глобус/микрофон) и начиналась ниже —
                // верхняя полоса (подсказки, вставка из буфера) не нажималась. Тянем её до верха рамки.
                if (outInsets.touchableInsets == android.inputmethodservice.InputMethodService.Insets.TOUCHABLE_INSETS_REGION) {
                    val b = outInsets.touchableRegion.bounds
                    var changed = false
                    if (b.top > loc[1]) { b.top = loc[1]; changed = true }
                    // и до самого низа окна: на части телефонов (навигация тремя кнопками) глобус и
                    // микрофон оказывались ниже расчётной зоны касаний и не нажимались
                    val bottom = window.decorView.height
                    if (bottom > b.bottom) { b.bottom = bottom; changed = true }
                    if (changed) outInsets.touchableRegion.set(b)
                }
            }
        } catch (_: Exception) { }
    }

    private fun sendCode(v: View, code: Int) {
        val ime = NoxIos.ime(v.context) ?: return
        // звук и отклик — как у обычных клавиш, по настройкам клавиатуры
        try {
            helium314.keyboard.latin.AudioAndHapticFeedbackManager.getInstance()
                .performHapticAndAudioFeedback(code, v, helium314.keyboard.event.HapticEvent.KEY_PRESS)
        } catch (_: Exception) { v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP) }
        ime.onCodeInput(code, -1, -1, false)
    }

    private fun setupBar(root: View, bar: View) {
        // переносим нижние отступы (навигация) с родителей на панель
        var pb = 0
        var w: View? = bar.parent as? View
        while (w != null && w !== root.parent) {
            if (w.paddingBottom > 0) {
                pb += w.paddingBottom
                w.setPadding(w.paddingLeft, w.paddingTop, w.paddingRight, 0)
            }
            w = w.parent as? View
        }
        root.findViewById<View>(R.id.keyboard_view_wrapper)?.let { kw ->
            if (kw.paddingBottom > 0) {
                pb += kw.paddingBottom
                kw.setPadding(kw.paddingLeft, kw.paddingTop, kw.paddingRight, 0)
            }
        }
        if (pb > 0) bar.setPadding(bar.paddingLeft, 0, bar.paddingRight, pb)

        if (bar.tag != null) return
        bar.tag = TAG_DONE
        val kv = root.findViewById<View>(R.id.keyboard_view) ?: return
        root.viewTreeObserver.addOnGlobalLayoutListener {
            // глобус и микрофон видны и на клавишах, и в эмодзи (как на iPhone)
            val emoji = root.findViewById<View>(R.id.emoji_pager)
            val vis = if (kv.isShown || emoji?.isShown == true) View.VISIBLE else View.INVISIBLE
            if (bar.visibility != vis) {
                bar.visibility = vis
                return@addOnGlobalLayoutListener
            }
            // положение считаем по клавиатуре; в эмодзи панель остаётся там же
            if (bar.height == 0 || !kv.isShown) return@addOnGlobalLayoutListener
            val a = IntArray(2); val b = IntArray(2); val r = IntArray(2)
            kv.getLocationInWindow(a); bar.getLocationInWindow(b); root.getLocationInWindow(r)
            val res = root.resources
            val rootBottom = (r[1] + root.height).toFloat()
            val dp = res.displayMetrics.density
            var keysBottom = (a[1] + kv.height).toFloat()
            (kv as? KeyboardView)?.keyboard?.let { kb ->
                var maxY = 0
                for (k in kb.sortedKeys) maxY = max(maxY, k.y + k.height)
                if (maxY > 0) keysBottom = (a[1] + kv.paddingTop + maxY).toFloat()
            }
            val gap = (a[1] + kv.height - keysBottom).toInt().coerceAtLeast(0)
            if (kv.height != keyboardHeight || gap != keyboardBottomGap) {
                keyboardHeight = kv.height
                keyboardBottomGap = gap
            }
            // Считаем по центру самих значков, а не всей панели: в панель входит нижний отступ
            // под системную навигацию (при трёх кнопках он большой, и значки наезжали на нижний ряд).
            val iconsH = (bar.height - bar.paddingTop - bar.paddingBottom).toFloat()
            val maxCenter = rootBottom - bar.paddingBottom - iconsH / 2f // ниже — уже зона навигации
            val target = min(keysBottom + 30 * dp, maxCenter)
                .coerceAtLeast(keysBottom + iconsH / 2f) // и никогда не заходим на клавиши
            val cur = b[1] - bar.translationY + bar.paddingTop + iconsH / 2f
            if (abs(bar.translationY - (target - cur)) > 1) bar.translationY = target - cur
        }
    }
}

/** Светлая кромка вдоль скруглённого верха клавиатуры, к бокам плавно исчезает. */
private class TopRimDrawable(dark: Boolean, private val dp: Float) : android.graphics.drawable.Drawable() {
    private val topColor = if (dark) 0x66FFFFFF else 0xF2FFFFFF.toInt()
    private val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        style = android.graphics.Paint.Style.STROKE
        strokeWidth = 1.2f * dp
    }
    private val path = android.graphics.Path()

    override fun onBoundsChange(bounds: android.graphics.Rect) {
        val r = 28f * dp
        val half = paint.strokeWidth / 2
        path.reset()
        path.addRoundRect(bounds.left + half, bounds.top + half, bounds.right - half, bounds.bottom + r,
            r, r, android.graphics.Path.Direction.CW)
        paint.shader = android.graphics.LinearGradient(0f, bounds.top.toFloat(), 0f, bounds.top + 44 * dp,
            topColor, topColor and 0x00FFFFFF, android.graphics.Shader.TileMode.CLAMP)
    }

    override fun draw(canvas: android.graphics.Canvas) {
        canvas.drawPath(path, paint)
    }
    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) { paint.colorFilter = colorFilter }
    @Deprecated("Deprecated in Java")
    override fun getOpacity() = android.graphics.PixelFormat.TRANSLUCENT
}
