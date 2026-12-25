package com.hxb.myandroidapp_1021.core.session

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.hxb.myandroidapp_1021.feedback.error.SessionError
import com.hxb.myandroidapp_1021.feedback.other.SessionException
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.ProviderException
import javax.crypto.BadPaddingException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject

private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
private const val TOKEN_KEY_ALIAS = "pda_session_token"
private const val CIPHER_TRANSFORMATION = "AES/GCM/NoPadding"
private const val IV_SIZE_BYTES = 12
private const val TAG_SIZE_BITS = 128
private const val PAYLOAD_OVERHEAD_BYTES = IV_SIZE_BYTES + TAG_SIZE_BITS / Byte.SIZE_BITS

class TokenCipher @Inject constructor() {
    fun encrypt(
        token: String,
        sessionMetadata: ByteArray
    ): String = runCipher {
        val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        cipher.updateAAD(sessionMetadata)
        val ciphertext = cipher.doFinal(token.encodeToByteArray())
        // 先拼接初始化向量和加密结果，再进行 Base64 编码
        Base64.encodeToString(cipher.iv + ciphertext, Base64.NO_WRAP)
    }

    fun decrypt(
        encryptedToken: String,
        sessionMetadata: ByteArray
    ): String? {
        val payload = try {
            Base64.decode(encryptedToken, Base64.NO_WRAP)
        } catch (_: IllegalArgumentException) {
            return null
        }
        if (payload.size <= PAYLOAD_OVERHEAD_BYTES) return null

        return runCipher {
            val key = loadKey() ?: return@runCipher null
            val parameters = GCMParameterSpec(TAG_SIZE_BITS, payload, 0, IV_SIZE_BYTES)
            val cipher = Cipher.getInstance(CIPHER_TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, parameters)
            cipher.updateAAD(sessionMetadata)
            try {
                cipher.doFinal(payload, IV_SIZE_BYTES, payload.size - IV_SIZE_BYTES)
                    .decodeToString()
            } catch (_: BadPaddingException) {
                null
            }
        }
    }

    private inline fun <T> runCipher(block: () -> T): T = try {
        block()
    } catch (error: GeneralSecurityException) {
        throw SessionException(SessionError.CIPHER_FAILED, error)
    } catch (error: IOException) {
        throw SessionException(SessionError.CIPHER_FAILED, error)
    } catch (error: ProviderException) {
        throw SessionException(SessionError.CIPHER_FAILED, error)
    }

    private fun loadKey(): SecretKey? {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        return keyStore.getKey(TOKEN_KEY_ALIAS, null) as? SecretKey
    }

    private fun getOrCreateKey(): SecretKey {
        loadKey()?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val parameters = KeyGenParameterSpec.Builder(
            TOKEN_KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setKeySize(256)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .build()
        generator.init(parameters)
        return generator.generateKey()
    }
}
