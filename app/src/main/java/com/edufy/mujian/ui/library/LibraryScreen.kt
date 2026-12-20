package com.edufy.mujian.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.edufy.mujian.domain.DayBar
import com.edufy.mujian.ui.components.EmptyState
import com.edufy.mujian.ui.components.Pill
import com.edufy.mujian.ui.components.WatchlistRow
import com.edufy.mujian.ui.components.Watermark
import com.edufy.mujian.ui.theme.Card
import com.edufy.mujian.ui.theme.Gold
import com.edufy.mujian.ui.theme.GoldSoft
import com.edufy.mujian.ui.theme.Ink
import com.edufy.mujian.ui.theme.Line
import com.edufy.mujian.ui.theme.Teal
import com.edufy.mujian.ui.theme.TextMain
import com.edufy.mujian.ui.theme.TextSub
import com.edufy.mujian.util.formatMinutes
import java.time.LocalDate
import java.util.Locale

@Composable
fun LibraryScreen(onOpen: (Int) -> Unit, onExplore: () -> Unit) {
    val vm: LibraryViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val filter by vm.filter.collectAsStateWithLifecycle()
    val filtered = remember(state.items, filter) {
        if (filter == "ALL") state.items else state.items.filter { it.status == filter }
    }

    Box(Modifier.fillMaxSize().background(Ink)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text("我的片库", color = TextMain, fontSize = 26.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.height(4.dp))
                    val avg = if (state.averageRating > 0) String.format(Locale.US, "%.1f", state.averageRating) else "—"
                    Text(
                        text = "收藏 ${state.items.size} 部 · 已看 ${state.totalWatched} 集 · 平均评分 $avg",
                        color = TextSub,
                        fontSize = 12.sp
                    )
                }
            }

            item { SummaryRow(state) }
            item { WeeklyCard(state) }

            if (state.profile.topTags.isNotEmpty()) {
                item { TasteCard(state.profile.topTags) }
            }

            item {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "追剧清单",
                            color = TextMain,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "点击条目查看详情",
                            color = TextSub,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill(
                            text = "全部 ${state.count(null)}",
                            selected = filter == "ALL",
                            onClick = { vm.setFilter("ALL") }
                        )
                        Pill(
                            text = "想看 ${state.count("WISH")}",
                            selected = filter == "WISH",
                            onClick = { vm.setFilter("WISH") }
                        )
                        Pill(
                            text = "在看 ${state.count("DOING")}",
                            selected = filter == "DOING",
                            onClick = { vm.setFilter("DOING") }
                        )
                        Pill(
                            text = "看过 ${state.count("DONE")}",
                            selected = filter == "DONE",
                            onClick = { vm.setFilter("DONE") }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyState(
                        title = if (state.items.isEmpty()) "片库还是空的" else "这个状态下还没有影片",
                        subtitle = if (state.items.isEmpty()) "去首页看看这周在放什么，把想看的收进来；在详情页勾选集数，进度会自动记下。" else "切换上方筛选看看其他状态。",
                        actionLabel = if (state.items.isEmpty()) "去发现" else null,
                        onAction = if (state.items.isEmpty()) onExplore else null
                    )
                }
            } else {
                items(filtered, key = { it.subjectId }) { item ->
                    WatchlistRow(
                        item = item,
                        watchedEpisodes = state.perSubject[item.subjectId] ?: 0,
                        onClick = { onOpen(item.subjectId) }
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
}

@Composable
private fun SummaryRow(state: LibraryState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard(
            label = "收藏",
            value = "${state.items.size} 部",
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "已看",
            value = "${state.totalWatched} 集",
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "预计时长",
            value = formatMinutes(state.estimatedMinutes),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Card,
        modifier = modifier
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
            Text(label, color = TextSub, fontSize = 11.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                color = GoldSoft,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WeeklyCard(state: LibraryState) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Card,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("本周观影", color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "连续打卡 ${state.weekly.streakDays} 天",
                        color = TextSub,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Text(
                    text = "${state.weekly.weekEpisodes} 集 · ${formatMinutes(state.weekly.estimatedMinutes)}",
                    color = GoldSoft,
                    fontSize = 11.sp
                )
            }
            Spacer(Modifier.height(14.dp))
            WeeklyBars(state.weekly.bars)
            if (state.weekly.weekEpisodes == 0) {
                Text(
                    text = "本周还没有观看记录，去详情页勾选一集试试。",
                    color = TextSub,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun WeeklyBars(bars: List<DayBar>) {
    val max = bars.maxOfOrNull { it.count } ?: 0
    val today = remember { LocalDate.now() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEach { bar ->
            val highlight = bar.date == today
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = if (bar.count > 0) bar.count.toString() else " ",
                    color = if (highlight) GoldSoft else TextSub,
                    fontSize = 10.sp
                )
                Spacer(Modifier.height(4.dp))
                val barHeight = if (max == 0) 4.dp else (58.dp * (bar.count.toFloat() / max.toFloat())).coerceAtLeast(4.dp)
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(barHeight)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (highlight) Gold else Teal.copy(alpha = 0.55f))
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "周${bar.label}",
                    color = if (highlight) GoldSoft else TextSub,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun TasteCard(topTags: List<Pair<String, Double>>) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Card,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("口味画像", color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "根据片库标签加权，越靠前越代表你的偏好",
                color = TextSub,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            )
            topTags.forEach { (tag, weight) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#$tag",
                        color = TextMain,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(88.dp)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Line)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(weight.toFloat().coerceIn(0.05f, 1f))
                                .fillMaxHeight()
                                .background(Brush.horizontalGradient(listOf(Gold, Teal)))
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${(weight * 100).toInt()}",
                        color = TextSub,
                        fontSize = 10.sp,
                        modifier = Modifier.width(24.dp)
                    )
                }
            }
        }
    }
}
