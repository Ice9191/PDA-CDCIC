package com.hxb.myandroidapp_1021.core.ui.common

import com.hxb.myandroidapp_1021.core.network.HttpClient.NetworkException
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

/**
 * 通用分页查询结果，供各分页列表 ViewModel 与 [PagedListController] 对接。
 */
data class PagedResult<T>(
    val records: List<T>,
    val pageNo: Int,
    val pageSize: Int,
    val total: Int
)

/**
 * 通用上拉增量分页状态，持有累积列表、刷新/加载更多状态、回顶指令与提示消息。
 */
data class PagedListState<T>(
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val loadMoreFailed: Boolean = false,
    val hasLoaded: Boolean = false,
    val reachedEnd: Boolean = false,
    val currentPageNo: Int = 0,
    val pageSize: Int = DEFAULT_PAGE_SIZE,
    val total: Int = 0,
    val overallTotal: Int = 0,
    val items: List<T> = emptyList(),
    val scrollToTopRequestId: Int = 0,
    val toastMessage: String? = null,
    val toastId: Int = 0
) {
    val hasMore: Boolean
        get() = hasLoaded && !reachedEnd && items.size < total

    companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }
}

/**
 * 通用增量分页控制器：统一管理下拉刷新、防抖重查、触底加载更多（含主键去重）、失败重试与过期请求隔离。
 */
