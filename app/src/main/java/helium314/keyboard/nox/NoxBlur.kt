package helium314.keyboard.nox

import android.graphics.ColorFilter
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.DrawableWrapper
import android.graphics.drawable.LayerDrawable
import android.os.Build
import android.view.View
import android.view.WindowManager
import androidx.annotation.RequiresApi
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.Log
import helium314.keyboard.latin.utils.prefs
import org.lsposed.hiddenapibypass.HiddenApiBypass

/**
 * Размытие того, что за клавиатурой (Android 12+), как в шторке уведомлений:
 * системный BackgroundBlurDrawable размывает только область самой клавиатуры, а не всё окно.
 * Поверх него лежит обычный полупрозрачный цвет фона (ползунок прозрачности).
 */
object NoxBlur {
    private const val TAG = "NoxBlur"
    private const val LAYER_ID = 0x4E0B
    private var failed = false

    fun attach(frame: View) {
        if (Build.VERSION.SDK_INT < 31) return
        val bg = frame.background
        val ours = bg is LayerDrawable && bg.numberOfLayers == 2 && bg.getId(0) == LAYER_ID
        val on = frame.context.prefs().getBoolean(Settings.PREF_NOX_BLUR, Defaults.PREF_NOX_BLUR)
        if (!on) {
            if (ours) frame.background = (bg as LayerDrawable).getDrawable(1)
            return
        }
        if (ours || bg !is ColorDrawable || failed) return // уже стоит, или фоновая картинка
        val blur = create(frame) ?: return
        val layers = LayerDrawable(arrayOf(NoFilter(blur), bg))
        layers.setId(0, LAYER_ID)
        frame.background = layers
    }

    @RequiresApi(31)
    private fun create(frame: View): Drawable? {
        try {
            val wm = frame.context.getSystemService(WindowManager::class.java)
            if (wm != null && !wm.isCrossWindowBlurEnabled) { // выключено системой (энергосбережение, прошивка)
                report(frame, "система запретила размытие окон (энергосбережение или ограничение прошивки)")
                return null
            }
            HiddenApiBypass.addHiddenApiExemptions("Landroid/view/ViewRootImpl;",
                "Landroid/view/View;", "Lcom/android/internal/graphics/drawable/BackgroundBlurDrawable;")
            val vri = View::class.java.getDeclaredMethod("getViewRootImpl").invoke(frame) ?: return null
            Log.i(TAG, "creating blur drawable")
            val d = vri.javaClass.getDeclaredMethod("createBackgroundBlurDrawable").invoke(vri) as Drawable
            val dp = frame.resources.displayMetrics.density
            d.javaClass.getMethod("setBlurRadius", Int::class.javaPrimitiveType).invoke(d, (30 * dp).toInt())
            val r = 28f * dp
            val f = Float::class.javaPrimitiveType
            d.javaClass.getMethod("setCornerRadius", f, f, f, f).invoke(d, r, r, 0f, 0f)
            return d
        } catch (e: Throwable) {
            failed = true
            Log.w(TAG, "blur not available: $e")
            val c = (e as? java.lang.reflect.InvocationTargetException)?.targetException ?: e
            report(frame, "прошивка не дала доступ (${c.javaClass.simpleName}: ${c.message})")
            return null
        }
    }

    private var reported: String? = null
    /** один раз показываем, почему размытие не включилось */
    private fun report(frame: View, why: String) {
        if (reported == why) return
        reported = why
        android.widget.Toast.makeText(frame.context.applicationContext, "Размытие не работает: $why",
            android.widget.Toast.LENGTH_LONG).show()
    }

    /** цветовой фильтр темы применяется к слою цвета, а размытию его не передаём (оно его не поддерживает) */
    private class NoFilter(d: Drawable) : DrawableWrapper(d) {
        override fun setColorFilter(colorFilter: ColorFilter?) {}
        override fun setTintList(tint: android.content.res.ColorStateList?) {}
    }
}
