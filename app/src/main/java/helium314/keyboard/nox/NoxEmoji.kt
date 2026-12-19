// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.nox

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode
import helium314.keyboard.latin.R
import java.util.Locale

/**
 * Эмодзи-панель как на iPhone: строка поиска сверху, вкладки категорий снизу на месте пробела,
 * заголовки категорий над сеткой.
 */
class NoxEmoji(private val root: ViewGroup) {
    private var done = false
    private var searchBox: View? = null

    /** вызывать из OnGlobalLayoutListener панели эмодзи */
    fun onLayout(tabStrip: LinearLayout?) {
        searchBox?.let { box ->
            val v = if (root.isShown) View.VISIBLE else View.GONE
            if (box.visibility != v) box.visibility = v
        }
        if (done || tabStrip == null) return
        val top = tabStrip.parent as? ViewGroup ?: return
        val bottom = root.findViewById<View>(R.id.bottom_row_keyboard) ?: return
        if (bottom.width == 0) return
        val bottomParent = bottom.parent as? ViewGroup ?: return
        done = true
        // нижний ряд как на iPhone: «АБВ» и ⌫ без подложек
        (bottom as? helium314.keyboard.keyboard.KeyboardView)?.let { it.mNoxFlat = true; it.invalidate() }

        val ctx = root.context
        val dp = ctx.resources.displayMetrics.density
        val dark = NoxIos.isKeyboardDark(ctx)
        val secondary = NoxIos.secondaryLabel(dark)
        root.findViewById<View>(R.id.emoji_category_page_id_view)?.visibility = View.GONE

        // верх: поиск вместо вкладок
        val idx = top.indexOfChild(tabStrip)
        val topLp = tabStrip.layoutParams
        top.removeView(tabStrip)
        (top as? HorizontalScrollView)?.isFillViewport = true
        val search = TextView(ctx).apply {
            text = NoxIos.text(NoxIos.Text.EMOJI_SEARCH)
            textSize = 16f
            setTextColor(secondary)
            gravity = Gravity.CENTER_VERTICAL
            setPadding((10 * dp).toInt(), 0, (12 * dp).toInt(), 0)
            compoundDrawablePadding = (6 * dp).toInt()
            ctx.getDrawable(R.drawable.nox_search)?.mutate()?.let { d ->
                d.setTint(secondary)
                d.setBounds(0, 0, (18 * dp).toInt(), (18 * dp).toInt())
                setCompoundDrawables(d, null, null, null)
            }
            background = GradientDrawable().apply {
                setColor(if (dark) 0xFF3A3A3C.toInt() else 0xFFFFFFFF.toInt())
                cornerRadius = 10 * dp
            }
            setOnClickListener { v ->
                v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
                NoxIos.ime(v.context)?.onCodeInput(KeyCode.EMOJI_SEARCH, -1, -1, false)
            }
        }
        val box = FrameLayout(ctx).apply {
            setPadding((8 * dp).toInt(), (4 * dp).toInt(), (8 * dp).toInt(), (4 * dp).toInt())
            addView(search, FrameLayout.LayoutParams(-1, -1))
        }
        searchBox = box
        top.addView(box, idx, ViewGroup.LayoutParams(-1, if (topLp != null && topLp.height > 0) topLp.height else -1))

        // низ: категории на месте пробела, между «ABC» и «⌫»
        val bIdx = bottomParent.indexOfChild(bottom)
        val bLp = bottom.layoutParams
        bottomParent.removeView(bottom)
        val side = (bottom.width * 0.16f).toInt()
        // Вкладки лежат поверх нижнего ряда (ABC, пробел, ⌫). Пробел под ними не рисуем, чтобы
        // фон под вкладками был тот же полупрозрачный фон клавиатуры, без второго слоя.
        val frame = object : FrameLayout(ctx) {
            override fun drawChild(canvas: Canvas, child: View, drawingTime: Long): Boolean {
                if (child !== bottom) return super.drawChild(canvas, child, drawingTime)
                canvas.save()
                if (android.os.Build.VERSION.SDK_INT >= 26)
                    canvas.clipOutRect(side, 0, width - side, height)
                else
                    @Suppress("DEPRECATION")
                    canvas.clipRect(side.toFloat(), 0f, (width - side).toFloat(), height.toFloat(), android.graphics.Region.Op.DIFFERENCE)
                val r = super.drawChild(canvas, child, drawingTime)
                canvas.restore()
                return r
            }
        }
        frame.addView(bottom, FrameLayout.LayoutParams(-1, -2))
        val hs = HorizontalScrollView(ctx).apply {
            isHorizontalScrollBarEnabled = false
            addView(tabStrip, FrameLayout.LayoutParams(-2, -1))
        }
        val hLp = FrameLayout.LayoutParams(-1, -1).apply {
            leftMargin = side
            rightMargin = side
        }
        frame.addView(hs, hLp)
        bottomParent.addView(frame, bIdx, bLp)
    }

