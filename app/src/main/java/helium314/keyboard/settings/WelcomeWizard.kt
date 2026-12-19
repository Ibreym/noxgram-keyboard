// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings
import androidx.compose.ui.draw.clip

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.core.content.ContextCompat
import helium314.keyboard.latin.R
import helium314.keyboard.latin.utils.JniUtils
import helium314.keyboard.latin.utils.Theme
import helium314.keyboard.latin.utils.UncachedInputMethodManagerUtils
import helium314.keyboard.latin.utils.previewDark
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun WelcomeWizard(
    close: () -> Unit,
    finish: () -> Unit
) {
    val ctx = LocalContext.current
    val imm = ctx.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    fun determineStep(): Int = when {
        !UncachedInputMethodManagerUtils.isThisImeEnabled(ctx, imm) -> 0
        !UncachedInputMethodManagerUtils.isThisImeCurrent(ctx, imm) -> 2
        else -> 3
    }
    var step by rememberSaveable { mutableIntStateOf(determineStep()) }
    val scope = rememberCoroutineScope { Dispatchers.IO }
    LaunchedEffect(step) {
        if (step == 2)
            scope.launch {
                while (step == 2 && !UncachedInputMethodManagerUtils.isThisImeCurrent(ctx, imm)) {
                    delay(50)
                }
                step = 3
            }
    }
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val c = WizardColors(dark)
    val appName = stringResource(ctx.applicationInfo.labelRes)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        step = determineStep()
    }

    Box(
        Modifier.fillMaxSize().background(
            androidx.compose.ui.graphics.Brush.verticalGradient(listOf(c.bgTop, c.bgBottom))
        )
    ) {
        Column(
            Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painterResource(R.drawable.ifrosty_logo), null,
                Modifier.size(if (step == 0) 104.dp else 72.dp).clip(RoundedCornerShape(24.dp))
            )
            Spacer(Modifier.height(20.dp))
            Text(
                if (step == 0) stringResource(R.string.setup_welcome_title, appName)
                else stringResource(R.string.setup_steps_title, appName),
                fontSize = if (step == 0) 32.sp else 26.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = if (step == 0) 38.sp else 32.sp,
                textAlign = TextAlign.Center,
                color = c.text
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.nox_welcome_subtitle),
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                color = c.textDim
            )
            Spacer(Modifier.height(28.dp))

            if (step == 0) {
                Image(
                    painterResource(R.drawable.ifrosty_preview), null,
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)),
                    contentScale = androidx.compose.ui.layout.ContentScale.FillWidth
                )
                Spacer(Modifier.height(32.dp))
                PrimaryButton(stringResource(R.string.setup_start_action)) { step = 1 }
            } else {
                StepDots(step, c)
                Spacer(Modifier.height(16.dp))
                when (step) {
                    1 -> {
                        StepCard(1, stringResource(R.string.setup_step1_title, appName),
                            stringResource(R.string.setup_step1_instruction, appName), c)
                        Spacer(Modifier.height(20.dp))
                        PrimaryButton(stringResource(R.string.setup_step1_action)) {
                            val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
                            intent.addCategory(Intent.CATEGORY_DEFAULT)
                            launcher.launch(intent)
                        }
                    }
                    2 -> {
                        StepCard(2, stringResource(R.string.setup_step2_title, appName),
                            stringResource(R.string.setup_step2_instruction, appName), c)
                        Spacer(Modifier.height(20.dp))
                        PrimaryButton(stringResource(R.string.setup_step2_action)) { imm.showInputMethodPicker() }
                        SecondaryButton(stringResource(R.string.setup_step3_action)) { close() }
                    }
                    else -> {
                        StepCard(3, stringResource(R.string.setup_step3_title),
                            stringResource(R.string.setup_step3_instruction, appName), c)
                        Spacer(Modifier.height(20.dp))
                        PrimaryButton(stringResource(R.string.setup_finish_action)) { finish() }
                        SecondaryButton(stringResource(R.string.setup_step3_action)) { close() }
                    }
                }
            }
        }
    }
}

private val IosBlue = Color(0xFF0A84FF)

private class WizardColors(dark: Boolean) {
    val bgTop = if (dark) Color(0xFF0B1220) else Color(0xFFEAF2FF)
    val bgBottom = if (dark) Color(0xFF000000) else Color(0xFFF2F2F7)
    val card = if (dark) Color(0xFF1C1C1E) else Color.White
    val text = if (dark) Color.White else Color.Black
    val textDim = if (dark) Color(0xFF98989F) else Color(0xFF6C6C70)
    val dotOff = if (dark) Color(0xFF3A3A3C) else Color(0xFFD1D1D6)
}

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(14.dp))
            .background(IosBlue).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SecondaryButton(text: String, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().padding(top = 8.dp).height(48.dp).clip(RoundedCornerShape(14.dp)).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = IosBlue, fontSize = 17.sp)
    }
}

@Composable
private fun StepDots(step: Int, c: WizardColors) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (i in 1..3) {
            Box(
                Modifier.height(6.dp).width(if (i == step) 24.dp else 6.dp).clip(RoundedCornerShape(3.dp))
                    .background(if (i <= step) IosBlue else c.dotOff)
            )
        }
    }
}

@Composable
private fun StepCard(number: Int, title: String, text: String, c: WizardColors) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.card).padding(18.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(Modifier.size(32.dp).clip(CircleShape).background(IosBlue), contentAlignment = Alignment.Center) {
            Text(if (number == 3) "✓" else "$number", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = c.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(text, color = c.textDim, fontSize = 15.sp, lineHeight = 20.sp)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    Theme(previewDark) {
        Surface {
            WelcomeWizard({}) {  }
        }
    }
}

@Preview(
    // content cut off on real device, but not here... great?
    device = "spec:orientation=landscape,width=400dp,height=780dp"
)
@Composable
private fun WidePreview() {
    Theme(previewDark) {
        Surface {
            WelcomeWizard({}) {  }
        }
    }
}
