package com.hxb.myandroidapp_1021.core.paging.model

data class PagedListState<T>(
    val isRefreshing: Boolean = false,       // 是否正在刷新第一页
    val isLoadingMore: Boolean = false,      // 是否正在加载下一页
    val loadMoreFailed: Boolean = false,     // 下一页是否加载失败
    val hasLoaded: Boolean = false,          // 是否已完成首次请求（含失败）
    val loadError: String? = null,           // 首次加载或重查第一页的失败原因
    val reachedEnd: Boolean = false,         // 是否已到达分页末尾
    val currentPageNo: Int = 0,              // 当前已加载的页码
    val pageSize: Int = DEFAULT_PAGE_SIZE,   // 每页请求数量
    val total: Int = 0,                      // 当前查询条件下的总记录数
    val overallTotal: Int = 0,               // 最近一次无筛选查询的总记录数
    val items: List<T> = emptyList(),        // 已加载的列表数据
    val scrollToTopRequestId: Int = 0,       // 回到顶部的请求序号
    val toastMessage: String? = null,        // 当前提示消息
    val toastId: Int = 0                     // 提示消息序号
) {
    // 是否还有下一页数据
    val hasMore: Boolean
        get() = hasLoaded && !reachedEnd && items.size < total

    // 是否允许请求下一页，包括手动重试
    val canLoadMore: Boolean
        get() = hasMore && !isRefreshing && !isLoadingMore

    // 加载失败后暂停自动请求，等待用户手动重试
    val canAutoLoadMore: Boolean
        get() = canLoadMore && !loadMoreFailed

    companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }
}
