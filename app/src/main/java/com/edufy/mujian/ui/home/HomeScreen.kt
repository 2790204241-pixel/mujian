package com.edufy.mujian.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.edufy.mujian.data.local.PlaybackEntity
import com.edufy.mujian.data.model.BgmSubject
import com.edufy.mujian.domain.OpenFilm
import com.edufy.mujian.domain.OpenFilms
import com.edufy.mujian.ui.components.EmptyState
import com.edufy.mujian.ui.components.ErrorState
import com.edufy.mujian.ui.components.RatingBadge
import com.edufy.mujian.ui.components.SectionHeader
import com.edufy.mujian.ui.components.SkeletonBlock
import com.edufy.mujian.ui.components.SubjectPosterCard
import com.edufy.mujian.ui.components.SubjectRow
import com.edufy.mujian.ui.components.Watermark
import com.edufy.mujian.ui.theme.Card
import com.edufy.mujian.ui.theme.Card2
import com.edufy.mujian.ui.theme.Gold
import com.edufy.mujian.ui.theme.GoldDeep
import com.edufy.mujian.ui.theme.GoldSoft
import com.edufy.mujian.ui.theme.Ink
import com.edufy.mujian.ui.theme.Line
import com.edufy.mujian.ui.theme.TextMain
import com.edufy.mujian.ui.theme.TextSub
import com.edufy.mujian.util.formatDateTime
import java.time.LocalDate

