package com.hxb.myandroidapp_1021.feature.scanconfig.data.repository

import com.hxb.myandroidapp_1021.feature.scanconfig.data.local.ScanConfigStore
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.ScanConfigModel
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.repository.ScanConfigRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScanConfigRepositoryImpl @Inject constructor(
    private val scanConfigStore: ScanConfigStore
) : ScanConfigRepository {
    override suspend fun loadConfig(): ScanConfigModel {
        return scanConfigStore.read()
    }

    override suspend fun saveConfig(config: ScanConfigModel) {
        scanConfigStore.save(config)
    }
}