package com.hxb.myandroidapp_1021.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.common.PagedListState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * 通用左右滑动分页列表容器：内建单向滚动同步、每页独立下拉刷新、未加载/真为空区分占位及回到顶部按钮。
 */
@Composable
fun <T> PagedOrderPager(
    state: PagedListState<T>,
    key: (T) -> Any,
    emptyText: String,
    onRefresh: () -> Unit,
    onPageSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(bottom = 88.dp),
    itemContent: @Composable LazyItemScope.(T) -> Unit
) {
    val pageCount = state.totalPages.coerceAtLeast(1)
    val pagerState = rememberPagerState(
        initialPage = (state.currentPageNo - 1).coerceIn(0, pageCount - 1),
        pageCount = { pageCount }
    )
    val latestHasLoaded by rememberUpdatedState(state.hasLoaded)
    val latestTotalPages by rememberUpdatedState(state.totalPages)
    val latestCurrentPageNo by rememberUpdatedState(state.currentPageNo)

    // 仅由输入跳页或条件重置触发单向滚动，不反向监听 currentPageNo，避免与手势滑动互相拉扯。
    LaunchedEffect(state.scrollRequestId, pageCount) {
        if (state.scrollRequestId > 0) {
            val target = (state.scrollTargetPage - 1).coerceIn(0, pageCount - 1)
            if (pagerState.currentPage != target) {
                if (state.scrollSmooth) {
                    pagerState.animateScrollToPage(target)
                } else {
                    pagerState.scrollToPage(target)
                }
            }
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { settled ->
                val targetPage = settled + 1
                if (latestHasLoaded && latestTotalPages > 0 && targetPage != latestCurrentPageNo) {
                    onPageSelected(targetPage)
                }
            }
    }

    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        key = { it },
        modifier = modifier
    ) { pageIndex ->
        val pageNo = pageIndex + 1
        val pageRecords = state.pages[pageNo].orEmpty()
        PagedOrderPageContent(
            pageIndex = pageIndex,
            pageNo = pageNo,
            settledPage = pagerState.settledPage,
            records = pageRecords,
            isPageCached = pageNo in state.pages,
            isRefreshing = state.isRefreshing,
            isPageLoading = pageNo in state.loadingPages,
            isPageFailed = pageNo in state.failedPages,
            hasLoaded = state.hasLoaded,
            total = state.total,
            emptyText = emptyText,
            contentPadding = contentPadding,
            key = key,
            onRefresh = onRefresh,
            itemContent = itemContent
        )
    }
}

@Composable
private fun <T> PagedOrderPageContent(
    pageIndex: Int,
    pageNo: Int,
    settledPage: Int,
    records: List<T>,
    isPageCached: Boolean,
    isRefreshing: Boolean,
    isPageLoading: Boolean,
    isPageFailed: Boolean,
    hasLoaded: Boolean,
    total: Int,
    emptyText: String,
    contentPadding: PaddingValues,
    key: (T) -> Any,
    onRefresh: () -> Unit,
    itemContent: @Composable LazyItemScope.(T) -> Unit
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val showScrollToTopButton by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 2 }
    }
    val showTrueEmpty =
        hasLoaded && !isRefreshing && !isPageLoading && (total == 0 || (isPageCached && records.isEmpty()))
    val showCenterPlaceholder = hasLoaded && !isRefreshing && !isPageCached && total > 0

    // 切换到其他页停稳后将离开页重置到顶部，确保再次滑回时从顶部开始展示。
    LaunchedEffect(settledPage) {
        if (settledPage != pageIndex &&
            (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0)
        ) {
            listState.scrollToItem(0)
        }
    }

    Box(Modifier.fillMaxSize()) {
        PullToRefresh(
            isRefreshing = isRefreshing,
            hasLoaded = hasLoaded,
            onRefresh = onRefresh,
            autoRefresh = pageIndex == 0,
            modifier = Modifier.fillMaxSize()
        ) { refreshHeader ->
            OrderList(
                orders = if (hasLoaded) records else emptyList(),
                listState = listState,
                emptyText = if (showTrueEmpty) emptyText else "",
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding,
                key = key,
                header = refreshHeader,
                itemContent = itemContent
            )
        }
        if (showCenterPlaceholder) {
            Row(
                modifier = Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isPageFailed) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                }
                Text(
                    text = if (isPageFailed) "第 $pageNo 页加载失败，请下拉重试" else "正在加载第 $pageNo 页...",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        ScrollToTopButton(
            visible = showScrollToTopButton,
            onClick = { coroutineScope.launch { listState.animateScrollToItem(0) } },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 32.dp)
        )
    }
}
