package com.ultron.assistant.tools.alarm

import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.ultron.assistant.ui.theme.DarkHairline
import com.ultron.assistant.ui.theme.MidGray
import com.ultron.assistant.ui.theme.PureBlack
import com.ultron.assistant.ui.theme.PureWhite
import com.ultron.assistant.ui.theme.UltronTheme
import kotlin.random.Random

// Full-screen monochrome puzzle wake-up alarm (Feature #46).
class AlarmRingActivity : ComponentActivity() {
    private var ringtone: Ringtone? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val label = intent.getStringExtra("label") ?: "wake up boss"
        val a = Random.nextInt(12, 39)
        val b = Random.nextInt(7, 29)
        val expected = a + b

        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        ringtone = RingtoneManager.getRingtone(this, alarmUri)?.also { it.play() }

        setContent {
            UltronTheme(darkTheme = true) {
                var answer by remember { mutableStateOf("") }
                var error by remember { mutableStateOf("") }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PureBlack)
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("ultron alarm", style = MaterialTheme.typography.labelMedium, color = MidGray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(label.lowercase(), style = MaterialTheme.typography.displaySmall, color = PureWhite)
                    Spacer(modifier = Modifier.height(32.dp))
                    Text("solve to dismiss: $a + $b", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                    Spacer(modifier = Modifier.height(12.dp))
                    BasicTextField(
                        value = answer,
                        onValueChange = { answer = it.filter { c -> c.isDigit() } },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.displaySmall.copy(color = PureWhite),
                        cursorBrush = SolidColor(PureWhite),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, DarkHairline)
                            .padding(16.dp)
                    )
                    if (error.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(error, style = MaterialTheme.typography.labelSmall, color = MidGray)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "dismiss alarm",
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite,
                        modifier = Modifier
                            .border(1.dp, PureWhite)
                            .clickable {
                                if (answer.toIntOrNull() == expected) {
                                    stopAndFinish()
                                } else {
                                    error = "incorrect answer — try again"
                                }
                            }
                            .padding(horizontal = 24.dp, vertical = 14.dp)
                    )
                }
            }
        }
    }

    private fun stopAndFinish() {
        runCatching { ringtone?.stop() }
        finish()
    }

    override fun onDestroy() {
        runCatching { ringtone?.stop() }
        super.onDestroy()
    }
}
