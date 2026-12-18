package edu.nus.xxandroidwalkthrough20261214.data.network

import edu.nus.xxandroidwalkthrough20261214.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import java.io.IOException
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val photoApi: PhotoApiService by lazy {
        retrofit.create(PhotoApiService::class.java)
    }

    val userApi: UserApiService by lazy {
        retrofit.create(UserApiService::class.java)
    }
}

/** Runs a Retrofit call off the main thread and maps failures to a [Result] with a readable message. */
suspend fun <T> apiCall(block: suspend () -> T): Result<T> = withContext(Dispatchers.IO) {
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Result.failure(Exception(httpMessage(e)))
    } catch (_: IOException) {
        Result.failure(Exception("Cannot reach server. Is the backend running?"))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Unexpected error"))
    }
}

private fun httpMessage(e: HttpException): String {
    val body = try { e.response()?.errorBody()?.string() } catch (_: Exception) {null}
    val detail = body?.let {
        try {
            val json = JSONObject(it)
            json.optString("detail").ifBlank { json.optString("message") }
                .ifBlank { json.optString("error") }
        } catch (_: Exception) {
            null
        }
    }
    return if (detail.isNullOrBlank())
            "Server error (HTTP ${e.code()})"
    else
        detail
    }

