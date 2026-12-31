package com.stepkly.tiktokx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

private data class Clip(val url: String, val title: String)
private val clips = listOf(
    Clip("https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4", "Демо-видео 01"),
    Clip("https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4", "Демо-видео 02"),
    Clip("https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4", "Демо-видео 03")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        setContent { FeedScreen() }
    }
}

@Composable
private fun FeedScreen() {
    val context = LocalContext.current
    val pager = rememberPagerState(pageCount = { clips.size })
    var liked by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    val player = remember {
        ExoPlayer.Builder(context).build().apply { repeatMode = Player.REPEAT_MODE_ONE; playWhenReady = true }
    }
    LaunchedEffect(pager.currentPage) {
        liked = false
        saved = false
        player.setMediaItem(MediaItem.fromUri(clips[pager.currentPage].url))
        player.prepare()
        player.play()
    }
    DisposableEffect(Unit) { onDispose { player.release() } }

    MaterialTheme(colorScheme = darkColorScheme()) {
        VerticalPager(state = pager, modifier = Modifier.fillMaxSize(), beyondViewportPageCount = 1) { page ->
            Box(Modifier.fillMaxSize().background(Color(0xFF17131D))) {
                if (page == pager.currentPage) {
                    AndroidView(
                        factory = { PlayerView(it).apply { this.player = player; useController = false; resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM } },
                        update = { it.player = player },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Text("TikTok X  •  DEMO", color = Color.White, fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 20.dp))
                Column(Modifier.align(Alignment.BottomStart).padding(start = 18.dp, end = 84.dp, bottom = 34.dp)) {
                    Text("@tiktokx", color = Color.White, fontSize = 17.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(clips[page].title, color = Color.White)
                    Text("Тестовая лента — свайпай вверх", color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
                }
                Column(Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    IconButton(onClick = { liked = !liked }) {
                        Icon(Icons.Default.Favorite, contentDescription = "Лайк",
                            tint = if (liked) Color(0xFFFF4F91) else Color.White, modifier = Modifier.size(32.dp))
                    }
                    IconButton(onClick = { saved = !saved }) {
                        Icon(Icons.Default.Bookmark, contentDescription = "В избранное",
                            tint = if (saved) Color(0xFFFF4F91) else Color.White, modifier = Modifier.size(30.dp))
                    }
                }
            }
        }
    }
}
