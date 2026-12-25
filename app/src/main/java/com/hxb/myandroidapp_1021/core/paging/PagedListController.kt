package com.hxb.myandroidapp_1021.core.paging

import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.core.paging.model.PagedListState
import com.hxb.myandroidapp_1021.core.paging.model.PagedResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

private val MIN_REFRESH_ANIMATION_DURATION = 300.milliseconds
private const val ACTION_DEBOUNCE_MS = 400L

class PagedListController<T>(
    private val scope: CoroutineScope,
    private val itemKey: (T) -> Any,
    private val isUnfiltered: () -> Boolean = { true },
    private val fetchPage: suspend (pageNo: Int, pageSize: Int) -> PagedResult<T>,
    private val onPageLoaded: (records: List<T>, isReset: Boolean) -> Unit = { _, _ -> }
) {
    private val _state = MutableStateFlow(PagedListState<T>())
    val state: StateFlow<PagedListState<T>> = _state.asStateFlow()

    private var pageLoadJob: Job? = null
    private var debounceJob: Job? = null
    private var lastRefreshTime: TimeMark? = null

    // 每次重新查询时递增，避免旧请求覆盖新结果
    private var queryVersion = 0

    /**
     * 下拉刷新：400ms 内及刷新中不重复触发；保留现有列表直至第 1 页返回防闪白
     */
    fun refresh(
        onBeforeRefresh: () -> Unit = {}
    ): Boolean {
        val current = _state.value
        if (current.isRefreshing) return false
        val elapsed = lastRefreshTime?.elapsedNow()
        if (current.hasLoaded && elapsed != null && elapsed < ACTION_DEBOUNCE_MS.milliseconds) return false
        cancelDebouncedReload()
        lastRefreshTime = TimeSource.Monotonic.markNow()
        onBeforeRefresh()
        loadFirstPage(clearListFirst = false, resetScroll = false)
        return true
    }

    /**
     * 查询或筛选条件确认变化时调用：默认先清空列表再触发刷新动画并回到顶部加载第 1 页
     */
    fun reloadFromFirstPage(
        clearListFirst: Boolean = true
    ) {
        cancelDebouncedReload()
        lastRefreshTime = TimeSource.Monotonic.markNow()
        loadFirstPage(clearListFirst = clearListFirst, resetScroll = true)
    }

    /**
     * 等待输入停止后应用查询条件，默认防抖 400ms，再从第一页加载
     */
    fun scheduleDebouncedReload(
        delayMs: Long = ACTION_DEBOUNCE_MS,
        clearListFirst: Boolean = true,
        onExecute: () -> Unit = {}
    ) {
        cancelDebouncedReload()
        debounceJob = scope.launch {
            delay(delayMs.milliseconds)
            onExecute()
            lastRefreshTime = TimeSource.Monotonic.markNow()
            loadFirstPage(clearListFirst = clearListFirst, resetScroll = true)
        }
    }

    fun cancelDebouncedReload() {
        debounceJob?.cancel()
    }

    /**
     * 触底自动加载或点击底部重试加载下一页，并在末尾按主键去重追加
     */
    fun loadMore(
        isRetry: Boolean = false
    ) {
        val current = _state.value
        val allowed = if (isRetry) current.canLoadMore else current.canAutoLoadMore
        if (!allowed) return

        val nextPage = current.currentPageNo + 1
        val version = queryVersion
        _state.update {
            it.copy(
                isLoadingMore = true,
                loadMoreFailed = false
            )
        }
        pageLoadJob?.cancel()
        pageLoadJob = scope.launch {
            try {
                val unfiltered = isUnfiltered()
                val page = fetchPage(nextPage, current.pageSize)
                if (version != queryVersion) return@launch
                handleLoadMoreSuccess(page, nextPage, unfiltered)
            } catch (error: NetworkException) {
                if (version != queryVersion) return@launch
                handleLoadMoreFailure(error)
            }
        }
    }

    fun updateItems(
        transform: (List<T>) -> List<T>
    ) {
        _state.update { it.copy(items = transform(it.items)) }
    }

    fun findRecord(
        predicate: (T) -> Boolean
    ): T? =
        _state.value.items.find(predicate)

    fun showToast(
        message: String
    ) {
        _state.update { it.copy(toastMessage = message, toastId = it.toastId + 1) }
    }

    fun dismissToast() {
        _state.update { it.copy(toastMessage = null) }
    }

    private fun loadFirstPage(
        clearListFirst: Boolean,
        resetScroll: Boolean
    ) {
        queryVersion++
        val version = queryVersion
        pageLoadJob?.cancel()

        val pageSize = _state.value.pageSize
        startRefresh(clearListFirst, resetScroll)

        pageLoadJob = scope.launch {
            val startedAt = TimeSource.Monotonic.markNow()
            try {
                val unfiltered = isUnfiltered()
                val page = fetchPage(1, pageSize)
                if (!awaitCurrentRefresh(version, startedAt)) return@launch
                handleFirstPageSuccess(page, unfiltered)
            } catch (error: NetworkException) {
                if (!awaitCurrentRefresh(version, startedAt)) return@launch
                handleFirstPageFailure(error, clearListFirst)
            }
        }
    }

    private fun startRefresh(
        clearListFirst: Boolean,
        resetScroll: Boolean
    ) {
        _state.update { current ->
            val base = if (clearListFirst) {
                current.copy(
                    hasLoaded = false,
                    reachedEnd = false,
                    currentPageNo = 0,
                    total = 0,
                    items = emptyList()
                )
            } else {
                current
            }

            val scrollRequestId = if (resetScroll) {
                current.scrollToTopRequestId + 1
            } else {
                current.scrollToTopRequestId
            }

            base.copy(
                isRefreshing = true,
                isLoadingMore = false,
                loadMoreFailed = false,
                loadError = null,
                scrollToTopRequestId = scrollRequestId
            )
        }
    }

    private fun handleFirstPageSuccess(
        page: PagedResult<T>,
        unfiltered: Boolean
    ) {
        val distinctItems = mergeDistinctItems(emptyList(), page.records)
        val reachedEnd = distinctItems.isEmpty() || distinctItems.size >= page.total
        _state.update { current ->
            current.copy(
                isRefreshing = false,
                isLoadingMore = false,
                loadMoreFailed = false,
                hasLoaded = true,
                loadError = null,
                reachedEnd = reachedEnd,
                currentPageNo = if (page.total > 0 && distinctItems.isNotEmpty()) 1 else 0,
                total = page.total,
                overallTotal = if (unfiltered) page.total else current.overallTotal,
                items = distinctItems
            )
        }
        onPageLoaded(distinctItems, true)
    }

    private fun handleFirstPageFailure(
        error: NetworkException,
        clearListFirst: Boolean
    ) {
        _state.update { current ->
            val keepItems = !clearListFirst && current.items.isNotEmpty()
            current.copy(
                isRefreshing = false,
                isLoadingMore = false,
                loadMoreFailed = false,
                hasLoaded = true,
                loadError = if (keepItems) null else error.userMessage,
                reachedEnd = clearListFirst || current.reachedEnd,
                toastMessage = error.userMessage,
                toastId = current.toastId + 1
            )
        }
    }

    private fun handleLoadMoreSuccess(
        page: PagedResult<T>,
        nextPage: Int,
        unfiltered: Boolean
    ) {
        val merged = mergeDistinctItems(_state.value.items, page.records)
        val reachedEnd = page.records.isEmpty() || merged.size >= page.total
        _state.update { latest ->
            latest.copy(
                isLoadingMore = false,
                loadMoreFailed = false,
                reachedEnd = reachedEnd,
                currentPageNo = if (page.records.isEmpty()) latest.currentPageNo else nextPage,
                total = page.total,
                overallTotal = if (unfiltered) page.total else latest.overallTotal,
                items = merged
            )
        }
        onPageLoaded(page.records, false)
    }

    private fun handleLoadMoreFailure(
        error: NetworkException
    ) {
        _state.update { latest ->
            latest.copy(
                isLoadingMore = false,
                loadMoreFailed = true,
                toastMessage = error.userMessage,
                toastId = latest.toastId + 1
            )
        }
    }

    // 请求立即发出，刷新动画至少显示 300ms，等待期间可能已切换查询条件
    private suspend fun awaitCurrentRefresh(
        version: Int,
        startedAt: TimeMark
    ): Boolean {
        if (version != queryVersion) return false
        val remaining = MIN_REFRESH_ANIMATION_DURATION - startedAt.elapsedNow()
        if (remaining.isPositive()) delay(remaining)
        return version == queryVersion
    }

    // 保留已有记录及其顺序，只过滤本次追加的重复主键
    private fun mergeDistinctItems(
        existing: List<T>,
        incoming: List<T>
    ): List<T> {
        if (incoming.isEmpty()) return existing
        val seen = existing.mapTo(HashSet(existing.size + incoming.size)) { itemKey(it) }
        val uniqueIncoming = incoming.filter { seen.add(itemKey(it)) }
        return existing + uniqueIncoming
    }
}
