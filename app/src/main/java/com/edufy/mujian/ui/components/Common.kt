package com.edufy.mujian.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.edufy.mujian.data.local.WatchlistEntity
import com.edufy.mujian.data.model.BgmSubject
import com.edufy.mujian.ui.theme.Card
import com.edufy.mujian.ui.theme.Card2
import com.edufy.mujian.ui.theme.Gold
import com.edufy.mujian.ui.theme.GoldDeep
import com.edufy.mujian.ui.theme.GoldSoft
import com.edufy.mujian.ui.theme.Ink2
import com.edufy.mujian.ui.theme.Line
import com.edufy.mujian.ui.theme.Teal
import com.edufy.mujian.ui.theme.TextMain
import com.edufy.mujian.ui.theme.TextSub
import com.edufy.mujian.util.STUDENT_ID
import com.edufy.mujian.util.STUDENT_NAME
import java.util.Locale

@Composable
fun Poster(
    url: String?,
    title: String,
    modifier: Modifier = Modifier,
    corner: Dp = 12.dp
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .background(
                Brush.linearGradient(
                    listOf(Card2, Color(0xFF263243), Card)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title.trim().take(1).ifBlank { "幕" },
            color = Color.White.copy(alpha = 0.22f),
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )
        AsyncImage(
            model = url,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
    }
}

@Composable
fun RatingBadge(score: Double, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF2A200B))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = Gold,
            modifier = Modifier.size(12.dp)
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = if (score > 0) String.format(Locale.US, "%.1f", score) else "暂无",
            color = GoldSoft,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun Pill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) Gold else Card,
        contentColor = if (selected) Color(0xFF1D1504) else TextSub,
        modifier = modifier
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = TextMain,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.weight(1f))
        trailing?.invoke()
    }
}

@Composable
fun StatusChip(status: String, modifier: Modifier = Modifier) {
    val (label, color) = when (status) {
        "DOING" -> "在看" to Gold
        "DONE" -> "看过" to Teal
        else -> "想看" to Color(0xFF9FB1FF)
    }
    Text(
        text = label,
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    )
}

@Composable
fun LoadingState(label: String = "正在加载…", modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = Gold, strokeWidth = 3.dp, modifier = Modifier.size(30.dp))
        Spacer(Modifier.height(12.dp))
        Text(label, color = TextSub, fontSize = 13.sp)
    }
}

@Composable
fun EmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(GoldDeep),
            contentAlignment = Alignment.Center
        ) {
            Text("幕", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        Text(title, color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            color = TextSub,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF1D1504)),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 8.dp)
            ) {
                Text(actionLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 40.dp),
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
        Text(
            text = message,
            color = TextSub,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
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
fun SkeletonBlock(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Card2.copy(alpha = 0.75f))
    )
}

@Composable
fun Watermark(modifier: Modifier = Modifier) {
    Text(
        text = "$STUDENT_NAME · $STUDENT_ID · 课程设计演示",
        color = TextSub.copy(alpha = 0.55f),
        fontSize = 10.sp,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Ink2.copy(alpha = 0.75f))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}

/** 横向海报卡（首页、推荐、搜索等场景共用）。 */
@Composable
fun SubjectPosterCard(
    subject: BgmSubject,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 124.dp
) {
    Column(
        modifier = modifier
            .width(width)
            .clickable(onClick = onClick)
    ) {
        Box {
            Poster(
                url = subject.poster,
                title = subject.displayName,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(width * 1.42f)
            )
            RatingBadge(
                score = subject.safeScore,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = subject.displayName,
            color = TextMain,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 18.sp
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "${subject.kindLabel} · ${subject.year.ifBlank { "—" }}",
            color = TextSub,
            fontSize = 11.sp,
            maxLines = 1
        )
    }
}

/** 竖向影视条目（搜索结果、本周口碑共用）。 */
@Composable
fun SubjectRow(
    subject: BgmSubject,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showSummary: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Poster(
            url = subject.poster,
            title = subject.displayName,
            modifier = Modifier.size(width = 66.dp, height = 92.dp),
            corner = 10.dp
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = subject.displayName,
                color = TextMain,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subject.showOriginal) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subject.safeName,
                    color = TextSub,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RatingBadge(score = subject.safeScore)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${subject.kindLabel} · ${subject.year.ifBlank { "—" }}",
                    color = TextSub,
                    fontSize = 11.sp
                )
            }
            if (showSummary && subject.cleanSummary.isNotBlank()) {
                Spacer(Modifier.height(5.dp))
                Text(
                    text = subject.cleanSummary,
                    color = TextSub.copy(alpha = 0.86f),
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
fun EmptyPosterText(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Card),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = TextSub, fontSize = 12.sp)
    }
}

@Composable
fun WatchlistRow(
    item: WatchlistEntity,
    watchedEpisodes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Card,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Poster(
                url = item.imageUrl,
                title = item.displayName,
                modifier = Modifier.size(width = 62.dp, height = 86.dp),
                corner = 10.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.displayName,
                        color = TextMain,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    StatusChip(status = item.status)
                }
                if (!item.nameCn.isNullOrBlank() && item.nameCn != item.name) {
                    Text(
                        text = item.name,
                        color = TextSub.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                val tagsText = item.tags.split(',').map { it.trim() }.filter { it.isNotEmpty() }.take(3)
                    .joinToString(" · ")
                if (tagsText.isNotEmpty()) {
                    Text(
                        text = tagsText,
                        color = TextSub,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                val total = item.epsTotal
                val fraction = if (total > 0) (watchedEpisodes.toFloat() / total).coerceIn(0f, 1f) else 0f
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Line)
                ) {
                    if (fraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .height(4.dp)
                                .background(Gold)
                        )
                    }
                }
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (total > 0) "已看 $watchedEpisodes / $total 集" else "已看 $watchedEpisodes 集",
                        color = TextSub,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.weight(1f))
                    if (item.userRating > 0) {
                        Text("我的评分 ${item.userRating}/10", color = GoldSoft, fontSize = 11.sp)
                    } else if (item.score > 0) {
                        Text("评分 ${String.format(Locale.US, "%.1f", item.score)}", color = TextSub, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
