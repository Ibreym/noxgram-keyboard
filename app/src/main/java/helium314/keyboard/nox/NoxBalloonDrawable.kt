// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.nox

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable
import kotlin.math.max
import kotlin.math.min

/**
 * Увеличенная клавиша при нажатии в форме «капли», как на iPhone: широкая скруглённая шапка
 * сверху плавно переходит в саму клавишу снизу, одним силуэтом.
 *
 * @param keyWidth ширина клавиши (низ капли)
 * @param keyHeight высота клавиши (низ капли)
 * @param keyCenterX центр клавиши по X внутри вида (смещается у краёв клавиатуры)
 */
class NoxBalloonDrawable(
    private val fillColor: Int,
    private val shadowColor: Int,
    private val keyWidth: Float,
    private val keyHeight: Float,
    private val keyCenterX: Float,
    private val dp: Float,
) : Drawable() {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor; style = Paint.Style.FILL }
    private val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = shadowColor; style = Paint.Style.FILL }
    private val path = Path()

    override fun onBoundsChange(bounds: android.graphics.Rect) {
        super.onBoundsChange(bounds)
        buildPath()
    }

    private fun buildPath() {
        val b = bounds
        val w = b.width().toFloat()
        val h = b.height().toFloat()
        if (w <= 0 || h <= 0) return
        val r = 9 * dp // радиус шапки
        val kr = 6 * dp // радиус низа (клавиши)
        val inset = 1 * dp // место под тень
        val topBottom = h - keyHeight - 2 * dp // где кончается шапка
        val neck = min(12 * dp, max(0f, topBottom * 0.35f)) // высота плавного перехода
        val kl = max(inset, keyCenterX - keyWidth / 2f)
        val kRight = min(w - inset, keyCenterX + keyWidth / 2f)
        val top = RectF(inset, inset, w - inset, topBottom)
        val bottomY = h - inset

        path.reset()
        // верхний край шапки
        path.moveTo(top.left + r, top.top)
        path.lineTo(top.right - r, top.top)
        path.quadTo(top.right, top.top, top.right, top.top + r)
        // правая сторона шапки вниз
        path.lineTo(top.right, top.bottom - neck)
        // плавно внутрь к правому краю клавиши
        path.cubicTo(top.right, top.bottom, kRight, top.bottom - neck * 0.2f, kRight, top.bottom + neck)
        // правая сторона клавиши
        path.lineTo(kRight, bottomY - kr)
        path.quadTo(kRight, bottomY, kRight - kr, bottomY)
        path.lineTo(kl + kr, bottomY)
        path.quadTo(kl, bottomY, kl, bottomY - kr)
        // левая сторона клавиши вверх
        path.lineTo(kl, top.bottom + neck)
        path.cubicTo(kl, top.bottom - neck * 0.2f, top.left, top.bottom, top.left, top.bottom - neck)
        path.lineTo(top.left, top.top + r)
        path.quadTo(top.left, top.top, top.left + r, top.top)
        path.close()
    }

    override fun draw(canvas: Canvas) {
        if (path.isEmpty) buildPath()
        canvas.save()
        canvas.translate(bounds.left.toFloat(), bounds.top + 1 * dp)
        canvas.drawPath(path, shadow)
        canvas.restore()
        canvas.save()
        canvas.translate(bounds.left.toFloat(), bounds.top.toFloat())
        canvas.drawPath(path, fill)
        canvas.restore()
    }

    override fun setAlpha(alpha: Int) {
        fill.alpha = alpha
        shadow.alpha = alpha * android.graphics.Color.alpha(shadowColor) / 255
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        // цвета задаются явно
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    companion object {
        /** Применить каплю к виду превью клавиши; возвращает итоговые ширину и высоту вида. */
        @JvmStatic
        fun previewSize(keyWidth: Int, keyHeight: Int, dp: Float): IntArray {
            val w = max(keyWidth * 1.55f, keyWidth + 22 * dp)
            val h = keyHeight * 2.2f + 4 * dp
            return intArrayOf(w.toInt(), h.toInt())
        }
    }
}
