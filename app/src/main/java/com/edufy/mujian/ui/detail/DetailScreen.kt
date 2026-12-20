package com.edufy.mujian.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.edufy.mujian.MujianApplication
import com.edufy.mujian.data.local.EpisodeEntity
import com.edufy.mujian.data.local.WatchlistEntity
import com.edufy.mujian.data.model.BgmSubject
import com.edufy.mujian.ui.components.LoadingState
import com.edufy.mujian.ui.components.Poster
import com.edufy.mujian.ui.components.RatingBadge
import com.edufy.mujian.ui.components.Watermark
import com.edufy.mujian.ui.theme.Card
import com.edufy.mujian.ui.theme.Card2
import com.edufy.mujian.ui.theme.Gold
import com.edufy.mujian.ui.theme.GoldSoft
import com.edufy.mujian.ui.theme.Ink
import com.edufy.mujian.ui.theme.Line
import com.edufy.mujian.ui.theme.Teal
import com.edufy.mujian.ui.theme.TextMain
import com.edufy.mujian.ui.theme.TextSub

@Composable
fun DetailScreen(id: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as MujianApplication
    val vm: DetailViewModel = viewModel(
        key = "detail-$id",
        factory = DetailViewModel.factory(app, id)
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val episodes by vm.episodes.collectAsStateWithLifecycle()
    val watch by vm.watch.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize().background(Ink)) {
        when {
            state.loading && state.subject == null -> {
                Column(Modifier.fillMaxSize()) {
                    SimpleTopBar(title = "作品详情", onBack = onBack)
                    LoadingState(label = "正在打开作品…", modifier = Modifier.weight(1f))
                }
            }
            state.subject == null -> {
                Column(Modifier.fillMaxSize()) {
                    SimpleTopBar(title = "作品详情", onBack = onBack)
                    DetailError(
                        message = state.error ?: "加载失败",
                        onRetry = vm::load,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            else -> {
                val subject = state.subject!!
                DetailContent(
                    subject = subject,
                    state = state,
                    episodes = episodes,
                    watch = watch,
                    onBack = onBack,
                    onToggleStatus = { status -> vm.toggleStatus(subject, status) },
                    onRate = { rating -> vm.rate(subject, rating) },
                    onSaveNote = { note -> vm.saveNote(subject.id, note) },
                    onToggleEpisode = { episode -> vm.toggleEpisode(subject, episode) }
                )
            }
        }
        Watermark(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        )
    }
}

@Composable
private fun SimpleTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 20.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "返回", tint = TextMain)
        }
        Text(title, color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DetailError(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color(0xFF33191A)),
            contentAlignment = Alignment.Center
        ) {
            Text("!", color = Color(0xFFFF9A9A), fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        Text("加载失败", color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(message, color = TextSub, fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 20.sp)
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF1D1504))
        ) {
            Text("重新加载", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DetailContent(
    subject: BgmSubject,
    state: DetailState,
    episodes: List<EpisodeEntity>,
    watch: WatchlistEntity?,
    onBack: () -> Unit,
    onToggleStatus: (String) -> Unit,
    onRate: (Int) -> Unit,
    onSaveNote: (String) -> Unit,
    onToggleEpisode: (EpisodeEntity) -> Unit
) {
    var summaryExpanded by remember { mutableStateOf(false) }
    var noteDraft by remember(watch?.subjectId, watch?.note) { mutableStateOf(watch?.note ?: "") }
    val watchedCount = episodes.count { it.watched }
    val total = subject.episodeTotal.takeIf { it > 0 } ?: episodes.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 44.dp)
    ) {
        item {
            BackdropHeader(subject, state.subjectFromCache, onBack)
        }
        item {
            ActionCard(
                subject = subject,
                watch = watch,
                onToggleStatus = onToggleStatus,
                onRate = onRate
            )
        }
        if (watch != null) {
            item {
                NoteCard(
                    watch = watch,
                    noteDraft = noteDraft,
                    onNoteChange = { noteDraft = it },
                    onSave = { onSaveNote(noteDraft) }
                )
            }
        }
        item {
            SynopsisCard(
                subject = subject,
                expanded = summaryExpanded,
                onToggleExpand = { summaryExpanded = !summaryExpanded }
            )
        }
        item {
            EpisodesHeader(episodes.size, watchedCount, total)
        }
        if (episodes.isEmpty()) {
            item {
                Text(
                    text = "暂无剧集信息：可能是剧场版、单集作品，或当前处于离线状态。",
                    color = TextSub,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
        } else {
            itemsIndexed(episodes, key = { _, ep -> ep.id }) { _, episode ->
                Column {
                    EpisodeRow(episode = episode, onToggle = { onToggleEpisode(episode) })
                    HorizontalDivider(color = Line.copy(alpha = 0.4f))
                }
            }
        }
        item {
            Text(
                text = "数据与图片来自 Bangumi 番组计划，版权归原作者所有。",
                color = TextSub.copy(alpha = 0.6f),
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp)
            )
        }
    }
}

@Composable
private fun BackdropHeader(subject: BgmSubject, fromCache: Boolean, onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(332.dp)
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
                        listOf(Color(0x55000000), Color(0x33000000), Ink)
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = Color(0x66000000),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "返回",
                        tint = Color.White
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            if (fromCache) {
                Text(
                    text = "离线缓存",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 10.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x66000000))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Poster(
                url = subject.poster,
                title = subject.displayName,
                modifier = Modifier.size(width = 108.dp, height = 152.dp),
                corner = 14.dp
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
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
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RatingBadge(score = subject.safeScore)
                    Spacer(Modifier.width(8.dp))
                    val rank = subject.safeRank
                    Text(
                        text = if (rank != null && rank > 0) "排名 #$rank" else subject.kindLabel,
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 11.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subject.tagsList.take(4).forEach { tag ->
                        Text(
                            text = tag,
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 10.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionCard(
    subject: BgmSubject,
    watch: WatchlistEntity?,
    onToggleStatus: (String) -> Unit,
    onRate: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Card,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusOption("想看", watch?.status == "WISH", Color(0xFF9FB1FF), Modifier.weight(1f)) { onToggleStatus("WISH") }
                StatusOption("在看", watch?.status == "DOING", Gold, Modifier.weight(1f)) { onToggleStatus("DOING") }
                StatusOption("看过", watch?.status == "DONE", Teal, Modifier.weight(1f)) { onToggleStatus("DONE") }
            }
            Text(
                text = if (watch == null) "点击状态即可加入片单；再次点击同一状态可取消。" else "已加入片单，再次点击当前状态可取消。",
                color = TextSub,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("我的评分", color = TextMain, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(10.dp))
                val current = watch?.userRating ?: 0
                repeat(5) { index ->
                    val value = (index + 1) * 2
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "评分 $value",
                        tint = if (current >= value) Gold else Line,
                        modifier = Modifier
                            .size(27.dp)
                            .clickable { onRate(value) }
                            .padding(2.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (current > 0) "$current/10" else "点星打分",
                    color = if (current > 0) GoldSoft else TextSub,
                    fontSize = 11.sp
                )
                if (current > 0) {
                    TextButton(onClick = { onRate(0) }, contentPadding = PaddingValues(horizontal = 6.dp)) {
                        Text("清零", color = TextSub, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusOption(
    label: String,
    active: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (active) color.copy(alpha = 0.16f) else Card2,
        border = if (active) BorderStroke(1.dp, color.copy(alpha = 0.8f)) else null,
        modifier = modifier
    ) {
        Text(
            text = label,
            color = if (active) color else TextSub,
            fontSize = 13.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 10.dp)
        )
    }
}

@Composable
private fun NoteCard(
    watch: WatchlistEntity,
    noteDraft: String,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Card,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("我的备注", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = noteDraft,
                onValueChange = onNoteChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("写一句给这部片的备注…", color = TextSub, fontSize = 12.sp) },
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Line,
                    focusedContainerColor = Card2,
                    unfocusedContainerColor = Card2,
                    cursorColor = Gold,
                    focusedTextColor = TextMain,
                    unfocusedTextColor = TextMain
                )
            )
            if (noteDraft != watch.note) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onSave,
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF1D1504)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text("保存备注", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SynopsisCard(
    subject: BgmSubject,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val summary = subject.cleanSummary
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Card,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InfoChip("年份 ${subject.year.ifBlank { "—" }}")
                InfoChip("集数 ${subject.episodeTotal.takeIf { it > 0 } ?: "—"}")
                InfoChip("类型 ${subject.kindLabel}")
                if (!subject.platform.isNullOrBlank()) InfoChip("平台 ${subject.platform}")
            }
            Spacer(Modifier.height(14.dp))
            Text("剧情简介", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                text = summary.ifBlank { "暂无简介" },
                color = TextSub,
                fontSize = 13.sp,
                lineHeight = 21.sp,
                maxLines = if (expanded) Int.MAX_VALUE else 4,
                overflow = TextOverflow.Ellipsis
            )
            if (summary.length > 100) {
                TextButton(
                    onClick = onToggleExpand,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = if (expanded) "收起" else "展开全文",
                        color = Gold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoChip(text: String) {
    Text(
        text = text,
        color = TextSub,
        fontSize = 11.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Card2)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
private fun EpisodesHeader(episodeCount: Int, watchedCount: Int, total: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp, bottom = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("选集", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(
                text = "已看 $watchedCount / ${if (total > 0) total else episodeCount} 集",
                color = TextSub,
                fontSize = 11.sp
            )
        }
        Spacer(Modifier.height(10.dp))
        val fraction = if (total > 0) (watchedCount.toFloat() / total).coerceIn(0f, 1f) else 0f
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(Line)
        ) {
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(5.dp)
                        .background(Gold)
                )
            }
        }
    }
}

@Composable
private fun EpisodeRow(episode: EpisodeEntity, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 20.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(23.dp)
                .clip(CircleShape)
                .background(if (episode.watched) Gold else Color.Transparent)
                .border(1.5.dp, if (episode.watched) Gold else Line, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (episode.watched) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color(0xFF1D1504),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "EP ${episode.sortLabel} · ${episode.displayName}",
                color = if (episode.watched) TextSub else TextMain,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!episode.airdate.isNullOrBlank()) {
                Text(
                    text = episode.airdate ?: "",
                    color = TextSub.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        if (episode.watched) {
            Text("已看", color = Teal, fontSize = 11.sp)
        }
    }
}