@Composable
fun HomeScreen(
    onOpen: (Int) -> Unit,
    onSearch: () -> Unit,
    onLibrary: () -> Unit,
    onFilm: (String) -> Unit
) {
    val vm: HomeViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val playbacks by vm.playbacks.collectAsStateWithLifecycle()
    val today = remember { LocalDate.now() }

    Box(Modifier.fillMaxSize().background(Ink)) {
        when {
            state.loading && state.weekdays.isEmpty() -> HomeSkeleton()
            state.error != null && state.hero == null -> {
                Column(Modifier.fillMaxSize()) {
                    HomeHeader(state, today)
                    ErrorState(
                        message = state.error ?: "加载失败",
                        onRetry = vm::load,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 18.dp, bottom = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    item { HomeHeader(state, today) }
                    item { SearchPill(onSearch) }
                    if (state.doingCount > 0) {
                        item { ReminderBanner(state, onLibrary) }
                    }
                    item { WeekdayStrip(state, vm::selectDay) }

                    val hero = state.hero
                    if (hero == null) {
                        item {
                            EmptyState(
                                title = "这一天没有放送",
                                subtitle = "换一天看看，或者去搜索框里找一部想看的。"
                            )
                        }
                    } else {
                        item {
                            HeroCard(
                                subject = hero,
                                owned = hero.id in state.ownedIds,
                                onOpen = { onOpen(hero.id) },
                                onWish = { vm.quickWish(hero) }
                            )
                        }
                        item { DayStripSection(state.dayItems, onOpen) }
                    }

                    if (state.recommendations.isNotEmpty()) {
                        item { RecommendationSection(state, onOpen) }
                    }
                    if (state.weekTop.isNotEmpty()) {
                        item { WeekTopSection(state.weekTop, onOpen) }
                    }
                    item { OpenFilmSection(OpenFilms.all, playbacks, onFilm) }
                    item {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Watermark()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(state: HomeState, today: LocalDate) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "幕间",
                        color = TextMain,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "MUJIAN",
                        color = Gold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        modifier = Modifier.padding(bottom = 7.dp)
                    )
                }
                Text(
                    text = "把想看的故事，留在今晚。",
                    color = TextSub,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${today.monthValue}月${today.dayOfMonth}日",
                    color = TextMain,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = weekLabel(today.dayOfWeek.value),
                    color = GoldSoft,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        if (state.fromCache) {
            Text(
                text = "离线缓存 · ${formatDateTime(state.updatedAt)}",
                color = GoldSoft,
                fontSize = 11.sp,
                modifier = Modifier
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF241C0B))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun SearchPill(onSearch: () -> Unit) {
    Surface(
        onClick = onSearch,
        shape = RoundedCornerShape(16.dp),
        color = Card,
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = TextSub,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "搜索动漫、电影、剧集",
                color = TextSub,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "搜索",
                color = Gold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ReminderBanner(state: HomeState, onLibrary: () -> Unit) {
    Surface(
        onClick = onLibrary,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF211A0B),
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Gold)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "在追 ${state.doingCount} 部 · 本周已看 ${state.report.weekEpisodes} 集",
                    color = GoldSoft,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "应用内提醒：即使通知未授权，待追进度也会出现在这里",
                    color = TextSub,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Text(
                text = "去片库 →",
                color = Gold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun WeekdayStrip(state: HomeState, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        state.weekdays.forEachIndexed { index, label ->
            val selected = index == state.selectedDayIndex
            Surface(
                onClick = { onSelect(index) },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) Gold else Card,
                contentColor = if (selected) Color(0xFF1D1504) else TextSub,
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) Color(0xFF1D1504).copy(alpha = 0.6f)
                                else TextSub.copy(alpha = 0.5f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroCard(
    subject: BgmSubject,
    owned: Boolean,
    onOpen: () -> Unit,
    onWish: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .height(252.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Card2, Card)))
    ) {
        AsyncImage(
            model = subject.poster,
            contentDescription = subject.displayName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0x33000000), Ink.copy(alpha = 0.97f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = subject.kindLabel,
                    color = Color(0xFF1D1504),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(Gold)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Spacer(Modifier.width(8.dp))
                RatingBadge(score = subject.safeScore)
                Spacer(Modifier.weight(1f))
                Text(
                    text = "今日主推",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = subject.displayName,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 27.sp
            )
            if (subject.showOriginal) {
                Text(
                    text = subject.safeName,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onOpen,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = Color(0xFF1D1504)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("查看详情", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
                OutlinedButton(
                    onClick = onWish,
                    enabled = !owned,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = if (owned) "已在片单" else "＋ 想看",
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun DayStripSection(items: List<BgmSubject>, onOpen: (Int) -> Unit) {
    Column {
        SectionHeader(
            title = "当日放送",
            modifier = Modifier.padding(horizontal = 20.dp),
            trailing = {
                Text(text = "${items.size} 部", color = TextSub, fontSize = 12.sp)
            }
        )
        Spacer(Modifier.height(12.dp))
        if (items.isEmpty()) {
            Text(
                text = "这一天暂时没有放送安排。",
                color = TextSub,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    SubjectPosterCard(subject = item, onClick = { onOpen(item.id) })
                }
            }
        }
    }
}

@Composable
private fun RecommendationSection(state: HomeState, onOpen: (Int) -> Unit) {
    Column {
        SectionHeader(
            title = "为你推荐",
            modifier = Modifier.padding(horizontal = 20.dp),
            trailing = {
                Text(
                    text = if (state.profile.topTags.isEmpty()) "高分 · 热度" else "根据你的片单口味",
                    color = GoldSoft,
                    fontSize = 11.sp
                )
            }
        )
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.recommendations, key = { it.id }) { item ->
                SubjectPosterCard(subject = item, onClick = { onOpen(item.id) })
            }
        }
    }
}

@Composable
private fun WeekTopSection(items: List<BgmSubject>, onOpen: (Int) -> Unit) {
    Column {
        SectionHeader(
            title = "本周口碑",
            modifier = Modifier.padding(horizontal = 20.dp),
            trailing = {
                Text(text = "评分 × 热度", color = TextSub, fontSize = 11.sp)
            }
        )
        Spacer(Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Card,
            modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                items.forEachIndexed { index, subject ->
                    SubjectRow(subject = subject, onClick = { onOpen(subject.id) })
                    if (index != items.lastIndex) {
                        HorizontalDivider(color = Line.copy(alpha = 0.55f))
                    }
                }
            }
        }
    }
}

@Composable
private fun OpenFilmSection(
    films: List<OpenFilm>,
    playbacks: List<PlaybackEntity>,
    onFilm: (String) -> Unit
) {
    val gradients = listOf(
        listOf(Color(0xFF3B2A13), Color(0xFFE9B44C)),
        listOf(Color(0xFF231A3E), Color(0xFF7A5CF0)),
        listOf(Color(0xFF0E2B2E), Color(0xFF5EC8BF))
    )
    Column {
        SectionHeader(
            title = "放映厅",
            modifier = Modifier.padding(horizontal = 20.dp),
            trailing = {
                Text(text = "内置短片 · 离线可看", color = TextSub, fontSize = 11.sp)
            }
        )
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(films, key = { _, film -> film.id }) { index, film ->
                val playback = playbacks.firstOrNull { it.filmId == film.id }
                val fraction = playback?.let {
                    if (it.durationMs > 0) (it.positionMs.toFloat() / it.durationMs).coerceIn(0f, 1f) else 0f
                } ?: 0f
                Column(
                    modifier = Modifier
                        .width(180.dp)
                        .clickable { onFilm(film.id) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(gradients[index % gradients.size]))
                    ) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = film.originalTitle,
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 9.sp,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = film.title,
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.35f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "播放",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (fraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(Color.White.copy(alpha = 0.25f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction)
                                        .height(3.dp)
                                        .background(Gold)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = film.title,
                            color = TextMain,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (fraction > 0f) "已看 ${(fraction * 100).toInt()}%" else film.durationLabel,
                            color = TextSub,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = film.originalTitle,
                        color = TextSub,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column {
                SkeletonBlock(Modifier.width(90.dp).height(30.dp))
                Spacer(Modifier.height(8.dp))
                SkeletonBlock(Modifier.width(160.dp).height(12.dp))
            }
            Spacer(Modifier.weight(1f))
            SkeletonBlock(Modifier.width(52.dp).height(28.dp))
        }
        Spacer(Modifier.height(18.dp))
        SkeletonBlock(Modifier.fillMaxWidth().height(48.dp))
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(7) {
                SkeletonBlock(Modifier.weight(1f).height(48.dp))
            }
        }
        Spacer(Modifier.height(18.dp))
        SkeletonBlock(Modifier.fillMaxWidth().height(230.dp))
        Spacer(Modifier.height(18.dp))
        Text(text = "正在为你排片…", color = TextSub, fontSize = 12.sp)
    }
}

private fun weekLabel(dayOfWeek: Int): String =
    listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
        .getOrElse((dayOfWeek - 1).coerceIn(0, 6)) { "周?" }
