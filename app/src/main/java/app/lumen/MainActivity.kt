package app.lumen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Calendar

/** Lumen is just its lock screen clock now: this shows the same words, and how to add the widget. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val line by produceState(clockParts(Calendar.getInstance())) {
                while (true) { delay(60_000 - System.currentTimeMillis() % 60_000); value = clockParts(Calendar.getInstance()) }
            }
            Column(Modifier.fillMaxSize().background(Color.Black).systemBarsPadding().padding(28.dp), verticalArrangement = Arrangement.Center) {
                Text("${line.first}  ${line.second}", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Light)
                Spacer(Modifier.height(40.dp))
                Text("Lock screen: long-press it, Edit, Widgets, Lumen Clock.", color = Color(0xFF8C8C8C), fontSize = 13.sp)
            }
        }
    }
}