class PagedListController<T>(
    private val scope: CoroutineScope,
    private val itemKey: (T) -> Any,
    private val isUnfiltered: () -> Boolean = { true },
    private val fetchPage: suspend (pageNo: Int, pageSize: Int) -> PagedResult<T>,
    private val onPageLoaded: (records: List<T>, isReset: Boolean) -> Unit = { _, _ -> }
) {
    private val _state = MutableStateFlow(PagedListState<T>())
    val state: StateFlow<PagedListState<T>> = _state.asStateFlow()

    private var activeJob: Job? = null
    private var queryDebounceJob: Job? = null
    private var lastRefreshMark: TimeMark? = null
    private var queryEpoch = 0

    /**
     * 下拉刷新：400ms 内及刷新中不重复触发；保留现有列表直至第 1 页返回防闪白。
     */
    fun refresh(onBeforeRefresh: () -> Unit = {}): Boolean {
        val current = _state.value
        if (current.isRefreshing) return false
        if (current.hasLoaded && lastRefreshMark?.let { it.elapsedNow() < ACTION_DEBOUNCE_MS.milliseconds } == true) {
            return false
        }
        queryDebounceJob?.cancel()
        lastRefreshMark = TimeSource.Monotonic.markNow()
        onBeforeRefresh()
        reloadFirstPage(clearListFirst = false, resetScroll = false)
        return true
    }

    /**
     * 查询或筛选条件确认变化时调用：默认先清空列表再触发刷新动画并回到顶部加载第 1 页。
     */
    fun reloadFromFirstPage(clearListFirst: Boolean = true) {
        queryDebounceJob?.cancel()
        lastRefreshMark = TimeSource.Monotonic.markNow()
        reloadFirstPage(clearListFirst = clearListFirst, resetScroll = true)
    }

    /**
     * 复用防抖调度：在 400ms 防抖窗口后执行前置状态更新，并清空列表触发顶部刷新重查第 1 页。
     */
    fun scheduleDebouncedReload(
        delayMs: Long = ACTION_DEBOUNCE_MS,
        clearListFirst: Boolean = true,
        onExecute: () -> Unit = {}
    ) {
        queryDebounceJob?.cancel()
        queryDebounceJob = scope.launch {
            delay(delayMs.milliseconds)
            onExecute()
            lastRefreshMark = TimeSource.Monotonic.markNow()
            reloadFirstPage(clearListFirst = clearListFirst, resetScroll = true)
        }
    }

    fun cancelDebouncedReload() {
        queryDebounceJob?.cancel()
    }

    /**
     * 触底自动加载或点击底部重试加载下一页，并在末尾按主键去重追加。
     */
    fun loadMore(isRetry: Boolean = false) {
        val current = _state.value
        if (current.isRefreshing || current.isLoadingMore || !current.hasLoaded || !current.hasMore) {
            return
        }
        if (!isRetry && current.loadMoreFailed) return

        val nextPage = current.currentPageNo + 1
        val epoch = queryEpoch
        _state.update {
            it.copy(
                isLoadingMore = true,
                loadMoreFailed = false
            )
        }
        activeJob?.cancel()
        activeJob = scope.launch {
            try {
                val unfiltered = isUnfiltered()
                val page = fetchPage(nextPage, current.pageSize)
                if (epoch != queryEpoch) return@launch
                val merged = mergeItems(_state.value.items, page.records)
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
            } catch (error: NetworkException) {
                if (epoch != queryEpoch) return@launch
                _state.update { latest ->
                    latest.copy(
                        isLoadingMore = false,
                        loadMoreFailed = true,
                        toastMessage = error.userMessage,
                        toastId = latest.toastId + 1
                    )
                }
            }
        }
    }

    fun updateItems(transform: (List<T>) -> List<T>) {
        _state.update { it.copy(items = transform(it.items)) }
    }

    fun findRecord(predicate: (T) -> Boolean): T? =
        _state.value.items.find(predicate)

    fun showToast(message: String) {
        _state.update { it.copy(toastMessage = message, toastId = it.toastId + 1) }
    }

    fun dismissToast() {
        _state.update { it.copy(toastMessage = null) }
    }

    private fun reloadFirstPage(clearListFirst: Boolean, resetScroll: Boolean) {
        queryEpoch += 1
        val epoch = queryEpoch
        activeJob?.cancel()

        val snapshot = _state.value
        _state.update { current ->
            current.copy(
                isRefreshing = true,
                isLoadingMore = false,
                loadMoreFailed = false,
                hasLoaded = if (clearListFirst) false else current.hasLoaded,
                reachedEnd = if (clearListFirst) false else current.reachedEnd,
                currentPageNo = if (clearListFirst) 0 else current.currentPageNo,
                total = if (clearListFirst) 0 else current.total,
                items = if (clearListFirst) emptyList() else current.items,
                scrollToTopRequestId = if (resetScroll) current.scrollToTopRequestId + 1 else current.scrollToTopRequestId
            )
        }
        activeJob = scope.launch {
            val startedAt = TimeSource.Monotonic.markNow()
            try {
                // 立即发起第 1 页请求，同时保证顶部刷新动画至少展示 300ms 防闪动。
                val unfiltered = isUnfiltered()
                val page = fetchPage(1, snapshot.pageSize)
                if (epoch != queryEpoch) return@launch

                ensureMinRefreshDuration(startedAt)
                if (epoch != queryEpoch) return@launch

                val deduped = mergeItems(emptyList(), page.records)
                val reachedEnd = page.total <= 0 || page.records.isEmpty() || deduped.size >= page.total
                _state.update { current ->
                    current.copy(
                        isRefreshing = false,
                        isLoadingMore = false,
                        loadMoreFailed = false,
                        hasLoaded = true,
                        reachedEnd = reachedEnd,
                        currentPageNo = if (page.total > 0 && deduped.isNotEmpty()) 1 else 0,
                        total = page.total,
                        overallTotal = if (unfiltered) page.total else current.overallTotal,
                        items = deduped
                    )
                }
                onPageLoaded(deduped, true)
            } catch (error: NetworkException) {
                if (epoch != queryEpoch) return@launch
                ensureMinRefreshDuration(startedAt)
                if (epoch != queryEpoch) return@launch
                _state.update { current ->
                    current.copy(
                        isRefreshing = false,
                        isLoadingMore = false,
                        loadMoreFailed = false,
                        hasLoaded = true,
                        reachedEnd = if (clearListFirst) true else current.reachedEnd,
                        toastMessage = error.userMessage,
                        toastId = current.toastId + 1
                    )
                }
            }
        }
    }

    private suspend fun ensureMinRefreshDuration(startedAt: TimeMark) {
        val remaining = MIN_REFRESH_ANIMATION_DURATION - startedAt.elapsedNow()
        if (remaining.isPositive()) delay(remaining)
    }

    private fun mergeItems(existing: List<T>, incoming: List<T>): List<T> {
        if (incoming.isEmpty()) return existing
        val seen = existing.mapTo(HashSet(existing.size + incoming.size)) { itemKey(it) }
        val uniqueIncoming = incoming.filter { seen.add(itemKey(it)) }
        return existing + uniqueIncoming
    }
}
