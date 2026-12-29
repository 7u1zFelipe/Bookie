package com.luizfelipe.bookie.net

import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

class HttpStatusException(val code: Int) : IOException("HTTP $code")

object Http {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun getText(url: String): String = withContext(Dispatchers.IO) {
        execute(url).use { it.body!!.string() }
    }

    /** Grava em um arquivo temporário e só troca pelo definitivo quando termina. */
    suspend fun download(url: String, target: File, onProgress: (Float) -> Unit = {}) =
        withContext(Dispatchers.IO) {
            target.parentFile?.mkdirs()
            val part = File(target.path + ".part")
            try {
                execute(url).use { response ->
                    val body = response.body!!
                    val total = body.contentLength()
                    var done = 0L
                    part.outputStream().use { output ->
                        val input = body.byteStream()
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            ensureActive()
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            done += read
                            if (total > 0) onProgress(done.toFloat() / total)
                        }
                    }
                }
                if (!part.renameTo(target)) throw IOException("Não foi possível salvar ${target.name}")
            } finally {
                part.delete()
            }
        }

    suspend fun send(request: Request): ByteArray = withContext(Dispatchers.IO) {
        execute(request).use { it.body!!.bytes() }
    }

    private suspend fun execute(url: String): Response =
        execute(Request.Builder().url(url).header("User-Agent", "Bookie-Android").build())

    private suspend fun execute(request: Request): Response {
        val response = client.newCall(request).await()
        if (!response.isSuccessful) {
            response.close()
            throw HttpStatusException(response.code)
        }
        return response
    }

    private suspend fun Call.await(): Response = suspendCancellableCoroutine { continuation ->
        continuation.invokeOnCancellation { cancel() }
        enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (continuation.isActive) continuation.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                if (continuation.isActive) continuation.resume(response) else response.close()
            }
        })
    }
}
