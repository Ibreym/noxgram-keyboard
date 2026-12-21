// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.nox

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import helium314.keyboard.latin.R

/**
 * Прозрачный экран, который только спрашивает доступ к микрофону для диктовки
 * (клавиатура сама показать системный запрос не может).
 */
class NoxMicPermissionActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT < 23 || checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            finish()
            return
        }
        if (savedInstanceState == null)
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQUEST)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != REQUEST) return
        if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(applicationContext, R.string.nox_voice_tap_again, Toast.LENGTH_LONG).show()
        } else if (Build.VERSION.SDK_INT >= 23 && !shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)) {
            // запрет «больше не спрашивать» — открываем настройки приложения
            Toast.makeText(applicationContext, R.string.nox_voice_mic_permission, Toast.LENGTH_LONG).show()
            try {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) { }
        } else {
            Toast.makeText(applicationContext, R.string.nox_voice_mic_permission, Toast.LENGTH_LONG).show()
        }
        finish()
    }

    companion object {
        private const val REQUEST = 1

        @JvmStatic
        fun start(context: Context) {
            Toast.makeText(context.applicationContext, R.string.nox_voice_mic_permission, Toast.LENGTH_SHORT).show()
            context.startActivity(Intent(context, NoxMicPermissionActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS))
        }
    }
}
