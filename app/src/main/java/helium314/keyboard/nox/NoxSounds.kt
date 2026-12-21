// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.nox

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode
import helium314.keyboard.latin.R
import helium314.keyboard.latin.common.Constants
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.prefs

/**
 * Разные звуки нажатия, как на iPhone: буквы, удаление, ввод, пробел и служебные клавиши.
 * Сэмплы — res/raw/nox_click_*.ogg (без тишины в начале, чтобы звук шёл сразу).
 *
 * Почему звук бывал «не с первого раза»:
 *  - сэмплы грузятся асинхронно, и нажатие до конца загрузки было беззвучным;
 *  - на многих телефонах (особенно MediaTek) звуковой тракт засыпает через пару секунд тишины,
 *    и первый короткий щелчок после паузы съедается, пока он просыпается.
 * Поэтому: пока клавиатура открыта, держим тракт «тёплым» беззвучным сэмплом,
 * а пока наши звуки не загрузились — играем системный звук.
 */
object NoxSounds {
    const val PREF = "nox_ios_sounds"
    const val DEFAULT = true

    private var pool: SoundPool? = null
    private var key = 0
    private var delete = 0
    private var enter = 0
    private var space = 0
    private var silence = 0
    private val loaded = HashSet<Int>()
    private var keepAliveStream = 0
    private var wantKeepAlive = false

    @JvmStatic
    fun isEnabled(): Boolean = try {
        Settings.getCurrentContext().prefs().getBoolean(PREF, DEFAULT)
    } catch (e: Exception) {
        DEFAULT
    }

    @Synchronized
    private fun ensureLoaded(context: Context): SoundPool {
        pool?.let { return it }
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        // быстрый набор: щелчки накладываются, плюс один поток под «прогрев»
        val p = SoundPool.Builder().setMaxStreams(8).setAudioAttributes(attrs).build()
        p.setOnLoadCompleteListener { sp, id, status ->
            if (status != 0) return@setOnLoadCompleteListener
            synchronized(this) {
                loaded.add(id)
                if (id == silence && wantKeepAlive && keepAliveStream == 0) startKeepAlive(sp)
            }
        }
        val app = context.applicationContext
        key = p.load(app, R.raw.nox_click_standard, 1)
        delete = p.load(app, R.raw.nox_click_delete, 1)
        enter = p.load(app, R.raw.nox_click_return, 1)
        space = p.load(app, R.raw.nox_click_space, 1)
        silence = p.load(app, R.raw.nox_silence, 0)
        pool = p
        return p
    }

    /** Предзагрузка, чтобы первое нажатие не было беззвучным. */
    @JvmStatic
    fun preload(context: Context) {
        if (isEnabled()) ensureLoaded(context)
    }

    private fun startKeepAlive(p: SoundPool) {
        // беззвучный сэмпл по кругу: тракт не засыпает, и первый щелчок звучит сразу
        keepAliveStream = p.play(silence, 0.01f, 0.01f, 2, -1, 1f) // приоритет выше щелчков — не вытесняется
    }

    /** Клавиатура открыта и звук включён — держим звуковой тракт готовым. */
    @JvmStatic
    @Synchronized
    fun onKeyboardShown(context: Context, soundOn: Boolean) {
        if (!soundOn || !isEnabled()) {
            onKeyboardHidden()
            return
        }
        val p = ensureLoaded(context)
        wantKeepAlive = true
        if (keepAliveStream == 0 && silence in loaded) startKeepAlive(p)
    }

    @JvmStatic
    @Synchronized
    fun onKeyboardHidden() {
        wantKeepAlive = false
        if (keepAliveStream != 0) {
            pool?.stop(keepAliveStream)
            keepAliveStream = 0
        }
    }

    /** @return true, если звук сыгран (и системный звук не нужен) */
    @JvmStatic
    fun play(context: Context, code: Int, volume: Float): Boolean {
        if (!isEnabled()) return false
        val p = ensureLoaded(context)
        val id = when {
            code == KeyCode.DELETE -> delete
            code == Constants.CODE_ENTER -> enter
            code == Constants.CODE_SPACE || code < 0 -> space // пробел и служебные (shift, 123, глобус)
            else -> key
        }
        synchronized(this) {
            if (id !in loaded) return false // ещё грузится — пусть сыграет системный звук
            if (wantKeepAlive && keepAliveStream == 0 && silence in loaded) startKeepAlive(p)
        }
        val v = if (volume < 0) 0.45f else volume.coerceIn(0f, 1f)
        return p.play(id, v, v, 1, 0, 1f) != 0
    }
}
