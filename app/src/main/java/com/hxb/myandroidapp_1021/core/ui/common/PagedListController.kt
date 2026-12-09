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

private val REFRESH_ANIMATION_DURATION = 500.milliseconds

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
 * 通用左右滑动分页状态，持有按页缓存、加载/失败页码、单向滚动指令与提示消息。
 */
data class PagedListState<T>(
    val isRefreshing: Boolean = false,
    val loadingPages: Set<Int> = emptySet(),
    val failedPages: Set<Int> = emptySet(),
    val hasLoaded: Boolean = false,
    val currentPageNo: Int = 1,
    val pageSize: Int = DEFAULT_PAGE_SIZE,
    val total: Int = 0,
    val pageInput: String = "1",
    val pages: Map<Int, List<T>> = emptyMap(),
    val scrollRequestId: Int = 0,
    val scrollTargetPage: Int = 1,
    val scrollSmooth: Boolean = true,
    val toastMessage: String? = null,
    val toastId: Int = 0
) {
    val totalPages: Int
        get() = if (total <= 0) 0 else (total + pageSize - 1) / pageSize

    companion object {
        const val DEFAULT_PAGE_SIZE = 20
        val PAGE_SIZE_OPTIONS = listOf(20, 40, 60, 80, 100)
    }
}

/**
 * 通用分页控制器：统一管理按页缓存、下拉刷新（保留旧数据防闪白并失效其余旧页）、
 * 邻近页静默预加载、页码输入防抖跳页、每页条数切换与过期请求隔离。
 */
