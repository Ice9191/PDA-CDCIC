package com.hxb.myandroidapp_1021.core.ui.components.list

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
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.paging.model.PagedListState
import com.hxb.myandroidapp_1021.core.ui.components.button.ScrollToTopButton
import com.hxb.myandroidapp_1021.core.ui.components.button.rememberThrottledClick
import com.hxb.myandroidapp_1021.core.ui.components.refresh.PullToRefresh
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feedback.shared.ListMessage
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * 通用上拉加载更多列表容器：支持下拉刷新、接近底部自动加载、底部状态提示与回到顶部按钮
 */
@Composable
fun <T> PagedOrderList(
    state: PagedListState<T>,
    items: List<T>,
    key: (T) -> Any,
    emptyText: String,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    autoLoadMore: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    loadMoreFailedText: String = ListMessage.LOAD_MORE_FAILED,
    retryText: String = ListMessage.RETRY,
    noMoreDataText: String = ListMessage.NO_MORE_DATA,
    itemContent: @Composable LazyItemScope.(T) -> Unit
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val directionThreshold = with(LocalDensity.current) { 4.dp.roundToPx() }
    var showScrollToTopButton by remember { mutableStateOf(false) }

    LaunchedEffect(listState, directionThreshold) {
        var previousIndex = listState.firstVisibleItemIndex
        var previousOffset = listState.firstVisibleItemScrollOffset
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (index, offset) ->
                if (index != previousIndex || abs(offset - previousOffset) >= directionThreshold) {
                    val scrollingUp =
                        index < previousIndex || (index == previousIndex && offset < previousOffset)
                    showScrollToTopButton = index > 3 && scrollingUp
                    previousIndex = index
                    previousOffset = offset
                }
            }
    }

    val isNearListEnd by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            totalItems > 0 && lastVisible >= totalItems - 3
        }
    }

    val canAutoLoadMore by rememberUpdatedState(autoLoadMore && state.canAutoLoadMore)
    val latestOnLoadMore by rememberUpdatedState(onLoadMore)

    LaunchedEffect(state.scrollToTopRequestId) {
        if (state.scrollToTopRequestId > 0) {
            listState.scrollToItem(0)
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { isNearListEnd && canAutoLoadMore }
            .distinctUntilChanged()
            .collect { trigger ->
                if (trigger) {
                    latestOnLoadMore()
                }
            }
    }

    val showLoadError =
        state.hasLoaded && !state.isRefreshing && items.isEmpty() && state.loadError != null
    val showEmpty =
        state.hasLoaded && !state.isRefreshing && items.isEmpty() && state.loadError == null
    val showInitialLoading = !state.hasLoaded && !state.isRefreshing && items.isEmpty()
    val showFooter = state.hasLoaded && items.isNotEmpty()

    Box(modifier = modifier) {
        PullToRefresh(
            isRefreshing = state.isRefreshing,
            hasLoaded = state.hasLoaded,
            onRefresh = onRefresh,
            autoRefresh = true,
            modifier = Modifier.fillMaxSize()
        ) { refreshHeader ->
            OrderList(
                orders = if (state.hasLoaded) items else emptyList(),
                listState = listState,
                emptyText = if (showEmpty) emptyText else "",
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.Top,
                key = key,
                header = refreshHeader,
                footer = if (showFooter) {
                    {
                        LoadMoreFooter(
                            isLoadingMore = state.isLoadingMore,
                            loadMoreFailed = state.loadMoreFailed,
                            hasMore = state.hasMore,
                            loadMoreFailedText = loadMoreFailedText,
                            noMoreDataText = noMoreDataText,
                            onRetry = onRetryLoadMore
                        )
                    }
                } else {
                    null
                },
                itemContent = { order ->
                    itemContent(order)
                    Spacer(Modifier.height(8.dp))
                }
            )
        }

        if (showInitialLoading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(24.dp),
                strokeWidth = 2.dp
            )
        } else if (showLoadError) {
            val throttledRetry = rememberThrottledClick(onRefresh)
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = state.loadError,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = retryText,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(onClick = throttledRetry)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        ScrollToTopButton(
            visible = showScrollToTopButton,
            onClick = { coroutineScope.launch { listState.animateScrollToItem(0) } },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp)
        )
    }
}

@Composable
private fun LoadMoreFooter(
    isLoadingMore: Boolean,
    loadMoreFailed: Boolean,
    hasMore: Boolean,
    loadMoreFailedText: String,
    noMoreDataText: String,
    onRetry: () -> Unit
) {
    val throttledRetry = rememberThrottledClick(onRetry)
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant

    when {
        isLoadingMore -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp
                )
                Text(
                    text = "加载中...",
                    fontSize = 13.sp,
                    color = textColor
                )
            }
        }

        loadMoreFailed -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = loadMoreFailedText,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(onClick = throttledRetry)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        !hasMore -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = noMoreDataText,
                    fontSize = 13.sp,
                    color = textColor
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PagedOrderListPreview() {
    ToolSystemPdaProjectTheme {
        val state = PagedListState(hasLoaded = true, items = listOf("领用单 001"), total = 1)
        PagedOrderList(
            state = state,
            items = state.items,
            key = { it },
            emptyText = "暂无单据",
            onRefresh = {},
            onLoadMore = {},
            onRetryLoadMore = {}
        ) { order -> Text(order) }
    }
}