    companion object {
        private const val HEADER_TAG = "nox_header"

        /** Выбранная категория: серый кружок под значком, цвет значков одинаковый. */
        @JvmStatic
        fun select(old: View?, current: View?) {
            val colors = helium314.keyboard.latin.settings.Settings.getValues().mColors
            (old as? android.widget.ImageView)?.let {
                colors.setColor(it, helium314.keyboard.latin.common.ColorType.EMOJI_CATEGORY)
                it.background = null
            }
            (current as? android.widget.ImageView)?.let {
                colors.setColor(it, helium314.keyboard.latin.common.ColorType.EMOJI_CATEGORY)
                it.background = CircleDrawable(if (NoxIos.isKeyboardDark(it.context)) 0x33FFFFFF else 0x1F000000)
            }
        }

        /** Заголовок категории над первой страницей сетки, прокручивается вместе с ней. */
        @JvmStatic
        fun decorate(rv: RecyclerView, title: String) {
            val dp = rv.resources.displayMetrics.density
            val headerH = (22 * dp).toInt()
            val old = rv.getTag(R.id.nox_emoji_header) as? HeaderDecoration
            if (old != null) {
                old.title = title.uppercase(Locale.getDefault())
                rv.invalidateItemDecorations()
                return
            }
            val deco = HeaderDecoration(title.uppercase(Locale.getDefault()), headerH, dp, NoxIos.secondaryLabel(NoxIos.isKeyboardDark(rv.context)))
            rv.setTag(R.id.nox_emoji_header, deco)
            rv.addItemDecoration(deco)
        }
    }

    private class HeaderDecoration(var title: String, private val headerH: Int, private val dp: Float, color: Int) :
        RecyclerView.ItemDecoration() {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = 11.5f * dp
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.04f
        }

        override fun getItemOffsets(outRect: android.graphics.Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
            if (parent.getChildAdapterPosition(view) == 0) outRect.top = headerH
        }

        override fun onDraw(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
            for (i in 0 until parent.childCount) {
                val child = parent.getChildAt(i)
                if (parent.getChildAdapterPosition(child) != 0) continue
                val baseline = child.top - headerH / 2f + paint.textSize / 2.8f
                c.drawText(title, 12 * dp, baseline, paint)
            }
        }
    }
}

/** Кружок по центру области (подсветка выбранной категории эмодзи). */
private class CircleDrawable(color: Int) : android.graphics.drawable.Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
    override fun draw(canvas: Canvas) {
        val b = bounds
        val r = minOf(b.width(), b.height()) * 0.42f
        canvas.drawCircle(b.exactCenterX(), b.exactCenterY(), r, paint)
    }
    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) { paint.colorFilter = colorFilter }
    @Deprecated("Deprecated in Java")
    override fun getOpacity() = android.graphics.PixelFormat.TRANSLUCENT
}
