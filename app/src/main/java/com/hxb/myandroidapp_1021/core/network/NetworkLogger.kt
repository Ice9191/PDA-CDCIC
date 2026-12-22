package com.hxb.myandroidapp_1021.core.network

import android.util.Log
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.core.network.model.ApiResponse
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import java.lang.reflect.Method
import okhttp3.Request
import retrofit2.Invocation
import retrofit2.Response
import retrofit2.http.Path
import retrofit2.http.Url
import retrofit2.Call as RetrofitCall

/**
 * 请求了哪个接口、耗时多久、在哪里失败
 */
object NetworkLogger {
    fun <T> logRequest(
        call: RetrofitCall<ApiResponse<T>>,
        response: Response<ApiResponse<T>>?,
        error: Throwable?,
        elapsedMillis: Long
    ) {
        val originalRequest = runCatching { call.request() }.getOrNull()
        val request = response?.raw()?.request ?: originalRequest
        val apiMethod = originalRequest?.tag(Invocation::class.java)?.method()
        val api = apiMethod?.let { "${it.declaringClass.simpleName}.${it.name}" } ?: "-"
        val target = sanitizedTarget(originalRequest, request, apiMethod)
        val outcome = when (error) {
            null -> "SUCCESS"
            is CancellationException -> "CANCELED"
            is NetworkException.Http -> "HTTP_ERROR"
            is NetworkException -> if (error.cause is SerializationException) "DECODE_ERROR" else error.type.name
            else -> error.javaClass.simpleName
        }
        val status = response?.code() ?: "-"
        val businessCode = response?.body()?.code ?: "-"
        Log.d(
            "HttpClient",
            "api=$api method=${request?.method ?: "-"} target=$target result=$outcome " +
                    "http=$status business=$businessCode elapsedMs=$elapsedMillis"
        )
    }

    private fun sanitizedTarget(
        originalRequest: Request?,
        request: Request?,
        apiMethod: Method?
    ): String {
        val hasDynamicPath = apiMethod?.parameterAnnotations?.any { annotations ->
            annotations.any { it is Path || it is Url }
        } ?: true
        val url = request?.url ?: return "-"
        if (hasDynamicPath || url.encodedPath != originalRequest?.url?.encodedPath) {
            return url.redact()
        }
        return url.newBuilder()
            .username("")
            .password("")
            .query(null)
            .fragment(null)
            .build()
            .toString()
    }
}
