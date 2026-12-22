package com.hxb.myandroidapp_1021.core.rfid

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log
import com.hxb.myandroidapp_1021.R
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

private val SOUND_PLAY_INTERVAL = 200.milliseconds

class RfidScanSound @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    /**
     * 预加载扫描音效，每个请求播放一次，节奏独立于 RFID 读取和页面更新
     */
    suspend fun playQueued(
        requests: ReceiveChannel<Unit>
    ) {
        withContext(Dispatchers.IO) {
            var soundPool: SoundPool? = null
            try {
                val pool = createSoundPool()
                soundPool = pool

                val loaded = CompletableDeferred<Boolean>()
                pool.setOnLoadCompleteListener { _, _, status -> loaded.complete(status == 0) }
                val soundId = pool.load(context, R.raw.scan, 1)
                if (soundId == 0 || !loaded.await()) {
                    Log.w("RfidScanSound", "RFID 提示音加载失败")
                    return@withContext
                }

                for (request in requests) {
                    if (pool.play(soundId, 1f, 1f, 1, 0, 1f) == 0) {
                        Log.w("RfidScanSound", "RFID 提示音播放失败")
                    }
                    delay(SOUND_PLAY_INTERVAL)
                }
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: RuntimeException) {
                Log.w("RfidScanSound", "RFID 提示音不可用", failure)
            } finally {
                requests.cancel()
                soundPool?.release()
            }
        }
    }

    private fun createSoundPool(): SoundPool {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        return SoundPool.Builder()
            .setMaxStreams(1)
            .setAudioAttributes(attributes)
            .build()
    }
}
