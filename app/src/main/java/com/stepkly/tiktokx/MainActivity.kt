package com.stepkly.tiktokx

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF09090D)
private val Glass = Color(0xFF24232B).copy(alpha = 0.58f)
private val Pink = Color(0xFFFF4F9A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 9, 13)
        window.navigationBarColor = android.graphics.Color.rgb(9, 9, 13)
        window.decorView.systemUiVisibility = 0
        setContent { TikTokXHome(onLaunchTikTok = ::launchTikTok) }
    }

    private fun launchTikTok(): Boolean {
        val packages = listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill")
        for (packageName in packages) {
            val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(launchIntent)
                return true
            }
        }
        return false
    }
}

@Composable
private fun TikTokXHome(onLaunchTikTok: () -> Boolean) {
    var showMissing by remember { mutableStateOf(false) }
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "launchButtonScale"
    )

    MaterialTheme {
        Box(Modifier.fillMaxSize().background(Ink)) {
            // Subtle ambient light, not a full-screen gradient.
            Box(
                Modifier.align(Alignment.TopCenter).offset(y = (-110).dp)
                    .size(330.dp).blur(100.dp)
                    .background(Pink.copy(alpha = 0.13f), CircleShape)
            )
            Box(
                Modifier.align(Alignment.BottomEnd).offset(x = 100.dp, y = 90.dp)
                    .size(260.dp).blur(90.dp)
                    .background(Color(0xFF7774A8).copy(alpha = 0.10f), CircleShape)
            )

            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(42.dp).clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF30202B), Color(0xFF17171D))))
                            .then(Modifier),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("X", color = Pink, fontSize = 23.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("TIKTOK X", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.4.sp)
                        Text("LAUNCHER", color = Color.White.copy(alpha = 0.42f), fontSize = 9.sp, letterSpacing = 3.2.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier.clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.055f))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("1.0", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(Modifier.weight(1f))

                Box(
                    Modifier.size(104.dp).clip(RoundedCornerShape(32.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF30242F).copy(alpha = 0.95f), Color(0xFF17171E).copy(alpha = 0.9f))
                            )
                        )
                        .then(Modifier),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.fillMaxSize().padding(1.dp).clip(RoundedCornerShape(31.dp))
                            .background(Color.White.copy(alpha = 0.035f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("♪", color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.Light)
                    }
                }

                Spacer(Modifier.height(30.dp))
                Text(
                    "Твой TikTok.",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-1).sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Запускай и смотри.",
                    color = Color.White.copy(alpha = 0.48f),
                    fontSize = 15.sp
                )

                Spacer(Modifier.height(38.dp))

                Box(
                    modifier = Modifier.fillMaxWidth().height(76.dp).scale(scale)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF3A303B).copy(alpha = 0.88f), Color(0xFF211F28).copy(alpha = 0.94f))
                            )
                        )
                        .clickable {
                            pressed = true
                            if (!onLaunchTikTok()) showMissing = true
                            pressed = false
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.fillMaxSize().padding(1.dp).clip(RoundedCornerShape(23.dp))
                            .background(Color.White.copy(alpha = 0.025f))
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Text("▶", color = Pink, fontSize = 18.sp)
                        Spacer(Modifier.width(13.dp))
                        Text("ЗАПУСТИТЬ TIKTOK", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.15.sp)
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    "Откроется установленное приложение TikTok",
                    color = Color.White.copy(alpha = 0.34f),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.weight(1f))

                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                        .background(Glass)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(7.dp).background(Color(0xFF73D6A0), CircleShape))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Официальный TikTok запускается отдельно",
                            color = Color.White.copy(alpha = 0.62f),
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("TIKTOK X  •  ANDROID", color = Color.White.copy(alpha = 0.22f), fontSize = 9.sp, letterSpacing = 2.sp)
            }
        }
    }

    if (showMissing) {
        AlertDialog(
            onDismissRequest = { showMissing = false },
            title = { Text("TikTok не найден") },
            text = { Text("Установи официальное приложение TikTok, затем вернись сюда и нажми «Запустить».") },
            confirmButton = {
                TextButton(onClick = { showMissing = false }) { Text("Понятно") }
            },
            containerColor = Color(0xFF222129),
            titleContentColor = Color.White,
            textContentColor = Color.White.copy(alpha = 0.72f)
        )
    }
}
