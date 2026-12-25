package com.hxb.myandroidapp_1021.core.session

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.hxb.myandroidapp_1021.core.session.model.SessionSnapshot
import com.hxb.myandroidapp_1021.core.session.model.StoredSession
import com.hxb.myandroidapp_1021.feedback.error.StorageError
import com.hxb.myandroidapp_1021.feedback.other.StorageException
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val CONFIGURED_BASE_URL = stringPreferencesKey("configured_base_url")
private val SESSION_BASE_URL = stringPreferencesKey("session_base_url")
private val TOKEN_CIPHERTEXT = stringPreferencesKey("token_ciphertext")
private val EXPIRES_AT = stringPreferencesKey("expires_at")

@Singleton
class SessionStore @Inject constructor(
    @ApplicationContext context: Context
) {
    // Keystore 的密钥绑定当前设备，会话文件放在系统备份范围之外
    private val dataStore = PreferenceDataStoreFactory.create(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
    ) {
        File(context.noBackupFilesDir, "session.preferences_pb")
    }

    suspend fun read(): SessionSnapshot = try {
        dataStore.data.first().toSnapshot()
    } catch (error: CancellationException) {
        throw error
    } catch (error: IOException) {
        throw StorageException(StorageError.SESSION_READ_FAILED, error)
    }

    suspend fun update(
        transform: (SessionSnapshot) -> SessionSnapshot
    ): SessionSnapshot = try {
        dataStore.edit { preferences ->
            val current = preferences.toSnapshot()
            val updated = transform(current)
            preferences.writeSnapshot(updated)
        }.toSnapshot()
    } catch (error: CancellationException) {
        throw error
    } catch (error: IOException) {
        throw StorageException(StorageError.SESSION_WRITE_FAILED, error)
    }

    private fun Preferences.toSnapshot(): SessionSnapshot {
        val baseUrl = this[SESSION_BASE_URL]
        val encryptedToken = this[TOKEN_CIPHERTEXT]
        val expiresAt = this[EXPIRES_AT]
        val session = if (baseUrl != null && encryptedToken != null && expiresAt != null) {
            StoredSession(
                baseUrl = baseUrl,
                encryptedToken = encryptedToken,
                expiresAt = expiresAt
            )
        } else {
            null
        }
        return SessionSnapshot(
            configuredBaseUrl = this[CONFIGURED_BASE_URL],
            session = session
        )
    }

    private fun MutablePreferences.writeSnapshot(
        snapshot: SessionSnapshot
    ) {
        setOrRemove(CONFIGURED_BASE_URL, snapshot.configuredBaseUrl)
        setOrRemove(SESSION_BASE_URL, snapshot.session?.baseUrl)
        setOrRemove(TOKEN_CIPHERTEXT, snapshot.session?.encryptedToken)
        setOrRemove(EXPIRES_AT, snapshot.session?.expiresAt)
    }

    private fun MutablePreferences.setOrRemove(
        key: Preferences.Key<String>,
        value: String?
    ) {
        if (value == null) {
            remove(key)
        } else {
            this[key] = value
        }
    }
}
