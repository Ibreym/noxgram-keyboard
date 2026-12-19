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
 * Три разных звука нажатия, как на iPhone: буквы, удаление, служебные клавиши.
 * Сэмплы синтезированы для Noxgram (res/raw/nox_click_*.wav).
 */
object NoxSounds {
    const val PREF = "nox_ios_sounds"
    const val DEFAULT = true

    private var pool: SoundPool? = null
    private var key = 0
    private var delete = 0
    private var modifier = 0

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
        val p = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(attrs).build()
        val app = context.applicationContext
        key = p.load(app, R.raw.nox_click_key, 1)
        delete = p.load(app, R.raw.nox_click_delete, 1)
        modifier = p.load(app, R.raw.nox_click_modifier, 1)
        pool = p
        return p
    }

    /** Предзагрузка, чтобы первое нажатие не было беззвучным. */
    @JvmStatic
    fun preload(context: Context) {
        if (isEnabled()) ensureLoaded(context)
    }

    /** @return true, если звук сыгран (и системный звук не нужен) */
    @JvmStatic
    fun play(context: Context, code: Int, volume: Float): Boolean {
        if (!isEnabled()) return false
        val p = ensureLoaded(context)
        val id = when {
            code == KeyCode.DELETE -> delete
            code == Constants.CODE_SPACE || code == Constants.CODE_ENTER || code < 0 -> modifier
            else -> key
        }
        val v = if (volume < 0) 0.45f else volume.coerceIn(0f, 1f)
        p.play(id, v, v, 1, 0, 1f)
        return true
    }
}
