package com.edufy.mujian.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.edufy.mujian.MujianApplication
import com.edufy.mujian.domain.OpenFilms
import com.edufy.mujian.ui.components.Watermark
import kotlinx.coroutines.delay

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun FilmPlayerScreen(filmId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as MujianApplication
    val film = remember(filmId) { OpenFilms.byId(filmId) }
    val vm: FilmPlayerViewModel = viewModel(
        key = "film-$filmId",
        factory = FilmPlayerViewModel.factory(app, filmId)
    )
    val playback by vm.playback.collectAsStateWithLifecycle()
    var error by remember { mutableStateOf<String?>(null) }
    var restored by remember { mutableStateOf(false) }
    val player = remember { ExoPlayer.Builder(context).build() }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlayerError(e: PlaybackException) {
                error = "播放失败：${e.errorCodeName}"
            }
        }
        player.addListener(listener)
        if (film != null) {
            player.setMediaItem(MediaItem.fromUri("asset:///${film.assetName}"))
            player.prepare()
            player.playWhenReady = true
        }
        onDispose {
            runCatching {
                val duration = player.duration
                vm.saveProgress(
                    positionMs = player.currentPosition.coerceAtLeast(0),
                    durationMs = if (duration == C.TIME_UNSET || duration < 0) 0 else duration
                )
            }
            player.removeListener(listener)
            player.release()
        }
    }

    // 第一次拿到数据库中的续播位置时，跳到上次停下的位置（太靠前或太靠后不跳）
    LaunchedEffect(playback) {
        if (!restored) {
            val saved = playback
            if (saved != null) {
                val canResume = saved.positionMs > 5_000 &&
                    (saved.durationMs <= 0 || saved.positionMs < saved.durationMs - 3_000)
                if (canResume) player.seekTo(saved.positionMs)
                restored = true
            }
        }
    }

    LaunchedEffect(player) {
        while (true) {
            delay(2_000)
            runCatching {
                val duration = player.duration
                vm.saveProgress(
                    positionMs = player.currentPosition.coerceAtLeast(0),
                    durationMs = if (duration == C.TIME_UNSET || duration < 0) 0 else duration
                )
            }
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (film == null) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回", tint = Color.White)
                    }
                    Text("放映厅", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "未找到这部内置短片。",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(20.dp)
                )
            }
        } else {
            // 全屏播放器：ExoPlayer 的 PlayerView 负责画面、进度条与播放控制
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = true
                        keepScreenOn = true
                    }
                },
                update = { view -> view.player = player },
                modifier = Modifier.fillMaxSize()
            )

            // 顶部返回栏（压在播放器上方）
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xCC000000), Color(0x66000000), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "返回", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = film.title,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${film.originalTitle} · ${film.durationLabel} · 内置演示短片",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 10.sp,
                        letterSpacing = 1.sp
                    )
                }
            }

            if (error != null) {
                Text(
                    text = error ?: "",
                    color = Color(0xFFFF9A9A),
                    fontSize = 13.sp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .background(Color(0xAA000000))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }

        }

        Watermark(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
        )
    }
}
