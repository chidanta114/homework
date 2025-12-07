package com.example.myapplication.Messages


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.components.MessageAppBar
import com.example.myapplication.components.MessageItem
import com.example.myapplication.components.SearchBar
import com.example.myapplication.data.model.Message
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.ui.Alignment.Companion.CenterHorizontally

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageListScreen(
    viewModel: MessageListViewModel,
    onMessageClick: (Message) -> Unit,
    onNavIconPressed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    var showSearchBar by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        MessageAppBar(
            title = {
                Text(
                    text = "消息",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            onNavIconPressed = onNavIconPressed,
            onSearchClicked = { showSearchBar = true }
        )

        // 搜索栏
        if (showSearchBar) {
            SearchBar(
                onSearchQueryChanged = viewModel::onSearchQueryChanged,
                onCloseSearch = {
                    showSearchBar = false
                    viewModel.onSearchActiveChanged(false)
                }
            )
        }

        // 内容区域
        Box(modifier = Modifier.fillMaxSize()) {
            when (uiState) {
                is MessageListUiState.Loading -> {
                    LoadingState()
                }
                is MessageListUiState.Success -> {
                    MessageList(
                        messages = (uiState as MessageListUiState.Success).messages,
                        searchQuery = if (isSearching) searchQuery else "",
                        onMessageClick = { message ->
                            viewModel.onMessageClick(message)
                            onMessageClick(message)
                        },
                        onRefresh = viewModel::refreshMessages,
                        isRefreshing = isRefreshing
                    )
                }
                is MessageListUiState.Empty -> {
                    EmptyState(onRetry = viewModel::retry)
                }
                is MessageListUiState.Error -> {
                    ErrorState(
                        message = (uiState as MessageListUiState.Error).message,
                        onRetry = viewModel::retry
                    )
                }
                is MessageListUiState.SearchResult -> {
                    val searchState = uiState as MessageListUiState.SearchResult
                    MessageList(
                        messages = searchState.messages,
                        searchQuery = searchState.query,
                        onMessageClick = { message ->
                            viewModel.onMessageClick(message)
                            onMessageClick(message)
                        },
                        onRefresh = viewModel::refreshMessages
                    )
                }
                is MessageListUiState.SearchEmpty -> {
                    SearchEmptyState(
                        query = (uiState as MessageListUiState.SearchEmpty).query,
                        onRetry = viewModel::retry
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun MessageList(
    messages: List<Message>,
    searchQuery: String,
    onMessageClick: (Message) -> Unit,
    onRefresh: () -> Unit,
    isRefreshing: Boolean = false
) {
    val listState = rememberLazyListState()

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = onRefresh
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pullRefresh(pullRefreshState)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(
                items = messages,
                key = { it.id }
            ) { message ->
                MessageItem(
                    message = message,
                    onItemClick = onMessageClick,
                    searchQuery = searchQuery
                )
            }

            // 加载更多占位
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (messages.size >= 20) "没有更多消息了" else "上拉加载更多",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 下拉刷新指示器
        PullRefreshIndicator(
            refreshing = isRefreshing,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopCenter),
            backgroundColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun LoadingState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(16.dp))
        Text("加载中...")
    }
}

@Composable
private fun EmptyState(onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "📨",
            style = MaterialTheme.typography.displayMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "暂无消息",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "还没有收到任何消息",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onRetry) {
            Text("刷新")
        }
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "❌",
            style = MaterialTheme.typography.displayMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "加载失败",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("重试")
        }
    }
}

@Composable
private fun SearchEmptyState(query: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🔍",
            style = MaterialTheme.typography.displayMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "未找到相关消息",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "搜索 \"$query\" 没有结果",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onRetry) {
            Text("重新搜索")
        }
    }
}
