package com.edufy.mujian.ui.profile

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.edufy.mujian.R
import com.edufy.mujian.companion.widget.MujianWidgetProvider
import com.edufy.mujian.ui.components.Pill
import com.edufy.mujian.ui.components.Watermark
import com.edufy.mujian.ui.theme.Card
import com.edufy.mujian.ui.theme.Gold
import com.edufy.mujian.ui.theme.GoldSoft
import com.edufy.mujian.ui.theme.Ink
import com.edufy.mujian.ui.theme.Teal
import com.edufy.mujian.ui.theme.TextMain
import com.edufy.mujian.ui.theme.TextSub
import com.edufy.mujian.util.STUDENT_ID
import com.edufy.mujian.util.STUDENT_NAME
import java.io.File
import java.util.Locale

@Composable
fun ProfileScreen() {
    val context = LocalContext.current
    val vm: ProfileViewModel = viewModel()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()

    var granted by remember { mutableStateOf(hasNotificationPermission(context)) }
    var deniedOnce by rememberSaveable { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { ok ->
        granted = ok
        deniedOnce = !ok
        Toast.makeText(
            context,
            if (ok) "系统通知已开启" else "未授权：已降级为应用内提醒",
            Toast.LENGTH_SHORT
        ).show()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                granted = hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("我的", color = TextMain, fontSize = 26.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(4.dp))
                Text("个人设置、提醒与数据备份都在这里", color = TextSub, fontSize = 12.sp)
            }
        }

        item {
            Surface(shape = RoundedCornerShape(20.dp), color = Card, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Gold, Color(0xFFB37F2B)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("幕", color = Color(0xFF1D1504), fontSize = 24.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(STUDENT_NAME, color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "物联网工程241 · $STUDENT_ID",
                            color = TextSub,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                        Text(
                            text = "课程设计 · Android 移动终端应用开发技术",
                            color = TextSub.copy(alpha = 0.8f),
                            fontSize = 10.sp,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(20.dp), color = Card, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatColumn("收藏", "${stats.collected} 部", Modifier.weight(1f))
                    StatColumn("在看", "${stats.watching} 部", Modifier.weight(1f))
                    StatColumn("已看", "${stats.watchedEpisodes} 集", Modifier.weight(1f))
                    StatColumn(
                        "平均分",
                        if (stats.avgRating > 0) String.format(Locale.US, "%.1f", stats.avgRating) else "—",
                        Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            ProfileCard("每日追剧提醒") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "每天 ${settings.hour}:${settings.minute.toString().padStart(2, '0')} 回顾在追剧集",
                            color = TextMain,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (settings.reminderEnabled) "由 WorkManager 周期任务触发，应用被杀掉也会提醒" else "已关闭，周期任务已取消",
                            color = TextSub,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Switch(
                        checked = settings.reminderEnabled,
                        onCheckedChange = vm::setReminderEnabled
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(18, 20, 21, 22).forEach { hour ->
                        Pill(
                            text = if (hour == 21) "21:00（默认）" else "$hour:00",
                            selected = settings.hour == hour,
                            onClick = { vm.setReminderHour(hour) }
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (granted) Teal else Gold)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (granted) "系统通知已开启，提醒会出现在通知栏" else "通知未授权：已降级为应用内提醒（首页顶部）",
                        color = if (granted) Teal else GoldSoft,
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (!granted) {
                        TextButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                        ) {
                            Text("开启通知", color = Gold, fontSize = 12.sp)
                        }
                    }
                }
                if (deniedOnce && !granted) {
                    TextButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                )
                            }
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("已拒绝？去系统设置里重新打开", color = TextSub, fontSize = 11.sp)
                    }
                }
                Text(
                    text = "通知只是增强项：即使未授权，首页的应用内提醒、片库与所有追剧功能都照常可用。",
                    color = TextSub.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        item {
            ProfileCard("桌面小组件 · 伴生模块") {
                Text(
                    text = "把追剧看板固定到主屏：在看数量、本周已看、连续打卡与当前在追进度一目了然。点卡片一键进入片库，点“刷新”立即同步主 App 数据。",
                    color = TextSub,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(10.dp))
                Image(
                    painter = painterResource(id = R.drawable.widget_preview),
                    contentDescription = "幕间追剧看板小组件预览",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 90.dp, max = 132.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { requestPinWidget(context) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = Color(0xFF1D1504)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("添加到桌面", fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "若桌面不支持直接添加：长按桌面 → 小组件 → 幕间 · 追剧看板",
                        color = TextSub,
                        fontSize = 10.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            ProfileCard("数据与备份") {
                Text(
                    text = "所有追剧数据保存在本机 Room 数据库，不登录、不上传服务器。导出 JSON 后可通过任意应用保存或发送。",
                    color = TextSub,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        vm.export { result ->
                            result.onSuccess { file ->
                                runCatching {
                                    shareBackup(context, file)
                                    Toast.makeText(context, "已生成 ${file.name}，打开分享面板", Toast.LENGTH_SHORT).show()
                                }.onFailure {
                                    Toast.makeText(context, "导出成功但打开分享失败：${it.message}", Toast.LENGTH_SHORT).show()
                                }
                            }.onFailure {
                                Toast.makeText(context, "导出失败：${it.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = Color(0xFF1D1504)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("导出追剧数据（JSON）", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "备份包含：追剧清单、集数进度、观看事件、放映厅续播位置。",
                    color = TextSub.copy(alpha = 0.8f),
                    fontSize = 11.sp
                )
            }
        }

        item {
            ProfileCard("关于幕间") {
                AboutRow("版本", "1.1.0（2026-12-20）")
                AboutRow("数据来源", "Bangumi 番组计划开放 API（api.bgm.tv）")
                AboutRow("技术栈", "Kotlin · Jetpack Compose · Room · Retrofit · WorkManager · Media3")
                AboutRow("课程", "Android 移动终端应用开发技术 · 课程设计")
                Text(
                    text = "图片与影视资料版权归原作者所有，本应用仅用于课程学习与演示。",
                    color = TextSub.copy(alpha = 0.75f),
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        item {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Watermark()
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = GoldSoft, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(3.dp))
        Text(label, color = TextSub, fontSize = 11.sp)
    }
}

@Composable
private fun ProfileCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Card,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            color = TextSub,
            fontSize = 12.sp,
            modifier = Modifier.width(64.dp)
        )
        Text(
            text = value,
            color = TextMain,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

private fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

/** 请求把“幕间 · 追剧看板”小组件固定到桌面；桌面不支持时给出长按添加的指引。 */
private fun requestPinWidget(context: Context) {
    val manager = AppWidgetManager.getInstance(context)
    if (manager.isRequestPinAppWidgetSupported) {
        val provider = ComponentName(context, MujianWidgetProvider::class.java)
        val requested = runCatching {
            manager.requestPinAppWidget(provider, null, null)
        }.getOrDefault(false)
        Toast.makeText(
            context,
            if (requested) "已请求添加到桌面，请按系统提示确认"
            else "请长按桌面 → 小组件 → 幕间 · 追剧看板",
            Toast.LENGTH_LONG
        ).show()
    } else {
        Toast.makeText(
            context,
            "当前桌面不支持直接添加，请长按桌面 → 小组件 → 幕间 · 追剧看板",
            Toast.LENGTH_LONG
        ).show()
    }
}

private fun shareBackup(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/json"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "幕间追剧数据备份")
        clipData = android.content.ClipData.newUri(context.contentResolver, "幕间追剧数据备份", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "分享追剧数据"))
}
