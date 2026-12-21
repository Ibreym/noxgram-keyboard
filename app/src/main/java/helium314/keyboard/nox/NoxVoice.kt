// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.nox

import android.Manifest
import android.animation.ValueAnimator
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.text.TextUtils
import android.view.Gravity
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import helium314.keyboard.latin.LatinIME
import helium314.keyboard.latin.R
import helium314.keyboard.latin.RichInputMethodManager
import java.lang.ref.WeakReference

/**
 * Встроенная диктовка, как на iPhone: говорим — текст появляется в поле, без переключения на другую клавиатуру.
 *
 * Раньше микрофон только переключал на «Голосовой ввод Google» как на отдельную клавиатуру. На многих
 * телефонах (OPPO, Xiaomi, Samsung…) она не включена в списке клавиатур, и нажатие молча ничего не делало.
 * Теперь используется системная служба распознавания речи (обычно из приложения Google).
 */
object NoxVoice {
    private var recognizer: SpeechRecognizer? = null
    private var mic: WeakReference<ImageView>? = null
    private var ime: WeakReference<LatinIME>? = null
    private var pulse: ValueAnimator? = null
    private var strip: TextView? = null
    private var gotResult = false
    private var micBackground: android.graphics.drawable.Drawable? = null

    @JvmStatic
    val isListening get() = recognizer != null

    /** Нажатие на микрофон: начать или закончить диктовку. */
    @JvmStatic
    fun toggle(latinIme: LatinIME, micView: ImageView) {
        if (recognizer != null) {
            // второе нажатие — закончить и вставить сказанное
            try { recognizer?.stopListening() } catch (_: Exception) { cancel() }
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(latinIme)) {
            toast(latinIme, R.string.nox_voice_unavailable)
            return
        }
        if (Build.VERSION.SDK_INT >= 23 &&
            latinIme.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            NoxMicPermissionActivity.start(latinIme)
            return
        }
        start(latinIme, micView)
    }

    private fun start(latinIme: LatinIME, micView: ImageView) {
        val sr = try { SpeechRecognizer.createSpeechRecognizer(latinIme) } catch (_: Exception) { null }
        if (sr == null) {
            toast(latinIme, R.string.nox_voice_unavailable)
            return
        }
        recognizer = sr
        mic = WeakReference(micView)
        ime = WeakReference(latinIme)
        gotResult = false
        sr.setRecognitionListener(listener)

        val locale = try { RichInputMethodManager.getInstance().currentSubtypeLocale } catch (_: Exception) { null }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, latinIme.packageName)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            if (locale != null && locale.language.isNotEmpty()) {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale.toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, locale.toLanguageTag())
            }
        }
        showListening(latinIme, micView)
        try {
            sr.startListening(intent)
        } catch (e: Exception) {
            cancel()
            toast(latinIme, R.string.nox_voice_unavailable)
        }
    }

    /** Остановить без вставки текста (клавиатура скрыта, сменилось поле и т.п.). */
    @JvmStatic
    fun cancel() {
        val sr = recognizer ?: return
        recognizer = null
        try { sr.cancel() } catch (_: Exception) { }
        try { sr.destroy() } catch (_: Exception) { }
        hideListening()
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) { }
        override fun onBeginningOfSpeech() { }
        override fun onRmsChanged(rmsdB: Float) { }
        override fun onBufferReceived(buffer: ByteArray?) { }
        override fun onEndOfSpeech() { }
        override fun onEvent(eventType: Int, params: Bundle?) { }

        override fun onPartialResults(partialResults: Bundle?) {
            val text = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
            if (!text.isNullOrBlank()) strip?.text = text
        }

        override fun onResults(results: Bundle?) {
            val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
            val latinIme = ime?.get()
            gotResult = true
            cancel()
            if (latinIme != null && !text.isNullOrBlank()) commit(latinIme, text.trim())
        }

        override fun onError(error: Int) {
            val latinIme = ime?.get()
            if (gotResult) return
            cancel()
            if (latinIme == null) return
            when (error) {
                SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> { } // ничего не сказали
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> NoxMicPermissionActivity.start(latinIme)
                SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT, SpeechRecognizer.ERROR_SERVER ->
                    toast(latinIme, R.string.nox_voice_error_network)
                else -> Toast.makeText(latinIme.applicationContext,
                    latinIme.getString(R.string.nox_voice_error, error), Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** Вставка как на iPhone: пробел перед текстом, если нужен, и заглавная в начале предложения. */
    private fun commit(latinIme: LatinIME, raw: String) {
        val before = try {
            latinIme.currentInputConnection?.getTextBeforeCursor(64, 0)?.toString()
        } catch (_: Exception) { null } ?: ""
        var text = raw
        val trimmed = before.trimEnd()
        val sentenceStart = trimmed.isEmpty() || trimmed.last() in ".!?…\n"
        if (sentenceStart && text.isNotEmpty() && text[0].isLowerCase())
            text = text.replaceFirstChar { it.titlecase() }
        if (before.isNotEmpty() && !before.last().isWhitespace() && text.firstOrNull()?.let { it.isLetterOrDigit() } == true)
            text = " $text"
        latinIme.onTextInput(text)
    }

    private fun showListening(latinIme: LatinIME, micView: ImageView) {
        val dark = NoxIos.isKeyboardDark(latinIme)
        val dp = latinIme.resources.displayMetrics.density
        micBackground = micView.background
        // кружок под значком: синий полупрозрачный, «дышит», пока слушаем
        micView.background = object : android.graphics.drawable.Drawable() {
            private val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = NoxIos.blue(dark) and 0x00FFFFFF or 0x59000000
            }
            override fun draw(canvas: android.graphics.Canvas) {
                val b = bounds
                canvas.drawCircle(b.exactCenterX(), b.exactCenterY(), minOf(b.width(), b.height()) * 0.5f, paint)
            }
            override fun setAlpha(alpha: Int) { paint.alpha = alpha * 0x59 / 255; invalidateSelf() }
            override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) { paint.colorFilter = colorFilter }
            @Deprecated("Deprecated in Java")
            override fun getOpacity() = android.graphics.PixelFormat.TRANSLUCENT
        }
        micView.isActivated = true
        pulse?.cancel()
        pulse = ValueAnimator.ofFloat(1f, 0.55f).apply {
            duration = 650
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener { micView.background?.alpha = ((it.animatedValue as Float) * 255).toInt() }
            start()
        }
        // в полосе подсказок — что слышим, как на iPhone
        strip = TextView(micView.context).apply {
            text = latinIme.getString(R.string.nox_voice_listening)
            textSize = 16f
            setTextColor(NoxIos.secondaryLabel(dark))
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.START
            setPadding((12 * dp).toInt(), 0, (12 * dp).toInt(), 0)
        }
        latinIme.noxShowVoiceStrip(strip)
    }

    private fun hideListening() {
        pulse?.cancel()
        pulse = null
        mic?.get()?.let {
            it.background = micBackground
            it.isActivated = false
        }
        mic = null
        micBackground = null
        if (strip != null) {
            strip = null
            ime?.get()?.noxHideVoiceStrip()
        }
    }

    private fun toast(latinIme: LatinIME, res: Int) {
        Toast.makeText(latinIme.applicationContext, res, Toast.LENGTH_LONG).show()
    }
}