class PagedListController<T>(
    private val scope: CoroutineScope,
    private val fetchPage: suspend (pageNo: Int, pageSize: Int) -> PagedResult<T>,
    private val onPageLoaded: (records: List<T>, isReset: Boolean) -> Unit = { _, _ -> }
) {
    private val _state = MutableStateFlow(PagedListState<T>())
    val state: StateFlow<PagedListState<T>> = _state.asStateFlow()

    private val pageJobs = mutableMapOf<Int, Job>()
    private var pageJumpDebounceJob: Job? = null
    private var queryEpoch = 0

    /**
     * 下拉刷新：保留当前页旧数据防闪白，请求返回后刷新当前页并失效其余旧页缓存以更新全量数据。
     */
    fun refresh() {
        val current = _state.value
        val targetPage = if (current.hasLoaded && current.totalPages > 0) {
            current.currentPageNo.coerceIn(1, current.totalPages)
        } else {
            1
        }
        reloadInventory(targetPage = targetPage, resetScroll = false)
    }

    /**
     * 查询条件变化时调用：保留屏幕现有数据直至第 1 页新数据返回，再整体替换并滚回第 1 页。
     */
    fun reloadFromFirstPage() {
        reloadInventory(targetPage = 1, resetScroll = true)
    }

    /**
     * 滑动停靠到指定页码时同步页码状态，未缓存时请求该页并预加载相邻页。
     */
    fun onPageSelected(pageNo: Int) {
        val current = _state.value
        val maxPage = current.totalPages
        if (!current.hasLoaded || pageNo < 1 || (maxPage > 0 && pageNo > maxPage)) return
        loadPageIfNeeded(pageNo = pageNo, requestScroll = false, smoothScroll = true)
    }

    /**
     * 页码输入框仅保留数字并在 400ms 防抖后自动跳页，超出总页数时截断到有效范围。
     */
    fun onPageInputChange(raw: String) {
        val digits = raw.filter(Char::isDigit)
        _state.update { it.copy(pageInput = digits) }
        pageJumpDebounceJob?.cancel()
        if (digits.isEmpty()) return
        pageJumpDebounceJob = scope.launch {
            delay(400.milliseconds)
            val target = digits.toIntOrNull() ?: return@launch
            val current = _state.value
            if (!current.hasLoaded || current.totalPages <= 0) {
                _state.update { it.copy(pageInput = "0") }
                return@launch
            }
            val clamped = target.coerceIn(1, current.totalPages)
            loadPageIfNeeded(pageNo = clamped, requestScroll = true, smoothScroll = true)
        }
    }

    /**
     * 切换每页条数后保留当前显示直至第 1 页新数据返回，再整体替换并回到第 1 页。
     */
    fun onPageSizeChange(newSize: Int) {
        if (newSize !in PagedListState.PAGE_SIZE_OPTIONS || newSize == _state.value.pageSize) {
            return
        }
        _state.update { it.copy(pageSize = newSize) }
        reloadInventory(targetPage = 1, resetScroll = true)
    }

    fun updatePages(transform: (Map<Int, List<T>>) -> Map<Int, List<T>>) {
        _state.update { it.copy(pages = transform(it.pages)) }
    }

    fun findRecord(predicate: (T) -> Boolean): T? =
        _state.value.pages.values.asSequence().flatten().find(predicate)

    fun showToast(message: String) {
        _state.update { it.copy(toastMessage = message, toastId = it.toastId + 1) }
    }

    fun dismissToast() {
        _state.update { it.copy(toastMessage = null) }
    }

    private fun loadPageIfNeeded(
        pageNo: Int,
        requestScroll: Boolean,
        smoothScroll: Boolean
    ) {
        val current = _state.value
        _state.update {
            it.copy(
                currentPageNo = pageNo,
                pageInput = pageNo.toString(),
                failedPages = it.failedPages - pageNo,
                scrollRequestId = if (requestScroll) it.scrollRequestId + 1 else it.scrollRequestId,
                scrollTargetPage = if (requestScroll) pageNo else it.scrollTargetPage,
                scrollSmooth = if (requestScroll) smoothScroll else it.scrollSmooth
            )
        }
        if (!current.hasLoaded) return
        if (pageNo in current.pages) {
            prefetchAdjacentPages(centerPage = pageNo)
            return
        }
        if (pageNo in current.loadingPages) return
        fetchSinglePage(pageNo = pageNo, notifyError = true, prefetchNeighbors = true)
    }

    private fun reloadInventory(targetPage: Int, resetScroll: Boolean) {
        queryEpoch += 1
        val epoch = queryEpoch
        pageJumpDebounceJob?.cancel()
        pageJobs.values.forEach { it.cancel() }
        pageJobs.clear()

        val snapshot = _state.value
        _state.update {
            it.copy(
                isRefreshing = true,
                loadingPages = emptySet(),
                failedPages = emptySet()
            )
        }
        pageJobs[targetPage] = scope.launch {
            try {
                // 正在刷新固定展示 500ms，结束时同步切入刷新完成并开始发起网络请求。
                delay(REFRESH_ANIMATION_DURATION)
                if (epoch != queryEpoch) return@launch
                _state.update { current ->
                    current.copy(
                        isRefreshing = false,
                        loadingPages = current.loadingPages + targetPage
                    )
                }

                var resolvedPage = targetPage
                var page = fetchPage(resolvedPage, snapshot.pageSize)
                if (epoch != queryEpoch) return@launch

                // 若刷新后总页数缩小导致当前页越界，自动退回到新的最后一页。
                val newTotalPages = if (page.total <= 0) 0 else (page.total + snapshot.pageSize - 1) / snapshot.pageSize
                if (resolvedPage > 1 && newTotalPages in 1 until resolvedPage && page.records.isEmpty()) {
                    resolvedPage = newTotalPages
                    page = fetchPage(resolvedPage, snapshot.pageSize)
                    if (epoch != queryEpoch) return@launch
                }

                val hasData = page.total > 0
                val finalPageNo = if (hasData) resolvedPage.coerceAtLeast(1) else 1
                val shouldScroll = resetScroll || finalPageNo != snapshot.currentPageNo
                _state.update { current ->
                    current.copy(
                        isRefreshing = false,
                        loadingPages = emptySet(),
                        failedPages = emptySet(),
                        hasLoaded = true,
                        currentPageNo = finalPageNo,
                        pageInput = if (hasData) finalPageNo.toString() else "0",
                        total = page.total,
                        pages = if (hasData) mapOf(finalPageNo to page.records) else emptyMap(),
                        scrollRequestId = if (shouldScroll) current.scrollRequestId + 1 else current.scrollRequestId,
                        scrollTargetPage = if (shouldScroll) finalPageNo else current.scrollTargetPage,
                        scrollSmooth = false
                    )
                }
                onPageLoaded(page.records, true)
                if (hasData) {
                    prefetchAdjacentPages(centerPage = finalPageNo)
                }
            } catch (error: NetworkException) {
                if (epoch != queryEpoch) return@launch
                _state.update { current ->
                    // 已有页面数据时保留旧数据防闪白，仅在首次未加载成功时置空。
                    current.copy(
                        isRefreshing = false,
                        loadingPages = emptySet(),
                        hasLoaded = true,
                        pageInput = if (current.pages.isEmpty() && current.total == 0) "0" else current.pageInput,
                        toastMessage = error.userMessage,
                        toastId = current.toastId + 1
                    )
                }
            } finally {
                pageJobs.remove(targetPage)
            }
        }
    }

    private fun prefetchAdjacentPages(centerPage: Int) {
        val current = _state.value
        if (!current.hasLoaded || current.totalPages <= 1) return
        listOf(centerPage + 1, centerPage - 1)
            .filter { it in 1..current.totalPages }
            .forEach { candidate ->
                if (candidate !in current.pages && candidate !in current.loadingPages) {
                    fetchSinglePage(pageNo = candidate, notifyError = false, prefetchNeighbors = false)
                }
            }
    }

    private fun fetchSinglePage(
        pageNo: Int,
        notifyError: Boolean,
        prefetchNeighbors: Boolean
    ) {
        val snapshot = _state.value
        val epoch = queryEpoch
        _state.update {
            it.copy(
                loadingPages = it.loadingPages + pageNo,
                failedPages = it.failedPages - pageNo
            )
        }
        pageJobs[pageNo]?.cancel()
        pageJobs[pageNo] = scope.launch {
            try {
                val page = fetchPage(pageNo, snapshot.pageSize)
                if (epoch != queryEpoch) return@launch
                _state.update { current ->
                    current.copy(
                        loadingPages = current.loadingPages - pageNo,
                        failedPages = current.failedPages - pageNo,
                        total = page.total,
                        pages = current.pages + (pageNo to page.records)
                    )
                }
                onPageLoaded(page.records, false)
                if (prefetchNeighbors) {
                    prefetchAdjacentPages(centerPage = pageNo)
                }
            } catch (error: NetworkException) {
                if (epoch != queryEpoch) return@launch
                _state.update { current ->
                    val shouldToast = notifyError || pageNo == current.currentPageNo
                    current.copy(
                        loadingPages = current.loadingPages - pageNo,
                        failedPages = current.failedPages + pageNo,
                        toastMessage = if (shouldToast) error.userMessage else current.toastMessage,
                        toastId = if (shouldToast) current.toastId + 1 else current.toastId
                    )
                }
            } finally {
                pageJobs.remove(pageNo)
            }
        }
    }
}
