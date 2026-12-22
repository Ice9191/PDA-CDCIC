package com.hxb.myandroidapp_1021.core.session.model

import okhttp3.HttpUrl

class RestoredSession(
    val baseUrl: HttpUrl?,         // 启动时确定的服务器地址
    val session: ActiveSession?    // 恢复成功的有效会话
)
