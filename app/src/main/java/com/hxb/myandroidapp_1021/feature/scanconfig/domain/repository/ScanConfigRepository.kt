package com.hxb.myandroidapp_1021.feature.scanconfig.domain.repository

import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.ScanConfigModel

interface ScanConfigRepository {
    /**
     * 读取扫描配置，首次读取时返回默认配置。
     */
    suspend fun loadConfig(): ScanConfigModel

    /**
     * 保存扫描配置。
     */
    suspend fun saveConfig(config: ScanConfigModel)
}