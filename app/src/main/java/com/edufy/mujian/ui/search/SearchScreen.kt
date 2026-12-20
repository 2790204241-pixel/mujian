package com.edufy.mujian.ui.search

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.edufy.mujian.ui.components.EmptyState
import com.edufy.mujian.ui.components.ErrorState
import com.edufy.mujian.ui.components.LoadingState
import com.edufy.mujian.ui.components.Pill
import com.edufy.mujian.ui.components.SubjectRow
import com.edufy.mujian.ui.components.Watermark
import com.edufy.mujian.ui.theme.Card
import com.edufy.mujian.ui.theme.Gold
import com.edufy.mujian.ui.theme.Ink
import com.edufy.mujian.ui.theme.Line
import com.edufy.mujian.ui.theme.TextMain
import com.edufy.mujian.ui.theme.TextSub

@Composable
fun SearchScreen(onBack: () -> Unit, onOpen: (Int) -> Unit) {
    val vm: SearchViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val hotKeywords = remember {
        listOf("进击的巨人", "葬送的芙莉莲", "三体", "流浪地球", "奥本海默", "间谍过家家", "鬼灭之刃", "沙丘")
    }

    Box(Modifier.fillMaxSize().background(Ink)) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 20.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "返回", tint = TextMain)
                }
                Text("搜索", color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedTextField(
                value = state.query,
                onValueChange = vm::updateQuery,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth(),
                placeholder = { Text("搜索动漫、电影、剧集", color = TextSub, fontSize = 14.sp) },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = TextSub)
                },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { vm.clearQuery() }) {
                            Icon(Icons.Filled.Close, contentDescription = "清空", tint = TextSub)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Line,
                    focusedContainerColor = Card,
                    unfocusedContainerColor = Card,
                    cursorColor = Gold,
                    focusedTextColor = TextMain,
                    unfocusedTextColor = TextMain
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        focusManager.clearFocus()
                        vm.search()
                    }
                )
            )

            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SearchType.entries.forEach { type ->
                    Pill(
                        text = type.label,
                        selected = state.type == type,
                        onClick = { vm.setType(type) }
                    )
                }
            }

            when {
                state.loading -> LoadingState("正在搜索…", modifier = Modifier.weight(1f))
                state.error != null -> ErrorState(
                    message = state.error ?: "搜索失败",
                    onRetry = { vm.search() },
                    modifier = Modifier.weight(1f)
                )
                state.searched && state.results.isEmpty() -> EmptyState(
                    title = "没有找到相关影视",
                    subtitle = "试试更短的关键词，或者切换“全部 / 动画 / 影视”分类。",
                    modifier = Modifier.weight(1f),
                    actionLabel = "换个关键词",
                    onAction = { vm.clearQuery() }
                )
                state.searched -> LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 40.dp)
                ) {
                    item {
                        Text(
                            text = "找到 ${state.total} 条结果",
                            color = TextSub,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                    items(state.results, key = { it.id }) { subject ->
                        Column {
                            SubjectRow(subject = subject, onClick = { onOpen(subject.id) })
                            HorizontalDivider(color = Line.copy(alpha = 0.5f))
                        }
                    }
                }
                else -> SuggestionContent(
                    history = history.map { it.keyword },
                    hotKeywords = hotKeywords,
                    focusManager = focusManager,
                    onKeyword = { keyword ->
                        focusManager.clearFocus()
                        vm.useKeyword(keyword)
                    },
                    onClearHistory = vm::clearHistory,
                    modifier = Modifier.weight(1f)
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
private fun SuggestionContent(
    history: List<String>,
    hotKeywords: List<String>,
    focusManager: FocusManager,
    onKeyword: (String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        if (history.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "最近搜索",
                        color = TextMain,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "清空",
                        color = TextSub,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clickable(onClick = onClearHistory)
                            .padding(6.dp)
                    )
                }
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(history, key = { it }) { keyword ->
                        Surface(
                            onClick = { onKeyword(keyword) },
                            shape = RoundedCornerShape(50),
                            color = Card
                        ) {
                            Text(
                                text = keyword,
                                color = TextMain,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "热门搜索",
                color = TextMain,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp)
            )
        }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(hotKeywords, key = { it }) { keyword ->
                    Surface(
                        onClick = {
                            focusManager.clearFocus()
                            onKeyword(keyword)
                        },
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF1B2431)
                    ) {
                        Text(
                            text = keyword,
                            color = Color(0xFFE4D3AB),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Card,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 22.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("怎么搜更好用", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "支持中文名、原名与关键词模糊匹配；\n动画与三次元影视可在上方分类里切换；\n搜索结果会进入“最近搜索”，最多保留 12 条。",
                        color = TextSub,
                        fontSize = 12.sp,
                        lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(28.dp)
                                .background(Gold, RoundedCornerShape(2.dp))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "数据来自 Bangumi 番组计划开放 API",
                            color = TextSub,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
