package com.hxb.myandroidapp_1021.feature.scanconfig.data.local

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.EpcMatch
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.EpcPolicy
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.ReadMode
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.ScanConfigModel
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.ScanSession
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.ScanTarget
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.TriggerMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

// RFID 读取设置
private val POWER = intPreferencesKey("power")
private val SESSION = stringPreferencesKey("session")
private val TARGET = stringPreferencesKey("target")
private val READ_MODE = stringPreferencesKey("read_mode")
private val SINGLE_READ_TIMEOUT_MS = longPreferencesKey("single_read_timeout_ms")
private val TRIGGER = stringPreferencesKey("trigger")
private val DURATION_MS = longPreferencesKey("duration_ms")
private val AUTO_STOP = booleanPreferencesKey("auto_stop")

// 声音设置
private val SOUND = booleanPreferencesKey("sound")

// 二维码和条形码设置
private val BARCODE_TIMEOUT_MS = longPreferencesKey("barcode_timeout_ms")

// 读取次数过滤
private val COUNT_ENABLED = booleanPreferencesKey("count_enabled")
private val MIN_COUNT = intPreferencesKey("min_count")
private val COUNT_WINDOW_MS = longPreferencesKey("count_window_ms")

// EPC 编码过滤
private val EPC_ENABLED = booleanPreferencesKey("epc_enabled")
private val EPC_POLICY = stringPreferencesKey("epc_policy")
private val EPC_MATCH = stringPreferencesKey("epc_match")
private val EPC_PATTERN = stringPreferencesKey("epc_pattern")
private val EPC_LENGTH = intPreferencesKey("epc_length")

@Singleton
class ScanConfigStore @Inject constructor(@ApplicationContext context: Context) {
    private val dataStore = PreferenceDataStoreFactory.create {
        File(context.noBackupFilesDir, "scan_config.preferences_pb")
    }

    suspend fun save(config: ScanConfigModel) {
        dataStore.edit { prefs ->
            // RFID 读取设置
            prefs[POWER] = config.power
            prefs[SESSION] = config.session.name
            prefs[TARGET] = config.target.name
            prefs[READ_MODE] = config.readMode.name
            prefs[SINGLE_READ_TIMEOUT_MS] = config.singleReadTimeoutMs
            prefs[TRIGGER] = config.trigger.name
            prefs[AUTO_STOP] = config.autoStop

            if (config.durationMs == null) {
                prefs.remove(DURATION_MS)
            } else {
                prefs[DURATION_MS] = config.durationMs
            }

            // 声音设置
            prefs[SOUND] = config.sound

            // 二维码和条形码设置
            prefs[BARCODE_TIMEOUT_MS] = config.barcodeTimeoutMs

            // 读取次数过滤
            prefs[COUNT_ENABLED] = config.countEnabled
            prefs[MIN_COUNT] = config.minCount
            prefs[COUNT_WINDOW_MS] = config.countWindowMs

            // EPC 编码过滤
            prefs[EPC_ENABLED] = config.epcEnabled
            prefs[EPC_POLICY] = config.epcPolicy.name
            prefs[EPC_MATCH] = config.epcMatch.name
            prefs[EPC_PATTERN] = config.epcPattern

            if (config.epcLength == null) {
                prefs.remove(EPC_LENGTH)
            } else {
                prefs[EPC_LENGTH] = config.epcLength
            }
        }
    }

    suspend fun read(): ScanConfigModel {
        val prefs = dataStore.data.first()
        val defaults = ScanConfigModel()

        return ScanConfigModel(
            power = prefs[POWER] ?: defaults.power,
            session = ScanSession.entries.firstOrNull {
                it.name == prefs[SESSION]
            } ?: defaults.session,
            target = ScanTarget.entries.firstOrNull {
                it.name == prefs[TARGET]
            } ?: defaults.target,
            readMode = ReadMode.entries.firstOrNull {
                it.name == prefs[READ_MODE]
            } ?: defaults.readMode,
            singleReadTimeoutMs = prefs[SINGLE_READ_TIMEOUT_MS] ?: defaults.singleReadTimeoutMs,
            trigger = TriggerMode.entries.firstOrNull {
                it.name == prefs[TRIGGER]
            } ?: defaults.trigger,
            durationMs = prefs[DURATION_MS],
            autoStop = prefs[AUTO_STOP] ?: defaults.autoStop,
            sound = prefs[SOUND] ?: defaults.sound,
            barcodeTimeoutMs = prefs[BARCODE_TIMEOUT_MS] ?: defaults.barcodeTimeoutMs,
            countEnabled = prefs[COUNT_ENABLED] ?: defaults.countEnabled,
            minCount = prefs[MIN_COUNT] ?: defaults.minCount,
            countWindowMs = prefs[COUNT_WINDOW_MS] ?: defaults.countWindowMs,
            epcEnabled = prefs[EPC_ENABLED] ?: defaults.epcEnabled,
            epcPolicy = EpcPolicy.entries.firstOrNull {
                it.name == prefs[EPC_POLICY]
            } ?: defaults.epcPolicy,
            epcMatch = EpcMatch.entries.firstOrNull {
                it.name == prefs[EPC_MATCH]
            } ?: defaults.epcMatch,
            epcPattern = prefs[EPC_PATTERN] ?: defaults.epcPattern,
            epcLength = prefs[EPC_LENGTH]
        )
    }
}